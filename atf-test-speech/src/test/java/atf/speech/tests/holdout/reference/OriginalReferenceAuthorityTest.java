package atf.speech.tests.holdout.reference;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OriginalReferenceAuthorityTest {
    private static final String STM = "REC 1 VOICE 0.10 0.30 <female,l2> HELLO WORLD\n";
    private static final String SEGMENTS = "UTT REC .10 .30\n";
    private static final String SPEAKERS = "UTT VOICE\n";
    @Test void IndependentDecimalCoordinatesAndSpeakerBindExactly() throws Exception {
        var a = OriginalReferenceAuthority.parse(STM, SEGMENTS, SPEAKERS); var interval = a.find("VOICE", "hello world");
        assertEquals("UTT", interval.utteranceId()); assertEquals(3200, interval.samples());
    }
    @Test void MatchingTextFromAnotherSpeakerCannotAuthorizeTheClip() throws Exception {
        var a = OriginalReferenceAuthority.parse(STM, SEGMENTS, "UTT OTHER\n");
        assertThrows(Exception.class, () -> a.find("VOICE", "HELLO WORLD"));
    }
    @Test void DuplicateReferencesAndChangedIntervalsAreRejected() throws Exception {
        var duplicate = OriginalReferenceAuthority.parse(STM + STM, SEGMENTS, SPEAKERS);
        assertThrows(Exception.class, () -> duplicate.find("VOICE", "HELLO WORLD"));
        var changed = OriginalReferenceAuthority.parse(STM, "UTT REC .10 .31\n", SPEAKERS);
        assertThrows(Exception.class, () -> changed.find("VOICE", "HELLO WORLD"));
    }
    @Test void DuplicateBindingsCannotMaskMissingOrReplacedSources() {
        assertThrows(Exception.class, () -> OriginalReferenceAuthority.parse(STM, SEGMENTS + SEGMENTS, SPEAKERS));
        assertThrows(Exception.class, () -> OriginalReferenceAuthority.parse(STM, SEGMENTS, SPEAKERS + SPEAKERS));
    }
}
