package atf.speech.streaming;

import java.time.Duration;
import java.util.Objects;

/** Original PCM sample count and monotonic emission time; never a confidence score. */
public record StreamUpdate(String sessionId, long revision, Kind kind, long processedSamples, String text, Duration emittedAfterStart) {
    public enum Kind { PARTIAL, FINAL }
    public StreamUpdate {
        Objects.requireNonNull(sessionId); Objects.requireNonNull(kind); Objects.requireNonNull(text); Objects.requireNonNull(emittedAfterStart);
        if (sessionId.isBlank() || revision < 1 || processedSamples < 0 || emittedAfterStart.isNegative()) throw new IllegalArgumentException("Invalid stream update");
    }
}
