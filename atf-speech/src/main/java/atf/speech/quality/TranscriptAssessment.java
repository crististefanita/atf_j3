package atf.speech.quality;

import atf.speech.Transcript;
import java.util.Objects;

/** One immutable evaluation; report projections must reuse its verdict rather than compare text again. */
public final class TranscriptAssessment {
    private final String reference;
    private final Transcript actual;
    private final WordErrorRate.Result edits;
    private final double maximumWer;
    private final AlignmentBudget alignmentBudget;
    private final boolean accepted;

    private TranscriptAssessment(String reference, Transcript actual, double maximumWer, AlignmentBudget budget, boolean allowBand) {
        if (!Double.isFinite(maximumWer) || maximumWer < 0) throw new IllegalArgumentException("WER threshold must be finite and non-negative");
        this.reference = Objects.requireNonNull(reference);
        this.actual = Objects.requireNonNull(actual);
        this.maximumWer = maximumWer;
        alignmentBudget = Objects.requireNonNull(budget, "budget");
        edits = allowBand ? WordErrorRate.evaluateWithBoundedBand(reference, actual.text(), alignmentBudget)
                : WordErrorRate.evaluate(reference, actual.text(), alignmentBudget);
        accepted = edits.rate().isPresent() ? edits.rate().orElseThrow() <= maximumWer : edits.insertions() == 0;
    }
    public static TranscriptAssessment evaluate(String reference, Transcript actual, double maximumWer) {
        return evaluate(reference, actual, maximumWer, WordErrorRate.DEFAULT_BUDGET);
    }
    public static TranscriptAssessment evaluate(String reference, Transcript actual, double maximumWer, AlignmentBudget budget) {
        return new TranscriptAssessment(reference, actual, maximumWer, budget, false);
    }
    public static TranscriptAssessment evaluateWithBoundedBand(String reference, Transcript actual, double maximumWer) {
        return new TranscriptAssessment(reference, actual, maximumWer, WordErrorRate.DEFAULT_BUDGET, true);
    }
    public AlignmentBudget alignmentBudget() { return alignmentBudget; }
    public String reference() { return reference; }
    public Transcript actual() { return actual; }
    public WordErrorRate.Result edits() { return edits; }
    public double maximumWer() { return maximumWer; }
    public boolean accepted() { return accepted; }
}
