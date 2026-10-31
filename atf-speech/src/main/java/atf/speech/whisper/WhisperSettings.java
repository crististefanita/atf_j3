package atf.speech.whisper;

import atf.speech.SpeechFailure;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.core.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

/** Explicit local configuration. Loading never downloads or starts a runtime. */
public record WhisperSettings(int schemaVersion, String task, String language, String engineVersion,
                              Path runtimeDirectory, String executable, Map<String, String> runtimeSha256,
                              Path model, String modelName, String modelSha256, WhisperVadSettings vad, Path workDirectory,
                              int timeoutSeconds, int threads, long maxAudioBytes, int maxAudioSeconds, int maxOutputBytes) {
    public WhisperSettings {
        if (schemaVersion != 2 || !"transcribe".equals(task) || !"en".equals(language)) throw new IllegalArgumentException("Only schema 2 / transcribe / en with pinned VAD is supported");
        if (!Objects.requireNonNull(engineVersion).matches("[0-9]+\\.[0-9]+\\.[0-9]+")) throw new IllegalArgumentException("Pin an engine version");
        runtimeDirectory = absolute(runtimeDirectory);
        model = absolute(model);
        workDirectory = absolute(workDirectory);
        Objects.requireNonNull(vad, "vad");
        if (workDirectory.startsWith(vad.model())) throw new IllegalArgumentException("Work output must be separate from VAD model");
        if (workDirectory.startsWith(runtimeDirectory) || workDirectory.startsWith(model)) throw new IllegalArgumentException("Work output must be separate from runtime and model");
        if (!Objects.requireNonNull(executable).matches("[A-Za-z0-9._-]+")) throw new IllegalArgumentException("Executable must be a runtime basename");
        if (!Objects.requireNonNull(modelName).matches("(tiny|base|small|medium)\\.en")) throw new IllegalArgumentException("Pin a supported English model family");
        runtimeSha256 = Map.copyOf(Objects.requireNonNull(runtimeSha256));
        if (!runtimeSha256.containsKey(executable) || runtimeSha256.isEmpty()) throw new IllegalArgumentException("Pin the executable and runtime files");
        runtimeSha256.forEach((name, hash) -> {
            if (!name.matches("[A-Za-z0-9._-]+")) throw new IllegalArgumentException("Runtime entries must be basenames");
            requireHash(hash);
        });
        requireHash(modelSha256);
        if (timeoutSeconds < 1 || timeoutSeconds > 3600 || threads < 1 || threads > 64
                || maxAudioBytes < 44 || maxAudioBytes > 64_000_000 || maxAudioSeconds < 1 || maxAudioSeconds > 1800
                || maxOutputBytes < 128 || maxOutputBytes > 8_000_000) throw new IllegalArgumentException("Invalid speech resource limits");
    }
    public static WhisperSettings load(Path yaml) throws IOException {
        if (!Files.isRegularFile(yaml) || Files.size(yaml) > 65536) throw new SpeechFailure(SpeechFailure.Kind.CONFIGURATION, "Missing or oversized speech configuration");
        try {
            return new ObjectMapper(new YAMLFactory().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION))
                    .readValue(yaml.toFile(), WhisperSettings.class);
        } catch (IOException | IllegalArgumentException failure) {
            throw new SpeechFailure(SpeechFailure.Kind.CONFIGURATION, "Invalid speech configuration", failure);
        }
    }
    private static Path absolute(Path path) {
        if (!Objects.requireNonNull(path).isAbsolute()) throw new IllegalArgumentException("Runtime paths must be absolute");
        return path.normalize();
    }
    private static void requireHash(String hash) {
        if (!Objects.requireNonNull(hash).matches("[a-fA-F0-9]{64}")) throw new IllegalArgumentException("Expected SHA-256");
    }
}

