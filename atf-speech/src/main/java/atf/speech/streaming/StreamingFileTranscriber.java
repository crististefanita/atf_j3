package atf.speech.streaming;

import atf.speech.*;
import atf.speech.audio.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.locks.LockSupport;

/** File/replay composition over the real streaming port. The loaded engine remains owned by the caller. */
public final class StreamingFileTranscriber implements SpeechTranscriber {
    public enum Replay { ACCELERATED, PACED }
    private final SpeechStreamEngine engine;
    private final Path workDirectory;
    private final int frameSamples;
    private final long maximumSamples;

    public StreamingFileTranscriber(SpeechStreamEngine engine, Path workDirectory, int frameSamples, long maximumSamples) {
        this.engine = Objects.requireNonNull(engine); this.workDirectory = Objects.requireNonNull(workDirectory).toAbsolutePath().normalize();
        if (frameSamples < 1 || frameSamples > 16000 || maximumSamples < frameSamples || maximumSamples > 16_000L * 3600)
            throw new IllegalArgumentException("Invalid streaming file budgets");
        this.frameSamples = frameSamples; this.maximumSamples = maximumSamples;
    }
    @Override public Transcript transcribe(AudioFile input) throws IOException { return transcribe(input, Replay.ACCELERATED).transcript(); }
    public StreamingTranscript transcribe(AudioFile input, Replay replay) throws IOException {
        return replay(input, replay).result();
    }
    public StreamingReplayResult replay(AudioFile input, Replay replay) throws IOException {
        Objects.requireNonNull(replay);
        long maximumBytes = maximumSamples * 2 + 65536;
        Duration maximumDuration = Duration.ofNanos(maximumSamples * 1_000_000_000L / 16000);
        var original = PcmWaveFile.inspect(input.path(), maximumBytes, maximumDuration);
        Files.createDirectories(workDirectory); Path directory = Files.createTempDirectory(workDirectory, "stream-file-");
        Path snapshot = directory.resolve("input.wav");
        try (var source = Files.newInputStream(input.path()); var output = Files.newOutputStream(snapshot)) {
            byte[] block = new byte[65536]; long copied = 0;
            for (int count; (count = source.read(block)) >= 0;) {
                copied += count; if (copied > maximumBytes) throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Audio grew beyond snapshot budget");
                output.write(block, 0, count);
            }
        }
        var captured = PcmWaveFile.inspect(snapshot, maximumBytes, maximumDuration);
        if (!captured.sha256().equals(original.sha256())) throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Audio changed while taking streaming snapshot");
        try (var frames = new CanonicalWaveFrames(captured, frameSamples); var session = engine.open()) {
            long start = System.nanoTime();
            StreamingReplayResult.FirstPartial firstPartial = null;
            for (var next = frames.read(); next.isPresent(); next = frames.read()) {
                var frame = next.orElseThrow();
                if (replay == Replay.PACED) waitUntil(start + frame.endSample() * 1_000_000_000L / 16000);
                var update = session.accept(frame);
                if (firstPartial == null && update.kind() == StreamUpdate.Kind.PARTIAL && !update.text().isBlank()) {
                    firstPartial = new StreamingReplayResult.FirstPartial(Duration.ofNanos(System.nanoTime() - start), frame.endSample());
                }
            }
            var result = session.finish();
            return new StreamingReplayResult(result, replay, captured, Duration.ofNanos(System.nanoTime() - start), Optional.ofNullable(firstPartial));
        }
    }
    private static void waitUntil(long due) throws SpeechFailure {
        for (long remaining; (remaining = due - System.nanoTime()) > 0;) {
            if (Thread.currentThread().isInterrupted()) throw new SpeechFailure(SpeechFailure.Kind.INTERRUPTED, "Paced replay interrupted before finish");
            LockSupport.parkNanos(remaining);
        }
    }
}
