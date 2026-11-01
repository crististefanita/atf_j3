package atf.speech.acceptance.reporting;

import atf.speech.SpeechFailure;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.quality.WordErrorRate;
import atf.reporting.contract.AtfAssertion;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Invocation-owned observations; public comparisons reuse the domain assessment's existing verdict. */
public final class SpeechObservation {
    private final Map<String, String> fields = new LinkedHashMap<>();
    private enum Outcome { NOT_RECORDED, RESULT, REJECTED }
    private Outcome outcome = Outcome.NOT_RECORDED;
    private final ObservationReceiptStore receipts = new ObservationReceiptStore();
    private atf.speech.media.PreparedAudio preparation;
    private atf.speech.media.streaming.MediaStreamEvidence streamingMedia;
    private java.nio.file.Path observedRun;
    private List<AtfAssertion> comparisons = List.of();
    private final java.util.List<atf.reporting.model.ReportObservation.Artifact> artifacts = new java.util.ArrayList<>();
    private final java.util.List<atf.reporting.model.ReportObservation.Body> bodies = new java.util.ArrayList<>();

    public void record(String caseId, TranscriptAssessment assessment) throws IOException {
        if (hasOutcome()) throw new IllegalStateException("One speech result per invocation");
        outcome = Outcome.RESULT;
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
        fields.put("WER maximum words", Integer.toString(assessment.alignmentBudget().maximumWords()));
        fields.put("WER maximum cells", Long.toString(assessment.alignmentBudget().maximumCells()));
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
        } else if (observedRun != null) save(observedRun);
    }
    public void recordPreparation(atf.speech.media.PreparedAudio prepared) throws IOException {
        if (preparation != null) throw new IllegalStateException("One preparation per invocation");
        preparation = java.util.Objects.requireNonNull(prepared);
        MediaObservationProjection.append(prepared, fields, bodies);
        save(observedRun != null ? observedRun : prepared.evidence().artifactDirectory());
    }
    /** Quality scenarios reuse the existing assessment; lifecycle scenarios publish metadata without inventing a quality PASS. */
    public void recordStreaming(String caseId, TranscriptAssessment assessment, atf.speech.streaming.StreamingTranscript result) throws IOException {
        if (!assessment.actual().equals(result.transcript())) throw new IllegalArgumentException("Assessment belongs to another streaming result");
        record(caseId, assessment); appendStream(result);
    }
    public void recordStreamContract(atf.speech.streaming.StreamingTranscript result) throws IOException {
        if (hasOutcome()) throw new IllegalStateException("One speech result per invocation");
        outcome = Outcome.RESULT;
        fields.put("Recognition origin", result.transcript().engine().origin().name());
        fields.put("Engine", result.transcript().engine().engine() + " " + result.transcript().engine().version() + " / " + result.transcript().engine().model());
        fields.put("Transcript / complete", result.transcript().text());
        fields.put("Quality assessment", "Not assessed by this lifecycle/latency scenario; strict native quality gate is separate");
        appendStream(result);
    }
    private void appendStream(atf.speech.streaming.StreamingTranscript result) throws IOException {
        var evidence = result.evidence();
        fields.put("Stream engine owner", evidence.engineId()); fields.put("Stream session", evidence.sessionId());
        fields.put("Stream profile SHA-256", evidence.profileSha256()); fields.put("Stream state", "FINAL / explicit finish / no replay");
        fields.put("Original PCM samples", Long.toString(evidence.inputSamples())); fields.put("Original PCM SHA-256", evidence.pcmSha256());
        fields.put("Source frames", Integer.toString(evidence.frameCount()));
        fields.put("Context prefix / EOF padding samples", evidence.prefixSamples() + " / " + evidence.flushSamples());
        fields.put("Worker startup / ready wall", evidence.readyWall().toString()); fields.put("Session wall", evidence.sessionWall().toString());
        fields.put("Finish wall / includes final formatting", evidence.finalFlushWall().toString()); fields.put("Final formatting wall", evidence.formattingWall().toString());
        fields.put("First non-empty partial", evidence.firstPartial().map(Object::toString).orElse("none / no speech emitted"));
        fields.put("Final formatting policy", evidence.finalTextMode() + " / terminal mark only if missing; original word boundaries preserved");
        fields.put("Worker artifacts / external", evidence.directory().getParent().toString());
        bodies.add(new atf.reporting.model.ReportObservation.Body("Raw ASR / complete", result.rawText(), atf.reporting.model.ReportObservation.Format.TEXT));
        var pins = new java.util.TreeMap<String, String>();
        evidence.artifactSha256().forEach((name, hash) -> pins.put(name.equals("TOKENS") ? "ASR vocabulary" : name, hash));
        bodies.add(jsonBody("Streaming artifact SHA-256", pins));
        save(evidence.directory());
    }
    public void recordReplay(atf.speech.streaming.StreamingReplayResult replay) throws IOException {
        if (!replay.result().evidence().sessionId().equals(fields.get("Stream session")))
            throw new IllegalArgumentException("Record the matching streaming result before replay timing");
        if (fields.containsKey("File replay mode")) throw new IllegalStateException("One replay per invocation");
        fields.put("File replay mode", replay.replay().name());
        fields.put("Source WAV SHA-256", replay.inputSnapshot().sha256());
        fields.put("Source WAV snapshot / external", replay.inputSnapshot().path().toString());
        fields.put("Replay audio duration", replay.inputSnapshot().duration().toString());
        fields.put("Replay wall / after OPEN through finish receipt", replay.replayWall().toString());
        fields.put("EOF tail / from original sample availability", replay.eofTail().map(Object::toString).orElse("not measured / accelerated replay"));
        save(observedRun);
        artifacts.add(new atf.reporting.model.ReportObservation.Artifact("Verified source WAV snapshot", replay.inputSnapshot().path().toUri(), replay.inputSnapshot().sha256()));
    }
    public boolean hasOutcome() { return outcome != Outcome.NOT_RECORDED; }
    public void recordMediaStream(atf.speech.media.streaming.StreamingMediaResult result) throws IOException {
        if (!result.stream().evidence().sessionId().equals(fields.get("Stream session")))
            throw new IllegalArgumentException("Record the matching streaming result before media evidence");
        if (streamingMedia != null) throw new IllegalStateException("One streaming media source per invocation");
        streamingMedia = result.media();
        StreamingMediaObservationProjection.append(result, fields, bodies); save(observedRun);
    }
    public atf.reporting.model.ReportObservation reportEvidence(String category, String recognitionSource) {
        var rows = new java.util.ArrayList<atf.reporting.model.ReportField>();
        rows.add(new atf.reporting.model.ReportField("Test category", category));
        rows.add(new atf.reporting.model.ReportField("Recognition source", recognitionSource));
        rows.add(new atf.reporting.model.ReportField("Speech result", hasOutcome() ? "recorded below" : preparation == null ? "not recorded by this invocation" : "not executed / preparation only"));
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
                atf.speech.json.SpeechJsonWriter.write(value),
                atf.reporting.model.ReportObservation.Format.JSON);
    }
    public List<AtfAssertion> comparisons() { return comparisons; }
    public Map<String, String> fields() { return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(fields)); }
    public void recordRejected(SpeechFailure failure) throws IOException {
        if (hasOutcome()) throw new IllegalStateException("One speech result per invocation");
        outcome = Outcome.REJECTED;
        fields.put("Rejected native result / category", failure.kind().name());
        fields.put("Rejected native result / diagnostic", failure.getMessage());
        if (failure.artifactDirectory().isPresent()) {
            var path = failure.artifactDirectory().orElseThrow();
            fields.put("Rejected result / full raw artifacts", path.toString());
            save(path);
        } else if (observedRun != null) save(observedRun);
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
        artifacts.addAll(receipts.persist(directory, fields, bodies, preparation, streamingMedia));
    }
}
