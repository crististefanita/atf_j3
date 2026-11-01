package atf.speech.quality;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class CorpusWordErrorRateTest {
    @Test void weightsByReferenceWordsInsteadOfAveragingClipPercentages() {
        var longClip = new WordErrorRate.Result(100, 100, 10, 0, 0);
        var shortClip = new WordErrorRate.Result(1, 1, 1, 0, 0);
        var result = CorpusWordErrorRate.evaluate(List.of(longClip, shortClip));
        assertEquals(11, result.errors()); assertEquals(101, result.referenceWords());
        assertEquals(11.0 / 101, result.rate().orElseThrow()); assertTrue(shortClip.rate().orElseThrow() > .15);
        assertTrue(result.rate().orElseThrow() < .15, "A corpus rate cannot replace the failing short-clip gate");
    }
    @Test void silenceHasNoDenominatorAndInsertionsRemainVisible() {
        var empty = CorpusWordErrorRate.empty(); assertTrue(empty.rate().isEmpty());
        var silence = empty.plus(WordErrorRate.evaluate("", "invented words"));
        assertEquals(2, silence.silenceInsertions()); assertTrue(silence.rate().isEmpty());
        var mixed = silence.plus(WordErrorRate.evaluate("real words", "real words"));
        assertEquals(1, mixed.rate().orElseThrow()); assertEquals(1, mixed.silenceUtterances()); assertEquals(1, mixed.speechUtterances());
    }
    @Test void preservesSubstitutionDeletionInsertionCountsAndLongTotals() {
        var one = new WordErrorRate.Result(3, 3, 1, 1, 1);
        var result = CorpusWordErrorRate.evaluate(List.of(one, one));
        assertEquals(new CorpusWordErrorRate(2, 2, 6, 6, 2, 2, 2, 0), result);
        var large = new CorpusWordErrorRate(1, 1, Integer.MAX_VALUE, Integer.MAX_VALUE, 0, 0, 0, 0).plus(one);
        assertEquals(2147483650L, large.referenceWords());
    }
    @Test void rejectsInconsistentCountsAndOverflowInsteadOfPublishingWrappedStatistics() {
        assertThrows(IllegalArgumentException.class, () -> new CorpusWordErrorRate(0, 1, 1, 1, 0, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new CorpusWordErrorRate(1, 1, 2, 1, 0, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new CorpusWordErrorRate(1, 0, 0, 1, 0, 0, 1, 2));
        assertThrows(IllegalArgumentException.class, () -> new CorpusWordErrorRate(0, 0, 0, 1, 0, 0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new CorpusWordErrorRate(1, 1, 1, 2, 0, 0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new CorpusWordErrorRate(2, 2, 1, 1, 0, 0, 0, 0));
        var full = new CorpusWordErrorRate(Long.MAX_VALUE, 1, 1, 1, 0, 0, 0, 0);
        assertThrows(ArithmeticException.class, () -> full.plus(WordErrorRate.evaluate("", "")));
    }
}
