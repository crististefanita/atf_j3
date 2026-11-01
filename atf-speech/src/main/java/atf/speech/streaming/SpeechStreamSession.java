package atf.speech.streaming;

import atf.speech.capture.PcmFrame;
import java.io.IOException;

/** Partial text is a replaceable snapshot. Only explicit finish can produce a complete transcript. */
public interface SpeechStreamSession extends AutoCloseable {
    StreamUpdate accept(PcmFrame frame) throws IOException;
    StreamingTranscript finish() throws IOException;
    void cancel() throws IOException;
    @Override default void close() throws IOException { cancel(); }
}
