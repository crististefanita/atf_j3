package atf.speech.quality;

/** Explicit evaluation resource policy. A cell limit is work, not an audio duration limit. */
public record AlignmentBudget(int maximumWords, long maximumCells) {
    public AlignmentBudget {
        if (maximumWords < 1 || maximumWords > Integer.MAX_VALUE / 2 || maximumCells < 0) {
            throw new IllegalArgumentException("Invalid alignment resource budget");
        }
    }
}
