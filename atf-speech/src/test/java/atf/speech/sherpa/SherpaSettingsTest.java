package atf.speech.sherpa;

import atf.speech.sherpa.text.FinalTextIntegrity;
import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SherpaSettingsTest {
    @TempDir Path temporary;
    @Test void canonicalProfileLoadsWithoutStartingNativeAndEveryPinIsVerified() throws Exception {
        var expected = SherpaTestProfiles.settings(temporary); var file = temporary.resolve("profile.yaml");
        new ObjectMapper().writeValue(file.toFile(), expected);
        assertEquals(expected, SherpaSettings.load(file)); expected.verify();
        assertFalse(Files.exists(expected.workDirectory()));
        Files.writeString(expected.artifacts().get(SherpaSettings.Artifact.ENCODER).path(), "changed");
        assertEquals(SpeechFailure.Kind.PROVENANCE, assertThrows(SpeechFailure.class, expected::verify).kind());
    }
    @Test void rejectsAmbiguousDocumentsTypesNullsDuplicatesAndUnknownValues() throws Exception {
        String valid = new ObjectMapper().writeValueAsString(SherpaTestProfiles.settings(temporary));
        for (String bad : new String[]{valid + "\n---\n{}", valid + " {}", valid.replace("\"schemaVersion\":1", "\"schemaVersion\":1.75"),
                valid.replace("\"threads\":2", "\"threads\":\"2\""), valid.replace("\"threads\":2", "\"threads\":null"),
                valid.replace("\"threads\":2", "\"threads\":2,\"threads\":3"), valid.replace("\"threads\":2,", ""),
                valid.replace("\"engineVersion\":\"1.13.5\"", "\"engineVersion\":\"1.14.0\""), valid.replaceFirst("\\{", "{\"unknown\":0,")}) {
            Path file = temporary.resolve("invalid.yaml"); Files.writeString(file, bad);
            assertEquals(SpeechFailure.Kind.CONFIGURATION, assertThrows(SpeechFailure.class, () -> SherpaSettings.load(file), bad).kind());
        }
    }
    @Test void formatterCannotChangeWordsOrMergeBoundariesToHideRecognitionErrors() throws Exception {
        assertEquals("Please open the folder.", FinalTextIntegrity.requireFormattingOnly("PLEASE OPEN THE FOLDER", "Please open the folder."));
        assertEquals("Pay $ 10.50.", FinalTextIntegrity.requireFormattingOnly("PAY $10.50", "Pay $ 10.50."));
        for (String[] pair : new String[][]{{"to day", "today"}, {"do not pay", "do pay"}, {"fifteen", "fifty"}, {"the rapist", "therapist"}, {"", "Hello."},
                {"pay 1.5", "Pay 15."}, {"pay -15", "Pay 15."}, {"pay $10", "Pay 10."}, {"use 10%", "Use 10."}, {"pay 1,500", "Pay 1.500."}})
            assertEquals(SpeechFailure.Kind.INVALID_OUTPUT, assertThrows(SpeechFailure.class, () -> FinalTextIntegrity.requireFormattingOnly(pair[0], pair[1])).kind());
    }
}
