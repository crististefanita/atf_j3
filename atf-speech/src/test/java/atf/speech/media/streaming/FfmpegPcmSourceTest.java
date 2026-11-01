package atf.speech.media.streaming;

import atf.speech.*;
import atf.speech.capture.PcmFrame;
import atf.speech.media.FfmpegSettings;
import atf.speech.streaming.*;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class FfmpegPcmSourceTest {
    @TempDir Path temporary;
    private FfmpegSettings profile(int timeout) { return new FfmpegSettings(1, Path.of(System.getProperty("java.home"), "bin",
            System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java"), "a".repeat(64), "1.0.0", 10000, timeout); }
    private MediaStreamSettings limits(long samples) { return new MediaStreamSettings(temporary, 2, samples, 128, false); }
    private FfmpegPcmSource source(String mode, long maximum, int timeout) throws Exception {
        Path directory = Files.createTempDirectory(temporary, "decoder-"); Path input = Files.writeString(directory.resolve("source.wav"), "fixture");
        var captured = new MediaInputSnapshot(input, input, "b".repeat(64), 7, "wav", "wav");
        List<String> command = List.of(profile(timeout).executable().toString(), "-Xmx32m", "-cp", System.getProperty("java.class.path"), FakePcmDecoder.class.getName(), mode);
        return new FfmpegPcmSource(captured, profile(timeout), limits(maximum), directory, command);
    }
    @Test void byteExactLastFrameAndZeroExitAreRequiredBeforeCompletedEvidence() throws Exception {
        Path directory;
        try (var source = source("normal", 100, 10)) {
            directory = source.directory(); long count = 0;
            for (var frame = source.read(); frame.isPresent(); frame = source.read()) { assertEquals(count, frame.orElseThrow().firstSample()); count += frame.orElseThrow().sampleCount(); }
            assertEquals(5, count); assertEquals(5, source.evidence().decodedSamples());
            assertEquals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(new byte[]{0,1,2,3,4,5,6,7,8,9})), source.evidence().pcmSha256());
            assertTrue(source.read().isEmpty()); assertFalse(source.active());
        }
        Files.move(directory, directory.resolveSibling("released-decoder"));
    }
    @ParameterizedTest @ValueSource(strings = {"odd", "empty", "error-after-pcm", "stderr-overflow"})
    void malformedMissingAndFailedOutputCannotBecomeSuccessfulEof(String mode) throws Exception {
        try (var source = source(mode, 100, 10)) {
            var error = assertThrows(SpeechFailure.class, () -> { while (source.read().isPresent()) { } });
            assertTrue(error.artifactDirectory().isPresent()); assertThrows(IllegalStateException.class, source::evidence);
            assertTrue(Files.readString(source.directory().resolve("decoder-receipt.json")).contains("FAILED"));
            assertTrue(Files.readString(source.directory().resolve("decoder.stderr.log")).contains("diagnostic-before-PCM"));
        }
    }
    @Test void pcmBudgetAndTimeoutFailClosedWithoutInventingATranscript() throws Exception {
        try (var source = source("normal", 2, 10)) {
            source.read(); assertEquals(SpeechFailure.Kind.OUTPUT_LIMIT, assertThrows(SpeechFailure.class, source::read).kind());
        }
        try (var source = source("stall", 100, 1)) {
            assertEquals(SpeechFailure.Kind.TIMEOUT, assertThrows(SpeechFailure.class, source::read).kind());
        }
    }
    @Test void interruptSurvivesDecoderCleanup() throws Exception {
        try (var source = source("stall", 100, 10)) {
            Thread.currentThread().interrupt();
            try { assertEquals(SpeechFailure.Kind.INTERRUPTED, assertThrows(SpeechFailure.class, source::read).kind()); assertTrue(Thread.currentThread().isInterrupted()); }
            finally { Thread.interrupted(); }
        }
    }
    @Test void decoderFailureAndConsumerFailureCancelAsrWithoutFinishOrReplay() throws Exception {
        for (String mode : List.of("error-after-pcm", "normal")) {
            var engine = new FixtureEngine();
            var decoder = source(mode, 100, 10);
            var pipeline = new StreamingMediaTranscriber(engine, profile(10), limits(100), (input, tool, options) -> decoder);
            assertThrows(SpeechFailure.class, () -> pipeline.transcribe(temporary.resolve("fixture.wav"), update -> {
                if (mode.equals("normal")) throw new IllegalStateException("fixture consumer rejected partial");
            }));
            assertEquals(1, engine.opens); assertEquals(1, engine.cancels); assertEquals(0, engine.finals);
        }
    }
    @Test void invalidBudgetsAndNonMediaInputAreRejectedBeforeLaunchingATool() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> new MediaStreamSettings(Path.of("relative"), 2, 100, 128, false));
        assertThrows(IllegalArgumentException.class, () -> limits(1));
        Path input = Files.writeString(temporary.resolve("unsupported.m3u8"), "harmless playlist fixture");
        assertEquals(SpeechFailure.Kind.AUDIO, assertThrows(SpeechFailure.class, () -> MediaInputSnapshot.capture(input, profile(10), temporary)).kind());
    }
    private static final class FixtureEngine implements SpeechStreamEngine {
        int opens, cancels, finals;
        public SpeechStreamSession open() { opens++; return new SpeechStreamSession() {
            public StreamUpdate accept(PcmFrame frame) { return new StreamUpdate("fixture", 1, StreamUpdate.Kind.PARTIAL, frame.endSample(), "fixture", Duration.ZERO); }
            public StreamingTranscript finish() { finals++; throw new AssertionError("A rejected decoder cannot finish ASR"); }
            public void cancel() { cancels++; }
        }; }
        public void close() { }
    }
}
