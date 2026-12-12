package atf.speech.capture.live;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class CaptureSettingsTest {
    @TempDir Path temporary;
    @Test void sourceRoleEndpointAndAllBudgetsRoundTripWithoutOpeningADevice() throws Exception {
        for (var source : CaptureSettings.Source.values()) {
            var settings = new CaptureSettings(source, "explicit-endpoint", CaptureSettings.Role.COMMUNICATIONS, temporary, 640, 16000, 80, 15000, 8000, 2000);
            Path profile = temporary.resolve(source + ".yaml"); new ObjectMapper().writeValue(profile.toFile(), settings);
            assertEquals(settings, CaptureSettings.load(profile));
        }
        try (var files = Files.list(temporary)) { assertEquals(2, files.count()); }
    }
    @Test void scalarCoercionUnknownFieldsAndMissingBudgetsCannotChangeTheEffectivePolicy() throws Exception {
        var mapper = new ObjectMapper(); var valid = mapper.valueToTree(CaptureSettings.defaults(CaptureSettings.Source.MICROPHONE, temporary));
        for (String mutation : new String[]{"string", "unknown", "missing", "fraction", "null"}) {
            var document = (com.fasterxml.jackson.databind.node.ObjectNode)valid.deepCopy();
            switch (mutation) {
                case "string" -> document.put("queueSamples", "32000"); case "unknown" -> document.put("retryAfterLoss", true);
                case "missing" -> document.remove("maximumWallMillis"); case "fraction" -> document.put("frameSamples", 160.5); default -> document.putNull("stopTimeoutMillis");
            }
            Path profile = temporary.resolve(mutation + ".yaml"); mapper.writeValue(profile.toFile(), document);
            assertEquals(SpeechFailure.Kind.CONFIGURATION, assertThrows(SpeechFailure.class, () -> CaptureSettings.load(profile)).kind());
        }
    }
    @Test void impossibleQueueAndUnboundedCaptureAreRejectedAtConfigurationTime() throws Exception {
        var mapper = new ObjectMapper(); var valid = (com.fasterxml.jackson.databind.node.ObjectNode)mapper.valueToTree(CaptureSettings.defaults(CaptureSettings.Source.SYSTEM_LOOPBACK, temporary));
        valid.put("queueSamples", 100); Path profile = temporary.resolve("small.yaml"); mapper.writeValue(profile.toFile(), valid);
        assertThrows(SpeechFailure.class, () -> CaptureSettings.load(profile));
        valid.put("queueSamples", 32000); valid.put("maximumWallMillis", 0); mapper.writeValue(profile.toFile(), valid);
        assertThrows(SpeechFailure.class, () -> CaptureSettings.load(profile));
    }
    @Test void processSelectorRejectsWrongSourceAndNonCanonicalPid() {
        for (String endpoint : new String[]{"process:", "process:0", "process:001", "process:+4", "process:2147483648"}) {
            assertThrows(IllegalArgumentException.class, () -> new CaptureSettings(CaptureSettings.Source.SYSTEM_LOOPBACK,
                    endpoint, CaptureSettings.Role.CONSOLE, temporary, 2560, 32000, 100, 10000, 10000, 5000));
        }
        assertThrows(IllegalArgumentException.class, () -> new CaptureSettings(CaptureSettings.Source.MICROPHONE,
                "process:1234", CaptureSettings.Role.CONSOLE, temporary, 2560, 32000, 100, 10000, 10000, 5000));
    }
}
