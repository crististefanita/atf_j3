package atf.speech.tests.e2e;

import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.media.FfmpegSettings;
import atf.speech.media.streaming.*;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.sherpa.*;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;

@SherpaNativeTest
@EnabledIfSystemProperty(named = "atf.speech.media.streaming", matches = "true")
public class StreamingMediaE2eTest {
    private static SherpaStreamEngine engine;
    private static SherpaSettings speech;
    @BeforeEach void owner(RecordedAssertions checks) throws Exception {
        checks.isTrue("Explicit media/ASR profiles required", System.getProperty("atf.speech.sherpa.config") != null && System.getProperty("atf.speech.media.config") != null);
        if (engine == null) { speech = SherpaSettings.load(Path.of(System.getProperty("atf.speech.sherpa.config"))); engine = new SherpaStreamEngine(speech); }
    }
    @AfterAll static void close() throws Exception { try { if (engine != null) engine.close(); } finally { engine = null; } }
    @ParameterizedTest(name = "quality-{0}") @ValueSource(strings = {"synthetic.mp3", "synthetic.mp4"})
    void realMediaKeepsTheIndependentOriginalQualityThreshold(String name, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var source = SpeechAudioCorpus.samples().stream().filter(item -> item.id().equals("synthetic-en")).findFirst().orElseThrow();
        var media = FfmpegSettings.load(Path.of(System.getProperty("atf.speech.media.config")));
        var pipeline = new StreamingMediaTranscriber(engine, media, new MediaStreamSettings(speech.workDirectory(), 2560, speech.maxSessionSamples(), 1048576, false));
        var result = pipeline.transcribe(StreamingMediaFixtures.verified(name), update -> { });
        var assessment = TranscriptAssessment.evaluate(source.reference(), result.stream().transcript(), source.maximumWer());
        observation.recordStreaming(name, assessment, result.stream()); observation.recordMediaStream(result);
        checks.equals("Complete decoder PCM reaches the final session", result.media().decodedSamples(), result.stream().evidence().inputSamples());
        checks.isTrue("Original strict quality threshold / no relaxation for codecs", assessment.accepted());
    }
}
