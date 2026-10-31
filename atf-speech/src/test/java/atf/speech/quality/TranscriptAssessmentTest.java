package atf.speech.quality;

import atf.speech.*;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class TranscriptAssessmentTest {
    private static Transcript text(String value) {
        return new Transcript(value,new EngineIdentity("assessment-fixture","1","none",EngineIdentity.Origin.TEST_FIXTURE));
    }
    @Test void exactTextPassesAZeroThreshold() { assertTrue(TranscriptAssessment.evaluate("Open the folder.",text("Open the folder."),0).accepted()); }
    @Test void knownEditUsesTheDeclaredThreshold() {
        var actual=TranscriptAssessment.evaluate("send fifteen items",text("send fifty items"),0.34);
        assertEquals(1,actual.edits().substitutions()); assertTrue(actual.accepted());
    }
    @Test void aWrongNumberFailsTheStrictThreshold() { assertFalse(TranscriptAssessment.evaluate("send fifteen items",text("send fifty items"),0).accepted()); }
    @Test void silenceHasNoRateAndRejectsInventedWords() {
        var actual=TranscriptAssessment.evaluate("",text("invented"),1);
        assertTrue(actual.edits().rate().isEmpty()); assertFalse(actual.accepted());
    }
    @Test void emptySilenceIsAcceptedWithoutInventingZeroWer() {
        var actual=TranscriptAssessment.evaluate("",text(""),0);
        assertTrue(actual.accepted()); assertTrue(actual.edits().rate().isEmpty());
    }
    @Test void invalidThresholdsAreRejected() {
        assertThrows(IllegalArgumentException.class,()->TranscriptAssessment.evaluate("",text(""),Double.NaN));
        assertThrows(IllegalArgumentException.class,()->TranscriptAssessment.evaluate("",text(""),-1));
    }
}
