package atf.speech.tests.component;

import atf.speech.AudioFile;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.capture.PcmFrame;
import atf.speech.sherpa.*;
import atf.speech.streaming.*;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.*;

@SpeechComponentTest(source = "LOCAL_INFERENCE / native streaming lifecycle and timing; quality gate separate")
@EnabledIfSystemProperty(named = "atf.speech.sherpa", matches = "true")
public class SherpaSessionComponentTest {
    private static SherpaStreamEngine engine;
    private static SherpaSettings settings;
    @BeforeEach void loadedOwner(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        checks.isTrue("Explicit sherpa runtime profile is required", System.getProperty("atf.speech.sherpa.config") != null);
        if (engine != null) return;
        try {
            settings = SherpaSettings.load(Path.of(System.getProperty("atf.speech.sherpa.config"))); engine = new SherpaStreamEngine(settings);
        } catch (atf.speech.SpeechFailure failure) { observation.recordRejectedPreservingFailure(failure); throw failure; }
    }
    @AfterAll static void release() throws Exception { try { if (engine != null) engine.close(); } finally { engine = null; settings = null; } }
    @ParameterizedTest(name = "paced-{0}") @ValueSource(strings = {"synthetic-en", "silence", "noise"})
    void pacedReplayPreservesFramesAndBoundsFinalization(String id, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var sample = SpeechAudioCorpus.samples().stream().filter(item -> item.id().equals(id)).findFirst().orElseThrow();
        var transcriber = new StreamingFileTranscriber(engine, settings.workDirectory(), 2560, settings.maxSessionSamples());
        var replay = transcriber.replay(new AudioFile(sample.path()), StreamingFileTranscriber.Replay.PACED);
        var result = replay.result();
        observation.recordStreamContract(result); observation.recordReplay(replay);
        long audioNanos = sample.frames() * 1_000_000_000L / 16000;
        long observedTailMillis = replay.eofTail().orElseThrow().toMillis();
        long budgetMillis = Long.getLong("atf.speech.sherpa.final.max.ms", 1000);
        checks.equals("Original sample count", sample.frames(), result.evidence().inputSamples());
        checks.equals("Effective native transducer model type", settings.modelType().name(), result.evidence().modelType());
        checks.isTrue("Final delay ms / actual=" + observedTailMillis + " / maximum=" + budgetMillis, observedTailMillis >= 0 && observedTailMillis <= budgetMillis);
        checks.isTrue("Raw and formatted transcripts retained", Files.isRegularFile(result.evidence().directory().resolve("transcript.raw.txt")));
        if (!sample.reference().isEmpty()) {
            checks.isTrue("Partial emitted before all original audio arrived", result.evidence().firstPartial().orElseThrow().toNanos() < audioNanos);
            checks.isTrue("Formatted final has a terminal mark", result.transcript().text().matches("(?s).*[.!?]$"));
        } else checks.equals("No speech from non-speech", "", result.transcript().text());
    }
    @Test void cancelledSessionDoesNotReplayAndTheSameWorkerOwnsTheNextSession(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        try (var cancelled = engine.open()) { cancelled.accept(new PcmFrame(0, new byte[5120])); cancelled.cancel(); cancelled.cancel(); }
        var sample = SpeechAudioCorpus.samples().stream().filter(item -> item.id().equals("silence")).findFirst().orElseThrow();
        var transcriber = new StreamingFileTranscriber(engine, settings.workDirectory(), 2560, settings.maxSessionSamples());
        var first = transcriber.transcribe(new AudioFile(sample.path()), StreamingFileTranscriber.Replay.ACCELERATED);
        var second = transcriber.transcribe(new AudioFile(sample.path()), StreamingFileTranscriber.Replay.ACCELERATED);
        observation.recordStreamContract(second);
        checks.equals("Persistent loaded engine identity", first.evidence().engineId(), second.evidence().engineId());
        checks.isFalse("Independent session identities", first.evidence().sessionId().equals(second.evidence().sessionId()));
        checks.equals("Next session starts from source sample zero", sample.frames(), second.evidence().inputSamples());
        checks.equals("Cancelled audio cannot leak text into the next session", "", second.rawText());
    }
}
