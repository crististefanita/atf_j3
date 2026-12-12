package atf.speech.tests.e2e;

import atf.speech.acceptance.reporting.corpus.SpeechCorpusContext;
import atf.speech.acceptance.reporting.corpus.SpeechCorpusCoverage;
import atf.speech.*;
import atf.speech.acceptance.reporting.*;
import atf.speech.audio.PcmWaveFile;
import atf.speech.quality.*;
import atf.speech.sherpa.*;
import atf.speech.streaming.*;
import atf.speech.tests.holdout.FrozenHoldout;
import atf.speech.tests.support.SherpaNativeTest;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

@SherpaNativeTest
@EnabledIfSystemProperty(named = "atf.speech.holdout", matches = "true")
@Execution(ExecutionMode.SAME_THREAD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SpeechHoldoutE2eTest {
    private static FrozenHoldout corpus;
    private static SherpaSettings settings;
    private static SherpaStreamEngine engine;
    private static final Map<String, Evaluation> RESULTS = new LinkedHashMap<>();
    private record Evaluation(FrozenHoldout.Case input, TranscriptAssessment assessment) { }
    @BeforeAll static void frozenAuthority() throws Exception { RESULTS.clear(); corpus = FrozenHoldout.configured(); }
    @BeforeEach void explicitNativeOwner(RecordedAssertions checks) throws Exception {
        checks.isTrue("Explicit pinned native profile", System.getProperty("atf.speech.sherpa.config") != null);
        if (engine == null) { settings = SherpaSettings.load(Path.of(System.getProperty("atf.speech.sherpa.config"))); engine = new SherpaStreamEngine(settings); }
    }
    @AfterAll static void release() throws Exception { try { if (engine != null) engine.close(); } finally { engine = null; } }
    static Stream<FrozenHoldout.Case> cases() throws Exception { return FrozenHoldout.configured().cases().stream(); }

    @Order(1) @ParameterizedTest(name = "{0}") @MethodSource("cases")
    void frozenNonNativeAndNoisySpeechRetainsTheOriginalGate(FrozenHoldout.Case input, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        checks.equals("Frozen input identity before recognition", input.pin().sha256(), PcmWaveFile.sha256(input.path()));
        StreamingReplayResult replay;
        try {
            replay = new StreamingFileTranscriber(engine, settings.workDirectory(), 2560, settings.maxSessionSamples())
                    .replay(new AudioFile(input.path()), StreamingFileTranscriber.Replay.ACCELERATED);
        } catch (SpeechFailure failure) { observation.recordRejectedPreservingFailure(failure); throw failure; }
        var result = replay.result();
        var assessment = TranscriptAssessment.evaluate(input.source().reference(), result.transcript(), corpus.spec().selection().maximumWer());
        RESULTS.put(input.toString(), new Evaluation(input, assessment));
        observation.recordStreaming(input.toString(), assessment, result); observation.recordReplay(replay);
        observation.recordCorpusContext(new SpeechCorpusContext(corpus.spec().id(), input.condition().name(), input.source().id(), input.source().speaker(),
                input.source().l1(), input.source().group(), input.pin().noise(), corpus.manifestPath()));
        checks.equals("Complete source frames reach finalization", input.pin().frames(), result.evidence().inputSamples());
        checks.equals("Verified snapshot belongs to the frozen case", input.pin().sha256(), replay.inputSnapshot().sha256());
        checks.isTrue("Frozen WER <= 0.15 / no post-inference threshold or reference changes", assessment.accepted());
    }

    @Order(2) @Test void corpusMicroWerDoesNotHideIndividualClipFailures(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var groups = new TreeMap<String, List<WordErrorRate.Result>>();
        for (var result : RESULTS.values()) {
            var item = result.input(); var edits = result.assessment().edits();
            for (String key : List.of("ALL / correlated variants", item.condition().name(), item.condition() + " / L1=" + item.source().l1(),
                    item.condition() + " / " + item.source().group())) groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(edits);
        }
        var totals = new TreeMap<String, CorpusWordErrorRate>(); groups.forEach((key, values) -> totals.put(key, CorpusWordErrorRate.evaluate(values)));
        totals.putIfAbsent("ALL / correlated variants", CorpusWordErrorRate.empty());
        String configured = System.getProperty("atf.speech.report.directory");
        Path reports = configured == null ? Path.of(System.getProperty("java.io.tmpdir")) : Path.of(configured); Files.createDirectories(reports);
        Path artifacts = Files.createTempDirectory(reports, "holdout-cohort-");
        observation.recordCorpusSummary(corpus.spec().id(), "DERIVED / actual local Sherpa holdout results; no new inference in this scenario",
                totals, new SpeechCorpusCoverage(corpus.cases().size(), RESULTS.size()), artifacts);
        checks.equals("All frozen audio cases were evaluated", corpus.cases().size(), RESULTS.size());
        var all = totals.get("ALL / correlated variants");
        checks.equals("No hidden silence insertions", 0L, all.silenceInsertions());
        checks.isTrue("Corpus micro-WER retains maximum 0.15", all.rate().orElseThrow() <= .15);
        checks.equals("A favorable corpus rate cannot erase a failed clip", 0L, RESULTS.values().stream().filter(result -> !result.assessment().accepted()).count());
    }
}
