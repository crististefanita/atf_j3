package atf.speech.whisper;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class RuntimeIntegrityTest {
    @TempDir Path temporary;
    private WhisperSettings materialized() throws Exception {
        Path runtime = Files.createDirectories(temporary.resolve("runtime"));
        Path engine = Files.writeString(runtime.resolve("whisper-cli.exe"), "explicit non-executable unit fixture");
        Path model = Files.writeString(temporary.resolve("model.bin"), "model fixture, never inferred");
        Path vad = Files.writeString(temporary.resolve("vad.bin"), "vad fixture, never inferred");
        return new WhisperSettings(2,"transcribe","en","1.9.5",runtime,"whisper-cli.exe",
                Map.of("whisper-cli.exe",PcmWaveFile.sha256(engine)),model,"base.en",PcmWaveFile.sha256(model),
                new WhisperVadSettings(vad,"silero-v6.2.0",PcmWaveFile.sha256(vad),0.5,250,100,30),
                temporary.resolve("work"),10,1,1000,5,1000);
    }
    @Test void realFileBytesMustMatchEveryPin() throws Exception { RuntimeIntegrity.verify(materialized()); }
    @Test void changedModelIsRejectedBeforeProcessStart() throws Exception {
        var settings = materialized(); Files.writeString(settings.model(), "changed");
        assertEquals(SpeechFailure.Kind.PROVENANCE, assertThrows(SpeechFailure.class, () -> RuntimeIntegrity.verify(settings)).kind());
    }
    @Test void extraUnpinnedDllIsRejected() throws Exception {
        var settings = materialized(); Files.writeString(settings.runtimeDirectory().resolve("foreign.dll"), "foreign");
        assertThrows(SpeechFailure.class, () -> RuntimeIntegrity.verify(settings));
    }
    @Test void missingExecutableIsRejected() throws Exception {
        var settings = materialized(); Files.delete(settings.runtimeDirectory().resolve(settings.executable()));
        assertThrows(SpeechFailure.class, () -> RuntimeIntegrity.verify(settings));
    }
    @Test void changedVadIsRejectedBeforeProcessStart() throws Exception {
        var settings = materialized(); Files.writeString(settings.vad().model(), "changed");
        assertEquals(SpeechFailure.Kind.PROVENANCE, assertThrows(SpeechFailure.class, () -> RuntimeIntegrity.verify(settings)).kind());
    }
    @Test void missingVadIsRejectedBeforeProcessStart() throws Exception {
        var settings = materialized(); Files.delete(settings.vad().model());
        assertEquals(SpeechFailure.Kind.PROVENANCE, assertThrows(SpeechFailure.class, () -> RuntimeIntegrity.verify(settings)).kind());
    }
}

