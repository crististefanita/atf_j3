package atf.speech.tests.component;

import atf.speech.AudioFile;
import atf.speech.SpeechFailure;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.audio.PcmWaveFile;
import atf.speech.quality.*;
import atf.speech.sherpa.*;
import atf.speech.streaming.*;
import atf.speech.tests.holdout.study.FrozenStudy;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.Path;
import java.util.stream.Stream;

@SpeechComponentTest(source = "LOCAL_INFERENCE / pinned independent JFK control, strict 0.15; no conversational acceptance")
@EnabledIfSystemProperty(named = "atf.speech.sherpa", matches = "true")
@EnabledIfSystemProperty(named = "atf.speech.reference.control", matches = "true")
public class SpeechReferenceControlComponentTest {
    static Stream<FrozenStudy.Candidate> candidates() throws Exception { return FrozenStudy.specification().developmentCandidates().stream(); }
    @ParameterizedTest(name = "independent-JFK-{0}") @MethodSource("candidates")
    void completeIndependentControlRetainsItsEnding(FrozenStudy.Candidate candidate, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var sample = SpeechAudioCorpus.samples().stream().filter(s -> s.id().equals("jfk-en")).findFirst().orElseThrow();
        Path root = Path.of(System.getProperty("atf.speech.reference.control.profiles"));
        var settings = SherpaSettings.load(root.resolve("sherpa-" + candidate.id() + ".yaml"));
        checks.equals("Pinned independent control bytes", sample.sha256(), PcmWaveFile.sha256(sample.path()));
        checks.equals("Preregistered EOF variant", candidate.flushSamples(), settings.flushSamples());
        try (var engine = new SherpaStreamEngine(settings)) {
            var replay = new StreamingFileTranscriber(engine, settings.workDirectory(), 2560, settings.maxSessionSamples())
                    .replay(new AudioFile(sample.path()), StreamingFileTranscriber.Replay.ACCELERATED);
            var assessment = TranscriptAssessment.evaluate(sample.reference(), replay.result().transcript(), .15);
            observation.recordStreaming("independent-JFK-" + candidate.id(), assessment, replay.result()); observation.recordReplay(replay);
            checks.equals("Every independent source sample delivered", sample.frames(), replay.result().evidence().inputSamples());
            checks.isTrue("Complete independent reference retains strict WER <= 0.15", assessment.accepted());
            var reference = sample.reference().strip().split("\\s+"); var actual = replay.result().transcript().text().strip().split("\\s+");
            checks.equals("Independent final token retained / unchanged WER policy", 0.0,
                    WordErrorRate.evaluate(reference[reference.length - 1], actual[actual.length - 1]).rate().orElseThrow());
        } catch (SpeechFailure failure) {
            if (!observation.hasOutcome()) observation.recordRejectedPreservingFailure(failure);
            throw failure;
        }
    }
}
