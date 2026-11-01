package atf.speech.capture.live;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Owned child boundary: native capture cannot pin the caller's JVM or hide an uncertain final prefix. */
public final class WindowsCaptureWorkerMain {
    private WindowsCaptureWorkerMain() { }
    public static void main(String[] args) {
        var binary = new BufferedOutputStream(new FileOutputStream(FileDescriptor.out), 32768); System.setOut(System.err);
        int exit = 2;
        try {
            if (args.length == 1 && args[0].equals("--list")) {
                binary.write(CaptureProtocol.mapper().writeValueAsBytes(WasapiDevice.enumerate())); binary.flush(); return;
            }
            if (args.length != 1) throw new IllegalArgumentException("Capture requires an explicit request path");
            exit = capture(Path.of(args[0]), binary, System.in, WasapiDevice::open);
        } catch (Exception failure) { failure.printStackTrace(System.err); }
        System.exit(exit);
    }
    static int capture(Path request, OutputStream binary, InputStream controls, CaptureDevice.Factory devices) throws Exception {
        var settings = CaptureProtocol.mapper().readValue(request.toFile(), CaptureSettings.class);
        Path receipt = request.resolveSibling("capture-worker-receipt.json");
        var command = new AtomicReference<String>("");
        Thread.ofPlatform().daemon().name("capture-control").start(() -> {
            try {
                while (true) {
                    String next = CaptureProtocol.line(controls, 32);
                    if (!next.equals("STOP") && !next.equals("CANCEL")) { command.set("INVALID"); return; }
                    command.set(next); if (next.equals("CANCEL")) return;
                }
            } catch (IOException ended) { command.compareAndSet("", "CANCEL"); }
        });
        var published = new AtomicLong(); var writerFailure = new AtomicReference<IOException>();
        CaptureEvidence.Device metadata = null; long began = 0, stopped = 0; IOException primary = null; Thread writer = null;
        try (var ingress = new CaptureIngress(settings)) {
            try {
                try (var device = devices.open(settings)) {
                    metadata = device.metadata();
                    writer = Thread.ofPlatform().daemon().name("capture-pcm-writer").unstarted(() -> {
                        try {
                            for (var frame = ingress.take(); frame.isPresent(); frame = ingress.take()) {
                                var value = frame.orElseThrow(); binary.write(value.pcm()); binary.flush(); published.addAndGet(value.sampleCount());
                            }
                        } catch (IOException failure) { writerFailure.set(failure); ingress.reject(failure); }
                    });
                    // Allocate and start transport before the native clock starts.
                    byte[] readiness = (CaptureProtocol.mapper().writeValueAsString(new CaptureProtocol.Ready(1, metadata)) + "\n").getBytes(StandardCharsets.UTF_8);
                    writer.start(); began = System.nanoTime(); device.start();
                    binary.write(readiness); binary.flush();
                    while (command.get().isEmpty()) {
                        if (writerFailure.get() != null) throw writerFailure.get();
                        if (System.nanoTime() - began >= TimeUnit.MILLISECONDS.toNanos(settings.maximumWallMillis())) throw new CaptureFailure(CaptureFailure.Kind.LIMIT, "Capture wall budget reached; explicit STOP required before limit");
                        device.awaitPacket(); drain(device, ingress);
                    }
                    if (System.nanoTime() - began >= TimeUnit.MILLISECONDS.toNanos(settings.maximumWallMillis())) throw new CaptureFailure(CaptureFailure.Kind.LIMIT, "Capture STOP arrived after the wall budget");
                    if (!command.get().equals("STOP")) throw new CaptureFailure(command.get().equals("INVALID") ? CaptureFailure.Kind.PROTOCOL : CaptureFailure.Kind.CANCELLED, "Capture ended by " + command.get());
                    stopped = System.nanoTime(); device.stop(); drain(device, ingress);
                }
                // Native cleanup must succeed before authorizing EOF on the transport.
                if (ingress.statistics().capturedSamples() == 0) throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "Device stopped without any PCM packet; no complete audio source");
                ingress.finish(); writer.join(settings.stopTimeoutMillis());
                if (writer.isAlive()) throw new CaptureFailure(CaptureFailure.Kind.TIMEOUT, "Capture pipe did not drain within the stop budget");
                if (writerFailure.get() != null) throw writerFailure.get();
            } catch (IOException failure) { primary = failure; ingress.reject(failure); }
            catch (RuntimeException failure) { primary = new CaptureFailure(CaptureFailure.Kind.IO, "Native capture failed", failure); ingress.reject(primary); }
            long now = System.nanoTime();
            var cpu = java.lang.management.ManagementFactory.getOperatingSystemMXBean();
            long cpuNanos = cpu instanceof com.sun.management.OperatingSystemMXBean os ? Math.max(0, os.getProcessCpuTime()) : 0;
            var kind = primary instanceof CaptureFailure typed ? typed.kind() : CaptureFailure.Kind.IO;
            CaptureProtocol.write(receipt, new CaptureProtocol.Receipt(1, primary == null ? "STOPPED" : "FAILED", primary == null ? null : kind,
                    primary == null ? "" : primary.toString(), metadata, ingress.statistics(), published.get(), ingress.sha256(),
                    began == 0 ? 0 : now - began, stopped == 0 ? 0 : now - stopped, cpuNanos));
            if (primary != null) { primary.printStackTrace(System.err); return 2; }
            return 0;
        }
    }
    private static void drain(CaptureDevice device, CaptureIngress ingress) throws IOException {
        for (var packet = device.packet(); packet.isPresent(); packet = device.packet()) ingress.accept(packet.orElseThrow());
    }
}
