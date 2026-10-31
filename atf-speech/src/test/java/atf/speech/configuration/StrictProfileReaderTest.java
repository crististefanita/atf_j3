package atf.speech.configuration;

import atf.speech.SpeechFailure;
import atf.speech.media.FfmpegSettings;
import atf.speech.whisper.WhisperSettings;
import atf.speech.whisper.WhisperVadSettings;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class StrictProfileReaderTest {
    @TempDir Path directory;
    private final ObjectMapper json = new ObjectMapper();

    private List<Object> profiles() {
        return List.of(new FfmpegSettings(1, directory.resolve("ffmpeg.exe"), "a".repeat(64), "8.1.2", 100000, 30),
                new WhisperSettings(2, "transcribe", "en", "1.9.5", directory.resolve("runtime"), "whisper-cli.exe",
                        Map.of("whisper-cli.exe", "a".repeat(64)), directory.resolve("model.bin"), "base.en", "b".repeat(64),
                        new WhisperVadSettings(directory.resolve("vad.bin"), "silero-v6.2.0", "c".repeat(64), 0.5, 250, 100, 30),
                        directory.resolve("work"), 10, 2, 100000, 20, 65536));
    }

    private Object load(Path file, Object profile) throws Exception {
        return profile instanceof WhisperSettings ? WhisperSettings.load(file) : FfmpegSettings.load(file);
    }

    private void rejected(String document, Object profile) throws Exception {
        Path file = Files.writeString(directory.resolve("profile.yaml"), document);
        assertEquals(SpeechFailure.Kind.CONFIGURATION,
                assertThrows(SpeechFailure.class, () -> load(file, profile)).kind());
    }

    @Test void canonicalGeneratedProfilesLoadWithoutAnyRuntimeFiles() throws Exception {
        for (Object profile : profiles()) {
            Path file = Files.writeString(directory.resolve("profile.yaml"), json.writeValueAsString(profile));
            assertEquals(profile, load(file, profile));
        }
    }

    @Test void secondDocumentUnknownFieldsAndDuplicatesAreNeverIgnored() throws Exception {
        for (Object profile : profiles()) {
            String document = json.writeValueAsString(profile);
            rejected(document + "\n---\nignoredSecondDocument: true\n", profile);
            rejected(document.substring(0, document.length() - 1) + ",\"unknown\":true}", profile);
            rejected(document.substring(0, document.length() - 1) + ",\"schemaVersion\":"
                    + (profile instanceof WhisperSettings ? 2 : 1) + "}", profile);
        }
    }

    @Test void numericStringsFloatsAndNumericHashesCannotBeCoerced() throws Exception {
        for (Object profile : profiles()) {
            for (String name : List.of("schemaVersion", "timeoutSeconds")) {
                ObjectNode tree = json.valueToTree(profile);
                int value = tree.path(name).intValue();
                tree.put(name, value + 0.75); rejected(tree.toString(), profile);
                tree.put(name, Integer.toString(value)); rejected(tree.toString(), profile);
            }
            ObjectNode tree = json.valueToTree(profile);
            tree.put(profile instanceof WhisperSettings ? "modelSha256" : "sha256", new BigInteger("1".repeat(64)));
            rejected(tree.toString(), profile);
            if (profile instanceof WhisperSettings) {
                tree = json.valueToTree(profile);
                ((ObjectNode) tree.get("vad")).put("threshold", "0.5");
                rejected(tree.toString(), profile);
            }
        }
    }

    @Test void missingAndNullCreatorValuesAreRefused() throws Exception {
        for (Object profile : profiles()) {
            ObjectNode tree = json.valueToTree(profile);
            tree.remove("schemaVersion"); rejected(tree.toString(), profile);
            tree.putNull("schemaVersion"); rejected(tree.toString(), profile);
        }
    }

    @Test void byteBudgetIsAppliedToTheReadSnapshot() throws Exception {
        for (Object profile : profiles()) {
            String value = json.writeValueAsString(profile);
            String full = value + " ".repeat(StrictProfileReader.MAXIMUM_BYTES - value.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);
            Path file = Files.writeString(directory.resolve("profile.yaml"), full);
            assertEquals(profile, load(file, profile));
            rejected(full + " ", profile);
            rejected("", profile);
        }
    }
}
