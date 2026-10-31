package atf.speech.quality;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.OptionalDouble;

/** Minimum edit counts under a fixed, conservative case/whitespace normalization policy. */
public final class WordErrorRate {
    public static final String NORMALIZATION_POLICY = "EN_CASE_WHITESPACE_NFC_V1";
    public static final int MAX_WORDS = 10_000;
    public static final long MAX_ALIGNMENT_CELLS = 4_000_000L;

    private WordErrorRate() { }

    public static Result evaluate(String reference, String hypothesis) {
        String[] expected = words(reference);
        String[] actual = words(hypothesis);
        if ((long) expected.length * actual.length > MAX_ALIGNMENT_CELLS) {
            throw new IllegalArgumentException("Alignment exceeds the baseline work budget");
        }
        Edits[] previous = new Edits[actual.length + 1];
        for (int column = 0; column <= actual.length; column++) previous[column] = new Edits(0, 0, column);
        for (int row = 1; row <= expected.length; row++) {
            Edits[] current = new Edits[actual.length + 1];
            current[0] = new Edits(0, row, 0);
            for (int column = 1; column <= actual.length; column++) {
                Edits diagonal = previous[column - 1];
                Edits best = expected[row - 1].equals(actual[column - 1]) ? diagonal
                        : new Edits(diagonal.substitutions + 1, diagonal.deletions, diagonal.insertions);
                Edits above = previous[column];
                Edits deletion = new Edits(above.substitutions, above.deletions + 1, above.insertions);
                if (deletion.count() < best.count()) best = deletion;
                Edits left = current[column - 1];
                Edits insertion = new Edits(left.substitutions, left.deletions, left.insertions + 1);
                if (insertion.count() < best.count()) best = insertion;
                current[column] = best;
            }
            previous = current;
        }
        Edits edits = previous[actual.length];
        return new Result(expected.length, actual.length, edits.substitutions, edits.deletions, edits.insertions);
    }

    private static String[] words(String value) {
        String normalized = Normalizer.normalize(Objects.requireNonNull(value, "text"), Normalizer.Form.NFC)
                .toLowerCase(Locale.ROOT).strip();
        String[] words = normalized.isEmpty() ? new String[0] : normalized.split("\\s+");
        if (words.length > MAX_WORDS) throw new IllegalArgumentException("Transcript exceeds the baseline word budget");
        return words;
    }

    private record Edits(int substitutions, int deletions, int insertions) {
        int count() { return substitutions + deletions + insertions; }
    }

    public record Result(int referenceWords, int hypothesisWords, int substitutions, int deletions, int insertions) {
        public Result {
            if (referenceWords < 0 || hypothesisWords < 0 || substitutions < 0 || deletions < 0 || insertions < 0
                    || substitutions + deletions > referenceWords || referenceWords - deletions + insertions != hypothesisWords) {
                throw new IllegalArgumentException("Inconsistent word edit counts");
            }
        }
        public int errors() { return substitutions + deletions + insertions; }
        /** Silence has no WER denominator; inspect insertion count independently. Rates may exceed one. */
        public OptionalDouble rate() {
            return referenceWords == 0 ? OptionalDouble.empty() : OptionalDouble.of((double) errors() / referenceWords);
        }
    }
}
