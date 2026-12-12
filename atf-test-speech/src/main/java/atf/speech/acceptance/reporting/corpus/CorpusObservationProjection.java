package atf.speech.acceptance.reporting.corpus;

import atf.reporting.model.ReportObservation;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.quality.CorpusWordErrorRate;
import java.io.IOException;
import java.util.*;

/** Corpus panels by declared family; the complete sorted artifact remains independent of presentation. */
public final class CorpusObservationProjection {
    private CorpusObservationProjection() { }
    private record Totals(CorpusWordErrorRate edits, Double microWer) { }
    public record Summary(Map<String, Object> groups, List<ReportObservation.Body> bodies) {
        public Summary { groups = Collections.unmodifiableSortedMap(new TreeMap<>(groups)); bodies = List.copyOf(bodies); }
    }
    public static Summary create(Map<String, CorpusWordErrorRate> groups) throws IOException {
        var complete = new TreeMap<String, Object>();
        var sections = new TreeMap<String, Map<String, Object>>();
        groups.forEach((label, sum) -> {
            var value = new Totals(sum, sum.rate().isPresent() ? sum.rate().orElseThrow() : null);
            complete.put(label, value);
            String family = label.split(" / ", 2)[0];
            sections.computeIfAbsent(family, ignored -> new TreeMap<>()).put(label, value);
        });
        var bodies = new ArrayList<ReportObservation.Body>();
        for (var section : sections.entrySet()) bodies.add(new ReportObservation.Body("Corpus micro-WER / " + section.getKey(),
                SpeechJsonWriter.write(section.getValue()), ReportObservation.Format.JSON));
        return new Summary(complete, bodies);
    }
}
