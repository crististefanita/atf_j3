package atf.speech.whisper;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class WhisperSettingsTest {
    @TempDir Path temporary;
    private Path config(String suffix) throws Exception {
        String json = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(WhisperTestSettings.create(temporary));
        return Files.writeString(temporary.resolve("speech.yaml"), json.substring(0, json.length()-1) + suffix + "}");
    }
    @Test void pinnedConfigurationRoundTripsWithoutStartingAnyProcess() throws Exception {
        assertEquals(WhisperTestSettings.create(temporary), WhisperSettings.load(config("")));
    }
    @Test void unknownOptionsAreRejected() throws Exception {
        assertEquals(SpeechFailure.Kind.CONFIGURATION, assertThrows(SpeechFailure.class, () -> WhisperSettings.load(config(",\"cloudFallback\":true"))).kind());
    }
    @Test void duplicateOptionsAreRejected() throws Exception {
        assertThrows(SpeechFailure.class, () -> WhisperSettings.load(config(",\"task\":\"translate\"")));
    }
    @Test void translationIsRejected() throws Exception {
        Path file = config("");
        Files.writeString(file, Files.readString(file).replace("\"transcribe\"", "\"translate\""));
        assertThrows(SpeechFailure.class, () -> WhisperSettings.load(file));
    }
    @Test void relativeRuntimePathIsRejected() throws Exception {
        Path file = config("");
        var tree = new com.fasterxml.jackson.databind.ObjectMapper().readTree(file.toFile());
        ((com.fasterxml.jackson.databind.node.ObjectNode) tree).put("model", "relative.bin");
        Files.writeString(file, tree.toString());
        assertThrows(SpeechFailure.class, () -> WhisperSettings.load(file));
    }
    @Test void vadCannotBeAbsentOrSilentlyDisabled() throws Exception {
        Path file=config("");
        var tree=(com.fasterxml.jackson.databind.node.ObjectNode)new com.fasterxml.jackson.databind.ObjectMapper().readTree(file.toFile());
        tree.remove("vad"); Files.writeString(file,tree.toString());
        assertThrows(SpeechFailure.class,()->WhisperSettings.load(file));
    }
    @Test void unsupportedSchemaIsRejectedRatherThanAssumingAVadPolicy() throws Exception {
        Path file=config("");
        Files.writeString(file,Files.readString(file).replace("schemaVersion\":2", "schemaVersion\":1"));
        assertThrows(SpeechFailure.class,()->WhisperSettings.load(file));
    }
    @Test void invalidHashIsRejected() throws Exception {
        Path file = config("");
        Files.writeString(file, Files.readString(file).replace("b".repeat(64), "bad-hash"));
        assertThrows(SpeechFailure.class, () -> WhisperSettings.load(file));
    }
}

