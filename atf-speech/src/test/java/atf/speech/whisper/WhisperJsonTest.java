package atf.speech.whisper;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class WhisperJsonTest {
    @TempDir Path temporary;
    private ObjectNode valid() {
        var mapper = new ObjectMapper();
        var root = mapper.createObjectNode();
        root.putObject("model").put("type", "base").put("multilingual", false);
        root.putObject("params").put("language","en").put("translate",false).put("model",WhisperTestSettings.create(temporary).model().toString());
        root.putObject("result").put("language","en");
        root.putArray("transcription").addObject().put("text"," Hello world.").putObject("offsets").put("from",0).put("to",1000);
        return root;
    }
    private WhisperJson.Result read(String text) throws Exception {
        return WhisperJson.read(Files.writeString(temporary.resolve("out.json"), text), WhisperTestSettings.create(temporary), Duration.ofSeconds(2));
    }
    @Test void completeTextAndOriginalOffsetsArePreserved() throws Exception {
        var actual = read(valid().toString());
        assertEquals("Hello world.", actual.text());
        assertEquals(1000, actual.segments().getFirst().toMilliseconds());
    }
    @Test void lateReplyAfterAQuietGapIsKeptAtItsOriginalOffset() throws Exception {
        var root = valid();
        var segments = (ArrayNode) root.path("transcription");
        segments.addObject().put("text", " Yes.").putObject("offsets").put("from", 1820).put("to", 2000);

        var actual = read(root.toString());

        assertEquals("Hello world. Yes.", actual.text());
        assertEquals(2, actual.segments().size());
        assertEquals(1820, actual.segments().getLast().fromMilliseconds());
        assertEquals(2000, actual.segments().getLast().toMilliseconds());
    }
    @Test void emptyArrayMeansObservedSilenceRatherThanAProgrammedTranscript() throws Exception {
        var root = valid(); root.putArray("transcription");
        assertEquals("", read(root.toString()).text());
    }
    @Test void wrongLanguageIsRejected() {
        var root = valid(); ((ObjectNode) root.path("result")).put("language","ro");
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void wrongTaskIsRejected() {
        var root = valid(); ((ObjectNode) root.path("params")).put("translate",true);
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void wrongModelFamilyIsRejected() {
        var root = valid(); ((ObjectNode) root.path("model")).put("type","large");
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void overlappingSegmentsAreRejected() {
        var root = valid();
        ((com.fasterxml.jackson.databind.node.ArrayNode) root.path("transcription")).addObject().put("text"," overlap").putObject("offsets").put("from",500).put("to",1500);
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void foreignModelOutputIsRejected() {
        var root = valid(); ((ObjectNode) root.path("params")).put("model","foreign.bin");
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void malformedAndTrailingJsonAreRejected() {
        assertThrows(SpeechFailure.class, () -> read("{"));
        assertThrows(SpeechFailure.class, () -> read(valid() + " {}"));
    }
    @Test void missingTranscriptionIsNotAnEmptySuccessfulResult() {
        var root = valid(); root.remove("transcription");
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void timestampPastAudioIsRejected() {
        var root = valid(); ((ObjectNode) root.path("transcription").get(0).path("offsets")).put("to",4000);
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void fractionalOffsetsAreRejected() {
        var root = valid(); ((ObjectNode) root.path("transcription").get(0).path("offsets")).put("from",0.5);
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void timestampQuantumIsStrictWithoutClampingTheNativeResult() throws Exception {
        var root = valid();
        var offsets = (ObjectNode)root.path("transcription").get(0).path("offsets");
        offsets.put("to", 2000);
        assertEquals(2000, read(root.toString()).segments().getFirst().toMilliseconds());
        offsets.put("to", 2010);
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
        var file = Files.writeString(temporary.resolve("quantized.json"), root.toString());
        assertEquals(2010, WhisperJson.read(file, WhisperTestSettings.create(temporary),
                Duration.ofSeconds(2).plusNanos(62500)).segments().getFirst().toMilliseconds());
        offsets.put("to", 2020); Files.writeString(file, root.toString());
        assertThrows(SpeechFailure.class, () -> WhisperJson.read(file, WhisperTestSettings.create(temporary), Duration.ofSeconds(2).plusNanos(62500)));
        offsets.put("to", 1001);
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void hallucinatedSilenceMarkerAndInvalidTenSecondOffsetAreNotSilentlyErased() {
        var root=valid(); ((ObjectNode)root.path("transcription").get(0)).put("text", "[BLANK_AUDIO]");
        ((ObjectNode)root.path("transcription").get(0).path("offsets")).put("to", 10000);
        assertThrows(SpeechFailure.class, () -> read(root.toString()));
    }
    @Test void oversizeOutputIsRejectedBeforeParsing() throws Exception {
        assertThrows(SpeechFailure.class, () -> read(" ".repeat(70000)));
    }
}

