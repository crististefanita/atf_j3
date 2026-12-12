package atf.speech.tests.component.media;

import atf.speech.*;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.media.FfmpegSettings;
import atf.speech.media.streaming.*;
import atf.speech.sherpa.*;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.*;
import static atf.testkit.assertions.AuditedAssertions.*;

@SpeechComponentTest(source = "LOCAL_INFERENCE / real incremental media decoder and ASR; quality gate separate")
@EnabledIfSystemProperty(named = "atf.speech.media.streaming", matches = "true")
public class StreamingMediaComponentTest {
    private static SherpaStreamEngine engine;
    private static SherpaSettings speech;
    private static FfmpegSettings media;
    @BeforeEach void owner(RecordedAssertions checks) throws Exception {
        checks.isTrue("Explicit ASR/media profiles", System.getProperty("atf.speech.sherpa.config") != null && System.getProperty("atf.speech.media.config") != null);
        if (engine == null) {
            speech = SherpaSettings.load(Path.of(System.getProperty("atf.speech.sherpa.config")));
            media = FfmpegSettings.load(Path.of(System.getProperty("atf.speech.media.config"))); engine = new SherpaStreamEngine(speech);
        }
    }
    @AfterAll static void close() throws Exception { try { if (engine != null) engine.close(); } finally { engine = null; } }
    private static Path input(String name) throws Exception { return StreamingMediaFixtures.verified(name); }
    private static StreamingMediaTranscriber pipeline(boolean paced) {
        return new StreamingMediaTranscriber(engine, media, new MediaStreamSettings(speech.workDirectory(), 2560, speech.maxSessionSamples(), 1048576, paced));
    }
    @ParameterizedTest(name = "decode-{0}") @ValueSource(strings = {"synthetic.mp3", "synthetic.mp4", "stereo.wav", "synthetic.flac", "synthetic.ogg", "synthetic.m4a", "synthetic.aac", "synthetic.webm"})
    void formatsReachTheSameAuditedPcmBoundary(String name, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        String original = atf.speech.audio.PcmWaveFile.sha256(input(name));
        var result = pipeline(false).transcribe(input(name), update -> { });
        observation.recordStreamContract(result.stream()); observation.recordMediaStream(result);
        checks.equals("Original media remains unchanged", original, atf.speech.audio.PcmWaveFile.sha256(input(name)));
        checks.equals("Captured source identity", original, result.media().sourceSha256());
        checks.equals("Every decoded sample reaches ASR", result.media().decodedSamples(), result.stream().evidence().inputSamples());
        checks.equals("Decoded PCM is byte-exact in the ASR receipt", result.media().pcmSha256(), result.stream().evidence().pcmSha256());
        assertEquals(71520.0, result.media().decodedSamples(), 2048.0, "Codec padding tolerance / no clipping");
        checks.isFalse("No full intermediate canonical WAV", Files.exists(result.media().directory().resolve("canonical.wav")));
    }
    @Test void pacedDecoderPublishesPartialBeforeItsProcessEnds(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var result = pipeline(true).transcribe(input("synthetic.mp3"), update -> { });
        observation.recordStreamContract(result.stream()); observation.recordMediaStream(result);
        checks.isTrue("Non-empty partial while the actual decoder is still running", result.partialWhileDecoderActive());
        long elapsed = result.decoderEofToFinal().toMillis(); long maximum = Long.getLong("atf.speech.sherpa.final.max.ms", 1000);
        checks.isTrue("Decoder EOF to final receipt ms / actual=" + elapsed + " / maximum=" + maximum, elapsed >= 0 && elapsed <= maximum);
    }
    @ParameterizedTest @ValueSource(strings = {"silent-video.mp4", "corrupt.mp4"})
    void unusableMediaCannotFinalizeAnAsrPrefix(String name, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var failure = assertThrows(SpeechFailure.class, () -> pipeline(false).transcribe(input(name), update -> { }));
        observation.recordRejected(failure);
        checks.equals("Decoder rejection remains process failure", SpeechFailure.Kind.PROCESS_EXIT, failure.kind());
        checks.isTrue("Decoder diagnostics retained", Files.isRegularFile(failure.artifactDirectory().orElseThrow().resolve("decoder.stderr.log")));
        var request = new com.fasterxml.jackson.databind.ObjectMapper().readTree(failure.artifactDirectory().orElseThrow().resolve("request.json").toFile());
        checks.equals("Rejected media source remains correlated", atf.speech.audio.PcmWaveFile.sha256(input(name)), request.path("source").path("sha256").asText());
        checks.equals("Rejected decoder keeps its runtime pin", media.sha256(), request.path("decoder").path("sha256").asText());
    }
}
