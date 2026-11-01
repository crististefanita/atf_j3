package atf.speech.capture.live;

import atf.speech.capture.PcmFrameSource;
import java.io.IOException;
import java.nio.file.Path;

/** Empty read is permitted only after a verified explicit stop. Cancel/failure must throw. */
public interface DevicePcmSource extends PcmFrameSource {
    void stop() throws IOException;
    CaptureEvidence evidence();
    Path directory();
}
