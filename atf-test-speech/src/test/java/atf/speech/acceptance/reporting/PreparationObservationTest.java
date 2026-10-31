package atf.speech.acceptance.reporting;

import atf.speech.*;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.tests.support.CanonicalPreparationFixture;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class PreparationObservationTest {
    @TempDir Path directory;

    @Test void preparationPublishesFactsAndNumericReceiptWithoutARecognitionResult() throws Exception {
        var prepared = CanonicalPreparationFixture.prepare(directory);
        var observation = new SpeechObservation();
        observation.recordPreparation(prepared);
        var evidence = observation.reportEvidence("component", "CONTRACT / preparation only");
        assertFalse(observation.hasOutcome());
        assertTrue(observation.comparisons().isEmpty());
        assertEquals("71520", observation.fields().get("Canonical PCM frames"));
        assertTrue(evidence.fields().stream().anyMatch(row -> row.value().contains("preparation only")));
        assertTrue(evidence.artifacts().stream().anyMatch(artifact -> artifact.label().equals("Media preparation receipt") && artifact.sha256().length() == 64));
        var receipt = new ObjectMapper().readTree(prepared.evidence().artifactDirectory().resolve("acceptance-observation.json").toFile());
        assertEquals(3, receipt.path("schemaVersion").intValue());
        assertEquals(71520, receipt.path("preparation").path("evidence").path("canonicalAudio").path("frames").longValue());
        assertTrue(receipt.path("preparation").path("evidence").path("canonicalAudio").path("frames").isIntegralNumber());
        assertThrows(IllegalStateException.class, () -> observation.recordPreparation(prepared));
    }

    @Test void aLaterRecognitionPreservesTheIndependentPreparationFacts() throws Exception {
        var observation = new SpeechObservation();
        observation.recordPreparation(CanonicalPreparationFixture.prepare(directory));
        var actual = new Transcript("hello", new EngineIdentity("projection-fixture", "1", "none", EngineIdentity.Origin.TEST_FIXTURE));
        observation.record("fixture", TranscriptAssessment.evaluate("hello", actual, 0));
        assertTrue(observation.hasOutcome());
        assertEquals("71520", observation.fields().get("Canonical PCM frames"));
        assertEquals("hello", observation.comparisons().getFirst().actual());
        assertEquals("TEST_FIXTURE", observation.fields().get("Recognition origin"));
    }

    @Test void rejectedRecognitionAndReceiptFailureKeepPreparationAndThePrimaryCause() throws Exception {
        var observation = new SpeechObservation();
        observation.recordPreparation(CanonicalPreparationFixture.prepare(directory));
        Path blocked = Files.writeString(directory.resolve("not-a-directory"), "fixture");
        var cause = new java.io.IOException("native cause");
        var original = new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "original failure", cause, blocked);
        observation.recordRejectedPreservingFailure(original);
        assertSame(cause, original.getCause());
        assertEquals(1, original.getSuppressed().length);
        assertEquals("71520", observation.fields().get("Canonical PCM frames"));
        assertEquals("INVALID_OUTPUT", observation.fields().get("Rejected native result / category"));
        assertTrue(observation.hasOutcome());
    }
}
