package atf.speech.media.streaming;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;

/** Completed decoder facts, not an ASR quality verdict or an original-media PTS mapping. */
public record MediaStreamEvidence(Path directory, Path original, Path snapshot, String sourceSha256, long sourceBytes,
                                  String format, String ffmpegVersion, String ffmpegSha256, boolean paced,
                                  long decodedSamples, String pcmSha256, Duration decoderWall) {
    public MediaStreamEvidence {
        Objects.requireNonNull(directory); Objects.requireNonNull(original); Objects.requireNonNull(snapshot);
        Objects.requireNonNull(sourceSha256); Objects.requireNonNull(format); Objects.requireNonNull(ffmpegVersion);
        Objects.requireNonNull(ffmpegSha256); Objects.requireNonNull(pcmSha256); Objects.requireNonNull(decoderWall);
        if (sourceBytes < 1 || decodedSamples < 1 || decoderWall.isNegative()) throw new IllegalArgumentException("Invalid decoder evidence");
    }
}
