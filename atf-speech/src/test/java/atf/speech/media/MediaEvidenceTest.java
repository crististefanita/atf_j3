package atf.speech.media;

import atf.speech.audio.PcmWaveFile;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class MediaEvidenceTest {
    @TempDir Path directory;

    private PreparationEvidence canonical(long bytes, Duration conversion) {
        return new PreparationEvidence(PreparationEvidence.Mode.CANONICAL_WAV, PreparationEvidence.Format.WAV,
                bytes, new PcmWaveFile.Metadata(directory.resolve("canonical.wav"), 64, 10, "a".repeat(64)),
                null, 0, directory.resolve("artifacts"), conversion, Duration.ofSeconds(1));
    }

    @Test void aCanonicalDecisionCannotClaimChangedPathsHashesBytesOrConversion() {
        var evidence = canonical(64, Duration.ZERO);
        assertDoesNotThrow(() -> new PreparedAudio(directory.resolve("canonical.wav"), "a".repeat(64),
                directory.resolve("canonical.wav"), "a".repeat(64), Map.of(), evidence));
        assertThrows(IllegalArgumentException.class, () -> new PreparedAudio(directory.resolve("other.wav"), "a".repeat(64),
                directory.resolve("canonical.wav"), "a".repeat(64), Map.of(), evidence));
        assertThrows(IllegalArgumentException.class, () -> new PreparedAudio(directory.resolve("canonical.wav"), "b".repeat(64),
                directory.resolve("canonical.wav"), "a".repeat(64), Map.of(), evidence));
        assertThrows(IllegalArgumentException.class, () -> new PreparedAudio(directory.resolve("canonical.wav"), "a".repeat(64),
                directory.resolve("canonical.wav"), "a".repeat(64), Map.of(), canonical(65, Duration.ZERO)));
        assertThrows(IllegalArgumentException.class, () -> canonical(64, Duration.ofMillis(1)));
    }
}
