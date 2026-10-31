package atf.speech;

import java.util.Objects;

/** Pinned native VAD policy; segment offsets remain on the original audio timeline. */
public record VoiceActivityEvidence(String modelName, String modelSha256, double threshold,
                                    int minimumSpeechMilliseconds, int minimumSilenceMilliseconds,
                                    int speechPaddingMilliseconds) {
    public VoiceActivityEvidence {
        Objects.requireNonNull(modelName);
        Objects.requireNonNull(modelSha256);
        if (!modelSha256.matches("[a-fA-F0-9]{64}")) throw new IllegalArgumentException("Invalid VAD hash");
        if (!Double.isFinite(threshold) || threshold <= 0 || threshold >= 1
                || minimumSpeechMilliseconds < 1 || minimumSpeechMilliseconds > 10000
                || minimumSilenceMilliseconds < 1 || minimumSilenceMilliseconds > 10000
                || speechPaddingMilliseconds < 0 || speechPaddingMilliseconds > 1000) {
            throw new IllegalArgumentException("Invalid VAD limits");
        }
    }
}
