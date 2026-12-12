package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureEvidence;
import atf.speech.capture.live.CaptureFailure;
/** Renderer/codec-neutral facts. Nested messages do not initialize a JSON mapper in the native worker. */
final class CaptureWorkerMessages {
    private CaptureWorkerMessages() { }
    record Ready(int version, CaptureEvidence.Device device) { }
    record Receipt(int version, String status, CaptureFailure.Kind failureKind, String diagnostic, CaptureEvidence.Device device,
                   CaptureEvidence.Statistics statistics, long publishedSamples, String pcmSha256, long captureNanos, long stopDrainNanos, long workerCpuNanos) { }
}
