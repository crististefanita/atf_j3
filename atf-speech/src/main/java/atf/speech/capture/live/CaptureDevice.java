package atf.speech.capture.live;

import java.io.IOException;
import java.util.Optional;

/** Worker-internal native boundary. It does not expose JNA or a test/runtime selector to callers. */
interface CaptureDevice extends AutoCloseable {
    record Packet(long devicePosition, long qpc100ns, int flags, byte[] pcm) { }
    CaptureEvidence.Device metadata();
    void start() throws IOException;
    void stop() throws IOException;
    void awaitPacket() throws IOException;
    default long lastEventWaitNanos() { return -1; }
    default long lastClockServiceNanos() { return -1; }
    Optional<Packet> packet() throws IOException;
    @Override void close() throws IOException;
    @FunctionalInterface interface Factory { CaptureDevice open(CaptureSettings settings) throws IOException; }
}
