package atf.speech.acceptance.reporting;

import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.speech.tests.support.CanonicalPreparationFixture;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class PreparationReportTest {
    @TempDir Path directory;

    @Test void bothRenderersRetainTwoIndependentPreparationOnlyInvocations() throws Exception {
        for (var renderer : SpeechReportRun.Renderer.values()) {
            Path report;
            try (var run = new SpeechReportRun(directory.resolve("reports"), renderer)) {
                report = run.reportPath();
                for (int index = 0; index < 2; index++) {
                    var prepared = CanonicalPreparationFixture.prepare(Files.createDirectory(directory.resolve(renderer + "-" + index)));
                    var observation = new SpeechObservation();
                    observation.recordPreparation(prepared);
                    long frames = prepared.evidence().canonicalAudio().frames();
                    var check = new AtfAssertion("Canonical fixture frames", "71520", Long.toString(frames), frames == 71520);
                    run.publish("PreparationFixture", "fixture", "preparation-" + index,
                            List.of(new PhaseEvidence("TEST BODY", List.of(check), AtfReportStatus.PASS, "", null)),
                            AtfReportStatus.PASS, "component", "CONTRACT / canonical PCM; no ASR", observation);
                }
            }
            String html = Files.readString(report);
            assertTrue(html.contains("preparation-0"));
            assertTrue(html.contains("preparation-1"));
            assertTrue(html.toLowerCase(java.util.Locale.ROOT).contains("canonical pcm frames"));
            assertTrue(html.contains("71520"));
            assertTrue(html.contains("not executed / preparation only"));
            assertTrue(html.contains("Media preparation receipt"));
            assertTrue(html.contains("CANONICAL_WAV"));
        }
    }
}
