package atf.speech.whisper;

import java.nio.file.Path;
import java.util.Map;

final class WhisperTestSettings {
    static WhisperSettings create(Path directory) {
        return new WhisperSettings(1, "transcribe", "en", "1.9.5", directory.resolve("runtime"), "whisper-cli.exe",
                Map.of("whisper-cli.exe", "a".repeat(64)), directory.resolve("model.bin"), "base.en", "b".repeat(64),
                directory.resolve("work"), 10, 2, 1_000_000, 20, 65536);
    }
}

