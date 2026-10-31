package atf.speech.tests.e2e;

import atf.speech.*;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.tests.support.*;
import atf.speech.whisper.*;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

@SpeechNativeTest
public class SpeechFileE2eTest {
    private WhisperSettings settings;
    @TempDir Path temporary;
    static Stream<SpeechAudioCorpus.Sample> corpus() throws Exception { return SpeechAudioCorpus.samples().stream(); }

    @BeforeEach void explicitOfflineRuntime(RecordedAssertions checks) throws Exception {
        String file = System.getProperty("atf.speech.config");
        checks.isTrue("Native selection requires an explicit runtime configuration", file != null && !file.isBlank());
        settings = WhisperSettings.load(Path.of(file));
        checks.equals("Pinned task", "transcribe", settings.task());
        checks.equals("Pinned language", "en", settings.language());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("corpus")
    void realAudioToAuditableTranscript(SpeechAudioCorpus.Sample sample, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        checks.equals("Independent fixture SHA-256 before inference", sample.sha256(), atf.speech.audio.PcmWaveFile.sha256(sample.path()));
        Path input = sample.path();
        if (sample.id().equals("synthetic-en")) input = Files.copy(input, temporary.resolve("audio cu spații 音声.wav"));
        Transcript actual = new WhisperCppTranscriber(settings).transcribe(new AudioFile(input));
        var evidence = actual.evidence().orElseThrow();
        var assessment = TranscriptAssessment.evaluate(sample.reference(), actual, sample.maximumWer());
        var quality = assessment.edits();
        observation.record(sample.id(), assessment);
        checks.equals("Recognition origin", EngineIdentity.Origin.LOCAL_INFERENCE, actual.engine().origin());
        checks.equals("Language", "en", actual.language());
        checks.equals("Engine version", settings.engineVersion(), actual.engine().version());
        checks.equals("Model identity", settings.modelName(), actual.engine().model());
        checks.equals("Model SHA-256", settings.modelSha256(), evidence.modelSha256());
        checks.equals("Pinned native VAD identity", settings.vad().evidence(), evidence.voiceActivity());
        checks.equals("Audio SHA-256 actually captured", sample.sha256(), evidence.audio().sha256());
        checks.equals("Reference PCM frames", sample.frames(), evidence.audio().frames());
        atf.testkit.assertions.AuditedAssertions.assertNotEquals(java.time.Duration.ZERO, evidence.process());
        checks.isTrue("Total includes validation, version, process and parsing",
                evidence.total().compareTo(evidence.validation().plus(evidence.versionProbe()).plus(evidence.process()).plus(evidence.parsing())) >= 0);
        checks.isTrue("Raw JSON retained / " + evidence.artifactDirectory(), Files.isRegularFile(evidence.artifactDirectory().resolve("transcript.json")));
        if (sample.reference().isEmpty()) {
            checks.isTrue("Silence WER has no denominator", quality.rate().isEmpty());
            checks.equals("Silence must not invent speech; observed: " + actual.text(), 0, quality.insertions());
        } else {
            checks.isFalse("Voiced audio must produce text", actual.text().isBlank());
            if (sample.id().equals("synthetic-padded-en")) {
                checks.isTrue("VAD offsets retain the original two-second prefix", evidence.segments().getFirst().fromMilliseconds() >= 1900);
                checks.isTrue("Final segment remains inside the original input", evidence.segments().getLast().toMilliseconds() <= evidence.audio().duration().toMillis());
            }
            checks.isTrue("Complete transcript satisfies the predeclared WER threshold", assessment.accepted());
        }
    }
}

