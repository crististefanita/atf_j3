package atf.speech.acceptance.reporting;

import atf.speech.*;
import atf.speech.quality.TranscriptAssessment;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SpeechObservationTest {
    private static Transcript text(String value) {
        return new Transcript(value,new EngineIdentity("projection-fixture","1","none",EngineIdentity.Origin.TEST_FIXTURE));
    }
    @Test void comparisonKeepsTheExistingFailureAndCompleteValuesBeyondPreview() throws Exception {
        String prefix="spoken word ".repeat(40);
        var assessment=TranscriptAssessment.evaluate(prefix+"fifteen",text(prefix+"fifty"),0);
        var observation=new SpeechObservation();
        observation.record("long",assessment);
        var row=observation.comparisons().getFirst();
        assertFalse(row.passed());
        assertEquals(assessment.reference(),row.expected());
        assertEquals(assessment.actual().text(),row.actual());
        assertTrue(row.actual().length()>240);
        assertEquals(assessment.actual().text(),observation.fields().get("Transcript / complete"));
    }
    @Test void observationsCannotBeReusedAcrossInvocations() throws Exception {
        var observation=new SpeechObservation();
        var assessment=TranscriptAssessment.evaluate("hello",text("hello"),0);
        observation.record("first",assessment);
        assertThrows(IllegalStateException.class,()->observation.record("second",assessment));
    }
}
