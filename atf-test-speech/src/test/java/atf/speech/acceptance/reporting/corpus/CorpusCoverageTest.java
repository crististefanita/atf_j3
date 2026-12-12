package atf.speech.acceptance.reporting.corpus;

import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.quality.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class CorpusCoverageTest {
    @TempDir Path root;
    @Test void partialEvaluationCannotLookLikeCompleteCorpusAcceptance() throws Exception {
        var totals = CorpusWordErrorRate.evaluate(List.of(WordErrorRate.evaluate("independent reference", "different words")));
        var observation = new SpeechObservation();
        observation.recordCorpusSummary("fixture", "DERIVED / DTO fixture; no ASR", Map.of("ALL / correlated variants", totals), new SpeechCorpusCoverage(48, 1), root);
        assertEquals("INCOMPLETE / partial rates only", observation.fields().get("Corpus evaluation completeness"));
        assertEquals("48 / 1 / 47", observation.fields().get("Corpus cases expected / evaluated / missing"));
        assertTrue(observation.comparisons().isEmpty());
    }
    @Test void coverageMustAgreeWithEvaluatedTotalsBeforeRecordingOutcome() {
        var observation = new SpeechObservation();
        assertThrows(IllegalArgumentException.class, () -> observation.recordCorpusSummary("fixture", "DERIVED",
                Map.of("ALL / correlated variants", CorpusWordErrorRate.empty()), new SpeechCorpusCoverage(48, 1), root));
        assertFalse(observation.hasOutcome());
        assertThrows(IllegalArgumentException.class, () -> new SpeechCorpusCoverage(0, 0));
        assertThrows(IllegalArgumentException.class, () -> new SpeechCorpusCoverage(1, 2));
    }
    @Test void legacyCallerKeepsUnknownExpectedCountInsteadOfInventingCompletion() throws Exception {
        var observation = new SpeechObservation();
        observation.recordCorpusSummary("fixture", "DERIVED", Map.of("ALL / correlated variants", CorpusWordErrorRate.empty()), root);
        assertEquals("UNKNOWN / expected count not supplied", observation.fields().get("Corpus evaluation completeness"));
    }
    @Test void zeroResultsRetainMissingCasesAndUndefinedRate() throws Exception {
        var observation = new SpeechObservation();
        observation.recordCorpusSummary("fixture", "DERIVED / no inference", Map.of("ALL / correlated variants", CorpusWordErrorRate.empty()),
                new SpeechCorpusCoverage(48, 0), root);
        assertEquals("48 / 0 / 48", observation.fields().get("Corpus cases expected / evaluated / missing"));
        assertEquals("INCOMPLETE / partial rates only", observation.fields().get("Corpus evaluation completeness"));
        assertTrue(observation.reportEvidence("fixture", "DERIVED").bodies().getFirst().text().contains("null"));
    }
}
