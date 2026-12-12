package atf.speech.tests.holdout.reference;

import atf.speech.tests.holdout.HoldoutPreparation;
import atf.speech.audio.PcmWaveFile;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;

/** Independent test-fixture reader compares canonical WAV payload with the actual native PCM receipt. */
public final class PcmPayloadAudit {
    private PcmPayloadAudit() { }
    public static String sha256(Path wave) throws Exception {
        PcmWaveFile.inspect(wave, 64_000_000, Duration.ofHours(1));
        var digest = MessageDigest.getInstance("SHA-256");
        for (short sample : HoldoutPreparation.pcm(wave)) { digest.update((byte)sample); digest.update((byte)(sample >>> 8)); }
        return HexFormat.of().formatHex(digest.digest());
    }
}
