package atf.speech.sherpa;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SherpaWorkerSettingsTest {
    @TempDir Path temporary;
    @Test void ownedJsonRoundTripsTheCanonicalProfileWithoutStartingNativeCode() throws Exception {
        var expected = SherpaTestProfiles.settings(temporary); Path profile = temporary.resolve("worker.json");
        WorkerProtocol.mapper().writeValue(profile.toFile(), expected);
        assertEquals(expected, WorkerProtocol.settings(profile)); assertFalse(Files.exists(expected.workDirectory()));
    }
    @Test void workerJsonCannotUseYamlMigrationsCoercionUnknownFieldsOrIncompleteDocuments() throws Exception {
        String valid = WorkerProtocol.mapper().writeValueAsString(SherpaTestProfiles.settings(temporary));
        for (String invalid : new String[]{"null", "[]", "false", "42", "\"profile\"", "schemaVersion: 1\n", valid + " {}", valid.substring(0, valid.length() - 1),
                valid.replace("\"threads\":2", "\"threads\":\"2\""), valid.replace("\"threads\":2", "\"threads\":2,\"threads\":3"),
                valid.replace("\"modelType\":\"AUTO\"", "\"modelType\":null"),
                valid.replace(",\"modelType\":\"AUTO\"", ""),
                valid.replace("\"modelType\":\"AUTO\"", "\"unknown\":\"AUTO\"")}) {
            Path profile = temporary.resolve("invalid.json"); Files.writeString(profile, invalid);
            assertEquals(SpeechFailure.Kind.CONFIGURATION, assertThrows(SpeechFailure.class, () -> WorkerProtocol.settings(profile)).kind());
        }
    }
    @Test void oversizedWorkerProfileIsRejectedBeforeBinding() throws Exception {
        Path profile = temporary.resolve("oversized.json"); Files.write(profile, new byte[65537]);
        assertEquals(SpeechFailure.Kind.CONFIGURATION, assertThrows(SpeechFailure.class, () -> WorkerProtocol.settings(profile)).kind());
    }
}
