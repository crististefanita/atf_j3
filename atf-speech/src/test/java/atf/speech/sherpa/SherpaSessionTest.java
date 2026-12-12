package atf.speech.sherpa;

import atf.speech.SpeechFailure;
import atf.speech.capture.PcmFrame;
import atf.speech.streaming.*;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SherpaSessionTest {
    @TempDir Path temporary;
    @Test void oneLoadedOwnerPublishesReplaceablePartialsAndExactlyOneFinalAcrossIndependentSessions() throws Exception {
        var settings = SherpaTestProfiles.settings(temporary); var starts = new AtomicInteger(); var fake = new FakeChannel();
        try (var engine = new SherpaStreamEngine(settings, (profile, path) -> { starts.incrementAndGet(); return fake; })) {
            String first;
            try (var session = engine.open()) {
                assertThrows(IllegalStateException.class, engine::open);
                var partial = session.accept(new PcmFrame(0, new byte[4])); first = partial.sessionId();
                assertEquals(StreamUpdate.Kind.PARTIAL, partial.kind()); assertEquals("HELLO", partial.text());
                var result = session.finish();
                assertEquals("Hello.", result.transcript().text()); assertEquals("HELLO", result.rawText());
                assertEquals(2, result.evidence().inputSamples()); assertEquals(StreamUpdate.Kind.FINAL, result.finalUpdate().kind());
                assertEquals(partial.revision() + 1, result.finalUpdate().revision());
                assertThrows(IllegalStateException.class, session::finish); assertThrows(IllegalStateException.class, () -> session.accept(new PcmFrame(2, new byte[2])));
                var receipt = WorkerProtocol.mapper().readTree(result.evidence().directory().resolve("stream-receipt.json").toFile());
                assertEquals("FINAL", receipt.path("status").asText()); assertEquals(2, receipt.path("processedSamples").asLong());
                assertEquals("AUTO", receipt.path("modelType").asText()); assertEquals("AUTO", result.evidence().modelType());
                assertEquals(4, Files.size(result.evidence().directory().resolve("stream-input.pcm")));
            }
            try (var second = engine.open()) {
                assertNotEquals(first, second.accept(new PcmFrame(0, new byte[2])).sessionId()); second.finish();
            }
        }
        assertEquals(1, starts.get()); assertEquals(2, fake.opens); assertEquals(2, fake.finals); assertTrue(fake.closed);
    }
    @Test void cancellationIsTerminalIdempotentAndDoesNotLeakTextIntoNextSession() throws Exception {
        var fake = new FakeChannel(); try (var engine = new SherpaStreamEngine(SherpaTestProfiles.settings(temporary), (profile, path) -> fake)) {
            var cancelled = engine.open(); cancelled.accept(new PcmFrame(0, new byte[2])); cancelled.cancel(); cancelled.cancel(); cancelled.close();
            assertThrows(IllegalStateException.class, cancelled::finish); assertEquals(0, fake.finals); assertEquals(1, fake.cancels);
            try (var fresh = engine.open()) { assertEquals(1, fresh.accept(new PcmFrame(0, new byte[2])).processedSamples()); fresh.finish(); }
        }
    }
    @Test void discontinuityInvalidatesWholeOwnerWithoutReplayingOrPublishingFinal() throws Exception {
        var fake = new FakeChannel(); try (var engine = new SherpaStreamEngine(SherpaTestProfiles.settings(temporary), (profile, path) -> fake)) {
            var session = engine.open(); session.accept(new PcmFrame(0, new byte[2]));
            var error = assertThrows(SpeechFailure.class, () -> session.accept(new PcmFrame(0, new byte[2])));
            assertEquals(SpeechFailure.Kind.INVALID_OUTPUT, error.kind()); assertTrue(fake.aborted); assertEquals(0, fake.finals);
            assertThrows(IllegalStateException.class, engine::open); session.close();
            var receipt = WorkerProtocol.mapper().readTree(error.artifactDirectory().orElseThrow().resolve("stream-receipt.json").toFile());
            assertEquals("FAILED", receipt.path("status").asText()); assertEquals(1, receipt.path("processedSamples").asLong());
        }
    }
    @Test void foreignCountsPrematureFinalAndLexicalMutationCannotReturnACompleteTranscript() throws Exception {
        for (String mode : List.of("count", "premature", "mutation")) {
            Path root = Files.createDirectory(temporary.resolve(mode)); var fake = new FakeChannel(); fake.mode = mode;
            try (var engine = new SherpaStreamEngine(SherpaTestProfiles.settings(root), (profile, path) -> fake)) {
                var session = engine.open();
                if (mode.equals("mutation")) { session.accept(new PcmFrame(0, new byte[2])); assertThrows(SpeechFailure.class, session::finish); }
                else assertThrows(SpeechFailure.class, () -> session.accept(new PcmFrame(0, new byte[2])));
                assertTrue(fake.aborted); assertThrows(IllegalStateException.class, session::finish);
            }
        }
    }
    @Test void explicitFrameAndArtifactBudgetsFailClosedAndKeepDiagnostics() throws Exception {
        for (String budget : List.of("maxFrames", "maxArtifactBytes")) {
            Path root = Files.createDirectory(temporary.resolve(budget)); var settings = SherpaTestProfiles.settings(root);
            settings = SherpaTestProfiles.change(settings, budget, budget.equals("maxFrames") ? 1 : 1024);
            try (var engine = new SherpaStreamEngine(settings, (profile, path) -> new FakeChannel())) {
                var session = engine.open();
                if (budget.equals("maxFrames")) session.accept(new PcmFrame(0, new byte[2]));
                final long next = budget.equals("maxFrames") ? 1 : 0;
                var failure = assertThrows(SpeechFailure.class, () -> session.accept(new PcmFrame(next, new byte[2048])));
                assertEquals(SpeechFailure.Kind.OUTPUT_LIMIT, failure.kind());
                assertTrue(Files.exists(failure.artifactDirectory().orElseThrow().resolve("stream-receipt.json")));
            }
        }
    }
    @Test void engineCloseCancelsPendingAudioWithoutImplicitFinish() throws Exception {
        var fake = new FakeChannel(); var engine = new SherpaStreamEngine(SherpaTestProfiles.settings(temporary), (profile, path) -> fake);
        var session = engine.open(); session.accept(new PcmFrame(0, new byte[2])); engine.close(); engine.close();
        assertTrue(fake.aborted); assertEquals(0, fake.finals); session.close(); assertThrows(IllegalStateException.class, session::finish);
    }
    @Test void decodedFinalCannotEscapeWhenTranscriptPersistenceFails() throws Exception {
        var fake = new FakeChannel();
        try (var engine = new SherpaStreamEngine(SherpaTestProfiles.settings(temporary), (profile, path) -> fake)) {
            var session = engine.open(); session.accept(new PcmFrame(0, new byte[2]));
            Path directory;
            try (var children = Files.list(engine.artifactDirectory())) {
                directory = children.filter(path -> path.getFileName().toString().startsWith("session-")).findFirst().orElseThrow();
            }
            Files.createDirectory(directory.resolve("transcript.txt"));
            var failure = assertThrows(SpeechFailure.class, session::finish);
            assertEquals(SpeechFailure.Kind.IO, failure.kind()); assertEquals(1, fake.finals); assertTrue(fake.aborted);
            assertThrows(IllegalStateException.class, session::finish); assertThrows(IllegalStateException.class, engine::open);
            assertEquals("FAILED", WorkerProtocol.mapper().readTree(directory.resolve("stream-receipt.json").toFile()).path("status").asText());
        }
    }
    @Test void failedTerminalReceiptPreservesItsDiagnosticAndNeverReturnsTranscript() throws Exception {
        var fake = new FakeChannel();
        try (var engine = new SherpaStreamEngine(SherpaTestProfiles.settings(temporary), (profile, path) -> fake)) {
            var session = engine.open(); session.accept(new PcmFrame(0, new byte[2]));
            Path directory;
            try (var children = Files.list(engine.artifactDirectory())) {
                directory = children.filter(path -> path.getFileName().toString().startsWith("session-")).findFirst().orElseThrow();
            }
            Files.createDirectory(directory.resolve("stream-receipt.json"));
            var failure = assertThrows(SpeechFailure.class, session::finish);
            assertEquals(SpeechFailure.Kind.IO, failure.kind()); assertTrue(failure.getCause().getSuppressed().length > 0);
            assertEquals(directory, failure.artifactDirectory().orElseThrow()); assertTrue(fake.aborted);
            assertThrows(IllegalStateException.class, engine::open); assertThrows(IllegalStateException.class, session::finish);
        }
    }
    @Test void reconstructablePartialRevisionsFitTheExistingArtifactBudget() throws Exception {
        String common = "speech ".repeat(120);
        var expected = new ArrayList<String>();
        expected.add("");
        expected.add(common + "😀 original");
        expected.add(common + "😁 revised");
        expected.add(common + "😁 revised");
        expected.add(common);
        for (int i = 0; i < 64; i++) expected.add(common + " next " + i);
        var fake = new FakeChannel();
        fake.partials.addAll(expected);
        var settings = SherpaTestProfiles.change(SherpaTestProfiles.settings(temporary), "maxArtifactBytes", 20_000);
        try (var engine = new SherpaStreamEngine(settings, (profile, path) -> fake); var session = engine.open()) {
            for (int i = 0; i < expected.size(); i++) {
                var update = session.accept(new PcmFrame(i, new byte[2]));
                assertEquals(expected.get(i), update.text());
                assertEquals(i + 1L, update.revision());
            }
            var result = session.finish();
            Path eventPath = result.evidence().directory().resolve("stream-events.jsonl");
            var lines = Files.readAllLines(eventPath);
            assertEquals(expected.size() + 1, lines.size());
            assertTrue(expected.stream().mapToInt(String::length).sum() > settings.maxArtifactBytes());
            assertTrue(Files.size(eventPath) < settings.maxArtifactBytes());
            String reconstructed = "";
            for (int i = 0; i < expected.size(); i++) {
                var row = WorkerProtocol.mapper().readTree(lines.get(i));
                assertEquals("prefix-utf16-v1", row.path("textEncoding").asText());
                assertEquals(i + 1L, row.path("revision").asLong());
                assertEquals(i + 1L, row.path("processedSamples").asLong());
                int prefix = row.path("textPrefixUtf16").asInt();
                reconstructed = reconstructed.substring(0, prefix) + row.path("textSuffix").asText();
                assertEquals(expected.get(i), reconstructed);
                if (i == 2) assertEquals(common.length(), prefix);
            }
            var terminal = WorkerProtocol.mapper().readTree(lines.getLast());
            assertEquals("FINAL", terminal.path("kind").asText());
            assertEquals(result.transcript().text(), terminal.path("text").asText());
        }
    }


    private static final class FakeChannel implements WorkerChannel {
        final Deque<String> partials = new ArrayDeque<>();
        int opens, finals, cancels; long samples; boolean aborted, closed; String mode = "";
        @Override public WorkerProtocol.Reply exchange(String type, String id, long first, String pcm) throws IOException {
            if (aborted) throw new IOException("Fixture worker unavailable");
            if (type.equals("OPEN")) { opens++; samples = 0; }
            if (type.equals("AUDIO")) samples += Base64.getDecoder().decode(pcm).length / 2;
            if (type.equals("FINISH")) finals++; if (type.equals("CANCEL")) cancels++;
            String raw = type.equals("AUDIO") || type.equals("FINISH") ? "HELLO" : "";
            if (type.equals("AUDIO") && !partials.isEmpty()) raw = partials.removeFirst();
            String formatted = type.equals("FINISH") ? (mode.equals("mutation") ? "Goodbye." : "Hello.") : "";
            if (mode.equals("premature") && type.equals("AUDIO")) formatted = "Hello.";
            return new WorkerProtocol.Reply(1, type, 1, id, samples + (mode.equals("count") && type.equals("AUDIO") ? 1 : 0), raw, formatted, 1, 1);
        }
        @Override public Duration readyWall() { return Duration.ofMillis(1); }
        @Override public void abort() { aborted = true; }
        @Override public void close() { closed = true; }
    }
}
