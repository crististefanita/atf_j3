package atf.speech.quality;

import java.util.Collection;
import java.util.Objects;
import java.util.OptionalDouble;

/** Exact corpus edit totals. Micro-WER uses summed edits/words; per-clip gates remain independent. */
public record CorpusWordErrorRate(long utterances, long speechUtterances, long referenceWords, long hypothesisWords,
                                  long substitutions, long deletions, long insertions, long silenceInsertions) {
    public CorpusWordErrorRate {
        if (utterances < 0 || speechUtterances < 0 || speechUtterances > utterances || referenceWords < speechUtterances || hypothesisWords < 0
                || substitutions < 0 || deletions < 0 || insertions < 0 || silenceInsertions < 0 || silenceInsertions > insertions
                || Math.addExact(substitutions, deletions) > referenceWords
                || Math.addExact(referenceWords - deletions, insertions) != hypothesisWords
                || utterances == 0 && hypothesisWords != 0
                || speechUtterances == utterances && silenceInsertions != 0
                || speechUtterances == 0 && silenceInsertions != insertions
                || (speechUtterances == 0) != (referenceWords == 0)) throw new IllegalArgumentException("Inconsistent corpus edit counts");
        Math.addExact(Math.addExact(substitutions, deletions), insertions);
    }
    public static CorpusWordErrorRate empty() { return new CorpusWordErrorRate(0, 0, 0, 0, 0, 0, 0, 0); }
    public static CorpusWordErrorRate evaluate(Collection<WordErrorRate.Result> results) {
        var sum = empty(); for (var result : Objects.requireNonNull(results)) sum = sum.plus(result); return sum;
    }
    public CorpusWordErrorRate plus(WordErrorRate.Result result) {
        Objects.requireNonNull(result);
        return new CorpusWordErrorRate(Math.addExact(utterances, 1), Math.addExact(speechUtterances, result.referenceWords() > 0 ? 1 : 0),
                Math.addExact(referenceWords, result.referenceWords()), Math.addExact(hypothesisWords, result.hypothesisWords()),
                Math.addExact(substitutions, result.substitutions()), Math.addExact(deletions, result.deletions()),
                Math.addExact(insertions, result.insertions()), Math.addExact(silenceInsertions, result.referenceWords() == 0 ? result.insertions() : 0));
    }
    public long errors() { return Math.addExact(Math.addExact(substitutions, deletions), insertions); }
    public OptionalDouble rate() { return referenceWords == 0 ? OptionalDouble.empty() : OptionalDouble.of((double) errors() / referenceWords); }
    public long silenceUtterances() { return utterances - speechUtterances; }
}
