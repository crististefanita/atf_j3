package atf.speech.tests.e2e.capture;

import atf.speech.tests.support.capture.ControlledDeviceSpeechRuns;
import atf.speech.capture.live.*;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** The independent file reference is evaluated only against the actual loopback transcript, never supplied to ASR. */
@SherpaNativeTest
@EnabledIfSystemProperty(named = "atf.speech.capture", matches = "true")
@EnabledIfSystemProperty(named = "atf.speech.capture.playback", matches = "true")
public class LoopbackSpeechE2eTest {
    @Test void audiblePinnedSpeechUsesTheOriginalCompleteTextQualityGate(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        ControlledDeviceSpeechRuns.verify(CaptureSettings.Source.SYSTEM_LOOPBACK, checks, observation);
    }
}
