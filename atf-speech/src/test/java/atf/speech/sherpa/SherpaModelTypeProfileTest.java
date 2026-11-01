package atf.speech.sherpa;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SherpaModelTypeProfileTest {
    @TempDir Path temporary;
    private final ObjectMapper mapper = new ObjectMapper();
    @Test void legacyProfilesAndJavaCallersKeepAutodetectionWithoutGuessingFromTheModelName() throws Exception {
        var original = SherpaTestProfiles.settings(temporary); ObjectNode json = mapper.valueToTree(original);
        json.remove("modelType"); assertEquals(original, load(json));
        assertEquals("", original.modelType().nativeName());
        json.put("schemaVersion", 2); assertEquals(SherpaSettings.ModelType.AUTO, load(json).modelType());
    }
    @Test void explicitProfileRetainsEveryPinBudgetAndFinalTextPolicy() throws Exception {
        var original = SherpaTestProfiles.settings(temporary); ObjectNode json = explicit(original); var settings = load(json);
        assertEquals("zipformer2", settings.modelType().nativeName()); assertEquals(original.artifacts(), settings.artifacts());
        assertEquals(original.startupTimeoutMillis(), settings.startupTimeoutMillis()); assertEquals(original.requestTimeoutMillis(), settings.requestTimeoutMillis());
        assertEquals(original.finalTextMode(), settings.finalTextMode()); assertEquals(settings, load(mapper.valueToTree(settings)));
        var visited = new ArrayList<SherpaSettings.Artifact>(); settings.verify(visited::add);
        assertEquals(List.of(SherpaSettings.Artifact.values()), visited); assertFalse(Files.exists(settings.workDirectory()));
        Files.writeString(settings.artifacts().get(SherpaSettings.Artifact.ENCODER).path(), "changed");
        assertEquals(SpeechFailure.Kind.PROVENANCE, assertThrows(SpeechFailure.class, settings::verify).kind());
    }
    @Test void explicitSelectionCannotSilentlyFallBackToAutodetectionOrCoerceAnotherValue() throws Exception {
        var original = SherpaTestProfiles.settings(temporary);
        for (String value : new String[]{"AUTO", "zipformer2", " ZIPFORMER2 ", "UNKNOWN"}) { var json = explicit(original); json.put("modelType", value); rejected(json); }
        var missing = explicit(original); missing.remove("modelType"); rejected(missing);
        var nil = explicit(original); nil.putNull("modelType"); rejected(nil);
        var number = explicit(original); number.put("modelType", 5); rejected(number);
        var bool = explicit(original); bool.put("modelType", true); rejected(bool);
        var legacy = explicit(original); legacy.put("schemaVersion", 2); rejected(legacy);
    }
    private ObjectNode explicit(SherpaSettings original) { ObjectNode json = mapper.valueToTree(original); json.put("schemaVersion", 3); json.put("modelType", "ZIPFORMER2"); return json; }
    private SherpaSettings load(ObjectNode json) throws Exception { Path path = temporary.resolve("profile.json"); mapper.writeValue(path.toFile(), json); return SherpaSettings.load(path); }
    private void rejected(ObjectNode json) { assertEquals(SpeechFailure.Kind.CONFIGURATION, assertThrows(SpeechFailure.class, () -> load(json)).kind()); }
}
