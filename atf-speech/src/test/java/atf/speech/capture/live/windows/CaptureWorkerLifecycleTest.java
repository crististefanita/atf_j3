package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureEndpoint;
import atf.speech.capture.live.CaptureEvidence;
import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.CaptureSettings;
import atf.speech.capture.live.wasapi.CaptureDevice;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class CaptureWorkerLifecycleTest {
    @TempDir Path temporary;
    private Path request(int queue, int stop) throws Exception {
        Path request = temporary.resolve("capture-request.wire");
        CaptureWire.writeRequest(request, new CaptureSettings(CaptureSettings.Source.MICROPHONE, "", CaptureSettings.Role.CONSOLE, temporary, 160, queue, 100, 1000, 5000, stop)); return request;
    }
    private CaptureWorkerMessages.Receipt receipt() throws Exception { return CaptureWire.readReceipt(temporary.resolve("capture-worker-receipt.wire")); }
    private static final class Device implements CaptureDevice {
        final String mode; final OutputStream controls; volatile int produced; int stops, closes; boolean available;
        Device(String mode, OutputStream controls) { this.mode = mode; this.controls = controls; }
        @Override public CaptureEvidence.Device metadata() {
            var endpoint = new CaptureEndpoint("fixture", "No device / controlled worker boundary", CaptureSettings.Source.MICROPHONE);
            return new CaptureEvidence.Device(endpoint, "fixture", "PCM_S16LE / 16000 Hz / mono", "fixture", 160, "fixture", "fixture");
        }
        @Override public void start() throws IOException { if (mode.equals("start-fail")) throw new IOException("native start failed"); }
        @Override public void awaitPacket() throws IOException {
            try { Thread.sleep(2); } catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new IOException(failure); }
            boolean continuous = mode.equals("overflow") || mode.equals("limit");
            available = continuous || produced < 4;
            if (mode.equals("no-pcm")) { available = false; controls.write("STOP\n".getBytes(StandardCharsets.UTF_8)); controls.flush(); }
            if (produced == 3 && !continuous) { controls.write((mode.equals("cancel") ? "CANCEL\n" : mode.equals("invalid") ? "RETRY\n" : "STOP\n").getBytes(StandardCharsets.UTF_8)); controls.flush(); }
        }
        @Override public Optional<Packet> packet() {
            if (!available) return Optional.empty(); available = false;
            byte[] bytes = new byte[202]; Arrays.fill(bytes, (byte)7); long first = produced++ * 101L;
            return Optional.of(new Packet(first, first + 1, mode.equals("discontinuity") && produced == 2 ? 1 : 0, bytes));
        }
        @Override public void stop() throws IOException { stops++; if (mode.equals("stop-fail")) throw new IOException("native stop failed"); }
        @Override public void close() throws IOException { closes++; if (mode.equals("close-fail")) throw new IOException("native close failed"); }
    }
    @Test void realWorkerLoopDrainsTheIncompleteTailOnlyAfterNativeStopAndClose() throws Exception {
        try (var controls = new PipedInputStream(); var send = new PipedOutputStream(controls)) {
            var device = new Device("normal", send); var output = new ByteArrayOutputStream();
            assertEquals(0, WindowsCaptureWorkerMain.capture(request(3200, 1000), output, controls, ignored -> device));
            var receipt = receipt(); assertEquals("STOPPED", receipt.status()); assertEquals(1, device.stops); assertEquals(1, device.closes);
            var input = new ByteArrayInputStream(output.toByteArray()); CaptureWire.readReady(input); byte[] pcm = input.readAllBytes();
            assertEquals(4 * 202, pcm.length); assertEquals(4 * 101L, receipt.publishedSamples());
            assertEquals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(pcm)), receipt.pcmSha256());
        }
    }
    @ParameterizedTest @ValueSource(strings = {"cancel", "invalid", "stop-fail", "close-fail"})
    void cancellationInvalidControlAndNativeCleanupNeverAuthorizeStop(String mode) throws Exception {
        try (var controls = new PipedInputStream(); var send = new PipedOutputStream(controls)) {
            var device = new Device(mode, send);
            assertEquals(2, WindowsCaptureWorkerMain.capture(request(3200, 1000), new ByteArrayOutputStream(), controls, ignored -> device));
            assertEquals("FAILED", receipt().status()); assertEquals(1, device.closes);
            assertTrue(receipt().diagnostic().contains(mode.equals("cancel") ? "CANCEL" : mode.equals("invalid") ? "INVALID" : "native"));
        }
    }
    @Test void aBlockedPipeCannotBlockTheProducerOrSilentlyEvictOldSamples() throws Exception {
        try (var controls = new PipedInputStream(); var send = new PipedOutputStream(controls)) {
            var output = new OutputStream() {
                boolean header = true;
                @Override public void write(int value) { }
                @Override public void write(byte[] bytes, int offset, int length) throws IOException {
                    if (header) { header = false; return; }
                    try { Thread.sleep(300); } catch (InterruptedException failure) { Thread.currentThread().interrupt(); }
                    throw new IOException("controlled blocked pipe released");
                }
            };
            assertEquals(2, WindowsCaptureWorkerMain.capture(request(160, 100), output, controls, ignored -> new Device("overflow", send)));
            assertEquals(CaptureFailure.Kind.OVERFLOW, receipt().failureKind()); assertTrue(receipt().statistics().droppedSamples() > 0);
            assertNotEquals("STOPPED", receipt().status());
            // The production process contains this daemon; let the controlled bounded write release before test teardown.
            Thread.sleep(350);
        }
    }
    @Test void reachedWallLimitIsFailureRatherThanAnImplicitStop() throws Exception {
        try (var controls = new PipedInputStream(); var send = new PipedOutputStream(controls)) {
            assertEquals(2, WindowsCaptureWorkerMain.capture(request(3200, 1000), new ByteArrayOutputStream(), controls, ignored -> new Device("limit", send)));
            assertEquals(CaptureFailure.Kind.LIMIT, receipt().failureKind()); assertEquals("FAILED", receipt().status());
        }
    }
    @Test void noPcmPacketsCannotBecomeASuccessfullyRecordedSilentSource() throws Exception {
        try (var controls = new PipedInputStream(); var send = new PipedOutputStream(controls)) {
            assertEquals(2, WindowsCaptureWorkerMain.capture(request(3200, 1000), new ByteArrayOutputStream(), controls, ignored -> new Device("no-pcm", send)));
            assertEquals(CaptureFailure.Kind.DEVICE, receipt().failureKind()); assertEquals(0, receipt().statistics().capturedSamples());
        }
    }
    @Test void blockedReadyCannotPreventNativeDrainingOrTurnQueueLossIntoSuccess() throws Exception {
        var entered = new java.util.concurrent.CountDownLatch(1); var release = new java.util.concurrent.CountDownLatch(1);
        try (var controls = new PipedInputStream(); var send = new PipedOutputStream(controls);
             var executor = java.util.concurrent.Executors.newSingleThreadExecutor()) {
            var device = new Device("overflow", send);
            var output = new OutputStream() {
                @Override public void write(int value) { }
                @Override public void write(byte[] bytes, int offset, int length) throws IOException {
                    entered.countDown();
                    try { if (!release.await(2, java.util.concurrent.TimeUnit.SECONDS)) throw new IOException("Controlled READY block expired"); }
                    catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); throw new IOException(interrupted); }
                }
            };
            Path input = request(160, 100);
            var run = executor.submit(() -> WindowsCaptureWorkerMain.capture(input, output, controls, ignored -> device));
            try {
                assertTrue(entered.await(2, java.util.concurrent.TimeUnit.SECONDS));
                assertEquals(2, run.get(1, java.util.concurrent.TimeUnit.SECONDS));
                assertTrue(device.produced > 0, "Native reads must run while READY is blocked");
                assertEquals(CaptureFailure.Kind.OVERFLOW, receipt().failureKind()); assertEquals(1, device.closes);
            } finally { release.countDown(); }
        }
    }
    @Test void failedNativeStartCannotPublishReadyOrPcm() throws Exception {
        try (var controls = new PipedInputStream(); var send = new PipedOutputStream(controls)) {
            var output = new ByteArrayOutputStream(); var device = new Device("start-fail", send);
            assertEquals(2, WindowsCaptureWorkerMain.capture(request(3200, 1000), output, controls, ignored -> device));
            assertEquals(0, output.size()); assertEquals("FAILED", receipt().status());
            assertTrue(receipt().diagnostic().contains("native start failed")); assertEquals(1, device.closes);
        }
    }
    @Test void rejectedPacketRetainsItsRawClockAndTimingWithoutAuthorizingThePrefix() throws Exception {
        try (var controls = new PipedInputStream(); var send = new PipedOutputStream(controls)) {
            assertEquals(2, WindowsCaptureWorkerMain.capture(request(3200, 1000), new ByteArrayOutputStream(), controls, ignored -> new Device("discontinuity", send)));
            assertEquals("FAILED", receipt().status()); assertEquals(CaptureFailure.Kind.DISCONTINUITY, receipt().failureKind());
            assertEquals(101, receipt().statistics().capturedSamples());
            String trace = Files.readString(temporary.resolve("capture-packet-trace.tsv"));
            assertTrue(trace.contains("# observedPackets\t2\n"));
            assertTrue(trace.lines().anyMatch(line -> line.startsWith("2\t") && line.endsWith("\t101\t102\t1\t202\t-1\t-1\t101\tREJECTED")));
            assertTrue(receipt().diagnostic().contains("native discontinuity flag / packetSequence=2 / acceptedPackets=1"));
            assertFalse(Files.exists(temporary.resolve("capture-delivery.json")));
        }
    }
    @Test void tracePersistenceFailurePreservesTheNativeDiscontinuity() throws Exception {
        Files.createDirectory(temporary.resolve("capture-packet-trace.tsv"));
        try (var controls = new PipedInputStream(); var send = new PipedOutputStream(controls)) {
            assertEquals(2, WindowsCaptureWorkerMain.capture(request(3200, 1000), new ByteArrayOutputStream(), controls, ignored -> new Device("discontinuity", send)));
            assertEquals("FAILED", receipt().status()); assertEquals(CaptureFailure.Kind.DISCONTINUITY, receipt().failureKind());
            assertTrue(receipt().diagnostic().contains("flags=1"));
        }
    }
}
