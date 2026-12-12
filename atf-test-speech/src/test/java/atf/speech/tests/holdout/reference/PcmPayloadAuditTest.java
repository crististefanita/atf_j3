package atf.speech.tests.holdout.reference;

import atf.speech.tests.holdout.HoldoutPreparation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PcmPayloadAuditTest {
    @TempDir Path root;
    @Test void signedSamplesAreHashedAsOriginalLittleEndianBytes() throws Exception {
        var file = root.resolve("independent-payload.wav");
        HoldoutPreparation.write(file, new short[]{0, 1, 256, Short.MIN_VALUE, Short.MAX_VALUE, -1});
        byte[] expected = {0, 0, 1, 0, 0, 1, 0, -128, -1, 127, -1, -1};
        assertEquals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(expected)), PcmPayloadAudit.sha256(file));
    }
}
