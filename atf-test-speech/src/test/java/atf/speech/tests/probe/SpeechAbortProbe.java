package atf.speech.tests.probe;

import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/** Explicit runner control: a real checked prerequisite followed by an intentional abort. */
@SpeechComponentTest
public class SpeechAbortProbe {
    @Test void abortMustRemainSkipAndUseAbortDiagnostic(RecordedAssertions checks) throws Exception {
        var sample = SpeechAudioCorpus.samples().getFirst();
        checks.equals("Prerequisite fixture SHA-256", sample.sha256(), PcmWaveFile.sha256(sample.path()));
        Assumptions.assumeTrue(false, "Controlled unavailable prerequisite / expected SKIP, not FAIL or PASS");
    }
}
