package atf.speech.tests.e2e.capture;

import atf.speech.tests.support.capture.ControlledDeviceSpeechRuns;
import atf.speech.capture.live.CaptureSettings;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** Requires an actual speaker-to-microphone acoustic path; unavailable routing is not a quality PASS. */
@SherpaNativeTest
@EnabledIfSystemProperty(named = "atf.speech.capture", matches = "true")
@EnabledIfSystemProperty(named = "atf.speech.capture.playback", matches = "true")
public class MicrophoneSpeechE2eTest {
    @Test void audiblePinnedSpeechUsesTheOriginalCompleteTextQualityGate(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        ControlledDeviceSpeechRuns.verify(CaptureSettings.Source.MICROPHONE, checks, observation);
    }
}
