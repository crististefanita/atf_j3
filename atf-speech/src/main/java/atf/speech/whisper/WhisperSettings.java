package atf.speech.whisper;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

/** Explicit local configuration. Loading never downloads or starts a runtime. */
public record WhisperSettings(int schemaVersion, String task, String language, String engineVersion,
                              Path runtimeDirectory, String executable, Map<String, String> runtimeSha256,
                              Path model, String modelName, String modelSha256, WhisperVadSettings vad, Path workDirectory,
                              int timeoutSeconds, int threads, long maxAudioBytes, int maxAudioSeconds, int maxOutputBytes) {
    private static final int MAX_TIMEOUT_SECONDS = 14_400;
    private static final long MAX_AUDIO_BYTES = 512_000_000L;
    private static final int MAX_AUDIO_SECONDS = 7_200;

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
        if (timeoutSeconds < 1 || timeoutSeconds > MAX_TIMEOUT_SECONDS || threads < 1 || threads > 64
                || maxAudioBytes < 44 || maxAudioBytes > MAX_AUDIO_BYTES || maxAudioSeconds < 1 || maxAudioSeconds > MAX_AUDIO_SECONDS
                || maxOutputBytes < 128 || maxOutputBytes > 8_000_000) throw new IllegalArgumentException("Invalid speech resource limits");
    }
    public WhisperSettings withWorkDirectory(Path directory) {
        return new WhisperSettings(schemaVersion, task, language, engineVersion, runtimeDirectory, executable,
                runtimeSha256, model, modelName, modelSha256, vad, directory, timeoutSeconds, threads,
                maxAudioBytes, maxAudioSeconds, maxOutputBytes);
    }
    public static WhisperSettings load(Path yaml) throws IOException {
        return atf.speech.configuration.StrictProfileReader.read(yaml, WhisperSettings.class, "speech");
    }
    private static Path absolute(Path path) {
        if (!Objects.requireNonNull(path).isAbsolute()) throw new IllegalArgumentException("Runtime paths must be absolute");
        return path.normalize();
    }
    private static void requireHash(String hash) {
        if (!Objects.requireNonNull(hash).matches("[a-fA-F0-9]{64}")) throw new IllegalArgumentException("Expected SHA-256");
    }
}

