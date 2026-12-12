package atf.speech.sherpa.text;

import atf.speech.sherpa.SherpaSettings;
import atf.speech.sherpa.SherpaTestProfiles;
import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SherpaFinalTextProfileTest {
    @TempDir Path temporary;
    private final ObjectMapper mapper = new ObjectMapper();

    @Test void originalSchemaOneKeepsItsFormatterWithoutWeakeningStrictBinding() throws Exception {
        var original = SherpaTestProfiles.settings(temporary);
        ObjectNode document = mapper.valueToTree(original); document.remove("finalTextMode");
        assertEquals(original, load(document));
        document.put("unknown", true); rejected(document);
    }
    @Test void nativeSchemaTwoPinsOnlyActualRuntimeAndAcousticArtifacts() throws Exception {
        var document = nativeProfile(); var settings = load(document);
        assertEquals(2, settings.schemaVersion()); assertEquals(SherpaSettings.FinalTextMode.RECOGNIZER_NATIVE, settings.finalTextMode());
        assertEquals(6, settings.artifacts().size()); settings.verify(); assertFalse(Files.exists(settings.workDirectory()));
        assertEquals(settings, load(mapper.valueToTree(settings)));
        try (var formatter = SherpaTextFormatter.create(settings)) {
            assertEquals("Native punctuation. Remains intact.", formatter.finish("Native punctuation. Remains intact"));
        }
    }
    @Test void modeIsRequiredAndCannotBeNullOrCoercedForSchemaTwo() throws Exception {
        ObjectNode missing = nativeProfile(); missing.remove("finalTextMode"); rejected(missing);
        ObjectNode nil = nativeProfile(); nil.putNull("finalTextMode"); rejected(nil);
        for (String mode : new String[]{"UNKNOWN", "recognizer_native", " RECOGNIZER_NATIVE "}) {
            var document = nativeProfile(); document.put("finalTextMode", mode); rejected(document);
        }
        var numeric = nativeProfile(); numeric.put("finalTextMode", 1); rejected(numeric);
    }
    @Test void rootNullArrayOrScalarCannotBecomeAnAbsentProfile() throws Exception {
        for (String document : new String[]{"null", "[]", "false", "42", "\"profile\""}) {
            Path file = temporary.resolve("invalid-root.json"); Files.writeString(file, document);
            assertEquals(SpeechFailure.Kind.CONFIGURATION, assertThrows(SpeechFailure.class, () -> SherpaSettings.load(file)).kind());
        }
    }
    @Test void mixedOrIncompleteArtifactSetsCannotHideBehindTheNativePolicy() throws Exception {
        var original = SherpaTestProfiles.settings(temporary.resolve("original"));
        ObjectNode extra = nativeProfile(); ((ObjectNode) extra.path("artifacts")).set("PUNCTUATION", mapper.valueToTree(original.artifacts().get(SherpaSettings.Artifact.PUNCTUATION))); rejected(extra);
        ObjectNode missing = nativeProfile(); ((ObjectNode) missing.path("artifacts")).remove("TOKENS"); rejected(missing);
        var legacyMode = nativeProfile(); legacyMode.put("schemaVersion", 1); rejected(legacyMode);
        var restore = nativeProfile(); restore.put("finalTextMode", "RESTORE_PUNCTUATION"); rejected(restore);
    }
    @Test void nativeFormatterPreservesExistingCasePunctuationAndWordBoundaries() throws Exception {
        try (var formatter = SherpaTextFormatter.nativeText()) {
            assertEquals("Keep this sentence. Keep the next one.", formatter.finish("Keep this sentence. Keep the next one"));
            assertEquals("Really? Yes!", formatter.finish("Really? Yes!"));
            assertEquals("to day.", formatter.finish("to day"), "No lexical repair, even when a recognizer emits a split word");
            assertEquals("Pay -$15.50 at 10:30.", formatter.finish("Pay -$15.50 at 10:30"));
            assertEquals("", formatter.finish("  \n"));
        }
    }
    @Test void restorationRemainsGuardedAndSilenceNeverCallsTheModel() throws Exception {
        var calls = new AtomicInteger(); var releases = new AtomicInteger();
        try (var formatter = SherpaTextFormatter.restoring(raw -> { calls.incrementAndGet(); assertEquals("one sentence", raw); return "One sentence"; }, releases::incrementAndGet)) {
            assertEquals("", formatter.finish("")); assertEquals(0, calls.get());
            assertEquals("One sentence.", formatter.finish("ONE SENTENCE")); assertEquals(1, calls.get());
        }
        assertEquals(1, releases.get());
        try (var formatter = SherpaTextFormatter.restoring(raw -> "today", () -> { })) {
            assertEquals(SpeechFailure.Kind.INVALID_OUTPUT, assertThrows(SpeechFailure.class, () -> formatter.finish("TO DAY")).kind());
        }
    }
    private ObjectNode nativeProfile() throws Exception {
        ObjectNode document = mapper.valueToTree(SherpaTestProfiles.settings(temporary.resolve("fixture-" + java.util.UUID.randomUUID())));
        document.put("schemaVersion", 2); document.put("finalTextMode", "RECOGNIZER_NATIVE");
        ((ObjectNode) document.path("artifacts")).remove(java.util.List.of("PUNCTUATION", "PUNCTUATION_VOCAB")); return document;
    }
    private SherpaSettings load(ObjectNode document) throws Exception {
        Path file = temporary.resolve("profile.json"); mapper.writeValue(file.toFile(), document); return SherpaSettings.load(file);
    }
    private void rejected(ObjectNode document) {
        assertEquals(SpeechFailure.Kind.CONFIGURATION, assertThrows(SpeechFailure.class, () -> load(document)).kind());
    }
}
