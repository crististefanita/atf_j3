package atf.speech.audio;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class PcmWaveFileTest {
    @TempDir Path temporary;
    private Path wav(byte[] bytes) throws Exception { return Files.write(temporary.resolve("audio.wav"), bytes); }
    private static byte[] valid() {
        var buffer = ByteBuffer.allocate(364).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put("RIFF".getBytes()).putInt(356).put("WAVEfmt ".getBytes()).putInt(16).putShort((short)1).putShort((short)1)
                .putInt(16000).putInt(32000).putShort((short)2).putShort((short)16).put("data".getBytes()).putInt(320).put(new byte[320]);
        return buffer.array();
    }
    @Test void actualPcmDurationAndHashAreMeasured() throws Exception {
        Path file = wav(valid());
        var actual = PcmWaveFile.inspect(file, 1000, Duration.ofSeconds(1));
        assertEquals(160, actual.frames());
        assertEquals(Duration.ofMillis(10), actual.duration());
        assertEquals(PcmWaveFile.sha256(file), actual.sha256());
        assertEquals(364, actual.bytes());
    }
    @Test void truncatedDataIsNeverAccepted() throws Exception {
        Path file = wav(java.util.Arrays.copyOf(valid(), 360));
        assertEquals(SpeechFailure.Kind.AUDIO, assertThrows(SpeechFailure.class, () -> PcmWaveFile.inspect(file, 1000, Duration.ofSeconds(1))).kind());
    }
    @Test void declaredChunkLengthCannotEscapeFile() throws Exception {
        byte[] bytes = valid();
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).putInt(40, Integer.MAX_VALUE);
        Path file = wav(bytes);
        assertThrows(SpeechFailure.class, () -> PcmWaveFile.inspect(file, 1000, Duration.ofSeconds(1)));
    }
    @Test void unsupportedSampleRateIsRejectedWithoutRelabeling() throws Exception {
        byte[] bytes = valid();
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).putInt(24, 8000);
        Path file = wav(bytes);
        assertThrows(SpeechFailure.class, () -> PcmWaveFile.inspect(file, 1000, Duration.ofSeconds(1)));
    }
    @Test void stereoIsRejectedUntilExplicitDownmixExists() throws Exception {
        byte[] bytes = valid(); bytes[22] = 2;
        Path file = wav(bytes);
        assertThrows(SpeechFailure.class, () -> PcmWaveFile.inspect(file, 1000, Duration.ofSeconds(1)));
    }
    @Test void durationBudgetIsEnforced() throws Exception {
        Path file = wav(valid());
        assertThrows(SpeechFailure.class, () -> PcmWaveFile.inspect(file, 1000, Duration.ofMillis(9)));
    }
    @Test void byteBudgetIsEnforcedBeforeReadingPayload() throws Exception {
        Path file = wav(valid());
        assertThrows(SpeechFailure.class, () -> PcmWaveFile.inspect(file, 363, Duration.ofSeconds(1)));
    }
    @Test void missingFileIsTyped() {
        assertEquals(SpeechFailure.Kind.AUDIO, assertThrows(SpeechFailure.class,
                () -> PcmWaveFile.inspect(temporary.resolve("missing.wav"), 1000, Duration.ofSeconds(1))).kind());
    }
}

