package atf.speech.tests.e2e;
import atf.speech.*;
import atf.speech.media.*;
import atf.speech.whisper.*;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.nio.file.Path;
import java.util.Optional;

@SpeechNativeTest
@EnabledIfSystemProperty(named="atf.speech.media",matches="true")
public class MediaTranscriptionE2eTest {
    @Test void videoToCanonicalAudioToTextRetainsIndependentWordsAndProvenance(RecordedAssertions checks,SpeechObservation observation) throws Exception {
        var settings=WhisperSettings.load(Path.of(System.getProperty("atf.speech.config")));
        var profile=FfmpegSettings.load(Path.of(System.getProperty("atf.speech.media.config")));
        var prepared=new LocalMediaPreparation(settings,Optional.of(profile)).prepare(Path.of(System.getProperty("atf.speech.media.inputs")).resolve("synthetic.mp4"));
        var actual=new WhisperCppTranscriber(settings).transcribe(new AudioFile(prepared.canonical()));
        var reference=SpeechAudioCorpus.samples().stream().filter(sample->sample.id().equals("synthetic-en")).findFirst().orElseThrow();
        var assessment=TranscriptAssessment.evaluate(reference.reference(),actual,reference.maximumWer());
        observation.record("synthetic-mp4",assessment);observation.recordPreparation(prepared);
        checks.equals("Whisper received the audited normalized bytes",prepared.canonicalSha256(),actual.evidence().orElseThrow().audio().sha256());
        checks.equals("Actual local inference",EngineIdentity.Origin.LOCAL_INFERENCE,actual.engine().origin());
        checks.isTrue("Independent original text threshold is unchanged after AAC/video",assessment.accepted());
        checks.isFalse("Video transcript is not empty",actual.text().isBlank());
    }
}
