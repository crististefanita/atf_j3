package atf.speech.acceptance.reporting;

import atf.speech.capture.live.CaptureEvidence;
import atf.speech.json.SpeechJsonWriter;
import atf.reporting.model.ReportObservation;
import java.io.IOException;
import java.util.*;

/** Capture delivery facts do not manufacture recognition quality, confidence or source-to-text latency. */
final class CaptureObservationProjection {
    private CaptureObservationProjection() { }
    static void append(CaptureEvidence capture, Map<String, String> fields, List<ReportObservation.Body> bodies) throws IOException {
        var device = capture.device(); var statistics = capture.statistics();
        fields.put("Device source", device.endpoint().source().name()); fields.put("Selected endpoint", device.endpoint().name());
        fields.put("Endpoint ID", device.endpoint().id()); fields.put("Native mix format", device.mixFormat());
        fields.put("Capture output format", device.requestedFormat()); fields.put("Capture conversion", device.conversion());
        fields.put("Capture timeline policy", device.timelinePolicy()); fields.put("Native scheduling", device.nativeScheduling());
        var request = capture.request();
        fields.put("Capture frame / queue samples", request.frameSamples() + " / " + request.queueSamples());
        fields.put("Capture native buffer / wall / startup / stop ms", request.nativeBufferMillis() + " / " + request.maximumWallMillis() + " / " + request.startupTimeoutMillis() + " / " + request.stopTimeoutMillis());
        fields.put("Native buffer frames", Integer.toString(device.nativeBufferFrames()));
        fields.put("Capture completion", "Explicit STOP / child exit + receipt + count + SHA-256 verified / no replay");
        fields.put("Capture samples / SHA-256", capture.deliveredSamples() + " / " + capture.pcmSha256());
        fields.put("Native packets / silent samples", statistics.packets() + " / " + statistics.silentSamples());
        fields.put("Initial native boundary marker", Boolean.toString(statistics.initialBoundaryMarker()));
        fields.put("Native repeated positions / QPC regressions", statistics.repeatedDevicePositions() + " / " + statistics.qpcRegressions());
        fields.put("Maximum Java ingress packet gap ns", Long.toString(statistics.maximumIngressGapNanos()));
        fields.put("Native QPC timing validity", statistics.qpcRegressions() == 0 ? "No observed regression / no acoustic latency claim" : "UNRELIABLE / raw values retained / no repaired or inferred timestamps");
        fields.put("Queue peak / rejected samples", statistics.peakQueueSamples() + " / " + statistics.droppedSamples());
        fields.put("Capture startup / wall / stop drain ns", capture.startupNanos() + " / " + capture.captureNanos() + " / " + capture.stopDrainNanos());
        fields.put("Capture worker CPU ns / includes startup", Long.toString(capture.workerCpuNanos()));
        fields.put("Device clock scope", "Native packet position + QPC / conversion timeline retained separately from canonical PCM; no acoustic latency claim");
        bodies.add(new ReportObservation.Body("Capture delivery / complete", SpeechJsonWriter.write(capture), ReportObservation.Format.JSON));
        appendTrace(capture.directory(), fields, bodies);
    }
    static void appendTrace(java.nio.file.Path directory, Map<String, String> fields, List<ReportObservation.Body> bodies) throws IOException {
        var path = directory.resolve("capture-packet-trace.tsv");
        if (!java.nio.file.Files.isRegularFile(path)) return;
        byte[] bytes;
        try (var input = java.nio.file.Files.newInputStream(path)) { bytes = input.readNBytes(16385); }
        if (bytes.length > 16384) throw new IOException("Capture packet timing diagnostic exceeds 16384 bytes");
        fields.put("Capture timing scope", "Worker-local observation / bounded packet tail; no host or acoustic clock claim");
        bodies.add(new ReportObservation.Body("Capture packet timing / bounded diagnostic", new String(bytes, java.nio.charset.StandardCharsets.UTF_8), ReportObservation.Format.TEXT));
    }
}
