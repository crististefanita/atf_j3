package atf.speech.quality;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.OptionalDouble;

/** Exact edit counts with the fixed diagonal/deletion/insertion tie-break and bounded primitive rows. */
public final class WordErrorRate {
    public static final String NORMALIZATION_POLICY = "EN_CASE_WHITESPACE_NFC_V1";
    public static final int MAX_WORDS = 10_000;
    public static final long MAX_ALIGNMENT_CELLS = 4_000_000L;
    public static final AlignmentBudget DEFAULT_BUDGET = new AlignmentBudget(MAX_WORDS, MAX_ALIGNMENT_CELLS);

    private WordErrorRate() { }

    public static Result evaluate(String reference, String hypothesis) {
        return evaluate(reference, hypothesis, DEFAULT_BUDGET);
    }

    public static Result evaluate(String reference, String hypothesis, AlignmentBudget budget) {
        return evaluate(reference, hypothesis, budget, false);
    }

    /** Exact alignment within the same work budget, using a band only when a full matrix cannot fit. */
    public static Result evaluateWithBoundedBand(String reference, String hypothesis, AlignmentBudget budget) {
        return evaluate(reference, hypothesis, budget, true);
    }

    private static Result evaluate(String reference, String hypothesis, AlignmentBudget budget, boolean allowBand) {
        Objects.requireNonNull(budget, "budget");
        String[] expected = words(reference, budget);
        String[] actual = words(hypothesis, budget);
        if (Arrays.equals(expected, actual)) return new Result(expected.length, actual.length, 0, 0, 0);
        if (expected.length == 0) return new Result(0, actual.length, 0, 0, actual.length);
        if (actual.length == 0) return new Result(expected.length, 0, 0, expected.length, 0);

        int radius = Math.max(expected.length, actual.length);
        boolean banded = (long) expected.length * actual.length > budget.maximumCells();
        if (banded) {
            long columns = budget.maximumCells() / expected.length;
            if (!allowBand || columns == 0) throw exceededBudget();
            radius = (int) ((columns - 1) / 2);
            if (radius < Math.abs(expected.length - actual.length)) throw exceededBudget();
        }
        var result = align(expected, actual, radius);
        // Every optimal path with cost at most the radius stays within this band.
        // This also retains the original tie-break among all optimal paths.
        if (banded && result.errors() > radius) throw exceededBudget();
        return result;
    }

    private static IllegalArgumentException exceededBudget() {
        return new IllegalArgumentException("Alignment exceeds the declared work budget");
    }

    private static Result align(String[] expected, String[] actual, int radius) {
        Row previous = new Row(actual.length + 1), current = new Row(actual.length + 1);
        int firstRowEnd = Math.min(actual.length, radius);
        for (int column = 0; column <= firstRowEnd; column++) previous.set(column, 0, 0, column);
        previous.end(firstRowEnd);
        for (int row = 1; row <= expected.length; row++) {
            int first = Math.max(1, row - radius);
            int last = Math.min(actual.length, row + radius);
            current.set(first - 1, 0, row <= radius ? row : Integer.MAX_VALUE, 0);
            current.end(last);
            for (int column = first; column <= last; column++) {
                int substitutions = previous.substitutions[column - 1]
                        + (expected[row - 1].equals(actual[column - 1]) ? 0 : 1);
                int deletions = previous.deletions[column - 1], insertions = previous.insertions[column - 1];
                int best = substitutions + deletions + insertions;
                if (previous.cost(column) + 1L < best) {
                    substitutions = previous.substitutions[column];
                    deletions = previous.deletions[column] + 1;
                    insertions = previous.insertions[column];
                    best = substitutions + deletions + insertions;
                }
                if (current.cost(column - 1) + 1L < best) {
                    substitutions = current.substitutions[column - 1];
                    deletions = current.deletions[column - 1];
                    insertions = current.insertions[column - 1] + 1;
                }
                current.set(column, substitutions, deletions, insertions);
            }
            Row swap = previous; previous = current; current = swap;
        }
        int last = actual.length;
        return new Result(expected.length, actual.length, previous.substitutions[last], previous.deletions[last], previous.insertions[last]);
    }

    private static String[] words(String value, AlignmentBudget budget) {
        String normalized = Normalizer.normalize(Objects.requireNonNull(value, "text"), Normalizer.Form.NFC)
                .toLowerCase(Locale.ROOT).strip();
        String[] words = normalized.isEmpty() ? new String[0] : normalized.split("\\s+");
        if (words.length > budget.maximumWords()) throw new IllegalArgumentException("Transcript exceeds the declared word budget");
        return words;
    }

    /** Exactly two reusable rows; no per-cell objects and no transcript trimming. */
    private static final class Row {
        private final int[] substitutions, deletions, insertions;
        private Row(int size) { substitutions = new int[size]; deletions = new int[size]; insertions = new int[size]; }
        private void end(int last) {
            if (last + 1 < substitutions.length) set(last + 1, 0, Integer.MAX_VALUE, 0);
        }
        private int cost(int column) { return substitutions[column] + deletions[column] + insertions[column]; }
        private void set(int column, int s, int d, int i) { substitutions[column] = s; deletions[column] = d; insertions[column] = i; }
    }

    public record Result(int referenceWords, int hypothesisWords, int substitutions, int deletions, int insertions) {
        public Result {
            if (referenceWords < 0 || hypothesisWords < 0 || substitutions < 0 || deletions < 0 || insertions < 0
                    || (long) substitutions + deletions > referenceWords
                    || (long) referenceWords - deletions + insertions != hypothesisWords
                    || (long) substitutions + deletions + insertions > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("Inconsistent word edit counts");
            }
        }
        public int errors() { return substitutions + deletions + insertions; }
        /** Silence has no denominator; insertions remain explicit. Rates may exceed one. */
        public OptionalDouble rate() {
            return referenceWords == 0 ? OptionalDouble.empty() : OptionalDouble.of((double) errors() / referenceWords);
        }
    }
}