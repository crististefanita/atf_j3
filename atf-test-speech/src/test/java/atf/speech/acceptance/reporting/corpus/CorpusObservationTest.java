package atf.speech.acceptance.reporting.corpus;

import atf.speech.acceptance.reporting.PhaseEvidence;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.acceptance.reporting.SpeechReportRun;
import atf.reporting.contract.*;
import atf.speech.*;
import atf.speech.quality.*;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** Projection fixtures only: these scenarios never execute a recognizer. */
@AtfUnitTest
class CorpusObservationTest {
    @TempDir Path temporary;
    @Test void corpusProvenanceRequiresAnActualResultAndKeepsImmutableAugmentation() throws Exception {
        Path manifest = Files.writeString(temporary.resolve("manifest.json"), "frozen fixture authority");
        var mutable = new HashMap<String, Double>(); mutable.put("targetSnrDb", 20.0);
        var context = new SpeechCorpusContext("fixture", "WHITE_SNR20", "case", "speaker", "Romanian", "NON_NATIVE", mutable, manifest);
        mutable.put("targetSnrDb", 10.0); assertEquals(20.0, context.augmentation().get("targetSnrDb"));
        var observation = new SpeechObservation();
        assertThrows(IllegalStateException.class, () -> observation.recordCorpusContext(context));
        var run = Files.createDirectory(temporary.resolve("rejected"));
        observation.recordRejected(new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "fixture", null, run));
        assertThrows(IllegalStateException.class, () -> observation.recordCorpusContext(context));
    }
    @Test void bothRenderersRetainDerivedRatesAndNeverInventAQualityComparison() throws Exception {
        for (var renderer : SpeechReportRun.Renderer.values()) {
            var summary = new SpeechObservation();
            var totals = CorpusWordErrorRate.evaluate(List.of(WordErrorRate.evaluate("one two", "one"), WordErrorRate.evaluate("", "noise")));
            var empty = CorpusWordErrorRate.evaluate(List.of(WordErrorRate.evaluate("", "noise")));
            Path artifacts = temporary.resolve(renderer + "-summary");
            summary.recordCorpusSummary("fixture-corpus", "DERIVED / fixture inputs only", Map.of("ALL", totals, "SILENCE", empty), artifacts);
            assertTrue(summary.comparisons().isEmpty());
            assertEquals("DERIVED / fixture inputs only", summary.reportEvidence("e2e", "LOCAL_INFERENCE").fields().get(1).value());
            String json = Files.readString(artifacts.resolve("corpus-summary.json"));
            var parsed = new com.fasterxml.jackson.databind.ObjectMapper().readTree(json);
            assertEquals(1.0, parsed.path("ALL").path("microWer").asDouble()); assertTrue(parsed.path("SILENCE").path("microWer").isNull());
            assertFalse(summary.fields().containsKey("Transcript / complete"));
            assertThrows(IllegalStateException.class, () -> summary.recordCorpusSummary("again", "fixture", Map.of(), artifacts));
            Path report;
            try (var run = new SpeechReportRun(temporary.resolve("reports"), renderer)) {
                report = run.reportPath();
                run.publish("CorpusFixture", "fixture", "derived-summary", List.of(new PhaseEvidence("TEST BODY",
                        List.of(new AtfAssertion("Fixture coverage", "2", "2", true)), AtfReportStatus.PASS, "", null)),
                        AtfReportStatus.PASS, "component", "LOCAL_INFERENCE", summary);
            }
            String html = Files.readString(report);
            assertFalse(html.contains("LOCAL_INFERENCE"), renderer + " / derived summary cannot retain an inference category");
            for (String expected : List.of("derived-summary", "DERIVED / fixture inputs only", "no new inference", "silenceInsertions", "microWer", "corpus-summary.json"))
                assertTrue(html.contains(expected), renderer + " / " + expected);
        }
    }

    @Test void frozenCohortsFitTheJ3BodyBudgetWithoutLosingAnyGroup() throws Exception {
        var spec = atf.speech.tests.holdout.FrozenHoldout.specification();
        var counts = CorpusWordErrorRate.evaluate(List.of(WordErrorRate.evaluate("fixture words", "fixture words")));
        var groups = new TreeMap<String, CorpusWordErrorRate>(); groups.put("ALL / correlated variants", counts);
        for (var condition : atf.speech.tests.holdout.FrozenHoldout.Condition.values()) {
            groups.put(condition.name(), counts);
            for (var sample : spec.samples()) {
                groups.put(condition + " / L1=" + sample.l1(), counts);
                groups.put(condition + " / " + sample.group(), counts);
            }
        }
        var observation = new SpeechObservation();
        observation.recordCorpusSummary("projection fixture", "DERIVED / no ASR", groups, temporary.resolve("cohorts"));
        int budget = atf.reporting.configuration.AtfReportConfigurationLoader.load().reportingSettings().bodyMaxDisplayCharacters();
        assertTrue(budget > 0, "Keep the configured display limit enabled");
        var bodies = observation.reportEvidence("component", "FIXTURE").bodies(); assertEquals(4, bodies.size());
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper(); var merged = mapper.createObjectNode();
        for (var body : bodies) {
            assertTrue(body.text().length() <= budget, body.label() + " would hide cohort rows in this project profile");
            var panel = mapper.readTree(body.text());
            var entries = panel.fields();
            while (entries.hasNext()) { var entry = entries.next(); assertFalse(merged.has(entry.getKey())); merged.set(entry.getKey(), entry.getValue()); }
        }
        assertEquals(55, merged.size());
        assertEquals(mapper.readTree(temporary.resolve("cohorts/corpus-summary.json").toFile()), merged);
    }

    @Test void corpusPersistenceRetainsTheVerifiedSourceLinkAsWellAsItsManifest() throws Exception {
        // DTO/persistence fixture only; no WAV decoding, model or ASR is executed.
        Path run = Files.createDirectory(temporary.resolve("stream"));
        for (String file : List.of("transcript.txt", "transcript.raw.txt", "stream-receipt.json", "stream-events.jsonl"))
            Files.writeString(run.resolve(file), "fixture");
        Files.write(run.resolve("stream-input.pcm"), new byte[2]);
        var evidence = new atf.speech.streaming.StreamEvidence("fixture", "session", "a".repeat(64), 1, "b".repeat(64), 8000, 12800, 1,
                java.time.Duration.ofMillis(1), java.time.Duration.ofMillis(1), java.time.Duration.ofMillis(1), java.time.Duration.ZERO,
                Optional.empty(), Map.of("TOKENS", "c".repeat(64)), run, "UNSPECIFIED");
        var text = new Transcript("Fixture.", new EngineIdentity("fixture", "1", "none", EngineIdentity.Origin.TEST_FIXTURE));
        var result = new atf.speech.streaming.StreamingTranscript(text, "fixture", new atf.speech.streaming.StreamUpdate("session", 2,
                atf.speech.streaming.StreamUpdate.Kind.FINAL, 1, text.text(), java.time.Duration.ofMillis(1)), evidence);
        Path wave = Files.write(temporary.resolve("source.wav"), new byte[46]);
        var snapshot = new atf.speech.audio.PcmWaveFile.Metadata(wave, 46, 1, atf.speech.audio.PcmWaveFile.sha256(wave));
        var replay = new atf.speech.streaming.StreamingReplayResult(result, atf.speech.streaming.StreamingFileTranscriber.Replay.ACCELERATED,
                snapshot, java.time.Duration.ofMillis(1));
        var observation = new SpeechObservation(); observation.recordStreamContract(result); observation.recordReplay(replay);
        Path manifest = Files.writeString(temporary.resolve("manifest.json"), "{}");
        observation.recordCorpusContext(new SpeechCorpusContext("fixture", "CLEAN", "source", "speaker", "English", "FIXTURE", Map.of(), manifest));
        var labels = observation.reportEvidence("component", "FIXTURE / no ASR").artifacts().stream().map(artifact -> artifact.label()).toList();
        assertTrue(labels.containsAll(List.of("Verified source WAV snapshot", "Frozen corpus manifest", "acceptance-observation.json")), labels.toString());
    }
}
