package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureEvidence;
import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.CaptureSettings;
import atf.speech.capture.live.DevicePcmSource;
import atf.speech.capture.PcmFrame;
import atf.speech.process.WorkerStartupTrace;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.Guid;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/** Explicit start, isolated native child and bounded transport. No device/model access from construction of settings. */
public final class WindowsPcmSource implements DevicePcmSource {
    private final CaptureSettings settings;
    private final Path directory;
    private final Process process;
    private final ExecutorService io = Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().name("capture-stdout").factory());
    private final AtomicReference<IOException> diagnosticFailure = new AtomicReference<>();
    private final AtomicReference<IOException> terminalFailure = new AtomicReference<>();
    private final Thread diagnostics;
    private final MessageDigest digest;
    private final CaptureEvidence.Device device;
    private final long startupNanos, began;
    private volatile long stopped;
    private volatile boolean closed;
    private long samples;
    private volatile CaptureEvidence evidence;
    private final java.util.concurrent.atomic.AtomicBoolean reading = new java.util.concurrent.atomic.AtomicBoolean();

    public static WindowsPcmSource start(CaptureSettings settings) throws IOException {
        Objects.requireNonNull(settings);
        if (!System.getProperty("os.name").startsWith("Windows")) throw new CaptureFailure(CaptureFailure.Kind.PLATFORM, "Windows WASAPI capture requested on another platform");
        Files.createDirectories(settings.workDirectory()); Path directory = Files.createTempDirectory(settings.workDirectory(), "device-capture-");
        try {
            CaptureProtocol.write(directory.resolve("capture-request.json"), settings);
            Path request = directory.resolve("capture-request.wire"); CaptureWire.writeRequest(request, settings);
            Path nativeDirectory = Files.createDirectory(directory.resolve("native"));
            var paths = new LinkedHashSet<String>();
            for (Class<?> type : List.of(WindowsCaptureWorkerMain.class, Native.class, Guid.GUID.class)) {
                try { paths.add(Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString()); }
                catch (java.net.URISyntaxException failure) { throw new IOException("Invalid capture worker classpath", failure); }
            }
            var command = List.of(Path.of(System.getProperty("java.home"), "bin", "java.exe").toString(), "-Xmx96m", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1",
                    "-Dfile.encoding=UTF-8", "-Djna.tmpdir=" + nativeDirectory, "-Djava.io.tmpdir=" + nativeDirectory,
                    "-cp", String.join(File.pathSeparator, paths), WindowsCaptureWorkerMain.class.getName(), request.toString());
            CaptureProtocol.write(directory.resolve("capture-command.json"), command);
            return new WindowsPcmSource(settings, directory, command);
        } catch (IOException failure) {
            try { Files.writeString(directory.resolve("capture-failure.txt"), failure.toString()); } catch (IOException detail) { if (detail != failure) failure.addSuppressed(detail); }
            throw CaptureFailure.at(failure, directory);
        }
    }
    // Package seam for real-process protocol regressions; production start always uses the owned worker above.
    WindowsPcmSource(CaptureSettings settings, Path directory, List<String> command) throws IOException {
        long start = System.nanoTime();
        this.settings = settings; this.directory = directory;
        try { digest = MessageDigest.getInstance("SHA-256"); } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
        try { process = new ProcessBuilder(command).directory(directory.toFile()).start(); }
        catch (IOException failure) { io.shutdownNow(); retain(failure); throw CaptureFailure.at(failure, directory); }
        diagnostics = Thread.ofPlatform().daemon().name("capture-stderr").start(this::drainDiagnostics);
        try {
            var ready = await(io.submit(this::readReady), start, settings.startupTimeoutMillis());
            if (ready.version() != 1 || ready.device() == null || ready.device().endpoint() == null || ready.device().endpoint().source() != settings.source()
                    || (!settings.endpointId().isEmpty() && !settings.endpointId().equals(ready.device().endpoint().id()))
                    || !"PCM_S16LE / 16000 Hz / mono".equals(ready.device().requestedFormat()))
                throw new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Foreign or invalid capture readiness receipt");
            device = ready.device(); startupNanos = System.nanoTime() - start; began = System.nanoTime();
        } catch (IOException failure) { IOException detail = startupFailure(failure); retain(detail); abort(); attachDiagnostic(detail); throw CaptureFailure.at(detail, directory); }
    }
    @Override public Optional<PcmFrame> read() throws IOException {
        if (closed) throw closedFailure();
        if (evidence != null) return Optional.empty();
        if (!reading.compareAndSet(false, true)) throw new IllegalStateException("Only one capture consumer is allowed");
        try {
            byte[] bytes = await(io.submit(() -> process.getInputStream().readNBytes(settings.frameSamples() * 2)), began, settings.maximumWallMillis() + settings.stopTimeoutMillis());
            if (bytes.length == 0) { verifyCompletion(); return Optional.empty(); }
            if ((bytes.length & 1) != 0) throw new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Incomplete PCM sample from capture worker");
            var frame = new PcmFrame(samples, bytes); digest.update(bytes); samples = frame.endSample(); return Optional.of(frame);
        } catch (IOException failure) { terminalFailure.compareAndSet(null, failure); retain(failure); abort(); attachDiagnostic(failure); throw CaptureFailure.at(failure, directory); }
        catch (RuntimeException failure) { var detail = new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Invalid capture completion data", failure); terminalFailure.compareAndSet(null, detail); retain(detail); abort(); attachDiagnostic(detail); throw CaptureFailure.at(detail, directory); }
        finally { reading.set(false); }
    }
    @Override public void stop() throws IOException {
        if (closed) throw closedFailure();
        synchronized (process) {
            if (stopped != 0 || evidence != null) return;
            stopped = System.nanoTime();
            try { process.getOutputStream().write("STOP\n".getBytes(StandardCharsets.UTF_8)); process.getOutputStream().flush(); }
            catch (IOException failure) { var detail = startupFailure(failure); terminalFailure.compareAndSet(null, detail); retain(detail); abort(); attachDiagnostic(detail); throw CaptureFailure.at(detail, directory); }
        }
    }
    private void verifyCompletion() throws IOException {
        // EOF alone and a zero exit never authorize a successful capture.
        try {
            if (!process.waitFor(settings.stopTimeoutMillis(), TimeUnit.MILLISECONDS)) throw new CaptureFailure(CaptureFailure.Kind.TIMEOUT, "Capture worker did not terminate after EOF");
            diagnostics.join(settings.stopTimeoutMillis());
        } catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new CaptureFailure(CaptureFailure.Kind.INTERRUPTED, "Capture completion interrupted", failure); }
        var receipt = readReceipt();
        if (!"STOPPED".equals(receipt.status())) throw new CaptureFailure(receipt.failureKind() == null ? CaptureFailure.Kind.PROTOCOL : receipt.failureKind(), "Capture rejected / " + receipt.diagnostic());
        if (samples == 0) throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "Capture ended without PCM; an empty transport cannot certify an audio source");
        String sha256 = HexFormat.of().formatHex(digest.digest());
        if (closed || stopped == 0 || process.exitValue() != 0 || receipt.version() != 1 || !device.equals(receipt.device()) || receipt.statistics() == null
                || receipt.failureKind() != null || receipt.publishedSamples() != samples || receipt.statistics().capturedSamples() != samples
                || receipt.statistics().droppedSamples() != 0 || !sha256.equals(receipt.pcmSha256()))
            throw new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Capture count/hash/identity/explicit-stop completion mismatch");
        if (diagnosticFailure.get() != null) throw diagnosticFailure.get();
        evidence = new CaptureEvidence(directory, settings, device, receipt.statistics(), samples, sha256, startupNanos, receipt.captureNanos(), receipt.stopDrainNanos(), receipt.workerCpuNanos());
        CaptureProtocol.write(directory.resolve("capture-delivery.json"), evidence);
    }
    private <T> T await(Future<T> operation, long start, int budgetMillis) throws IOException {
        long deadline = start + TimeUnit.MILLISECONDS.toNanos(budgetMillis);
        while (true) {
            if (closed) { operation.cancel(true); throw closedFailure(); }
            if (diagnosticFailure.get() != null) { operation.cancel(true); throw diagnosticFailure.get(); }
            long remaining = deadline - System.nanoTime();
            if (stopped != 0) remaining = Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(settings.stopTimeoutMillis()) - (System.nanoTime() - stopped));
            if (remaining <= 0) { operation.cancel(true); throw new CaptureFailure(CaptureFailure.Kind.TIMEOUT, "Capture transport deadline expired; no replay"); }
            try { return operation.get(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(50)), TimeUnit.NANOSECONDS); }
            catch (TimeoutException next) { /* A quiet device does not signal EOF. */ }
            catch (InterruptedException failure) { operation.cancel(true); Thread.currentThread().interrupt(); throw new CaptureFailure(CaptureFailure.Kind.INTERRUPTED, "Capture read interrupted", failure); }
            catch (ExecutionException failure) { if (failure.getCause() instanceof IOException typed) throw typed; throw new CaptureFailure(CaptureFailure.Kind.IO, "Capture transport failed", failure.getCause()); }
        }
    }
    private void drainDiagnostics() {
        try (var input = process.getErrorStream(); var output = Files.newOutputStream(directory.resolve("capture.stderr.log"))) {
            byte[] bytes = new byte[4096]; int count = 0;
            for (int size; (size = input.read(bytes)) >= 0;) {
                int keep = Math.min(size, Math.max(0, 65536 - count)); output.write(bytes, 0, keep); output.flush(); count += size;
                if (count > 65536) { diagnosticFailure.set(new CaptureFailure(CaptureFailure.Kind.LIMIT, "Capture diagnostic budget exceeded")); process.destroyForcibly(); return; }
            }
        } catch (IOException failure) { if (!closed) diagnosticFailure.compareAndSet(null, failure); }
    }
    private void retain(IOException failure) {
        try { Files.writeString(directory.resolve("capture-failure.txt"), failure.toString()); } catch (IOException detail) { if (detail != failure) failure.addSuppressed(detail); }
    }
    private CaptureWorkerMessages.Ready readReady() throws IOException {
        var input = new PushbackInputStream(process.getInputStream(), 1); int first = input.read();
        if (first < 0) throw new EOFException("Capture ended before readiness"); input.unread(first);
        // The package-private controlled-process seam retains its strict legacy JSON adversary.
        return first == '{' ? CaptureProtocol.mapper().readValue(CaptureProtocol.line(input, 32768), CaptureWorkerMessages.Ready.class) : CaptureWire.readReady(input);
    }
    private CaptureWorkerMessages.Receipt readReceipt() throws IOException {
        Path wire = directory.resolve("capture-worker-receipt.wire"), json = directory.resolve("capture-worker-receipt.json");
        if (Files.exists(wire)) {
            var receipt = CaptureWire.readReceipt(wire); CaptureProtocol.write(json, receipt); return receipt;
        }
        if (!Files.isRegularFile(json) || Files.size(json) > 65536) throw new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Missing or oversized capture completion receipt");
        return CaptureProtocol.mapper().readValue(json.toFile(), CaptureWorkerMessages.Receipt.class);
    }
    private IOException startupFailure(IOException original) {
        try {
            if (Files.exists(directory.resolve("capture-worker-receipt.wire")) || Files.exists(directory.resolve("capture-worker-receipt.json"))) {
                var rejected = readReceipt();
                if (rejected.version() == 1 && "FAILED".equals(rejected.status()) && rejected.failureKind() != null)
                    return new CaptureFailure(rejected.failureKind(), "Capture startup rejected / " + rejected.diagnostic(), original);
            }
        } catch (IOException diagnostic) { if (diagnostic != original) original.addSuppressed(diagnostic); }
        if (original instanceof CaptureFailure typed && typed.kind() == CaptureFailure.Kind.TIMEOUT) {
            String phase = "not observed";
            try { phase = WorkerStartupTrace.describe(WorkerStartupTrace.Boundary.CAPTURE, directory.resolve("capture.stderr.log"), 65536); }
            catch (IOException detail) { if (detail != original) original.addSuppressed(detail); }
            return new CaptureFailure(CaptureFailure.Kind.TIMEOUT, "Capture startup deadline expired / last observed phase=" + phase + "; no replay", original);
        }
        return original;
    }
    private void attachDiagnostic(IOException primary) {
        var detail = diagnosticFailure.get(); if (detail != null && detail != primary) primary.addSuppressed(detail);
        if (!(primary instanceof CaptureFailure typed) || typed.kind() != CaptureFailure.Kind.TIMEOUT) return;
        if (!Files.exists(directory.resolve("capture-worker-receipt.wire")) && !Files.exists(directory.resolve("capture-worker-receipt.json"))) return;
        try {
            var receipt = readReceipt();
            var nativeDevice = receipt.device();
            if (receipt.version() != 1 || (device != null && !device.equals(nativeDevice)) || (nativeDevice != null && (nativeDevice.endpoint().source() != settings.source()
                    || (!settings.endpointId().isEmpty() && !settings.endpointId().equals(nativeDevice.endpoint().id())))))
                throw new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Foreign terminal diagnostic after capture timeout");
            if ("FAILED".equals(receipt.status()) && receipt.failureKind() != null)
                primary.addSuppressed(new CaptureFailure(receipt.failureKind(), "Terminal diagnostic after primary timeout / " + receipt.diagnostic()));
            else if ("STOPPED".equals(receipt.status()) && receipt.failureKind() == null)
                primary.addSuppressed(new IOException("Terminal diagnostic after primary timeout / status=STOPPED; completion remains unauthorized"));
            else throw new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Invalid terminal diagnostic after capture timeout");
        } catch (IOException diagnostic) { if (diagnostic != primary) primary.addSuppressed(diagnostic); }
    }
    private CaptureFailure closedFailure() {
        var failure = terminalFailure.get();
        return CaptureFailure.at(failure == null ? new CaptureFailure(CaptureFailure.Kind.CANCELLED, "Capture cancelled; no final transcript authorized") : failure, directory);
    }
    @Override public CaptureEvidence evidence() { if (evidence == null) throw new IllegalStateException("Capture has no verified explicit-stop delivery"); return evidence; }
    @Override public Path directory() { return directory; }
    public CaptureEvidence.Device device() { return device; }
    private void abort() {
        closed = true; boolean interrupted = Thread.interrupted();
        process.destroyForcibly();
        var terminated = process.onExit(); long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        try {
            while (!terminated.isDone()) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) { diagnosticFailure.compareAndSet(null, new IOException("Capture worker termination unconfirmed")); break; }
                try { terminated.get(remaining, TimeUnit.NANOSECONDS); }
                catch (InterruptedException failure) { interrupted = true; }
                catch (TimeoutException | ExecutionException failure) { diagnosticFailure.compareAndSet(null, new IOException("Capture termination cleanup failed", failure)); break; }
            }
            try { diagnostics.join(1000); } catch (InterruptedException failure) { interrupted = true; }
            if (diagnostics.isAlive()) diagnosticFailure.compareAndSet(null, new IOException("Capture diagnostics drain termination unconfirmed"));
        } finally { io.shutdownNow(); if (interrupted) Thread.currentThread().interrupt(); }
    }
    @Override public void close() throws IOException {
        if (closed) return;
        if (evidence == null) {
            try { synchronized (process) { process.getOutputStream().write("CANCEL\n".getBytes(StandardCharsets.UTF_8)); process.getOutputStream().flush(); } }
            catch (IOException ignored) { /* Preserve the failure receipt; an already ended worker cannot be cancelled again. */ }
            try { process.waitFor(settings.stopTimeoutMillis(), TimeUnit.MILLISECONDS); }
            catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
        }
        abort();
        if (diagnosticFailure.get() != null) throw diagnosticFailure.get();
    }
}
