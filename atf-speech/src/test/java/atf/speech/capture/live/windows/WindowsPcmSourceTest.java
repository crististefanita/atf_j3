package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.CaptureSettings;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class WindowsPcmSourceTest {
    @TempDir Path temporary;
    // Functional negatives use the production default readiness budget; only deadline tests shorten it.
    private static final int READY_MILLIS = 10000;
    private WindowsPcmSource source(String mode, int startup, int stop) throws Exception {
        Path run = Files.createTempDirectory(temporary, "child-");
        var settings = new CaptureSettings(CaptureSettings.Source.MICROPHONE, "", CaptureSettings.Role.CONSOLE, temporary, 160, 320, 100, 10000, startup, stop);
        return new WindowsPcmSource(settings, run, List.of(Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString(),
                "-Xmx48m", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1", "-cp", Path.of(FakeCaptureWorker.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString(),
                (mode.startsWith("binary-") ? FakeBinaryCaptureWorker.class : FakeCaptureWorker.class).getName(), mode, run.toString()));
    }
    @Test void verifiedStopDrainsTheExactLastFragmentAndCanBeRepeated() throws Exception {
        try (var source = source("normal", READY_MILLIS, 2000)) {
            source.stop(); source.stop(); assertEquals(160, source.read().orElseThrow().sampleCount());
            assertEquals(1, source.read().orElseThrow().sampleCount()); assertTrue(source.read().isEmpty()); assertTrue(source.read().isEmpty());
            assertEquals(161, source.evidence().deliveredSamples()); assertTrue(Files.isRegularFile(source.directory().resolve("capture-delivery.json")));
        }
    }
    @ParameterizedTest @ValueSource(strings = {"wrong-count", "wrong-hash", "loss", "zero-no-receipt", "unsolicited", "odd", "failed", "empty"})
    void eofOrZeroExitCannotForgeACompleteCapture(String mode) throws Exception {
        try (var source = source(mode, READY_MILLIS, 2000)) {
            if (!mode.equals("unsolicited")) source.stop();
            var failure = assertThrows(IOException.class, () -> { while (source.read().isPresent()) { } });
            assertFalse(Files.exists(source.directory().resolve("capture-delivery.json"))); assertThrows(IllegalStateException.class, source::evidence);
            if (mode.equals("failed")) assertEquals(CaptureFailure.Kind.DISCONTINUITY, ((CaptureFailure)failure).kind());
            assertTrue(Files.readString(source.directory().resolve("capture.stderr.log")).contains("fixture-diagnostic-before-PCM"));
        }
    }
    @Test void independentBinaryReplyDrainsTheExactTailAndProjectsTheAuditJson() throws Exception {
        try (var source = source("binary-normal", READY_MILLIS, 2000)) {
            source.stop(); assertEquals(160, source.read().orElseThrow().sampleCount());
            assertEquals(1, source.read().orElseThrow().sampleCount()); assertTrue(source.read().isEmpty());
            assertEquals(161, source.evidence().deliveredSamples());
            assertTrue(Files.isRegularFile(source.directory().resolve("capture-worker-receipt.wire")));
            assertTrue(Files.readString(source.directory().resolve("capture-worker-receipt.json")).contains(source.evidence().pcmSha256()));
        }
    }
    @ParameterizedTest @ValueSource(strings = {"binary-wrong-hash", "binary-truncated", "binary-trailing"})
    void invalidBinaryCompletionCannotFallBackToAnotherReceiptOrCertifyAPrefix(String mode) throws Exception {
        try (var source = source(mode, READY_MILLIS, 2000)) {
            source.stop();
            var failure = assertThrows(CaptureFailure.class, () -> { while (source.read().isPresent()) { } });
            assertEquals(CaptureFailure.Kind.PROTOCOL, failure.kind()); assertThrows(IllegalStateException.class, source::evidence);
            assertFalse(Files.exists(source.directory().resolve("capture-delivery.json")));
        }
    }
    @Test void startupPermissionRefusalRetainsItsTypedNativeDiagnostic() throws Exception {
        var failure = assertThrows(CaptureFailure.class, () -> source("startup-denied", READY_MILLIS, 1000));
        assertEquals(CaptureFailure.Kind.PERMISSION, failure.kind()); assertTrue(failure.getMessage().contains("0x80070005"));
    }
    @ParameterizedTest @ValueSource(strings = {"invalid-utf8", "foreign-source"})
    void malformedOrForeignReadinessCannotOpenACaptureOwner(String mode) {
        assertEquals(CaptureFailure.Kind.PROTOCOL, assertThrows(CaptureFailure.class, () -> source(mode, READY_MILLIS, 1000)).kind());
    }
    @Test void repeatedArtifactAnnotationKeepsTheOriginalTypedFailureAndCause() {
        var nativeFailure = new IOException("HRESULT=0x80070005");
        var primary = new CaptureFailure(CaptureFailure.Kind.PERMISSION, "Permission denied", nativeFailure);
        var annotated = CaptureFailure.at(primary, temporary);
        assertSame(annotated, CaptureFailure.at(annotated, temporary));
        assertEquals(temporary, annotated.artifactDirectory().orElseThrow()); assertSame(primary, annotated.getCause());
        assertEquals(CaptureFailure.Kind.PERMISSION, annotated.kind()); assertSame(nativeFailure, annotated.getCause().getCause());
    }
    @Test void processStartFailureRetainsTheOwnedArtifactDirectoryWithoutStartingIoThreads() throws Exception {
        Path run = Files.createDirectory(temporary.resolve("missing-runtime"));
        var failure = assertThrows(CaptureFailure.class, () -> new WindowsPcmSource(CaptureSettings.defaults(CaptureSettings.Source.MICROPHONE, temporary), run, List.of(run.resolve("does-not-exist.exe").toString())));
        assertEquals(run, failure.artifactDirectory().orElseThrow()); assertTrue(Files.isRegularFile(run.resolve("capture-failure.txt")));
        Files.move(run, run.resolveSibling("released-missing-runtime"));
    }
    @Test void stopRacingAnAlreadyFailedWorkerRetainsTheDriverFailureRatherThanCancellation() throws Exception {
        try (var source = source("async-failed", READY_MILLIS, 1000)) {
            Path receipt = source.directory().resolve("capture-worker-receipt.json"); long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(3);
            while (!Files.exists(receipt) && System.nanoTime() < deadline) Thread.sleep(10);
            assertTrue(Files.exists(receipt));
            // STOP can succeed at the pipe or observe the already ended child; either path must preserve the native failure.
            try { source.stop(); } catch (CaptureFailure failure) { assertEquals(CaptureFailure.Kind.DISCONTINUITY, failure.kind()); }
            assertEquals(CaptureFailure.Kind.DISCONTINUITY, assertThrows(CaptureFailure.class, () -> { while (source.read().isPresent()) { } }).kind());
            assertThrows(IllegalStateException.class, source::evidence);
        }
    }
    @Test void startupAndStopDeadlinesDoNotAuthorizeEof() throws Exception {
        assertEquals(CaptureFailure.Kind.TIMEOUT, assertThrows(CaptureFailure.class, () -> source("startup-stall", 150, 1000)).kind());
        try (var source = source("stall", READY_MILLIS, 250)) {
            source.stop(); assertEquals(CaptureFailure.Kind.TIMEOUT, assertThrows(CaptureFailure.class, source::read).kind());
        }
    }
    @ParameterizedTest @ValueSource(strings = {"binary-late-failed", "binary-late-stopped", "binary-late-truncated", "binary-late-foreign"})
    void timeoutRetainsLateTerminalDiagnosticsWithoutAcceptingAReceiptOrReplayingControl(String mode) throws Exception {
        Path directory;
        try (var source = source(mode, READY_MILLIS, 250)) {
            directory = source.directory(); source.stop();
            long publicationDeadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(3);
            while (!Files.exists(directory.resolve("observed-control.txt")) && System.nanoTime() < publicationDeadline) Thread.sleep(10);
            assertTrue(Files.exists(directory.resolve("observed-control.txt")), "The controlled child must observe STOP before the deadline assertion");
            var failure = assertThrows(CaptureFailure.class, source::read);
            assertEquals(CaptureFailure.Kind.TIMEOUT, failure.kind());
            var secondary = Arrays.asList(failure.getCause().getSuppressed());
            if (mode.equals("binary-late-failed")) assertTrue(secondary.stream().anyMatch(detail -> detail instanceof CaptureFailure typed && typed.kind() == CaptureFailure.Kind.DISCONTINUITY));
            else if (mode.equals("binary-late-stopped")) assertTrue(secondary.stream().anyMatch(detail -> detail.getMessage().contains("completion remains unauthorized")));
            else assertTrue(secondary.stream().anyMatch(detail -> detail instanceof CaptureFailure typed && typed.kind() == CaptureFailure.Kind.PROTOCOL));
            assertThrows(IllegalStateException.class, source::evidence); assertFalse(Files.exists(directory.resolve("capture-delivery.json")));
            assertEquals(CaptureFailure.Kind.TIMEOUT, assertThrows(CaptureFailure.class, source::read).kind());
            assertEquals("STOP", Files.readString(directory.resolve("observed-control.txt")));
            if (!mode.equals("binary-late-truncated")) assertTrue(Files.isRegularFile(directory.resolve("capture-worker-receipt.json")));
        }
        Files.move(directory, directory.resolveSibling(directory.getFileName() + "-released"));
    }
    @Test void interruptAndExplicitCancelRemainTerminalAndReleaseTheProcess() throws Exception {
        var source = source("cancel", READY_MILLIS, 1000); Path run = source.directory();
        Thread.currentThread().interrupt();
        try { assertEquals(CaptureFailure.Kind.INTERRUPTED, assertThrows(CaptureFailure.class, source::read).kind()); assertTrue(Thread.currentThread().isInterrupted()); }
        finally { Thread.interrupted(); source.close(); }
        Files.move(run, run.resolveSibling("released"));
        var cancelled = source("cancel", READY_MILLIS, 1000); cancelled.close(); cancelled.close();
        assertEquals(CaptureFailure.Kind.CANCELLED, assertThrows(CaptureFailure.class, cancelled::read).kind()); assertThrows(IllegalStateException.class, cancelled::evidence);
    }
}
