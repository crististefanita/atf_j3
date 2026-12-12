package atf.speech.capture.live;

import java.io.IOException;

/** A source failure never authorizes finishing an ASR prefix. Native HRESULT remains in the cause chain. */
public final class CaptureFailure extends IOException {
    public enum Kind { PLATFORM, DEVICE, PERMISSION, FORMAT, DISCONTINUITY, OVERFLOW, LIMIT, CANCELLED, PROTOCOL, TIMEOUT, INTERRUPTED, IO }
    private final Kind kind;
    private final java.nio.file.Path artifacts;
    public CaptureFailure(Kind kind, String message) { this(kind, message, null, null); }
    public CaptureFailure(Kind kind, String message, Throwable cause) { this(kind, message, cause, null); }
    private CaptureFailure(Kind kind, String message, Throwable cause, java.nio.file.Path artifacts) { super(message, cause); this.kind = java.util.Objects.requireNonNull(kind); this.artifacts = artifacts; }
    public Kind kind() { return kind; }
    public java.util.Optional<java.nio.file.Path> artifactDirectory() { return java.util.Optional.ofNullable(artifacts); }
    public static CaptureFailure at(java.io.IOException failure, java.nio.file.Path directory) {
        if (failure instanceof CaptureFailure typed && directory.equals(typed.artifacts)) return typed;
        return new CaptureFailure(failure instanceof CaptureFailure typed ? typed.kind() : Kind.IO, failure.getMessage() + " / artifacts: " + directory, failure, directory);
    }
}
