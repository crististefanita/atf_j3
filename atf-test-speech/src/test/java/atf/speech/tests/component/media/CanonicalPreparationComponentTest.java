package atf.speech.tests.component.media;

import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.media.PreparationEvidence;
import atf.speech.tests.support.CanonicalPreparationFixture;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

@SpeechComponentTest(source = "CONTRACT / canonical WAV preparation; no FFmpeg, ASR or VAD executed")
public class CanonicalPreparationComponentTest {

    @Test void preparationIsAuditableWithoutRecognitionOrAMediaRuntime(RecordedAssertions checks,
                                                                      SpeechObservation observation) throws Exception {
        Path output = Path.of(System.getProperty("atf.speech.report.directory", "target/speech-reports")).toAbsolutePath().normalize();
        Path evidence = Files.createTempDirectory(Files.createDirectories(output.resolve("component-evidence")), "canonical-");
        var prepared = CanonicalPreparationFixture.prepare(evidence);
        observation.recordPreparation(prepared);
        checks.equals("Preparation decision", PreparationEvidence.Mode.CANONICAL_WAV, prepared.evidence().mode());
        verifyCanonicalSource(checks, prepared.original(), prepared.canonical());
        checks.equals("Reference PCM frames", 71520L, prepared.evidence().canonicalAudio().frames());
        checks.equals("No conversion interval", Duration.ZERO, prepared.evidence().conversionWall());
        checks.equals("No external media tool", null, prepared.evidence().tool());
        checks.isTrue("Canonical preparation receipt retained", Files.isRegularFile(prepared.evidence().receipt()));
        checks.isFalse("Preparation must not invent recognition", observation.hasOutcome());
    }

    public static void verifyCanonicalSource(RecordedAssertions checks, Path original, Path canonical) {
        checks.isTrue("Canonical WAV uses the original source path", original.equals(canonical));
    }
}
