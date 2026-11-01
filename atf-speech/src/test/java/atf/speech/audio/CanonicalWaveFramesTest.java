package atf.speech.audio;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class CanonicalWaveFramesTest {
    @TempDir Path temporary;
    private PcmWaveFile.Metadata wave() throws Exception {
        var bytes = ByteBuffer.allocate(54).order(ByteOrder.LITTLE_ENDIAN);
        bytes.put("RIFF".getBytes()).putInt(46).put("WAVEfmt ".getBytes()).putInt(16).putShort((short)1).putShort((short)1)
                .putInt(16000).putInt(32000).putShort((short)2).putShort((short)16).put("data".getBytes()).putInt(10);
        for (short sample : new short[]{Short.MIN_VALUE, -1, 0, 1, Short.MAX_VALUE}) bytes.putShort(sample);
        Path file = Files.write(temporary.resolve("fixture.wav"), bytes.array());
        return PcmWaveFile.inspect(file, 1024, Duration.ofSeconds(1));
    }
    @Test void completePcmAndLastPartialFrameRemainByteExact() throws Exception {
        var metadata = wave(); var data = new ByteArrayOutputStream();
        var reader = new CanonicalWaveFrames(metadata, 2);
        try (reader) {
            var first = reader.read().orElseThrow(); var second = reader.read().orElseThrow(); var last = reader.read().orElseThrow();
            assertEquals(0, first.firstSample()); assertEquals(2, second.firstSample()); assertEquals(4, last.firstSample());
            assertEquals(1, last.sampleCount()); assertEquals(5, last.endSample());
            data.write(first.pcm()); data.write(second.pcm()); data.write(last.pcm());
            assertTrue(reader.read().isEmpty()); assertTrue(reader.read().isEmpty());
        }
        reader.close(); assertThrows(IllegalStateException.class, reader::read);
        assertArrayEquals(java.util.Arrays.copyOfRange(Files.readAllBytes(metadata.path()), 44, 54), data.toByteArray());
    }
    @Test void truncatedOwnedSnapshotCannotInventMissingAudio() throws Exception {
        var metadata = wave();
        try (var file = new RandomAccessFile(metadata.path().toFile(), "rw")) { file.setLength(52); }
        try (var reader = new CanonicalWaveFrames(metadata, 8)) { assertThrows(EOFException.class, reader::read); }
    }
}
