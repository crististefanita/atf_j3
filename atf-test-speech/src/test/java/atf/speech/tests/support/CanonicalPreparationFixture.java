package atf.speech.tests.support;

import atf.speech.media.LocalMediaPreparation;
import atf.speech.media.PreparedAudio;
import atf.speech.whisper.WhisperSettings;
import atf.speech.whisper.WhisperVadSettings;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

/** Canonical PCM fixture: media preparation is real; ASR/VAD/runtime files are deliberately absent. */
public final class CanonicalPreparationFixture {
    private CanonicalPreparationFixture() { }
    public static PreparedAudio prepare(Path directory) throws Exception {
        Path source = directory.resolve("canonical.wav");
        try (var resource = CanonicalPreparationFixture.class.getResourceAsStream("/audio/synthetic-en.wav")) {
            Files.copy(java.util.Objects.requireNonNull(resource), source);
        }
        var settings = new WhisperSettings(2, "transcribe", "en", "1.9.5", directory.resolve("missing-runtime"), "whisper-cli.exe",
                Map.of("whisper-cli.exe", "a".repeat(64)), directory.resolve("missing-asr.bin"), "base.en", "b".repeat(64),
                new WhisperVadSettings(directory.resolve("missing-vad.bin"), "silero-v6.2.0", "c".repeat(64), 0.5, 250, 100, 30),
                directory.resolve("work"), 10, 2, 1000000, 20, 65536);
        return new LocalMediaPreparation(settings, Optional.empty()).prepare(source);
    }
}
