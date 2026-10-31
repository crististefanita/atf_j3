package atf.speech;

import atf.speech.audio.PcmWaveFile;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Measured wall intervals and immutable identities, not a confidence or pure decoder timer. */
public record TranscriptionEvidence(PcmWaveFile.Metadata audio, String modelSha256, Map<String, String> runtimeSha256,
                                    VoiceActivityEvidence voiceActivity, List<Segment> segments, Path artifactDirectory, int threads,
                                    Duration validation, Duration versionProbe, Duration process, Duration parsing, Duration total) {
    public TranscriptionEvidence {
        Objects.requireNonNull(audio);
        Objects.requireNonNull(modelSha256);
        Objects.requireNonNull(voiceActivity);
        runtimeSha256 = Map.copyOf(runtimeSha256);
        segments = List.copyOf(segments);
        Objects.requireNonNull(artifactDirectory);
        for (Duration value : List.of(validation, versionProbe, process, parsing, total)) {
            if (value.isNegative()) throw new IllegalArgumentException("Negative execution interval");
        }
    }
    public record Segment(long fromMilliseconds, long toMilliseconds, String text) {
        public Segment {
            if (fromMilliseconds < 0 || toMilliseconds < fromMilliseconds) throw new IllegalArgumentException("Invalid segment interval");
            Objects.requireNonNull(text);
        }
    }
}

