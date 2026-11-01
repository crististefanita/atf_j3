package atf.speech.streaming;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Complete-session evidence. Cancellation/failure receipts remain external and cannot construct this result. */
public record StreamEvidence(String engineId, String sessionId, String profileSha256, long inputSamples, String pcmSha256,
                             int prefixSamples, int flushSamples, int frameCount, Duration readyWall, Duration sessionWall,
                             Duration finalFlushWall, Duration formattingWall, Optional<Duration> firstPartial,
                             Map<String, String> artifactSha256, Path directory, String finalTextMode, String modelType) {
    public StreamEvidence(String engineId, String sessionId, String profileSha256, long inputSamples, String pcmSha256,
                          int prefixSamples, int flushSamples, int frameCount, Duration readyWall, Duration sessionWall,
                          Duration finalFlushWall, Duration formattingWall, Optional<Duration> firstPartial,
                          Map<String, String> artifactSha256, Path directory, String finalTextMode) {
        this(engineId, sessionId, profileSha256, inputSamples, pcmSha256, prefixSamples, flushSamples, frameCount, readyWall, sessionWall,
                finalFlushWall, formattingWall, firstPartial, artifactSha256, directory, finalTextMode, "UNSPECIFIED / legacy evidence");
    }
    public StreamEvidence(String engineId, String sessionId, String profileSha256, long inputSamples, String pcmSha256,
                          int prefixSamples, int flushSamples, int frameCount, Duration readyWall, Duration sessionWall,
                          Duration finalFlushWall, Duration formattingWall, Optional<Duration> firstPartial,
                          Map<String, String> artifactSha256, Path directory) {
        this(engineId, sessionId, profileSha256, inputSamples, pcmSha256, prefixSamples, flushSamples, frameCount, readyWall, sessionWall,
                finalFlushWall, formattingWall, firstPartial, artifactSha256, directory, "UNSPECIFIED / legacy evidence");
    }
    public StreamEvidence {
        Objects.requireNonNull(engineId); Objects.requireNonNull(sessionId); Objects.requireNonNull(profileSha256); Objects.requireNonNull(pcmSha256);
        Objects.requireNonNull(readyWall); Objects.requireNonNull(sessionWall); Objects.requireNonNull(finalFlushWall); Objects.requireNonNull(formattingWall);
        firstPartial = Objects.requireNonNull(firstPartial); artifactSha256 = Map.copyOf(artifactSha256); directory = Objects.requireNonNull(directory).toAbsolutePath().normalize();
        if (Objects.requireNonNull(finalTextMode).isBlank()) throw new IllegalArgumentException("Declare the final-text mode or an explicit unknown state");
        if (Objects.requireNonNull(modelType).isBlank()) throw new IllegalArgumentException("Declare the native model type or an explicit unknown state");
        if (inputSamples < 0 || prefixSamples < 0 || flushSamples < 0 || frameCount < 0) throw new IllegalArgumentException("Invalid stream evidence counts");
    }
}
