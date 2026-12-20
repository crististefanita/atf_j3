package atf.speech.acceptance.reporting;

import atf.speech.tests.component.media.CanonicalPreparationComponentTest;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.AtfUnitTest;
import atf.testkit.assertions.RecordedAssertions;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.junit.jupiter.api.Assertions.*;

/** Consumer adapter regressions using real JUnit and the delivered JAR; these are not ASR acceptance. */
@AtfUnitTest @Isolated
class SpeechAssertionRequirementTest {
    @TempDir Path temporary;
    private static final IllegalStateException PRIMARY = new IllegalStateException("original fixture failure");

    @Test void eachInvocationKeepsItsOwnCoverageVerdictAndStandardRowsInBothRenderers() throws Exception {
        for (var renderer : SpeechReportRun.Renderer.values()) {
            var run = execute(MatrixFixture.class, renderer);
            assertEquals(6, run.summary().getTestsFoundCount());
            assertEquals(1, run.summary().getTestsSucceededCount());
            assertEquals(4, run.summary().getTestsFailedCount());
            assertEquals(1, run.summary().getTestsAbortedCount());
            assertTrue(run.summary().getFailures().stream().anyMatch(failure -> failure.getException() == PRIMARY));
            var rows = rows(run.file());
            var coverage = rows.stream().filter(row -> row.child(0).text().equals("Audited assertion coverage / TEST BODY")).toList();
            assertEquals(2, coverage.size());
            for (var row : coverage) {
                assertEquals("at least 1 evaluated assertion", row.child(1).text());
                assertEquals("0", row.child(2).text()); assertTrue(failed(row));
            }
            var suffix = rows.stream().filter(row -> row.child(0).text().equals("suffix beyond preview")).findFirst().orElseThrow();
            assertTrue(failed(suffix));
            assertTrue(suffix.child(1).text().length() <= 240 && suffix.child(2).text().length() <= 240);
            assertEquals(suffix.child(1).text(), suffix.child(2).text(), "The hidden suffix mismatch still has a FAIL verdict");
            assertTrue(Files.readString(run.file()).contains("controlled fixture abort"));
        }
    }

    @Test void caughtAndHandledAssertionsCannotProduceAFalsePassReport() throws Exception {
        for (var renderer : SpeechReportRun.Renderer.values()) {
            var run = execute(HandledFixture.class, renderer);
            assertEquals(2, run.summary().getTestsFailedCount()); assertEquals(0, run.summary().getTestsSucceededCount());
            var rows = rows(run.file());
            assertEquals(2, rows.stream().filter(row -> row.child(0).text().startsWith("original mismatch") && failed(row)).count());
            assertTrue(rows.stream().noneMatch(row -> row.child(0).text().startsWith("Audited assertion coverage")));
        }
    }

    @Test void canonicalSourceComparisonStaysConciseAndRejectsAnIdenticallyNamedCopy() throws Exception {
        for (var renderer : SpeechReportRun.Renderer.values()) {
            var positive = execute(CanonicalPreparationComponentTest.class, renderer);
            assertEquals(1, positive.summary().getTestsSucceededCount());
            assertEquals(List.of("true", "true"), canonicalValues(positive.file(), false));
            assertTrue(Files.readString(positive.file()).contains("Media preparation / complete"));

            var negative = execute(WrongCanonicalTarget.class, renderer);
            assertEquals(1, negative.summary().getTestsFailedCount());
            assertEquals(List.of("true", "false"), canonicalValues(negative.file(), true));
        }
    }

    private static List<String> canonicalValues(Path report, boolean shouldFail) throws Exception {
        var row = rows(report).stream()
                .filter(candidate -> candidate.child(0).text().equals("Canonical WAV uses the original source path"))
                .findFirst().orElseThrow();
        assertEquals(shouldFail, failed(row));
        return List.of(row.child(1).text(), row.child(2).text());
    }

    private record Run(Path file, org.junit.platform.launcher.listeners.TestExecutionSummary summary) { }

    private Run execute(Class<?> fixture, SpeechReportRun.Renderer renderer) throws Exception {
        Path root = Path.of(System.getProperty("atf.speech.audit.probe.directory", temporary.toString()));
        Path output = root.resolve(fixture.getSimpleName() + "-" + renderer + "-" + UUID.randomUUID());
        String priorDirectory = System.getProperty("atf.speech.report.directory"), priorRenderer = System.getProperty("atf.speech.report.renderer");
        try {
            System.setProperty("atf.speech.report.directory", output.toString()); System.setProperty("atf.speech.report.renderer", renderer.name());
            var listener = new SummaryGeneratingListener();
            LauncherFactory.create().execute(LauncherDiscoveryRequestBuilder.request().selectors(selectClass(fixture)).build(), listener);
            try (var files = Files.list(output)) {
                var reports = files.filter(file -> file.toString().endsWith(".html")).toList();
                assertEquals(1, reports.size(), "One class owner aggregates its own invocation results");
                return new Run(reports.getFirst(), listener.getSummary());
            }
        } finally { restore("atf.speech.report.directory", priorDirectory); restore("atf.speech.report.renderer", priorRenderer); }
    }

    private static void restore(String key, String value) { if (value == null) System.clearProperty(key); else System.setProperty(key, value); }
    private static List<Element> rows(Path file) throws Exception {
        return Jsoup.parse(Files.readString(file)).select("table.helm-validation-table tr, table.assertions tr").stream()
                .filter(row -> row.childrenSize() == 4 && row.child(0).normalName().equals("td")).toList();
    }
    private static boolean failed(Element row) { return row.child(3).text().contains("❌") || row.child(3).text().equalsIgnoreCase("Fail"); }

    @SpeechComponentTest(source = "CONTRACT / canonical path mismatch under a long staging root")
    static class WrongCanonicalTarget {
        @Test void rejectsCopyWithTheSameFilename(RecordedAssertions checks) {
            Path root = Path.of(System.getProperty("atf.speech.report.directory"))
                    .resolve("temporary-workspace-context/".repeat(12));
            CanonicalPreparationComponentTest.verifyCanonicalSource(checks,
                    root.resolve("source/canonical.wav"), root.resolve("copy/canonical.wav"));
        }
    }

    @SpeechComponentTest(source = "CONTRACT / audit adapter fixture; no ASR, VAD or network executed")
    static class MatrixFixture {
        @BeforeEach void setup(RecordedAssertions checks) { checks.equals("setup prerequisite", 1, 1); }
        @Test void audited(RecordedAssertions checks) { checks.equals("body proof", "expected", "expected"); }
        @Test void emptyBody() { }
        @Test void plainJUnitBody() { org.junit.jupiter.api.Assertions.assertEquals(1, 1); }
        @Test void originalFailure() { throw PRIMARY; }
        @Test void abort() { Assumptions.assumeTrue(false, "controlled fixture abort"); }
        @Test void previewMismatch(RecordedAssertions checks) {
            String prefix = "word ".repeat(100); checks.equals("suffix beyond preview", prefix + "fifteen", prefix + "fifty");
        }
    }

    @SpeechComponentTest(source = "CONTRACT / exception handler fixture; no ASR, VAD or network executed")
    @ExtendWith(ConsumeAssertion.class)
    static class HandledFixture {
        @Test void caught(RecordedAssertions checks) { try { checks.equals("original mismatch caught", 1, 2); } catch (AssertionError expected) { } }
        @Test void handled(RecordedAssertions checks) { checks.equals("original mismatch handled", 1, 2); }
    }
    public static class ConsumeAssertion implements TestExecutionExceptionHandler {
        @Override public void handleTestExecutionException(org.junit.jupiter.api.extension.ExtensionContext context, Throwable failure) throws Throwable {
            if (!(failure instanceof AssertionError)) throw failure;
        }
    }
}
