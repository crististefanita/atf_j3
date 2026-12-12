package atf.speech.quality;

import atf.speech.EngineIdentity;
import atf.speech.Transcript;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class WordErrorRateOracleTest {
    @Test void primitiveRowsMatchAnIndependentFullMatrixAndBacktrackingOracle() {
        List<String> inputs = new ArrayList<>(List.of(""));
        for (int length = 1; length <= 5; length++) {
            for (int mask = 0; mask < 1 << length; mask++) {
                var words = new ArrayList<String>();
                for (int index = 0; index < length; index++) words.add((mask & 1 << index) == 0 ? "a" : "b");
                inputs.add(String.join(" ", words));
            }
        }
        for (String reference : inputs) for (String actual : inputs) {
            assertEquals(oracle(reference, actual), WordErrorRate.evaluate(reference, actual), reference + " -> " + actual);
        }
        assertEquals(63 * 63, inputs.size() * inputs.size());
    }

    @Test void identicalLongTextsAndEmptySidesNeedNoAlignmentCells() {
        String text = "word ".repeat(2001);
        assertEquals(0, WordErrorRate.evaluate(text, text).errors());
        var budget = new AlignmentBudget(20_000, 0);
        String longer = "word ".repeat(15_000);
        assertEquals(0, WordErrorRate.evaluate(longer, longer, budget).errors());
        assertEquals(15_000, WordErrorRate.evaluate("", longer, budget).insertions());
        assertEquals(15_000, WordErrorRate.evaluate(longer, "", budget).deletions());
        assertThrows(IllegalArgumentException.class, () -> WordErrorRate.evaluate(longer, longer));
    }

    @Test void explicitResourcePolicyCanEvaluateAChangedLongTranscriptWithoutTruncation() {
        String reference = "word ".repeat(2000) + "fifteen";
        String actual = "word ".repeat(2000) + "fifty";
        assertThrows(IllegalArgumentException.class, () -> WordErrorRate.evaluate(reference, actual));
        var budget = new AlignmentBudget(3000, 5_000_000);
        var transcript = new Transcript(actual, new EngineIdentity("oracle-fixture", "1", "none", EngineIdentity.Origin.TEST_FIXTURE));
        var assessment = TranscriptAssessment.evaluate(reference, transcript, 0, budget);
        assertEquals(1, assessment.edits().substitutions());
        assertEquals(2001, assessment.edits().referenceWords());
        assertSame(budget, assessment.alignmentBudget());
        assertFalse(assessment.accepted());
    }

    @Test void bandedAlignmentPreservesExactTiesWithinTheDeclaredCellBudget() {
        String left = "a b ".repeat(27) + "a word b";
        String right = "b a ".repeat(27) + "b new word a";
        var band = new AlignmentBudget(100, 600);
        assertThrows(IllegalArgumentException.class, () -> WordErrorRate.evaluate(left, right, band));
        assertEquals(oracle(left, right), WordErrorRate.evaluateWithBoundedBand(left, right, band));
        assertThrows(IllegalArgumentException.class,
                () -> WordErrorRate.evaluateWithBoundedBand(left, "different ".repeat(57), band));
    }

    @Test void bandedAlignmentMatchesAnIndependentOracleForRepeatedAndUnevenSequences() {
        var random = new java.util.Random(17);
        for (int trial = 0; trial < 100; trial++) {
            var reference = new ArrayList<String>();
            for (int word = 0; word < 40; word++) reference.add(String.valueOf((char) ('a' + random.nextInt(4))));
            var hypothesis = new ArrayList<>(reference);
            hypothesis.remove(random.nextInt(hypothesis.size()));
            hypothesis.add(random.nextInt(hypothesis.size()), "b");
            hypothesis.set(random.nextInt(hypothesis.size()), "e");
            String left = String.join(" ", reference), right = String.join(" ", hypothesis);
            var budget = new AlignmentBudget(100, 360);
            assertEquals(oracle(left, right), WordErrorRate.evaluateWithBoundedBand(left, right, budget));
        }
    }


    @Test void invalidBudgetsAndOverflowingPublicCountsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new AlignmentBudget(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new AlignmentBudget(1, -1));
        assertThrows(IllegalArgumentException.class, () -> new AlignmentBudget(Integer.MAX_VALUE, 1));
        assertThrows(IllegalArgumentException.class, () -> new WordErrorRate.Result(Integer.MAX_VALUE, 1, Integer.MAX_VALUE, 1, 1));
    }

    /** Separate distance matrix and reverse trace, rather than copying the production forward edit-state algorithm. */
    private static WordErrorRate.Result oracle(String reference, String hypothesis) {
        String[] left = reference.isEmpty() ? new String[0] : reference.split(" ");
        String[] right = hypothesis.isEmpty() ? new String[0] : hypothesis.split(" ");
        int[][] cost = new int[left.length + 1][right.length + 1];
        for (int i = 0; i <= left.length; i++) cost[i][0] = i;
        for (int j = 0; j <= right.length; j++) cost[0][j] = j;
        for (int i = 1; i <= left.length; i++) for (int j = 1; j <= right.length; j++) {
            int diagonal = cost[i - 1][j - 1] + (left[i - 1].equals(right[j - 1]) ? 0 : 1);
            cost[i][j] = Math.min(diagonal, Math.min(cost[i - 1][j] + 1, cost[i][j - 1] + 1));
        }
        int i = left.length, j = right.length, s = 0, d = 0, in = 0;
        while (i > 0 || j > 0) {
            int mismatch = i > 0 && j > 0 && left[i - 1].equals(right[j - 1]) ? 0 : 1;
            if (i > 0 && j > 0 && cost[i][j] == cost[i - 1][j - 1] + mismatch) { s += mismatch; i--; j--; }
            else if (i > 0 && cost[i][j] == cost[i - 1][j] + 1) { d++; i--; }
            else { in++; j--; }
        }
        return new WordErrorRate.Result(left.length, right.length, s, d, in);
    }
}
