package atf.speech.acceptance.reporting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class SupportingArtifactObservationTest {
    @TempDir Path root;
    @Test void fullSupportingArtifactCannotInventRecognitionOrAcceptance() throws Exception {
        Path file = Files.writeString(root.resolve("audit.json"), "{\"reference\":\"" + "independent full reference ".repeat(20) + "\"}");
        var observation = new SpeechObservation(); observation.recordSupportingArtifact("Independent supporting evidence", file);
        var evidence = observation.reportEvidence("component", "ARTIFACT_REPLAY / no ASR");
        assertFalse(observation.hasOutcome()); assertTrue(observation.comparisons().isEmpty());
        assertEquals(file.toUri(), evidence.artifacts().getFirst().location());
        assertTrue(Files.readString(file).length() > 240); assertEquals(64, evidence.artifacts().getFirst().sha256().length());
    }
}
