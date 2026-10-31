package atf.speech.acceptance.reporting;

import atf.speech.SpeechFailure;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.quality.WordErrorRate;
import atf.reporting.contract.AtfAssertion;
import java.io.IOException;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Invocation-owned observations; public comparisons reuse the domain assessment's existing verdict. */
public final class SpeechObservation {
    private final Map<String, String> fields = new LinkedHashMap<>();
    private List<AtfAssertion> comparisons = List.of();

    public void record(String caseId, TranscriptAssessment assessment) throws IOException {
        if (!fields.isEmpty()) throw new IllegalStateException("One speech result per invocation");
        var actual = assessment.actual();
        var quality = assessment.edits();
        fields.put("Corpus case", caseId);
        fields.put("Reference / complete", assessment.reference());
        fields.put("Transcript / complete", actual.text());
        fields.put("WER policy", WordErrorRate.NORMALIZATION_POLICY);
        fields.put("WER reference words", Integer.toString(quality.referenceWords()));
        fields.put("WER edits S / D / I", quality.substitutions() + " / " + quality.deletions() + " / " + quality.insertions());
        fields.put("WER maximum", Double.toString(assessment.maximumWer()));
        fields.put("WER rate", quality.rate().isPresent() ? Double.toString(quality.rate().orElseThrow()) : "undefined / empty reference");
        comparisons = List.of(new AtfAssertion("Transcript / WER <= " + assessment.maximumWer()
                + "; S/D/I=" + quality.substitutions() + "/" + quality.deletions() + "/" + quality.insertions()
                + "; reference words=" + quality.referenceWords(), assessment.reference(), actual.text(), assessment.accepted()));
        if (actual.evidence().isPresent()) {
            var evidence = actual.evidence().orElseThrow();
            fields.put("Audio SHA-256", evidence.audio().sha256());
            fields.put("Model SHA-256", evidence.modelSha256());
            fields.put("Engine", actual.engine().engine() + " " + actual.engine().version() + " / " + actual.engine().model());
            fields.put("Audio duration", evidence.audio().duration().toString());
            fields.put("Validation / snapshot wall", evidence.validation().toString());
            fields.put("Version probe wall", evidence.versionProbe().toString());
            fields.put("Native process wall / includes cold model load", evidence.process().toString());
            fields.put("JSON validation wall", evidence.parsing().toString());
            fields.put("Adapter total wall", evidence.total().toString());
            fields.put("Full artifacts / external", evidence.artifactDirectory().toString());
            save(evidence.artifactDirectory());
        }
    }
    public List<AtfAssertion> comparisons() { return comparisons; }
    public Map<String, String> fields() { return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(fields)); }
    public void recordRejected(SpeechFailure failure) throws IOException {
        if (!fields.isEmpty()) throw new IllegalStateException("One speech result per invocation");
        fields.put("Rejected native result / category", failure.kind().name());
        fields.put("Rejected native result / diagnostic", failure.getMessage());
        if (failure.artifactDirectory().isPresent()) {
            var path = failure.artifactDirectory().orElseThrow();
            fields.put("Rejected result / full raw artifacts", path.toString());
            save(path);
        }
    }
    private void save(java.nio.file.Path directory) throws IOException {
        Files.writeString(directory.resolve("acceptance-observation.json"),
                new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(fields));
    }
}

