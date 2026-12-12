package atf.speech.tests.component.capture;

import atf.speech.capture.live.windows.WindowsPcmSource;
import atf.speech.tests.support.capture.NativeCaptureRuns;
import atf.speech.capture.live.*;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@SpeechComponentTest(source = "LOCAL_DEVICE / actual Windows capture and delivery; no ASR quality verdict")
@EnabledIfSystemProperty(named = "atf.speech.capture", matches = "true")
public class DeviceCaptureComponentTest {
    @ParameterizedTest @EnumSource(CaptureSettings.Source.class)
    void actualDeviceDeliversOnlyAfterVerifiedStop(CaptureSettings.Source source, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var settings = NativeCaptureRuns.settings(source);
        checks.equals("Explicit requested source", source, settings.source());
        try (var input = WindowsPcmSource.start(settings); var stop = NativeCaptureRuns.stopAfter(input, 2000)) {
            long samples = 0;
            for (var frame = input.read(); frame.isPresent(); frame = input.read()) {
                checks.equals("Canonical frame has no gap or duplicate", samples, frame.orElseThrow().firstSample()); samples = frame.orElseThrow().endSample();
            }
            var evidence = input.evidence(); observation.recordCaptureContract(evidence);
            checks.equals("All native PCM reached the consumer", samples, evidence.deliveredSamples());
            checks.equals("No app queue loss", 0L, evidence.statistics().droppedSamples());
            checks.equals("Resolved endpoint source", source, evidence.device().endpoint().source());
            checks.isTrue("Requested stop drained within the configured budget", evidence.stopDrainNanos() <= settings.stopTimeoutMillis() * 1000000L);
        }
    }
}
