package atf.speech.capture.live;

import atf.speech.streaming.StreamingTranscript;
import java.time.Duration;
import java.util.Objects;

/** Separate capture and ASR identities must agree on every input sample and byte. */
public record LiveSpeechResult(StreamingTranscript stream, CaptureEvidence capture, Duration stoppedSourceToFinal) {
    public LiveSpeechResult {
        Objects.requireNonNull(stream); Objects.requireNonNull(capture); Objects.requireNonNull(stoppedSourceToFinal);
        if (stoppedSourceToFinal.isNegative() || stream.evidence().inputSamples() != capture.deliveredSamples()
                || !stream.evidence().pcmSha256().equals(capture.pcmSha256())) throw new IllegalArgumentException("Device delivery and ASR do not correlate");
    }
}
