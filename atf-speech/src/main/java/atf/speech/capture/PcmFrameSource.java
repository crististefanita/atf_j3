package atf.speech.capture;

import java.io.IOException;
import java.util.Optional;

/** Pull boundary for deterministic replay or a later explicitly started device owner. */
public interface PcmFrameSource extends AutoCloseable {
    Optional<PcmFrame> read() throws IOException;
    @Override void close() throws IOException;
}
