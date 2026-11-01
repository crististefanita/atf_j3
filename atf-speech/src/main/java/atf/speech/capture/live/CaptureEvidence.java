package atf.speech.capture.live;

import java.nio.file.Path;
import java.util.Objects;

/** Delivery proof for an explicitly stopped capture. It is not an acoustic quality or latency verdict. */
public record CaptureEvidence(Path directory, CaptureSettings request, Device device, Statistics statistics, long deliveredSamples, String pcmSha256,
                              long startupNanos, long captureNanos, long stopDrainNanos, long workerCpuNanos) {
    public record Device(CaptureEndpoint endpoint, String mixFormat, String requestedFormat, String conversion, int nativeBufferFrames, String timelinePolicy, String nativeScheduling) {
        public Device {
            Objects.requireNonNull(endpoint); Objects.requireNonNull(mixFormat); Objects.requireNonNull(requestedFormat); Objects.requireNonNull(conversion);
            Objects.requireNonNull(timelinePolicy); Objects.requireNonNull(nativeScheduling);
            if (nativeBufferFrames < 1 || nativeBufferFrames > 160000) throw new IllegalArgumentException("Invalid native buffer size");
        }
    }
    public record Statistics(long packets, long capturedSamples, long silentSamples, boolean initialBoundaryMarker,
                             long firstDevicePosition, long lastDevicePosition, long firstQpc100ns, long lastQpc100ns,
                             int peakQueueSamples, long droppedSamples, long repeatedDevicePositions, long qpcRegressions, long maximumIngressGapNanos) {
        public Statistics {
            if (packets < 0 || capturedSamples < 0 || silentSamples < 0 || silentSamples > capturedSamples || peakQueueSamples < 0 || droppedSamples < 0 || repeatedDevicePositions < 0 || qpcRegressions < 0 || maximumIngressGapNanos < 0
                    || (packets == 0 && (capturedSamples != 0 || firstDevicePosition != -1 || lastDevicePosition != -1 || firstQpc100ns != -1 || lastQpc100ns != -1 || initialBoundaryMarker))
                    || (packets > 0 && (capturedSamples < 1 || firstDevicePosition < 0 || lastDevicePosition < firstDevicePosition || firstQpc100ns < 0 || lastQpc100ns < 0))) throw new IllegalArgumentException("Invalid native capture statistics");
        }
    }
    public CaptureEvidence {
        Objects.requireNonNull(directory); Objects.requireNonNull(request); Objects.requireNonNull(device); Objects.requireNonNull(statistics); Objects.requireNonNull(pcmSha256);
        if (!directory.isAbsolute() || deliveredSamples < 1 || deliveredSamples != statistics.capturedSamples() || statistics.droppedSamples() != 0
                || request.source() != device.endpoint().source() || (!request.endpointId().isEmpty() && !request.endpointId().equals(device.endpoint().id()))
                || statistics.peakQueueSamples() > request.queueSamples() || !pcmSha256.matches("[0-9a-f]{64}") || startupNanos < 0 || captureNanos < 0 || stopDrainNanos < 0 || workerCpuNanos < 0)
            throw new IllegalArgumentException("Invalid or lossy capture evidence");
    }
}
