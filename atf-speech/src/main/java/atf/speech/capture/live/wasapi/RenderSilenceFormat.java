package atf.speech.capture.live.wasapi;

import atf.speech.capture.live.CaptureFailure;
/** Zero bytes are silent only for signed PCM/IEEE float. Never render unsigned PCM8 as zero-valued audio. */
final class RenderSilenceFormat {
    private RenderSilenceFormat() { }
    static void validate(int tag, int bits, int channels, int blockAlign, String subFormat) throws CaptureFailure {
        if (tag == 0xfffe) {
            if ("{00000001-0000-0010-8000-00AA00389B71}".equalsIgnoreCase(subFormat)) tag = 1;
            else if ("{00000003-0000-0010-8000-00AA00389B71}".equalsIgnoreCase(subFormat)) tag = 3;
        }
        boolean signed = tag == 1 && (bits == 16 || bits == 24 || bits == 32);
        boolean floating = tag == 3 && (bits == 32 || bits == 64);
        if ((!signed && !floating) || channels < 1 || channels > 32 || blockAlign != channels * (bits / 8))
            throw new CaptureFailure(CaptureFailure.Kind.FORMAT, "Native render mix has no verified all-zero silence representation");
    }
}
