package atf.speech.capture.live.wasapi;

import atf.speech.capture.live.CaptureFailure;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class RenderSilenceFormatTest {
    @Test void signedAndFloatingNativeMixesCanRenderRealZeros() {
        assertDoesNotThrow(() -> RenderSilenceFormat.validate(1, 16, 1, 2, ""));
        assertDoesNotThrow(() -> RenderSilenceFormat.validate(3, 32, 2, 8, ""));
        assertDoesNotThrow(() -> RenderSilenceFormat.validate(0xfffe, 32, 2, 8, "{00000003-0000-0010-8000-00AA00389B71}"));
    }
    @Test void unsignedCompressedAndMisalignedFormatsCannotProduceAudibleNonSilence() {
        assertEquals(CaptureFailure.Kind.FORMAT, assertThrows(CaptureFailure.class, () -> RenderSilenceFormat.validate(1, 8, 1, 1, "")).kind());
        assertThrows(CaptureFailure.class, () -> RenderSilenceFormat.validate(0xfffe, 32, 2, 8, "unknown"));
        assertThrows(CaptureFailure.class, () -> RenderSilenceFormat.validate(3, 32, 2, 4, ""));
    }
}
