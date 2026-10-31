package atf.speech.whisper;

import atf.speech.VoiceActivityEvidence;
import java.nio.file.Path;
import java.util.Objects;

/** Explicit opt-in model file; the adapter never downloads or disables VAD implicitly. */
public record WhisperVadSettings(Path model, String modelName, String modelSha256, double threshold,
                                 int minimumSpeechMilliseconds, int minimumSilenceMilliseconds,
                                 int speechPaddingMilliseconds) {
    public WhisperVadSettings {
        if (!Objects.requireNonNull(model).isAbsolute()) throw new IllegalArgumentException("VAD path must be absolute");
        model = model.normalize();
        if (!"silero-v6.2.0".equals(modelName)) throw new IllegalArgumentException("Pin the supported Silero VAD model family");
        new VoiceActivityEvidence(modelName, modelSha256, threshold, minimumSpeechMilliseconds,
                minimumSilenceMilliseconds, speechPaddingMilliseconds);
    }
    public VoiceActivityEvidence evidence() {
        return new VoiceActivityEvidence(modelName, modelSha256, threshold, minimumSpeechMilliseconds,
                minimumSilenceMilliseconds, speechPaddingMilliseconds);
    }
}
