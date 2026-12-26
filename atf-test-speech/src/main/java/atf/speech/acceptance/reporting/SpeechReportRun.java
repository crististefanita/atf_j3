package atf.speech.acceptance.reporting;

import atf.reporting.audit.AssertionAuditReport;
import atf.reporting.configuration.AtfReportConfigurationLoader;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.html.HtmlReportSession;
import atf.reporting.model.diagnostic.ReportPhaseDiagnostic;
import atf.reporting.security.SensitiveDataRedactor;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Consumer composition; renderer implementation and generic regressions remain in J0. */
public final class SpeechReportRun implements AutoCloseable {
    public enum Renderer { EXTENT, FALLBACK }
    private final AtfReportPorts.Session session;
    private final ReportingSettings settings;
    private final SensitiveDataRedactor redactor = new SensitiveDataRedactor();
    private final Thread owner = Thread.currentThread();
    private boolean closed;

    public SpeechReportRun(Path directory, Renderer renderer) {
        try { Files.createDirectories(directory); } catch (IOException failure) { throw new UncheckedIOException(failure); }
        Path file = directory.resolve("speech-audit-" + renderer.name().toLowerCase(Locale.ROOT) + "-"
                + Instant.now().toString().replace(':', '-') + "-" + UUID.randomUUID().toString().substring(0, 8) + ".html");
        settings = AtfReportConfigurationLoader.load().reportingSettings();
        session = renderer == Renderer.EXTENT ? new ExtentReportSession(file, settings) : new HtmlReportSession(file, settings);
    }
    public int previewLimit() { return settings.assertionMaxDisplayCharacters(); }
    public String display(String name, String value) { return redactor.redactField(name, value); }

    public void publish(String testClass, String testPackage, String title,
                        List<PhaseEvidence> phases, AtfReportStatus status, String category, String recognitionSource,
                        SpeechObservation observation) {
        requireOwner();
        PhaseEvidence observationOwner=phases.stream().filter(data -> data.name().equals("TEST BODY")).findFirst()
                .orElse(phases.isEmpty()?null:phases.getFirst());
        String effectiveSource = observation.recognitionSource(recognitionSource);
        String assertionStep = "e2e".equals(category) ? "E2E assertions" : "Component assertions";
        try (var scenario = session.startScenario(testClass, testPackage, title, List.of(category, "speech", effectiveSource.split(" / ", 2)[0]))) {
            for (var data : phases) try (var phase = scenario.startPhase(data.name())) {
                if (data.timing() != null) phase.executionTiming(data.timing());
                if (data == observationOwner) {
                    if (!phase.supportsObservations()) throw new IllegalStateException("Speech audit requires Reporting observation support");
                    phase.observation(observation.reportEvidence(category, effectiveSource));
                }
                if (data.name().equals("TEST BODY")) {
                    AssertionAuditReport.publishStep(phase, "Transcript quality", observation.comparisons(), AtfReportStatus.INFO);
                }
                AssertionAuditReport.publishStep(phase, assertionStep, data.checks(), data.status());
                if (!data.diagnostic().isBlank()) {
                    phase.diagnostic(data.status() == AtfReportStatus.SKIP ? ReportPhaseDiagnostic.Kind.EXECUTION_ABORTED
                            : ReportPhaseDiagnostic.Kind.EXECUTION_FAILURE, redactor.redactText(data.diagnostic()));
                }
                phase.complete(data.status());
            }
            scenario.complete(status);
        }
    }
    public Path reportPath() { return session.reportPath().toAbsolutePath().normalize(); }
    private void requireOwner() {
        if (closed || Thread.currentThread() != owner) throw new IllegalStateException("Closed report or concurrent publication");
    }
    @Override public void close() {
        if (closed) return;
        requireOwner();
        session.close();
        closed = true;
        if (!Files.isRegularFile(reportPath())) throw new IllegalStateException("Report was not published");
    }
}
