package atf.speech.tests.e2e;

import atf.speech.acceptance.reporting.corpus.SpeechCorpusContext;
import atf.speech.acceptance.reporting.corpus.SpeechCorpusCoverage;
import atf.speech.tests.holdout.study.FrozenStudy;
import atf.speech.*;
import atf.speech.acceptance.reporting.*;
import atf.speech.audio.PcmWaveFile;
import atf.speech.quality.*;
import atf.speech.sherpa.*;
import atf.speech.streaming.*;
import atf.speech.tests.holdout.*;
import atf.speech.tests.support.SherpaNativeTest;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.parallel.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

@SherpaNativeTest
@EnabledIfSystemProperty(named = "atf.speech.study", matches = "true")
@Execution(ExecutionMode.SAME_THREAD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SpeechStudyE2eTest {
    private static SherpaSettings settings;
    private static FrozenStudy.Spec study;
    private static SherpaStreamEngine engine;
    private static List<FrozenStudy.Case> inputs;
    private static final Map<String, TranscriptAssessment> RESULTS = new LinkedHashMap<>();
    @BeforeAll static void freezeBeforeEngineStartup() throws Exception {
        RESULTS.clear(); study = FrozenStudy.specification(); inputs = FrozenStudy.configured();
        Path profile = Path.of(System.getProperty("atf.speech.sherpa.config"));
        if (inputs.getFirst().purpose() == FrozenStudy.Purpose.BLIND_V2) BlindStudyGate.configured(profile, inputs);
        settings = SherpaSettings.load(profile);
        String id = System.getProperty("atf.speech.study.candidate");
        if (id == null) throw new IllegalArgumentException("Choose an explicit preregistered study candidate");
        var candidate = study.developmentCandidates().stream().filter(c -> c.id().equals(id)).findFirst().orElseThrow();
        if (settings.flushSamples() != candidate.flushSamples()) throw new IllegalArgumentException("Profile differs from the preregistered candidate");
    }
    @BeforeEach void explicitNativeOwner(RecordedAssertions checks) throws Exception {
        checks.isTrue("Explicit prepared native owner / no V2 inference without release", settings != null);
        if (engine == null) engine = new SherpaStreamEngine(settings);
    }
    @AfterAll static void close() throws Exception { try { if (engine != null) engine.close(); } finally { engine = null; } }
    static Stream<FrozenStudy.Case> cases() throws Exception { return FrozenStudy.configured().stream(); }
    @Order(1) @ParameterizedTest(name = "{0}") @MethodSource("cases")
    void independentSpeechRetainsOriginalQualityGate(FrozenStudy.Case input, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        checks.equals("Frozen independent input", input.pin().sha256(), PcmWaveFile.sha256(input.path()));
        StreamingReplayResult replay;
        try {
            replay = new StreamingFileTranscriber(engine, settings.workDirectory(), 2560, settings.maxSessionSamples())
                    .replay(new AudioFile(input.path()), StreamingFileTranscriber.Replay.ACCELERATED);
        } catch (SpeechFailure failure) { observation.recordRejectedPreservingFailure(failure); throw failure; }
        var assessment = TranscriptAssessment.evaluate(input.clip().reference(), replay.result().transcript(), .15);
        RESULTS.put(input.toString(), assessment); observation.recordStreaming(input.toString(), assessment, replay.result()); observation.recordReplay(replay);
        observation.recordCorpusContext(new SpeechCorpusContext(study.id() + " / " + input.purpose(), input.pin().condition(), input.clip().id(), input.clip().speaker(),
                input.clip().l1(), input.purpose().name(), input.pin().noise(), FrozenStudy.pinsPath()));
        checks.equals("Every original sample reached native finalization", input.pin().frames(), replay.result().evidence().inputSamples());
        checks.isTrue("Independent strict WER <= 0.15 / complete text, no threshold changes", assessment.accepted());
    }
    @Order(2) @Test void totalsCannotEraseFailedUtterances(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var groups = new TreeMap<String, List<WordErrorRate.Result>>();
        for (var input : inputs) {
            var assessment = RESULTS.get(input.toString()); if (assessment == null) continue;
            for (String key : List.of("ALL / correlated variants", input.pin().condition(), input.pin().condition() + " / L1=" + input.clip().l1()))
                groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(assessment.edits());
        }
        var totals = new TreeMap<String, CorpusWordErrorRate>(); groups.forEach((key, results) -> totals.put(key, CorpusWordErrorRate.evaluate(results)));
        totals.putIfAbsent("ALL / correlated variants", CorpusWordErrorRate.empty());
        Path root = Path.of(System.getProperty("atf.speech.report.directory", System.getProperty("java.io.tmpdir"))); Files.createDirectories(root);
        Path directory = Files.createTempDirectory(root, "study-cohorts-");
        observation.recordCorpusSummary(study.id() + " / " + inputs.getFirst().purpose(), "DERIVED / actual native independent study; no new inference in summary",
                totals, new SpeechCorpusCoverage(inputs.size(), RESULTS.size()), directory);
        checks.equals("Complete frozen study partition evaluated", inputs.size(), RESULTS.size());
        checks.isTrue("Micro-WER retains maximum 0.15", totals.get("ALL / correlated variants").rate().orElseThrow() <= .15);
        checks.equals("No individual failed clip hidden by totals", 0L, RESULTS.values().stream().filter(a -> !a.accepted()).count());
    }
}
