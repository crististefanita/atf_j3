package atf.speech.whisper;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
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
    @Test void longAudioProfileAllowsUnsplitRecordings() throws Exception {
        Path file = config("");
        var tree = new com.fasterxml.jackson.databind.ObjectMapper().readTree(file.toFile());
        var object = (com.fasterxml.jackson.databind.node.ObjectNode) tree;
        object.put("timeoutSeconds", 7200);
        object.put("maxAudioBytes", 512_000_000L);
        object.put("maxAudioSeconds", 7200);
        var settings = WhisperSettings.load(Files.writeString(file, tree.toString()));
        assertEquals(7200, settings.timeoutSeconds());
        assertEquals(512_000_000L, settings.maxAudioBytes());
        assertEquals(7200, settings.maxAudioSeconds());
    }
    @Test void dialogueProfilePassesTheExplicitVadWindowToTheNativeCommand() throws Exception {
        Path configuration = config("");
        var profile = (ObjectNode) new ObjectMapper().readTree(configuration.toFile());
        var vad = (ObjectNode) profile.path("vad");
        vad.put("threshold", 0.30).put("minimumSpeechMilliseconds", 80)
                .put("minimumSilenceMilliseconds", 4000).put("speechPaddingMilliseconds", 1000);
        var settings = WhisperSettings.load(Files.writeString(configuration, profile.toString()));
        Path executable = temporary.resolve("runtime with spaces").resolve("whisper-cli.exe");
        Path snapshot = temporary.resolve("input.wav");
        Path prefix = temporary.resolve("transcript");
        var command = new WhisperCppTranscriber(settings).inferenceCommand(executable, snapshot, prefix);

        assertEquals(List.of(executable.toString(), "-m", settings.model().toString(), "-f", snapshot.toString(),
                "-l", "en", "-ng", "-nf", "-t", Integer.toString(settings.threads()), "-bs", "1", "-bo", "1",
                "-tp", "0", "-tpi", "0", "--vad", "-vm", settings.vad().model().toString(), "-vt", "0.3",
                "-vspd", "80", "-vsd", "4000", "-vp", "1000", "-oj", "-of", prefix.toString()), command);
        assertEquals(4000, settings.vad().evidence().minimumSilenceMilliseconds());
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

