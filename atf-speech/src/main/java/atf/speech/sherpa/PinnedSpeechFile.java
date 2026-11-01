package atf.speech.sherpa;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Objects;

/** External artifact identity; verifying it cannot download or execute anything. */
public record PinnedSpeechFile(Path path, String sha256) {
    public PinnedSpeechFile {
        if (!Objects.requireNonNull(path).isAbsolute() || !Objects.requireNonNull(sha256).matches("[a-fA-F0-9]{64}"))
            throw new IllegalArgumentException("Expected absolute pinned artifact");
        path = path.normalize(); sha256 = sha256.toLowerCase(java.util.Locale.ROOT);
    }
    public void verify() throws IOException {
        if (!Files.isRegularFile(path) || !PcmWaveFile.sha256(path).equals(sha256))
            throw new SpeechFailure(SpeechFailure.Kind.PROVENANCE, "Pinned artifact mismatch: " + path.getFileName());
    }
}
