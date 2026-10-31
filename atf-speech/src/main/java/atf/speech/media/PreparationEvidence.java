package atf.speech.media;

import atf.speech.audio.PcmWaveFile;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;

/** Facts about media preparation, independent of recognition and test verdicts. */
public record PreparationEvidence(Mode mode, Format sourceFormat, long sourceBytes,
                                  PcmWaveFile.Metadata canonicalAudio, Tool tool, int audioTrack,
                                  Path artifactDirectory, Duration conversionWall, Duration preparationBeforeReceiptWall) {
    public enum Mode { CANONICAL_WAV, FFMPEG_NORMALIZATION }
    public enum Format { WAV, MP3, MP4 }
    public record Tool(String name, String version, String sha256) {
        public Tool {
            Objects.requireNonNull(name);
            Objects.requireNonNull(version);
            if (!Objects.requireNonNull(sha256).matches("[a-fA-F0-9]{64}")) throw new IllegalArgumentException("Expected tool SHA-256");
        }
    }

    public PreparationEvidence {
        Objects.requireNonNull(mode);
        Objects.requireNonNull(sourceFormat);
        Objects.requireNonNull(canonicalAudio);
        if (sourceBytes < 1 || audioTrack != 0 || !artifactDirectory.isAbsolute()) throw new IllegalArgumentException("Invalid media evidence");
        if ((mode == Mode.FFMPEG_NORMALIZATION) != (tool != null)) throw new IllegalArgumentException("Tool identity must match preparation mode");
        if (mode == Mode.CANONICAL_WAV && sourceFormat != Format.WAV) throw new IllegalArgumentException("Only WAV can be canonical without conversion");
        if (conversionWall.isNegative() || preparationBeforeReceiptWall.compareTo(conversionWall) < 0) throw new IllegalArgumentException("Invalid preparation intervals");
        if (mode == Mode.CANONICAL_WAV && !conversionWall.isZero()) throw new IllegalArgumentException("Passthrough has no conversion interval");
        artifactDirectory = artifactDirectory.normalize();
    }

    public Path receipt() { return artifactDirectory.resolve("conversion.json"); }
}
