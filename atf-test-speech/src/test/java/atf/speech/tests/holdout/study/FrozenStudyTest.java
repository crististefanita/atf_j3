package atf.speech.tests.holdout.study;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;

class FrozenStudyTest {
    private static ObjectNode tree() throws Exception { return (ObjectNode)new ObjectMapper().readTree(Files.readString(FrozenStudy.specPath())); }
    private static void reject(ObjectNode tree) {
        assertThrows(Exception.class, () -> FrozenStudy.validate(new ObjectMapper().treeToValue(tree, FrozenStudy.Spec.class)));
    }
    @Test void realFrozenStudyHasIndependentConversationsAndOriginalThreshold() throws Exception {
        var spec = FrozenStudy.specification(); assertEquals(.15, spec.maximumWer());
        assertEquals(16, spec.partitions().get(0).clips().size()); assertEquals(12, spec.partitions().get(1).clips().size());
        assertEquals(8, spec.partitions().get(0).clips().stream().map(FrozenStudy.Clip::speaker).distinct().count());
        assertEquals(12, spec.partitions().get(1).clips().stream().map(FrozenStudy.Clip::speaker).distinct().count());
    }
    @Test void anotherSpeakerFromADevelopmentConversationCannotEnterV2() throws Exception {
        var t = tree(); var clip = (ObjectNode)t.path("partitions").get(1).path("clips").get(0);
        clip.put("speaker", "EDACC-C21-A"); clip.put("conversation", "EDACC-C21"); clip.put("recording", "EDACC-C21"); reject(t);
    }
    @Test void v1ConversationAndReferenceRepairAreRejected() throws Exception {
        var t = tree(); var clip = (ObjectNode)t.path("partitions").get(0).path("clips").get(0);
        clip.put("speaker", "EDACC-C20-A"); clip.put("conversation", "EDACC-C20"); clip.put("recording", "EDACC-C20"); reject(t);
        t = tree(); ((ObjectNode)t.path("partitions").get(0).path("clips").get(0)).put("reference", "ASR generated replacement"); reject(t);
    }
    @Test void thresholdAndUnsupportedPaddingCannotBeChanged() throws Exception {
        var t = tree(); t.put("maximumWer", .30); reject(t);
        t = tree(); ((ObjectNode)t.path("developmentCandidates").get(2)).put("flushSamples", 48000); reject(t);
    }
}
