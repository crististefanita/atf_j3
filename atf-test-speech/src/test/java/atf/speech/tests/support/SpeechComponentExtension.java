package atf.speech.tests.support;

import atf.speech.acceptance.reporting.PhaseEvidence;
import atf.speech.acceptance.reporting.SpeechReportRun;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.model.timing.ReportPhaseTiming;
import atf.testkit.assertions.*;
import atf.testkit.reporting.AtfReportPath;
import atf.testkit.reporting.AtfReportPathPolicyResolver;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import java.nio.file.Path;
import java.util.Locale;

/** JUnit owns scope and outcome; main owns the consumer's report composition. */
public final class SpeechComponentExtension implements ComponentAuditAdapter {
    private final ComponentAuditExtension audit = ComponentAuditExtension.scoped(
            SpeechComponentExtension.class, Owner.class, SpeechComponentExtension::owner, SpeechComponentExtension::publication);
    @Override public ComponentAuditExtension auditExtension() { return audit; }
    private static SpeechObservation observation(ExtensionContext context) {
        return context.getStore(ExtensionContext.Namespace.create(SpeechComponentExtension.class, "observation"))
                .getOrComputeIfAbsent("result", ignored -> new SpeechObservation(), SpeechObservation.class);
    }
    @Override public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == SpeechObservation.class || audit.supportsParameter(parameter, context);
    }
    @Override public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == SpeechObservation.class ? observation(context) : audit.resolveParameter(parameter, context);
    }

    private static Owner owner(ExtensionContext context) {
        Path output = Path.of(System.getProperty("atf.speech.report.directory", "target/speech-reports")).toAbsolutePath().normalize();
        var renderer = SpeechReportRun.Renderer.valueOf(System.getProperty("atf.speech.report.renderer", "EXTENT").toUpperCase(Locale.ROOT));
        return new Owner(new SpeechReportRun(output, renderer));
    }
    private static final class Owner implements AutoCloseable {
        private final SpeechReportRun report;
        private boolean printPath;
        private Owner(SpeechReportRun report) { this.report = report; }
        @Override public void close() {
            report.close();
            if (printPath) System.out.println("ATF_REPORT_PATH=" + report.reportPath());
        }
    }
    private static ComponentAuditExtension.Publication publication(Owner owner, ExtensionContext context) {
        owner.printPath |= AtfReportPathPolicyResolver.resolve(context.getRequiredTestClass()) == AtfReportPath.Policy.ENABLED;
        return new ComponentAuditExtension.Publication() {
            @Override public AssertionValueDisplay display() { return new AssertionValueDisplay(owner.report.previewLimit(), owner.report::display); }
            @Override public ComponentAssertionAudit.AssertionRequirement assertionRequirement() {
                return ComponentAssertionAudit.AssertionRequirement.TEST_BODY;
            }
            @Override public void close() { /* The class/suite owner closes the shared report. */ }
            @Override public void publish(ComponentAssertionAudit.Result result) {
                if (result.failure() instanceof atf.speech.SpeechFailure failure && !observation(context).hasOutcome()) {
                    observation(context).recordRejectedPreservingFailure(failure);
                }
                if (result.failure() instanceof atf.speech.capture.live.CaptureFailure failure && !observation(context).hasOutcome()) {
                    observation(context).recordCaptureRejectedPreservingFailure(failure);
                }
                var phases = result.phases().stream().map(phase -> new PhaseEvidence(
                        phase.phase().name().replace('_', ' '),
                        phase.checks().stream().map(check -> new AtfAssertion(check.name(), check.expected(), check.actual(), check.passed())).toList(),
                        status(phase.outcome()), diagnostic(phase, result),
                        phase.timing().map(timing -> new ReportPhaseTiming(timing.elapsed(), timing.intervals())).orElse(null))).toList();
                owner.report.publish(context.getRequiredTestClass().getSimpleName(), context.getRequiredTestClass().getPackageName(),
                        context.getDisplayName(), phases, status(result.outcome()),
                        (context.getRequiredTestClass().isAnnotationPresent(SpeechNativeTest.class) || context.getRequiredTestClass().isAnnotationPresent(SherpaNativeTest.class)) ? "e2e" : "component",
                        source(context.getRequiredTestClass()), observation(context));
            }
        };
    }
    private static String source(Class<?> type) {
        if (type.isAnnotationPresent(SpeechNativeTest.class) || type.isAnnotationPresent(SherpaNativeTest.class)) return "LOCAL_INFERENCE / actual audio; pinned native engine and model";
        var component = type.getAnnotation(SpeechComponentTest.class);
        return component == null ? "UNDECLARED" : component.source();
    }
    private static String diagnostic(ComponentAssertionAudit.PhaseResult phase, ComponentAssertionAudit.Result result) {
        return result.failure() instanceof AssertionError && phase.checks().stream().anyMatch(check -> !check.passed())
                ? "" : phase.diagnostic();
    }
    private static AtfReportStatus status(ComponentAssertionAudit.Outcome outcome) {
        return switch (outcome) { case PASS -> AtfReportStatus.PASS; case FAIL -> AtfReportStatus.FAIL; case ABORTED -> AtfReportStatus.SKIP; };
    }
}
