package atf.speech.streaming;

import atf.speech.audio.PcmWaveFile;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/** File-adapter clock: starts after OPEN, ends after finish returns, including its terminal receipt. */
public record StreamingReplayResult(StreamingTranscript result, StreamingFileTranscriber.Replay replay,
                                    PcmWaveFile.Metadata inputSnapshot, Duration replayWall) {
    public StreamingReplayResult {
        Objects.requireNonNull(result); Objects.requireNonNull(replay); Objects.requireNonNull(inputSnapshot); Objects.requireNonNull(replayWall);
        if (result.evidence().inputSamples() != inputSnapshot.frames() || replayWall.isNegative()
                || replay == StreamingFileTranscriber.Replay.PACED && replayWall.compareTo(inputSnapshot.duration()) < 0)
            throw new IllegalArgumentException("Replay clock or source count does not match the completed session");
    }
    /** Accelerated replay has no live EOF-tail measurement. */
    public Optional<Duration> eofTail() {
        return replay == StreamingFileTranscriber.Replay.PACED ? Optional.of(replayWall.minus(inputSnapshot.duration())) : Optional.empty();
    }
}
