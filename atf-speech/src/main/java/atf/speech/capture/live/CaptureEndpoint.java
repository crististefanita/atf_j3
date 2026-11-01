package atf.speech.capture.live;

import java.util.Objects;

/** Actual selected endpoint, not an alias for every Windows output or every microphone. */
public record CaptureEndpoint(String id, String name, CaptureSettings.Source source) {
    public CaptureEndpoint { if (Objects.requireNonNull(id).isBlank() || Objects.requireNonNull(name).isBlank()) throw new IllegalArgumentException("Missing endpoint identity"); Objects.requireNonNull(source); }
}
