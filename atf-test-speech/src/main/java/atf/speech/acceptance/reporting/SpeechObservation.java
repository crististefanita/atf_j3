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
    private java.nio.file.Path observedRun;
    private List<AtfAssertion> comparisons = List.of();
    private final java.util.List<atf.reporting.model.ReportObservation.Artifact> artifacts = new java.util.ArrayList<>();
    private final java.util.List<atf.reporting.model.ReportObservation.Body> bodies = new java.util.ArrayList<>();

    public void record(String caseId, TranscriptAssessment assessment) throws IOException {
        if (!fields.isEmpty()) throw new IllegalStateException("One speech result per invocation");
        var actual = assessment.actual();
        var quality = assessment.edits();
        fields.put("Corpus case", caseId);
        fields.put("Recognition origin", actual.engine().origin().name());
        fields.put("Engine", actual.engine().engine() + " " + actual.engine().version() + " / " + actual.engine().model());
        fields.put("Language / task", "en / transcribe");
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
            fields.put("Run ID", evidence.artifactDirectory().getFileName().toString());
            fields.put("PCM format", "signed PCM16 / mono / 16000 Hz");
            fields.put("Audio bytes / frames", evidence.audio().bytes() + " / " + evidence.audio().frames());
            fields.put("CPU threads", Integer.toString(evidence.threads()));
            fields.put("VAD model", evidence.voiceActivity().modelName());
            fields.put("VAD SHA-256", evidence.voiceActivity().modelSha256());
            fields.put("VAD threshold", Double.toString(evidence.voiceActivity().threshold()));
            fields.put("VAD speech / silence / padding ms", evidence.voiceActivity().minimumSpeechMilliseconds() + " / "
                    + evidence.voiceActivity().minimumSilenceMilliseconds() + " / " + evidence.voiceActivity().speechPaddingMilliseconds());
            fields.put("ASR segment count", Integer.toString(evidence.segments().size()));
            fields.put("Segment clock", "original input / 10 ms native quantum / upper bound rounded up once");
            bodies.add(jsonBody("Runtime file SHA-256", evidence.runtimeSha256()));
            bodies.add(jsonBody("Original audio segments", evidence.segments()));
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
    public void recordPreparation(atf.speech.media.PreparedAudio prepared) throws IOException {
        if (observedRun == null) throw new IllegalStateException("Record recognition before media preparation");
        fields.put("Original media SHA-256", prepared.originalSha256());
        fields.put("Canonical media SHA-256", prepared.canonicalSha256());
        fields.put("Original media", prepared.original().toString());
        bodies.add(jsonBody("Media preparation / complete", prepared));
        save(observedRun);
        if (prepared.conversion().containsKey("artifacts")) {
            var file=java.nio.file.Path.of(prepared.conversion().get("artifacts")).resolve("conversion.json");
            artifacts.add(new atf.reporting.model.ReportObservation.Artifact("conversion.json",file.toUri(),atf.speech.audio.PcmWaveFile.sha256(file)));
        }
    }
    public atf.reporting.model.ReportObservation reportEvidence(String category, String recognitionSource) {
        var rows = new java.util.ArrayList<atf.reporting.model.ReportField>();
        rows.add(new atf.reporting.model.ReportField("Test category", category));
        rows.add(new atf.reporting.model.ReportField("Recognition source", recognitionSource));
        rows.add(new atf.reporting.model.ReportField("Speech result", fields.isEmpty() ? "not recorded by this invocation" : "recorded below"));
        fields.forEach((name, value) -> {
            if (!name.endsWith(" / complete")) rows.add(new atf.reporting.model.ReportField(name, value));
        });
        var completeBodies = new java.util.ArrayList<>(bodies);
        for (String name : List.of("Reference / complete", "Transcript / complete")) {
            if (fields.containsKey(name)) completeBodies.add(new atf.reporting.model.ReportObservation.Body(name, fields.get(name),
                    atf.reporting.model.ReportObservation.Format.TEXT));
        }
        return new atf.reporting.model.ReportObservation("Speech execution evidence", rows, completeBodies, artifacts);
    }
    private static atf.reporting.model.ReportObservation.Body jsonBody(String label, Object value) throws IOException {
        return new atf.reporting.model.ReportObservation.Body(label,
                new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(value),
                atf.reporting.model.ReportObservation.Format.JSON);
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
    /** A secondary receipt error cannot replace the decoder failure already owned by JUnit. */
    public void recordRejectedPreservingFailure(SpeechFailure failure) {
        try { recordRejected(failure); }
        catch (IOException diagnostic) {
            failure.addSuppressed(diagnostic);
            fields.put("Observation receipt persistence failure", diagnostic.toString());
            bodies.add(new atf.reporting.model.ReportObservation.Body("Receipt persistence failure", diagnostic.toString(),
                    atf.reporting.model.ReportObservation.Format.TEXT));
            if (observedRun != null) artifacts.add(new atf.reporting.model.ReportObservation.Artifact(
                    "Raw artifact location", observedRun.toUri(), ""));
        }
    }
    private void save(java.nio.file.Path directory) throws IOException {
        observedRun = directory;
        artifacts.clear();
        Files.writeString(directory.resolve("acceptance-observation.json"),
                new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(
                        Map.of("schemaVersion", 2, "fields", fields, "bodies", bodies)));
        for (String name : List.of("acceptance-observation.json", "request.json", "transcript.txt", "transcript.json",
                "process.stdout.log", "process.stderr.log", "version.stdout.log", "version.stderr.log", "failure.txt", "input.wav")) {
            var file = directory.resolve(name);
            if (Files.isRegularFile(file)) artifacts.add(new atf.reporting.model.ReportObservation.Artifact(name, file.toUri(),
                    atf.speech.audio.PcmWaveFile.sha256(file)));
        }
    }
}

