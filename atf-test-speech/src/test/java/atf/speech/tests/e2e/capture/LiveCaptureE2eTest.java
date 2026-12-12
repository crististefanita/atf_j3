package atf.speech.tests.e2e.capture;

import atf.speech.capture.live.windows.WindowsPcmSource;
import atf.speech.tests.support.capture.NativeCaptureRuns;
import atf.speech.capture.live.*;
import atf.speech.sherpa.*;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;

@SherpaNativeTest
@EnabledIfSystemProperty(named = "atf.speech.capture", matches = "true")
public class LiveCaptureE2eTest {
    @ParameterizedTest @EnumSource(CaptureSettings.Source.class)
    void actualDeviceAndPersistentAsrShareTheSamePcmReceipt(CaptureSettings.Source source, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var capture = NativeCaptureRuns.settings(source);
        checks.equals("Explicit requested source", source, capture.source());
        var settings = SherpaSettings.load(Path.of(System.getProperty("atf.speech.sherpa.config")));
        try (var engine = new SherpaStreamEngine(settings); var input = WindowsPcmSource.start(capture); var stop = NativeCaptureRuns.stopAfter(input, 2000)) {
            var revisions = new AtomicLong();
            var result = new LiveSpeechTranscriber(engine).transcribe(input, update -> revisions.set(update.revision()));
            observation.recordStreamContract(result.stream()); observation.recordLiveCapture(result);
            checks.equals("Device and ASR count correlate", result.capture().deliveredSamples(), result.stream().evidence().inputSamples());
            checks.equals("Effective native transducer model type", settings.modelType().name(), result.stream().evidence().modelType());
            checks.equals("Device and ASR bytes correlate", result.capture().pcmSha256(), result.stream().evidence().pcmSha256());
            checks.isTrue("Final follows every replaceable partial", result.stream().finalUpdate().revision() > revisions.get());
            checks.isTrue("Final flush stays within the existing smoke budget", result.stoppedSourceToFinal().toMillis() <= Long.getLong("atf.speech.sherpa.final.max.ms", 1000));
        }
    }
}
