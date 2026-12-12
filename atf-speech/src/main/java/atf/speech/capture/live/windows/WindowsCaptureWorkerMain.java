package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureEvidence;
import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.wasapi.CaptureDevice;
import atf.speech.capture.live.wasapi.WasapiDevice;
import atf.speech.process.WorkerStartupTrace;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Owned child boundary: native capture cannot pin the caller's JVM or hide an uncertain final prefix. */
public final class WindowsCaptureWorkerMain {
    private WindowsCaptureWorkerMain() { }
    public static void main(String[] args) {
        var progress = new WorkerStartupTrace(WorkerStartupTrace.Boundary.CAPTURE, System.err);
        progress.accept("PROCESS_ENTRY");
        var binary = new BufferedOutputStream(new FileOutputStream(FileDescriptor.out), 32768); System.setOut(System.err);
        int exit = 2;
        try {
            if (args.length == 1 && args[0].equals("--list")) {
                binary.write(CaptureWire.endpointListing(WasapiDevice.enumerate())); binary.flush(); return;
            }
            if (args.length != 1) throw new IllegalArgumentException("Capture requires an explicit request path");
            exit = capture(Path.of(args[0]), binary, System.in, WasapiDevice::open, progress);
        } catch (Exception failure) { failure.printStackTrace(System.err); }
        System.exit(exit);
    }
    static int capture(Path request, OutputStream binary, InputStream controls, CaptureDevice.Factory devices) throws Exception {
        return capture(request, binary, controls, devices, phase -> { });
    }
    static int capture(Path request, OutputStream binary, InputStream controls, CaptureDevice.Factory devices, java.util.function.Consumer<String> progress) throws Exception {
        progress.accept("READING_REQUEST");
        var settings = CaptureWire.readRequest(request);
        Path receipt = request.resolveSibling("capture-worker-receipt.wire");
        var command = new AtomicReference<String>("");
        Thread.ofPlatform().daemon().name("capture-control").start(() -> {
            try {
                while (true) {
                    String next = CaptureWire.line(controls, 32);
                    if (!next.equals("STOP") && !next.equals("CANCEL")) { command.set("INVALID"); return; }
                    command.set(next); if (next.equals("CANCEL")) return;
                }
            } catch (IOException ended) { command.compareAndSet("", "CANCEL"); }
        });
        CaptureEvidence.Device metadata = null; long began = 0, stopped = 0; IOException primary = null; CapturePipe pipe = null;
        var trace = new CapturePacketTrace();
        progress.accept("PREPARING_INGRESS");
        try (var ingress = new CaptureIngress(settings)) {
            try {
                progress.accept("OPENING_DEVICE");
                try (var device = devices.open(settings)) {
                    metadata = device.metadata();
                    progress.accept("PREPARING_READY");
                    byte[] readiness = CaptureWire.ready(new CaptureWorkerMessages.Ready(1, metadata));
                    pipe = new CapturePipe(binary, readiness, ingress, progress);
                    progress.accept("STARTING_DEVICE");
                    began = System.nanoTime(); trace.starting(); device.start(); trace.started(); pipe.sourceStarted();
                    while (command.get().isEmpty()) {
                        pipe.check();
                        if (System.nanoTime() - began >= TimeUnit.MILLISECONDS.toNanos(settings.maximumWallMillis())) throw new CaptureFailure(CaptureFailure.Kind.LIMIT, "Capture wall budget reached; explicit STOP required before limit");
                        long wait = trace.tick();
                        try { device.awaitPacket(); } finally { trace.waited(wait, device.lastEventWaitNanos(), device.lastClockServiceNanos()); }
                        drain(device, ingress, trace);
                    }
                    if (System.nanoTime() - began >= TimeUnit.MILLISECONDS.toNanos(settings.maximumWallMillis())) throw new CaptureFailure(CaptureFailure.Kind.LIMIT, "Capture STOP arrived after the wall budget");
                    if (!command.get().equals("STOP")) throw new CaptureFailure(command.get().equals("INVALID") ? CaptureFailure.Kind.PROTOCOL : CaptureFailure.Kind.CANCELLED, "Capture ended by " + command.get());
                    stopped = System.nanoTime(); device.stop(); drain(device, ingress, trace);
                }
                // Native cleanup must succeed before authorizing EOF on the transport.
                if (ingress.statistics().capturedSamples() == 0) throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "Device stopped without any PCM packet; no complete audio source");
                ingress.finish(); pipe.await(settings.stopTimeoutMillis());
            } catch (IOException failure) { primary = failure; if (pipe != null) pipe.reject(failure); else ingress.reject(failure); }
            catch (RuntimeException failure) { primary = new CaptureFailure(CaptureFailure.Kind.IO, "Native capture failed", failure); if (pipe != null) pipe.reject(primary); else ingress.reject(primary); }
            try { trace.write(request.resolveSibling("capture-packet-trace.tsv")); }
            catch (IOException diagnostic) { if (primary == null) primary = diagnostic; else primary.addSuppressed(diagnostic); }
            long now = System.nanoTime();
            long cpuNanos = ProcessHandle.current().info().totalCpuDuration().map(java.time.Duration::toNanos).orElse(0L);
            var kind = primary instanceof CaptureFailure typed ? typed.kind() : CaptureFailure.Kind.IO;
            CaptureWire.writeReceipt(receipt, new CaptureWorkerMessages.Receipt(1, primary == null ? "STOPPED" : "FAILED", primary == null ? null : kind,
                    primary == null ? "" : primary.toString(), metadata, ingress.statistics(), pipe == null ? 0 : pipe.publishedSamples(), ingress.sha256(),
                    began == 0 ? 0 : now - began, stopped == 0 ? 0 : now - stopped, cpuNanos));
            if (primary != null) { primary.printStackTrace(System.err); return 2; }
            return 0;
        }
    }
    private static void drain(CaptureDevice device, CaptureIngress ingress, CapturePacketTrace trace) throws IOException {
        while (true) {
            long began = trace.tick(); java.util.Optional<CaptureDevice.Packet> packet;
            try { packet = device.packet(); } finally { trace.read(began); }
            if (packet.isEmpty()) return;
            trace.packet(packet.orElseThrow(), began);
            boolean accepted = false;
            try { ingress.accept(packet.orElseThrow()); accepted = true; }
            finally { trace.processed(accepted); }
        }
    }
}
