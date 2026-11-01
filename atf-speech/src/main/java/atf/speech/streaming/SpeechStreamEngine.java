package atf.speech.streaming;

import java.io.IOException;

/** Loaded engine owner. Sessions are serial and independent; closing never finishes audio implicitly. */
public interface SpeechStreamEngine extends AutoCloseable {
    SpeechStreamSession open() throws IOException;
    @Override void close() throws IOException;
}
