package atf.speech.media;
import atf.testkit.AtfUnitTest;
import atf.speech.SpeechFailure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class FfmpegSettingsTest {
    @TempDir Path directory;
    @Test void mediaPinIsStrictAndDoesNotStartAProcess() throws Exception {
        var settings=new FfmpegSettings(1,directory.resolve("ffmpeg.exe"),"a".repeat(64),"8.1.2",100000,30);
        Path file=directory.resolve("media.yaml");var mapper=new com.fasterxml.jackson.databind.ObjectMapper();
        Files.writeString(file,mapper.writeValueAsString(settings));assertEquals(settings,FfmpegSettings.load(file));
        var tree=(com.fasterxml.jackson.databind.node.ObjectNode)mapper.readTree(file.toFile());tree.put("cloudFallback",true);Files.writeString(file,tree.toString());
        assertThrows(SpeechFailure.class,()->FfmpegSettings.load(file));
    }
    @Test void relativeExecutableUnpinnedHashAndUnboundedInputsAreRejected() {
        assertThrows(IllegalArgumentException.class,()->new FfmpegSettings(1,Path.of("ffmpeg.exe"),"a".repeat(64),"8.1.2",100000,30));
        assertThrows(IllegalArgumentException.class,()->new FfmpegSettings(1,directory.resolve("ffmpeg.exe"),"bad","8.1.2",100000,30));
        assertThrows(IllegalArgumentException.class,()->new FfmpegSettings(1,directory.resolve("ffmpeg.exe"),"a".repeat(64),"8.1.2",Long.MAX_VALUE,30));
    }
}
