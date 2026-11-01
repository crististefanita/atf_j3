package atf.speech.tests.e2e;

import atf.speech.AudioFile;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.audio.PcmWaveFile;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.sherpa.*;
import atf.speech.streaming.*;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.Path;
import java.util.stream.Stream;

/** Strict acceptance gate: the existing manifest, normalization and thresholds remain unchanged. */
@SherpaNativeTest
public class SherpaFileE2eTest {
    private static SherpaStreamEngine engine;
    private static SherpaSettings settings;
    static Stream<SpeechAudioCorpus.Sample> corpus() throws Exception { return SpeechAudioCorpus.samples().stream(); }
    @BeforeEach void loadOnce(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        checks.isTrue("Explicit sherpa runtime profile is required", System.getProperty("atf.speech.sherpa.config") != null);
        if (engine != null) return;
        try {
            settings = SherpaSettings.load(Path.of(System.getProperty("atf.speech.sherpa.config")));
            engine = new SherpaStreamEngine(settings);
        } catch (atf.speech.SpeechFailure failure) { observation.recordRejectedPreservingFailure(failure); throw failure; }
    }
    @AfterAll static void releaseOwner() throws Exception { try { if (engine != null) engine.close(); } finally { engine = null; settings = null; } }
    @ParameterizedTest(name = "{0}") @MethodSource("corpus")
    void realStreamingTranscriptMeetsOriginalQualityContract(SpeechAudioCorpus.Sample sample, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        checks.equals("Independent fixture SHA-256 before inference", sample.sha256(), PcmWaveFile.sha256(sample.path()));
        var file = new StreamingFileTranscriber(engine, settings.workDirectory(), 2560, settings.maxSessionSamples());
        var replay = file.replay(new AudioFile(sample.path()), StreamingFileTranscriber.Replay.ACCELERATED);
        var result = replay.result();
        var assessment = TranscriptAssessment.evaluate(sample.reference(), result.transcript(), sample.maximumWer());
        observation.recordStreaming(sample.id(), assessment, result);
        observation.recordReplay(replay);
        checks.equals("All original samples acknowledged", sample.frames(), result.evidence().inputSamples());
        checks.equals("Explicit final kind", StreamUpdate.Kind.FINAL, result.finalUpdate().kind());
        checks.equals("Native engine version", settings.engineVersion(), result.transcript().engine().version());
        checks.equals("Effective native transducer model type", settings.modelType().name(), result.evidence().modelType());
        if (sample.reference().isEmpty()) {
            checks.equals("Non-speech has zero inserted words", 0, assessment.edits().insertions());
            checks.equals("Non-speech remains empty before formatting", "", result.rawText());
        }
        checks.isTrue("Original complete-transcript WER threshold / no relaxation", assessment.accepted());
    }
}
