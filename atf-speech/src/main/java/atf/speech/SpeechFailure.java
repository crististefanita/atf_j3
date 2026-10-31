package atf.speech;

import java.io.IOException;

/** Stable failure category; diagnostics never replace the primary cause. */
public final class SpeechFailure extends IOException {
    public enum Kind { CONFIGURATION, AUDIO, PROVENANCE, PROCESS_START, PROCESS_EXIT, TIMEOUT, INTERRUPTED, OUTPUT_LIMIT, INVALID_OUTPUT, IO }
    private final Kind kind;
    private final java.nio.file.Path artifacts;
    public SpeechFailure(Kind kind, String message) { this(kind, message, null, null); }
    public SpeechFailure(Kind kind, String message, Throwable cause) { this(kind, message, cause, null); }
    public SpeechFailure(Kind kind, String message, Throwable cause, java.nio.file.Path artifacts) {
        super(message, cause); this.kind = java.util.Objects.requireNonNull(kind); this.artifacts = artifacts;
    }
    public Kind kind() { return kind; }
    public java.util.Optional<java.nio.file.Path> artifactDirectory() { return java.util.Optional.ofNullable(artifacts); }
}

