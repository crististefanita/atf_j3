package atf.speech.media.streaming;

/** Test-only process fixture. Never performs media decoding or recognition. */
public final class FakePcmDecoder {
    public static void main(String[] args) throws Exception {
        String mode = args[0]; System.err.println("diagnostic-before-PCM"); System.err.flush();
        if (mode.equals("stall")) { Thread.sleep(60000); return; }
        if (mode.equals("stderr-overflow")) { System.err.print("x".repeat(4096)); System.err.flush(); return; }
        if (mode.equals("empty")) return;
        byte[] bytes = mode.equals("odd") ? new byte[3] : mode.equals("error-after-pcm") ? new byte[4] : new byte[]{0,1,2,3,4,5,6,7,8,9};
        System.out.write(bytes); System.out.flush();
        if (mode.equals("error-after-pcm")) System.exit(7);
    }
}
