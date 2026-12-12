package atf.speech.tests.component.media;
import atf.speech.*;
import atf.speech.media.*;
import atf.speech.whisper.*;
import atf.speech.tests.support.*;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.*;
import java.util.Optional;
import static atf.testkit.assertions.AuditedAssertions.assertThrows;

@SpeechComponentTest(source="CONTRACT / local media preparation; tool pin when converted; no ASR executed")
@EnabledIfSystemProperty(named="atf.speech.media",matches="true")
public class MediaFileComponentTest {
    private static WhisperSettings speech() throws Exception {return WhisperSettings.load(Path.of(System.getProperty("atf.speech.config")));}
    private static FfmpegSettings media() throws Exception {return FfmpegSettings.load(Path.of(System.getProperty("atf.speech.media.config")));}
    private static Path input(String name){return Path.of(System.getProperty("atf.speech.media.inputs")).resolve(name);}
    @ParameterizedTest @ValueSource(strings={"synthetic.mp4","synthetic.mp3","stereo.wav"})
    void normalizesWithoutReplacingTheOriginalOrLosingItsIdentity(String name,RecordedAssertions checks,SpeechObservation observation) throws Exception {
        Path input=input(name);String before=atf.speech.audio.PcmWaveFile.sha256(input);
        var prepared=new LocalMediaPreparation(speech(),Optional.of(media())).prepare(input);
        observation.recordPreparation(prepared);
        var pcm=atf.speech.audio.PcmWaveFile.inspect(prepared.canonical(),1_000_000,java.time.Duration.ofSeconds(20));
        checks.equals("Original identity retained",before,prepared.originalSha256());
        checks.equals("Original bytes unchanged",before,atf.speech.audio.PcmWaveFile.sha256(input));
        checks.equals("Canonical hash independently inspected",pcm.sha256(),prepared.canonicalSha256());
        atf.testkit.assertions.AuditedAssertions.assertEquals(71520.0, pcm.frames(), 2048.0,
                "Canonical frames / codec padding tolerance; no clipping");
        checks.isFalse("Normalization does not replace source",input.equals(prepared.canonical()));
        checks.isTrue("Conversion receipt exists",Files.isRegularFile(Path.of(prepared.conversion().get("artifacts")).resolve("conversion.json")));
    }
    @ParameterizedTest @ValueSource(strings={"silent-video.mp4","corrupt.mp4"})
    void invalidOrAudioLessVideoCannotProduceAnAcceptedWav(String name,RecordedAssertions checks,SpeechObservation observation) throws Exception {
        var failure=assertThrows(SpeechFailure.class,()->new LocalMediaPreparation(speech(),Optional.of(media())).prepare(input(name)));
        observation.recordRejected(failure);
        checks.equals("Media process rejects invalid/no-audio input",SpeechFailure.Kind.PROCESS_EXIT,failure.kind());
        checks.isTrue("Failure artifacts remain inspectable",failure.artifactDirectory().isPresent());
        checks.isTrue("Original process failure remains the cause",failure.getCause() instanceof SpeechFailure);
    }
    @Test void missingMediaProfileCannotSilentlyAcceptVideo(RecordedAssertions checks) throws Exception {
        var failure=assertThrows(SpeechFailure.class,()->new LocalMediaPreparation(speech(),Optional.empty()).prepare(input("synthetic.mp4")));
        checks.equals("Explicit profile required",SpeechFailure.Kind.CONFIGURATION,failure.kind());
    }
}
