package atf.speech.capture.live.wasapi;

import atf.speech.capture.live.CaptureFailure;
import atf.testkit.AtfUnitTest;
import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class WasapiPacketReaderTest {
    private final WasapiPacketReader reader = new WasapiPacketReader(false);

    @Test
    void snapshotSurvivesReleaseAndNextNativeLease() throws Exception {
        var reader = new WasapiPacketReader(true);
        byte[] first = {-128, 127, -1, 0, 55, -55};
        byte[] second = {99, 15};
        var releases = new ArrayList<Integer>();
        try (var nativeBuffer = new Memory(first.length)) {
            nativeBuffer.write(0, first, 0, first.length);
            byte[] packet = reader.read(nativeBuffer, 3, 0, frames -> {
                releases.add(frames);
                nativeBuffer.clear();
            });
            nativeBuffer.write(0, second, 0, second.length);
            assertArrayEquals(second, reader.read(nativeBuffer, 1, 0, releases::add));
            assertArrayEquals(first, packet);
        }
        assertEquals(List.of(3, 1), releases);
    }

    @Test
    void silentLeaseNeverDereferencesTheNativePointer() throws Exception {
        var releases = new ArrayList<Integer>();
        assertArrayEquals(new byte[6], reader.read(null, 3, 2, releases::add));
        assertEquals(List.of(3), releases);
    }

    @Test
    void invalidSizeAndMissingPointerReleaseZeroFrames() {
        var releases = new ArrayList<Integer>();
        var invalidSize = assertThrows(CaptureFailure.class, () -> reader.read(null, 160001, 2, releases::add));
        var missingPointer = assertThrows(CaptureFailure.class, () -> reader.read(null, 1, 0, releases::add));
        assertEquals(CaptureFailure.Kind.FORMAT, invalidSize.kind());
        assertEquals(CaptureFailure.Kind.PROTOCOL, missingPointer.kind());
        assertEquals(List.of(0, 0), releases);
    }

    @Test
    void copyFailureRemainsPrimaryAndReleaseFailureIsSuppressed() {
        var releases = new ArrayList<Integer>();
        var copy = new IllegalStateException("fixture copy failure");
        var release = new IOException("fixture release failure");
        var nativeBuffer = new Pointer(1) {
            @Override public void read(long offset, byte[] output, int index, int count) { throw copy; }
        };
        var failure = assertThrows(IllegalStateException.class, () -> reader.read(nativeBuffer, 1, 0, frames -> {
            releases.add(frames);
            throw release;
        }));
        assertSame(copy, failure);
        assertArrayEquals(new Throwable[]{release}, failure.getSuppressed());
        assertEquals(List.of(0), releases);
    }

    @Test
    void failedReleaseNeverPublishesTheSnapshot() {
        var release = new IOException("fixture release failure");
        var releases = new ArrayList<Integer>();
        assertSame(release, assertThrows(IOException.class, () -> reader.read(null, 3, 2, frames -> {
            releases.add(frames);
            throw release;
        })));
        assertEquals(List.of(3), releases);
    }

    @Test
    void changingProcessBufferRejectsBothCopiesAndReleasesZeroFrames() {
        var verifiedReader = new WasapiPacketReader(true);
        var releases = new ArrayList<Integer>();
        var nativeBuffer = new Pointer(1) {
            private int reads;
            @Override public void read(long offset, byte[] output, int index, int count) {
                output[index + 3] = (byte) ++reads;
            }
        };
        var failure = assertThrows(CaptureFailure.class, () -> verifiedReader.read(nativeBuffer, 3, 0, releases::add));
        assertEquals(CaptureFailure.Kind.DISCONTINUITY, failure.kind());
        assertTrue(failure.getMessage().contains("firstByte=3 / packetBytes=6"));
        assertEquals(List.of(0), releases);
    }
}
