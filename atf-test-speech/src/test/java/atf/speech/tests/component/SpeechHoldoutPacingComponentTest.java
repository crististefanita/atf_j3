package atf.speech.tests.component;

import atf.speech.AudioFile;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.sherpa.*;
import atf.speech.streaming.StreamingFileTranscriber;
import atf.speech.tests.holdout.FrozenHoldout;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.Path;
import java.util.stream.Stream;

@SpeechComponentTest(source = "LOCAL_INFERENCE / cadence equivalence on two preselected clean sources; strict quality is evaluated separately")
@EnabledIfSystemProperty(named = "atf.speech.holdout", matches = "true")
@EnabledIfSystemProperty(named = "atf.speech.sherpa", matches = "true")
public class SpeechHoldoutPacingComponentTest {
    private static SherpaStreamEngine engine;
    private static SherpaSettings settings;
    static Stream<FrozenHoldout.Case> cases() throws Exception {
        return FrozenHoldout.configured().cases().stream().filter(item -> item.condition() == FrozenHoldout.Condition.CLEAN).limit(2);
    }
    @BeforeEach void owner(RecordedAssertions checks) throws Exception {
        checks.isTrue("Explicit native profile", System.getProperty("atf.speech.sherpa.config") != null);
        if (engine == null) { settings = SherpaSettings.load(Path.of(System.getProperty("atf.speech.sherpa.config"))); engine = new SherpaStreamEngine(settings); }
    }
    @AfterAll static void close() throws Exception { try { if (engine != null) engine.close(); } finally { engine = null; } }
    @ParameterizedTest(name = "cadence-{0}") @MethodSource("cases")
    void pacedReplayCannotLoseWordsComparedWithAcceleratedReplay(FrozenHoldout.Case item, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var source = new StreamingFileTranscriber(engine, settings.workDirectory(), 2560, settings.maxSessionSamples());
        var accelerated = source.replay(new AudioFile(item.path()), StreamingFileTranscriber.Replay.ACCELERATED);
        var paced = source.replay(new AudioFile(item.path()), StreamingFileTranscriber.Replay.PACED);
        observation.recordStreamContract(paced.result()); observation.recordReplay(paced);
        checks.equals("Paced replay acknowledges every frozen sample", item.pin().frames(), paced.result().evidence().inputSamples());
        checks.equals("Accelerated and paced modes receive identical PCM", accelerated.result().evidence().pcmSha256(), paced.result().evidence().pcmSha256());
        checks.equals("Complete raw text is independent of replay cadence", accelerated.result().rawText(), paced.result().rawText());
        checks.equals("Complete formatted text is independent of replay cadence", accelerated.result().transcript().text(), paced.result().transcript().text());
    }
}
