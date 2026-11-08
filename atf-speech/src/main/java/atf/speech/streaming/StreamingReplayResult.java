package atf.speech.streaming;

import atf.speech.audio.PcmWaveFile;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/** File-adapter clock: starts after OPEN, ends after finish returns, including its terminal receipt. */
public record StreamingReplayResult(StreamingTranscript result, StreamingFileTranscriber.Replay replay,
                                    PcmWaveFile.Metadata inputSnapshot, Duration replayWall, Optional<FirstPartial> firstPartial) {
    public record FirstPartial(Duration afterReplayStart, long frameEndSample) {
        public FirstPartial {
            if (Objects.requireNonNull(afterReplayStart).isNegative() || frameEndSample < 1)
                throw new IllegalArgumentException("Invalid first partial observation");
        }
        public Duration mediaOffset() { return Duration.ofSeconds(frameEndSample / 16_000, frameEndSample % 16_000 * 62_500); }
    }
    public StreamingReplayResult(StreamingTranscript result, StreamingFileTranscriber.Replay replay,
                                 PcmWaveFile.Metadata inputSnapshot, Duration replayWall) {
        this(result, replay, inputSnapshot, replayWall, Optional.empty());
    }
    public StreamingReplayResult {
        Objects.requireNonNull(result); Objects.requireNonNull(replay); Objects.requireNonNull(inputSnapshot); Objects.requireNonNull(replayWall);
        Objects.requireNonNull(firstPartial);
        if (result.evidence().inputSamples() != inputSnapshot.frames() || replayWall.isNegative()
                || replay == StreamingFileTranscriber.Replay.PACED && replayWall.compareTo(inputSnapshot.duration()) < 0)
            throw new IllegalArgumentException("Replay clock or source count does not match the completed session");
        if (firstPartial.isPresent()) {
            var observed = firstPartial.orElseThrow();
            if (observed.frameEndSample() > inputSnapshot.frames() || observed.afterReplayStart().compareTo(replayWall) > 0
                    || replay == StreamingFileTranscriber.Replay.PACED && observed.afterReplayStart().compareTo(observed.mediaOffset()) < 0)
                throw new IllegalArgumentException("First partial is outside its replay timeline");
        }
    }
    /** Accelerated replay has no live EOF-tail measurement. */
    public Optional<Duration> eofTail() {
        return replay == StreamingFileTranscriber.Replay.PACED ? Optional.of(replayWall.minus(inputSnapshot.duration())) : Optional.empty();
    }
    /** Delay beyond the due time of the frame that yielded the first text. */
    public Optional<Duration> firstPartialAfterFrameDue() {
        return replay == StreamingFileTranscriber.Replay.PACED
                ? firstPartial.map(observed -> observed.afterReplayStart().minus(observed.mediaOffset())) : Optional.empty();
    }
}
