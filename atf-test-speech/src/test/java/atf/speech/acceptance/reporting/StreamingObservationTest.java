package atf.speech.acceptance.reporting;

import atf.reporting.contract.*;
import atf.speech.*;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.streaming.*;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** DTO/report fixtures only: these tests never certify acoustic recognition. */
@AtfUnitTest
class StreamingObservationTest {
    @TempDir Path temporary;

    private StreamingTranscript fixture(Path directory) throws Exception {
        Files.createDirectories(directory);
        Files.writeString(directory.resolve("transcript.raw.txt"), "OPEN TO DAY");
        Files.writeString(directory.resolve("transcript.txt"), "Open to day.");
        Files.writeString(directory.resolve("stream-receipt.json"), "{\"status\":\"FINAL\"}");
        Files.writeString(directory.resolve("stream-events.jsonl"), "{\"kind\":\"FINAL\"}\n");
        Files.write(directory.resolve("stream-input.pcm"), new byte[2]);
        var evidence = new StreamEvidence("fixture-owner", directory.getFileName().toString(), "a".repeat(64), 1, "b".repeat(64),
                8000, 12800, 1, Duration.ofMillis(200), Duration.ofMillis(100), Duration.ofMillis(20), Duration.ofMillis(5),
                Optional.empty(), Map.of("TOKENS", "c".repeat(64)), directory, "RESTORE_PUNCTUATION");
        var text = new Transcript("Open to day.", new EngineIdentity("fixture", "1", "text-only", EngineIdentity.Origin.TEST_FIXTURE));
        return new StreamingTranscript(text, "OPEN TO DAY", new StreamUpdate(evidence.sessionId(), 2, StreamUpdate.Kind.FINAL, 1,
                text.text(), Duration.ofMillis(100)), evidence);
    }

    @Test void lifecycleEvidenceHasNoQualityComparisonAndRetainsRawAndOriginalArtifacts() throws Exception {
        var observation = new SpeechObservation(); var result = fixture(temporary.resolve("contract"));
        observation.recordStreamContract(result);
        assertTrue(observation.hasOutcome()); assertTrue(observation.comparisons().isEmpty());
        assertTrue(observation.fields().get("Quality assessment").startsWith("Not assessed"));
        assertEquals("UNSPECIFIED / legacy evidence", observation.fields().get("Native transducer model type"));
        String receipt = Files.readString(result.evidence().directory().resolve("acceptance-observation.json"));
        assertTrue(receipt.contains("OPEN TO DAY")); assertTrue(receipt.contains("ASR vocabulary"));
        assertThrows(IllegalStateException.class, () -> observation.recordStreamContract(result));
        assertThrows(IllegalStateException.class, () -> observation.recordRejected(new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "fixture")));
    }

    @Test void bothRenderersKeepStrictQualityFailureAndDistinctLifecycleInvocation() throws Exception {
        for (var renderer : SpeechReportRun.Renderer.values()) {
            Path report;
            try (var run = new SpeechReportRun(temporary.resolve("reports"), renderer)) {
                report = run.reportPath();
                var failed = new SpeechObservation(); var actual = fixture(temporary.resolve(renderer + "-quality"));
                failed.recordStreaming("fixture-quality", TranscriptAssessment.evaluate("Open today.", actual.transcript(), 0), actual);
                assertFalse(failed.comparisons().getFirst().passed());
                run.publish("StreamFixture", "fixture", "strict-quality-failure", List.of(new PhaseEvidence("TEST BODY", List.of(), AtfReportStatus.FAIL, "fixture", null)),
                        AtfReportStatus.FAIL, "component", "FIXTURE / no native execution", failed);
                var contract = new SpeechObservation(); contract.recordStreamContract(fixture(temporary.resolve(renderer + "-contract")));
                run.publish("StreamFixture", "fixture", "lifecycle-only", List.of(new PhaseEvidence("TEST BODY",
                        List.of(new AtfAssertion("Fixture identity", "fixture-owner", "fixture-owner", true)), AtfReportStatus.PASS, "", null)),
                        AtfReportStatus.PASS, "component", "FIXTURE / no native execution", contract);
            }
            String html = Files.readString(report);
            for (String expected : List.of("strict-quality-failure", "lifecycle-only", "Open today.", "Open to day.", "OPEN TO DAY", "Not assessed", "ASR vocabulary", "stream-receipt.json", "RESTORE_PUNCTUATION"))
                assertTrue(html.contains(expected), renderer + " / " + expected);
        }
    }
    @Test void acceleratedReplayCannotPublishALiveTailOrAttachToAnotherSession() throws Exception {
        var result = fixture(temporary.resolve("replay"));
        var source = new atf.speech.audio.PcmWaveFile.Metadata(temporary.resolve("input.wav"), 46, 1, "d".repeat(64));
        var replay = new StreamingReplayResult(result, StreamingFileTranscriber.Replay.ACCELERATED, source, Duration.ofMillis(1));
        assertTrue(replay.eofTail().isEmpty());
        var observation = new SpeechObservation();
        assertThrows(IllegalArgumentException.class, () -> observation.recordReplay(replay));
        observation.recordStreamContract(result); observation.recordReplay(replay);
        assertEquals("not measured / accelerated replay", observation.fields().get("EOF tail / from original sample availability"));
        assertThrows(IllegalStateException.class, () -> observation.recordReplay(replay));
        var foreign = fixture(temporary.resolve("foreign"));
        assertThrows(IllegalArgumentException.class, () -> observation.recordReplay(
                new StreamingReplayResult(foreign, StreamingFileTranscriber.Replay.ACCELERATED, source, Duration.ofMillis(1))));
    }
    @Test void rejectedDecoderKeepsItsStderrAndFailedReceiptInBothRenderers() throws Exception {
        for (var renderer : SpeechReportRun.Renderer.values()) {
            Path artifacts = Files.createDirectory(temporary.resolve("rejected-" + renderer));
            Files.writeString(artifacts.resolve("decoder.stderr.log"), "fixture decoder diagnostic / no real media or ASR");
            Files.writeString(artifacts.resolve("decoder-receipt.json"), "{\"status\":\"FAILED\"}");
            Files.writeString(artifacts.resolve("media-stream-failure.txt"), "fixture source failed before ASR final");
            var observation = new SpeechObservation();
            observation.recordRejected(new SpeechFailure(SpeechFailure.Kind.PROCESS_EXIT, "fixture decoder failed", null, artifacts));
            Path report;
            try (var run = new SpeechReportRun(temporary.resolve("reports"), renderer)) {
                report = run.reportPath();
                run.publish("DecoderFixture", "fixture", "rejected-decoder", List.of(new PhaseEvidence("TEST BODY", List.of(), AtfReportStatus.FAIL, "fixture", null)),
                        AtfReportStatus.FAIL, "component", "FIXTURE / no native execution", observation);
            }
            String html = Files.readString(report);
            for (String name : List.of("decoder.stderr.log", "decoder-receipt.json", "media-stream-failure.txt", "PROCESS_EXIT"))
                assertTrue(html.contains(name), renderer + " / " + name);
            assertTrue(observation.comparisons().isEmpty());
        }
    }
}
