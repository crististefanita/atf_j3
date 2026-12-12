package atf.speech.acceptance.reporting.corpus;

/** Explicit evaluation coverage, independent of quality and renderer status. */
public record SpeechCorpusCoverage(long expected, long evaluated) {
    public SpeechCorpusCoverage {
        if (expected <= 0 || evaluated < 0 || evaluated > expected) throw new IllegalArgumentException("Invalid corpus evaluation coverage");
    }
    public long missing() { return expected - evaluated; }
    public boolean complete() { return missing() == 0; }
}
