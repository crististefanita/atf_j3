package atf.speech.quality;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class WordErrorRateTest {
    @Test void identicalWordsHaveNoErrors() { assertEquals(0, WordErrorRate.evaluate("hello world", "hello world").errors()); }
    @Test void normalizesOnlyCaseWhitespaceAndUnicodeComposition() {
        assertEquals(0, WordErrorRate.evaluate("HELLO   world", "hello\tworld").errors());
        assertEquals(0, WordErrorRate.evaluate("caf\u00e9", "cafe\u0301").errors());
        assertEquals(1, WordErrorRate.evaluate("hello,", "hello").substitutions());
        assertEquals(1, WordErrorRate.evaluate("fifteen", "fifty").substitutions());
    }
    @Test void countsSubstitution() { assertEquals(1, WordErrorRate.evaluate("send fifteen items", "send fifty items").substitutions()); }
    @Test void countsDeletion() { assertEquals(1, WordErrorRate.evaluate("send fifteen items", "send items").deletions()); }
    @Test void countsInsertion() { assertEquals(1, WordErrorRate.evaluate("send items", "send more items").insertions()); }
    @Test void allMissingWordsAreDeletions() { assertEquals(1.0, WordErrorRate.evaluate("two words", "").rate().orElseThrow()); }
    @Test void silenceKeepsUndefinedRateAndExplicitHallucinations() {
        assertTrue(WordErrorRate.evaluate("", "").rate().isEmpty());
        assertEquals(0, WordErrorRate.evaluate("", "").insertions());
        assertEquals(3, WordErrorRate.evaluate("", "invented spoken words").insertions());
        assertTrue(WordErrorRate.evaluate("", "invented spoken words").rate().isEmpty());
    }
    @Test void ratesAboveOneAreNotClamped() { assertEquals(2.0, WordErrorRate.evaluate("one", "two three").rate().orElseThrow()); }
    @Test void repeatedWordsAndReorderingKeepMinimumEditCounts() {
        var shifted = WordErrorRate.evaluate("a b a", "b a b");
        assertEquals(0, shifted.substitutions());
        assertEquals(1, shifted.deletions());
        assertEquals(1, shifted.insertions());
        assertEquals(1, WordErrorRate.evaluate("a a", "a").deletions());
    }
    @Test void rejectsInvalidInputAndUnboundedWork() {
        assertThrows(NullPointerException.class, () -> WordErrorRate.evaluate(null, "word"));
        assertThrows(IllegalArgumentException.class, () -> WordErrorRate.evaluate("word ".repeat(2001), "different ".repeat(2001)));
        assertThrows(IllegalArgumentException.class, () -> WordErrorRate.evaluate("", "word ".repeat(WordErrorRate.MAX_WORDS + 1)));
    }
}
