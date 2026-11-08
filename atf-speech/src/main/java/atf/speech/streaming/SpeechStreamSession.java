package atf.speech.streaming;

import atf.speech.capture.PcmFrame;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/** Partial text is a replaceable snapshot. Only explicit finish can produce a complete transcript. */
public interface SpeechStreamSession extends AutoCloseable {
    /** Identity available after OPEN. The receipt itself is written at termination. */
    record DiagnosticReference(String sessionId, Path terminalReceipt) {
        public DiagnosticReference {
            Objects.requireNonNull(sessionId);
            Objects.requireNonNull(terminalReceipt);
            if (sessionId.isBlank() || !terminalReceipt.isAbsolute())
                throw new IllegalArgumentException("Invalid stream diagnostic reference");
            terminalReceipt = terminalReceipt.normalize();
        }
    }
    default Optional<DiagnosticReference> diagnosticReference() { return Optional.empty(); }
    StreamUpdate accept(PcmFrame frame) throws IOException;
    StreamingTranscript finish() throws IOException;
    void cancel() throws IOException;
    @Override default void close() throws IOException { cancel(); }
}
