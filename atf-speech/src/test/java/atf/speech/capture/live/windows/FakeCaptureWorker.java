package atf.speech.capture.live.windows;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Independent wire fixture: JDK only, no production serializer, WASAPI, recording or ASR. */
public final class FakeCaptureWorker {
    private static final String DEVICE = """
            {"endpoint":{"id":"fixture","name":"Fake capture / no device","source":"MICROPHONE"},
            "mixFormat":"fixture","requestedFormat":"PCM_S16LE / 16000 Hz / mono","conversion":"none / fixture",
            "nativeBufferFrames":160,"timelinePolicy":"fixture clock","nativeScheduling":"fixture scheduling"}
            """.replace("\n", "").strip();
    public static void main(String[] args) throws Exception {
        String mode = args[0]; Path directory = Path.of(args[1]);
        if (mode.equals("startup-stall")) { Thread.sleep(10000); return; }
        if (mode.equals("startup-denied")) {
            Files.writeString(directory.resolve("capture-worker-receipt.json"), """
                    {"version":1,"status":"FAILED","failureKind":"PERMISSION","diagnostic":"fixture HRESULT=0x80070005",
                    "device":null,"statistics":null,"publishedSamples":0,"pcmSha256":"","captureNanos":0,"stopDrainNanos":0,"workerCpuNanos":0}
                    """); return;
        }
        String device = mode.equals("foreign-source") ? DEVICE.replace("MICROPHONE", "SYSTEM_LOOPBACK") : DEVICE;
        byte[] readiness = ("{\"version\":1,\"device\":" + device + "}\n").getBytes(StandardCharsets.UTF_8);
        if (mode.equals("invalid-utf8")) for (int index = 0; index < readiness.length - 3; index++) {
            if (readiness[index] == 'F' && readiness[index + 1] == 'a') { readiness[index] = (byte)0xff; break; }
        }
        byte[] bytes = new byte[mode.equals("empty") ? 0 : mode.equals("odd") ? 323 : 322]; for (int index = 0; index < bytes.length; index++) bytes[index] = (byte)index;
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        boolean empty = mode.equals("empty"), failed = mode.equals("failed") || mode.equals("async-failed");
        String statistics = """
                {"packets":%d,"capturedSamples":%d,"silentSamples":0,"initialBoundaryMarker":false,
                "firstDevicePosition":%d,"lastDevicePosition":%d,"firstQpc100ns":%d,"lastQpc100ns":%d,
                "peakQueueSamples":%d,"droppedSamples":%d,"repeatedDevicePositions":0,"qpcRegressions":0,"maximumIngressGapNanos":0}
                """.formatted(empty ? 0 : 1, empty ? 0 : 161, empty ? -1 : 0, empty ? -1 : 0,
                empty ? -1 : 1, empty ? -1 : 1, empty ? 0 : 161, mode.equals("loss") ? 1 : 0);
        String receipt = """
                {"version":1,"status":"%s","failureKind":%s,"diagnostic":"fixture gap retained",
                "device":%s,"statistics":%s,"publishedSamples":%d,"pcmSha256":"%s",
                "captureNanos":1000000,"stopDrainNanos":10000,"workerCpuNanos":1000}
                """.formatted(failed ? "FAILED" : "STOPPED", failed ? "\"DISCONTINUITY\"" : "null", device,
                statistics, empty ? 0 : mode.equals("wrong-count") ? 162 : 161, mode.equals("wrong-hash") ? "0".repeat(64) : hash);
        // All deterministic reply preparation belongs to readiness; STOP measures transport/drain, not first-use formatting.
        System.out.write(readiness); System.out.flush();
        if (mode.equals("invalid-utf8") || mode.equals("foreign-source")) return;
        System.err.println("fixture-diagnostic-before-PCM");
        if (mode.equals("stall") || mode.equals("cancel")) { control(); if (mode.equals("stall")) Thread.sleep(10000); return; }
        System.out.write(bytes); System.out.flush();
        if (!mode.equals("unsolicited") && !mode.equals("async-failed")) control();
        if (mode.equals("zero-no-receipt")) return;
        Path pending = directory.resolve("capture-worker-receipt.json.part"); Files.writeString(pending, receipt);
        Files.move(pending, directory.resolve("capture-worker-receipt.json"), StandardCopyOption.ATOMIC_MOVE);
        if (failed) System.exit(2);
    }
    private static void control() throws IOException {
        for (int count = 0, value; (value = System.in.read()) >= 0 && value != '\n'; count++)
            if (count >= 32) throw new IOException("Fixture control exceeded its bound");
    }
}
