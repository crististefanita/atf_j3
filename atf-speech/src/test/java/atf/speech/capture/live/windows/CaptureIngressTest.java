package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.CaptureSettings;
import atf.speech.capture.live.wasapi.CaptureDevice;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.*;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class CaptureIngressTest {
    @TempDir Path temporary;
    private CaptureSettings settings(int queue) { return new CaptureSettings(CaptureSettings.Source.MICROPHONE, "", CaptureSettings.Role.CONSOLE, temporary, 160, queue, 100, 10000, 5000, 1000); }
    private static CaptureDevice.Packet packet(long position, long qpc, int flags, byte[] pcm) { return new CaptureDevice.Packet(position, qpc, flags, pcm); }
    @Test void exactSamplesAndIncompleteFinalFrameSurviveNativePacketBoundaries() throws Exception {
        byte[] input = new byte[722]; new Random(81).nextBytes(input); var output = new ByteArrayOutputStream();
        try (var ingress = new CaptureIngress(settings(640))) {
            ingress.accept(packet(0, 100, 1, Arrays.copyOfRange(input, 0, 202)));
            ingress.accept(packet(101, 200, 0, Arrays.copyOfRange(input, 202, 722))); ingress.finish();
            long samples = 0; int frames = 0;
            for (var frame = ingress.take(); frame.isPresent(); frame = ingress.take()) {
                assertEquals(samples, frame.orElseThrow().firstSample()); samples = frame.orElseThrow().endSample(); output.write(frame.orElseThrow().pcm()); frames++;
            }
            assertEquals(361, samples); assertEquals(3, frames); assertArrayEquals(input, output.toByteArray());
            assertEquals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input)), ingress.sha256());
            assertTrue(ingress.statistics().initialBoundaryMarker()); assertEquals(0, ingress.statistics().droppedSamples());
        }
    }
    @Test void temporaryEmptinessWaitsUntilAnExplicitFinish() throws Exception {
        try (var ingress = new CaptureIngress(settings(320)); var executor = Executors.newSingleThreadExecutor()) {
            var read = executor.submit(ingress::take);
            assertThrows(TimeoutException.class, () -> read.get(100, TimeUnit.MILLISECONDS));
            ingress.finish(); assertTrue(read.get(2, TimeUnit.SECONDS).isEmpty());
        }
    }
    @ParameterizedTest @ValueSource(ints = {1, 4, 8})
    void laterDiscontinuityTimestampErrorAndUnknownFlagsInvalidateThePrefix(int flag) throws Exception {
        try (var ingress = new CaptureIngress(settings(320))) {
            ingress.accept(packet(0, 1, 0, new byte[320]));
            var failure = assertThrows(CaptureFailure.class, () -> ingress.accept(packet(160, 2, flag, new byte[320])));
            assertEquals(flag == 8 ? CaptureFailure.Kind.PROTOCOL : CaptureFailure.Kind.DISCONTINUITY, failure.kind());
            assertSame(failure, assertThrows(IOException.class, ingress::take)); assertSame(failure, assertThrows(IOException.class, ingress::finish));
        }
    }
    @Test void initialMarkerRetainsTheNativeOriginWithoutInventingAPrefix() throws Exception {
        try (var ingress = new CaptureIngress(settings(320))) {
            ingress.accept(packet(448, 100, 1, new byte[320])); ingress.finish();
            assertEquals(0, ingress.take().orElseThrow().firstSample()); assertEquals(448, ingress.statistics().firstDevicePosition());
            assertEquals(160, ingress.statistics().capturedSamples()); assertTrue(ingress.statistics().initialBoundaryMarker());
        }
    }
    @Test void nativePositionResetIsRejectedButRepeatedPositionsKeepTheOriginalClockFacts() throws Exception {
        try (var ingress = new CaptureIngress(settings(640))) {
            ingress.accept(packet(100, 100, 0, new byte[320]));
            assertThrows(CaptureFailure.class, () -> ingress.accept(packet(99, 200, 0, new byte[320])));
        }
        try (var ingress = new CaptureIngress(settings(640))) {
            ingress.accept(packet(0, 100, 0, new byte[320])); ingress.accept(packet(0, 99, 0, new byte[320])); ingress.finish();
            assertEquals(1, ingress.statistics().repeatedDevicePositions()); assertEquals(1, ingress.statistics().qpcRegressions());
            assertEquals(99, ingress.statistics().lastQpc100ns()); assertEquals(320, ingress.statistics().capturedSamples());
        }
    }
    @Test void slowConsumerProducesAnExplicitOverflowWithoutEvictingOldAudio() throws Exception {
        try (var ingress = new CaptureIngress(settings(160))) {
            ingress.accept(packet(0, 1, 0, new byte[320]));
            assertEquals(CaptureFailure.Kind.OVERFLOW, assertThrows(CaptureFailure.class, () -> ingress.accept(packet(160, 2, 0, new byte[320]))).kind());
            assertEquals(160, ingress.statistics().droppedSamples()); assertEquals(320, ingress.statistics().capturedSamples());
            assertThrows(IOException.class, ingress::take);
        }
    }
    @Test void nativeSilentFlagIsCountedAsDeliveredAudioRatherThanInventedEof() throws Exception {
        try (var ingress = new CaptureIngress(settings(320))) {
            ingress.accept(packet(0, 1, 2, new byte[320])); ingress.finish(); assertEquals(160, ingress.take().orElseThrow().sampleCount());
            assertEquals(160, ingress.statistics().silentSamples()); assertTrue(ingress.take().isEmpty());
        }
    }
    @Test void cancellationWakesBlockedReaderAndNeverReturnsEof() throws Exception {
        var ingress = new CaptureIngress(settings(320));
        try (var executor = Executors.newSingleThreadExecutor()) {
            var read = executor.submit(ingress::take); ingress.close(); ingress.close();
            var cause = assertThrows(ExecutionException.class, () -> read.get(2, TimeUnit.SECONDS)).getCause();
            assertInstanceOf(CaptureFailure.class, cause); assertEquals(CaptureFailure.Kind.CANCELLED, ((CaptureFailure)cause).kind());
        }
    }
    @Test void malformedPacketAndProducerAfterFinishAreRejected() throws Exception {
        try (var ingress = new CaptureIngress(settings(320))) { assertThrows(CaptureFailure.class, () -> ingress.accept(packet(0, 1, 0, new byte[3]))); }
        try (var ingress = new CaptureIngress(settings(320))) { ingress.finish(); assertThrows(IOException.class, () -> ingress.accept(packet(0, 1, 0, new byte[320]))); }
    }
}
