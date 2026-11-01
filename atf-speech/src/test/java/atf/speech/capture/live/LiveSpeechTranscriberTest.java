package atf.speech.capture.live;

import atf.speech.*;
import atf.speech.capture.*;
import atf.speech.streaming.*;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class LiveSpeechTranscriberTest {
    @TempDir Path temporary;
    private static final byte[] PCM = new byte[322];
    private static String hash() throws Exception { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(PCM)); }
    private CaptureEvidence evidence() throws Exception {
        return new CaptureEvidence(temporary, CaptureSettings.defaults(CaptureSettings.Source.MICROPHONE, temporary), new CaptureEvidence.Device(new CaptureEndpoint("fixture", "Fixture", CaptureSettings.Source.MICROPHONE), "fixture", "PCM_S16LE / 16000 Hz / mono", "fixture", 160, "fixture clock", "fixture scheduling"),
                new CaptureEvidence.Statistics(2, 161, 161, false, 0, 160, 1, 2, 161, 0, 0, 0, 0), 161, hash(), 1, 2, 1, 1);
    }
    private final class Source implements DevicePcmSource {
        private boolean read, closed; private IOException failure; private boolean authorized = true; private boolean failClose;
        @Override public Optional<PcmFrame> read() throws IOException { if (read) { if (failure != null) throw failure; return Optional.empty(); } read = true; return Optional.of(new PcmFrame(0, PCM)); }
        @Override public void stop() { }
        @Override public CaptureEvidence evidence() { if (!authorized) throw new IllegalStateException("No STOP proof"); try { return LiveSpeechTranscriberTest.this.evidence(); } catch (Exception error) { throw new RuntimeException(error); } }
        @Override public Path directory() { return temporary; }
        @Override public void close() throws IOException { closed = true; if (failClose) throw new IOException("source cleanup"); }
    }
    private final class Engine implements SpeechStreamEngine, SpeechStreamSession {
        int opens, accepts, finishes, cancels; boolean foreignHash;
        @Override public SpeechStreamSession open() { opens++; return this; }
        @Override public StreamUpdate accept(PcmFrame frame) { accepts++; return new StreamUpdate("fixture-session", accepts, StreamUpdate.Kind.PARTIAL, frame.endSample(), "replaceable fixture", Duration.ZERO); }
        @Override public StreamingTranscript finish() throws IOException {
            finishes++; var update = new StreamUpdate("fixture-session", accepts + 1, StreamUpdate.Kind.FINAL, 161, "Fixture.", Duration.ZERO);
            try {
                return new StreamingTranscript(new Transcript(update.text(), new EngineIdentity("fixture", "1", "none", EngineIdentity.Origin.TEST_FIXTURE)), "fixture", update,
                        new StreamEvidence("fixture-owner", update.sessionId(), "0".repeat(64), 161, foreignHash ? "0".repeat(64) : hash(), 0, 0, accepts,
                                Duration.ZERO, Duration.ZERO, Duration.ZERO, Duration.ZERO, Optional.empty(), Map.of(), temporary));
            } catch (Exception error) { throw new IOException(error); }
        }
        @Override public void cancel() { cancels++; }
        @Override public void close() { cancel(); }
    }
    @Test void verifiedDeviceProofAuthorizesExactlyOneFinalAndPreservesReplaceablePartial() throws Exception {
        var source = new Source(); var engine = new Engine(); var partials = new ArrayList<StreamUpdate>();
        var result = new LiveSpeechTranscriber(engine).transcribe(source, partials::add);
        assertEquals(1, engine.opens); assertEquals(1, engine.finishes); assertEquals(161, result.capture().deliveredSamples());
        assertEquals(List.of("replaceable fixture"), partials.stream().map(StreamUpdate::text).toList()); assertTrue(source.closed);
        assertTrue(Files.readString(temporary.resolve("live-speech-receipt.json")).contains("FINAL"));
    }
    @Test void sourceLossAfterAPrefixCancelsWithoutFinishOrReplay() throws Exception {
        var source = new Source(); source.failure = new CaptureFailure(CaptureFailure.Kind.DISCONTINUITY, "driver gap"); var engine = new Engine();
        assertSame(source.failure, assertThrows(CaptureFailure.class, () -> new LiveSpeechTranscriber(engine).transcribe(source, update -> { })));
        assertEquals(1, engine.opens); assertEquals(1, engine.accepts); assertEquals(0, engine.finishes); assertEquals(1, engine.cancels); assertTrue(source.closed);
        assertFalse(Files.exists(temporary.resolve("live-speech-receipt.json")));
    }
    @Test void callbackFailureOrUnprovenEofCannotFlushThePrefix() {
        for (boolean callback : new boolean[]{true, false}) {
            var source = new Source(); source.authorized = callback; var engine = new Engine();
            assertThrows(IllegalStateException.class, () -> new LiveSpeechTranscriber(engine).transcribe(source, update -> { if (callback) throw new IllegalStateException("consumer failed"); }));
            assertEquals(0, engine.finishes); assertEquals(1, engine.opens); assertEquals(1, engine.cancels); assertTrue(source.closed);
        }
    }
    @Test void countOrHashMismatchAndCleanupFailureNeverPublishAFinalReceipt() {
        var engine = new Engine(); engine.foreignHash = true; var source = new Source();
        assertThrows(IllegalArgumentException.class, () -> new LiveSpeechTranscriber(engine).transcribe(source, update -> { }));
        assertFalse(Files.exists(temporary.resolve("live-speech-receipt.json")));
        var cleanup = new Source(); cleanup.failClose = true; var other = new Engine();
        assertEquals("source cleanup", assertThrows(IOException.class, () -> new LiveSpeechTranscriber(other).transcribe(cleanup, update -> { })).getMessage());
        assertFalse(Files.exists(temporary.resolve("live-speech-receipt.json")));
    }
    @Test void cleanupDoesNotReplaceThePrimaryDriverFailure() {
        var source = new Source(); source.failClose = true; source.failure = new CaptureFailure(CaptureFailure.Kind.DEVICE, "unplugged"); var engine = new Engine();
        var failure = assertThrows(CaptureFailure.class, () -> new LiveSpeechTranscriber(engine).transcribe(source, update -> { }));
        assertEquals("unplugged", failure.getMessage()); assertEquals("source cleanup", failure.getSuppressed()[0].getMessage()); assertEquals(0, engine.finishes);
    }
}
