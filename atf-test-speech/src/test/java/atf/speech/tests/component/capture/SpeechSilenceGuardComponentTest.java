package atf.speech.tests.component.capture;

import atf.speech.*;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.tests.support.*;
import atf.speech.whisper.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/** Acoustic no-speech acceptance, using an independently empty reference. */
@SpeechComponentTest(source = "LOCAL_INFERENCE / pinned VAD; silence and non-speech acceptance")
@Tag("speech-native")
@EnabledIfSystemProperty(named = "atf.speech.native", matches = "true")
public class SpeechSilenceGuardComponentTest {
    static Stream<SpeechAudioCorpus.Sample> samples() throws Exception {
        return SpeechAudioCorpus.samples().stream().filter(sample -> sample.reference().isEmpty());
    }
    @ParameterizedTest(name="{0}") @MethodSource("samples")
    void noSpeechProducesNoInventedWordsOrSegments(SpeechAudioCorpus.Sample sample, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var settings=WhisperSettings.load(Path.of(System.getProperty("atf.speech.config")));
        var actual=new WhisperCppTranscriber(settings).transcribe(new AudioFile(sample.path()));
        var result=TranscriptAssessment.evaluate(sample.reference(),actual,sample.maximumWer());
        observation.record(sample.id(),result);
        checks.isTrue("Independent empty reference accepts zero insertions",result.accepted());
        checks.equals("No invented transcript", "", actual.text());
        checks.equals("No out-of-audio placeholder segment",0,actual.evidence().orElseThrow().segments().size());
        checks.equals("Pinned VAD identity",settings.vad().evidence(),actual.evidence().orElseThrow().voiceActivity());
        checks.isTrue("Raw native JSON retained",Files.isRegularFile(actual.evidence().orElseThrow().artifactDirectory().resolve("transcript.json")));
    }
}
