package atf.speech.capture.live.wasapi;

import atf.speech.capture.live.CaptureFailure;
import com.sun.jna.Pointer;
import java.io.IOException;
import java.util.Arrays;

/** Copies PCM while the native buffer is valid and builds the owned snapshot after release. */
final class WasapiPacketReader {
    private static final int MAX_FRAMES = 16000 * 10;
    private static final int SILENT = 2;
    private final byte[] scratch = new byte[MAX_FRAMES * Short.BYTES];
    private final byte[] verification;

    WasapiPacketReader(boolean verifyNativeStability) {
        verification = verifyNativeStability ? new byte[scratch.length] : null;
    }

    @FunctionalInterface
    interface Release {
        void frames(int count) throws IOException;
    }

    byte[] read(Pointer data, int frames, int flags, Release release) throws IOException {
        boolean silent = (flags & SILENT) != 0;
        int length = 0;
        boolean copied = false;
        Throwable primary = null;
        try {
            if (frames < 1 || frames > MAX_FRAMES)
                throw new CaptureFailure(CaptureFailure.Kind.FORMAT, "Invalid WASAPI packet size: " + frames);
            length = frames * Short.BYTES;
            if (!silent) {
                if (data == null) throw new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Missing WASAPI PCM pointer");
                data.read(0, scratch, 0, length);
                verifyStable(data, length);
            }
            copied = true;
        } catch (IOException | RuntimeException | Error failure) {
            primary = failure;
            throw failure;
        } finally {
            try {
                release.frames(copied ? frames : 0);
            } catch (IOException | RuntimeException | Error failure) {
                if (primary == null) throw failure;
                if (primary != failure) primary.addSuppressed(failure);
            }
        }
        return silent ? new byte[length] : Arrays.copyOf(scratch, length);
    }

    private void verifyStable(Pointer data, int length) throws CaptureFailure {
        if (verification == null) return;
        data.read(0, verification, 0, length);
        int offset = Arrays.mismatch(scratch, 0, length, verification, 0, length);
        if (offset >= 0)
            throw new CaptureFailure(CaptureFailure.Kind.DISCONTINUITY,
                    "WASAPI packet changed before release / firstByte=" + offset + " / packetBytes=" + length);
    }
}
