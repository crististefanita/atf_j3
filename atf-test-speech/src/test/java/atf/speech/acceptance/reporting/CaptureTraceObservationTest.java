package atf.speech.acceptance.reporting;

import atf.speech.capture.live.CaptureFailure;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class CaptureTraceObservationTest {
    @TempDir Path temporary;
    @Test void rejectedSourceProjectsTheCompleteBoundedDiagnosticWithoutQualityComparisons() throws Exception {
        String text = "# capture-packet-trace v1 / fixture only\n2\t101\t102\t1\tREJECTED\n";
        Path trace = temporary.resolve("capture-packet-trace.tsv"); Files.writeString(trace, text);
        var observation = new SpeechObservation();
        observation.recordCaptureRejected(new CaptureFailure(CaptureFailure.Kind.DISCONTINUITY, "native flag=1"), temporary);
        var evidence = observation.reportEvidence("component", "TEST_FIXTURE / no device");
        assertTrue(evidence.bodies().stream().anyMatch(body -> body.text().equals(text)));
        assertTrue(evidence.artifacts().stream().anyMatch(artifact -> artifact.label().equals("capture-packet-trace.tsv")));
        assertEquals("DISCONTINUITY", observation.fields().get("Capture rejection"));
        assertTrue(observation.comparisons().isEmpty());
        assertFalse(observation.fields().containsKey("Transcript / complete"));
    }
    @Test void oversizedDiagnosticCannotReplaceTheNativeFailureOrCreateAResult() throws Exception {
        Files.writeString(temporary.resolve("capture-packet-trace.tsv"), "x".repeat(16385));
        var observation = new SpeechObservation();
        var nativeFailure = new CaptureFailure(CaptureFailure.Kind.DISCONTINUITY, "native flag=1");
        assertThrows(java.io.IOException.class, () -> observation.recordCaptureRejected(nativeFailure, temporary));
        assertTrue(observation.hasOutcome()); assertTrue(observation.comparisons().isEmpty());
        assertEquals("DISCONTINUITY", observation.fields().get("Capture rejection"));
        assertEquals("native flag=1", nativeFailure.getMessage());
    }
    @Test void olderRunsWithoutTimingRemainUsableAndDoNotInventClockMeasurements() throws Exception {
        var observation = new SpeechObservation();
        observation.recordCaptureRejected(new CaptureFailure(CaptureFailure.Kind.TIMEOUT, "before ready"), temporary);
        assertFalse(observation.fields().containsKey("Capture timing scope"));
        assertTrue(observation.reportEvidence("component", "TEST_FIXTURE").bodies().isEmpty());
    }
}
