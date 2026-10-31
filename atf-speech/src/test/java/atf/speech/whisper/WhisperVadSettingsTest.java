package atf.speech.whisper;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class WhisperVadSettingsTest {
    @TempDir Path temporary;
    @Test void thresholdsMustBeFiniteInteriorProbabilities() {
        for(double value:new double[]{0,1,-0.1,Double.NaN,Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,()->new WhisperVadSettings(temporary.resolve("vad.bin"),"silero-v6.2.0","a".repeat(64),value,250,100,30));
        }
    }
    @Test void pathsFamilyAndPaddingAreExplicit() {
        assertThrows(IllegalArgumentException.class,()->new WhisperVadSettings(Path.of("relative.bin"),"silero-v6.2.0","a".repeat(64),0.5,250,100,30));
        assertThrows(IllegalArgumentException.class,()->new WhisperVadSettings(temporary.resolve("vad.bin"),"foreign","a".repeat(64),0.5,250,100,30));
        assertThrows(IllegalArgumentException.class,()->new WhisperVadSettings(temporary.resolve("vad.bin"),"silero-v6.2.0","a".repeat(64),0.5,250,100,-1));
        assertEquals(0.5,new WhisperVadSettings(temporary.resolve("vad.bin"),"silero-v6.2.0","a".repeat(64),0.5,250,100,30).evidence().threshold());
    }
}
