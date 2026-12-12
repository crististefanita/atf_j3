package atf.speech.tests.component.evidence;

import atf.speech.EngineIdentity;
import atf.speech.Transcript;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.audio.PcmWaveFile;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.quality.WordErrorRate;
import atf.speech.tests.support.SpeechComponentTest;
import atf.speech.tests.support.corpora.LibriSpeechCorpus;
import atf.speech.tests.support.corpora.LibriSpeechCorpus.Sample;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.stream.Stream;

/** Explicit audit of local receipts from the pinned production WASM worker. */
@SpeechComponentTest(source = "LOCAL_WASM_RECEIPT / independent LibriSpeech development transcripts; strict 0.15 quality gate")
@EnabledIfSystemProperty(named = "atf.speech.librispeech.receipts", matches = ".+")
public class LibriSpeechInferenceEvidenceComponentTest {
    static Stream<Sample> samples() throws IOException {
        return LibriSpeechCorpus.load().samples().stream();
    }

    @ParameterizedTest(name = "{0}: exact WASM receipt and unchanged quality gate")
    @MethodSource("samples")
    void auditsProductionWorkerAgainstThePublishedTranscript(Sample sample, RecordedAssertions checks,
                                                               SpeechObservation observation) throws Exception {
        var dataset = LibriSpeechCorpus.load();
        var pcm = PcmWaveFile.inspect(dataset.audio(sample), 1_000_000, Duration.ofSeconds(30));
        var directory = Path.of(System.getProperty("atf.speech.librispeech.receipts")).resolve(sample.id());
        JsonNode receipt = read(directory.resolve("result.json"));
        JsonNode site = read(Path.of(System.getProperty("atf.speech.librispeech.site")).resolve("manifest.json"));
        String transcript = receipt.path("final").asText();
        var actual = new Transcript(transcript, new EngineIdentity("sherpa-onnx-wasm", "1.13.5",
                site.path("upstream").path("model").asText(), EngineIdentity.Origin.LOCAL_INFERENCE));
        var assessment = TranscriptAssessment.evaluate(sample.reference(), actual, sample.maximumWer());
        observation.record(sample.id(), assessment);
        observation.recordSupportingArtifact("Pinned corpus manifest", dataset.manifestPath());
        observation.recordSupportingArtifact("Local WASM inference receipt", directory.resolve("result.json"));
        observation.recordSupportingArtifact("Full transcript TXT", directory.resolve("transcriere.txt"));

        checks.equals("Receipt references the exact pinned PCM bytes", pcm.sha256(), receipt.path("fixtureSha256").asText());
        checks.equals("All original PCM samples reached the worker", pcm.frames(), receipt.path("acknowledged").asLong(-1));
        checks.equals("Final sample count excludes decoder padding", pcm.frames(), receipt.path("samples").asLong(-1));
        checks.equals("Receipt uses the built production site identity", site.path("identity").asText(), receipt.path("identity").asText());
        checks.equals("TXT preserves the complete final transcript", transcript, Files.readString(directory.resolve("transcriere.txt")));
        checks.isTrue("Worker emitted incremental revisions", !receipt.path("revisions").isEmpty());
        checks.isTrue("Revision positions are monotonic and within source PCM",
                sourceTimeline(receipt.path("revisions"), pcm.frames()));
        checks.isTrue("STOP remains within the unchanged five-second deadline",
                receipt.path("stopToFinalMs").asDouble(Double.MAX_VALUE) <= 5000);
        checks.equals("The preregistered WER ceiling remains 0.15", 0.15, assessment.maximumWer());
        checks.isTrue("Strict WER " + assessment.edits().rate().orElseThrow() + "; S/D/I="
                + assessment.edits().substitutions() + "/" + assessment.edits().deletions() + "/"
                + assessment.edits().insertions() + " <= " + assessment.maximumWer(), assessment.accepted());
    }

    @Test
    void reconcilesStrictAggregateWithoutReplacingPerUtteranceGates(RecordedAssertions checks) throws Exception {
        var dataset = LibriSpeechCorpus.load();
        var site = read(Path.of(System.getProperty("atf.speech.librispeech.site")).resolve("manifest.json"));
        String model = site.path("upstream").path("model").asText();
        var totals = Counts.empty();
        var partitions = new HashMap<String, Counts>();
        for (Sample sample : dataset.samples()) {
            Path directory = Path.of(System.getProperty("atf.speech.librispeech.receipts")).resolve(sample.id());
            JsonNode receipt = read(directory.resolve("result.json"));
            var actual = new Transcript(receipt.path("final").asText(), new EngineIdentity(
                    "sherpa-onnx-wasm", "1.13.5", model, EngineIdentity.Origin.LOCAL_INFERENCE));
            var assessment = TranscriptAssessment.evaluate(sample.reference(), actual, sample.maximumWer());
            checks.isTrue(sample.id() + " passes its own unchanged per-utterance gate", assessment.accepted());
            totals = totals.plus(assessment.edits());
            partitions.merge(sample.split(), Counts.of(assessment.edits()), Counts::plus);
        }

        checks.equals("All six independently pinned utterances were scored", 6L, totals.evaluations());
        checks.equals("Aggregate reference word count", 144L, totals.referenceWords());
        checks.equals("Aggregate substitutions/deletions/insertions", "11/0/0", totals.editSummary());
        checks.equals("Aggregate strict WER", 11.0 / 144, totals.rate());
        checks.equals("Clean development word count", 75L, partitions.get("clean/validation").referenceWords());
        checks.equals("Clean development strict WER", 3.0 / 75, partitions.get("clean/validation").rate());
        checks.equals("Other development word count", 69L, partitions.get("other/validation").referenceWords());
        checks.equals("Other development strict WER", 8.0 / 69, partitions.get("other/validation").rate());
    }

    private record Counts(long evaluations, long referenceWords, long substitutions,
                          long deletions, long insertions) {
        static Counts empty() { return new Counts(0, 0, 0, 0, 0); }
        static Counts of(WordErrorRate.Result result) {
            return new Counts(1, result.referenceWords(), result.substitutions(), result.deletions(), result.insertions());
        }
        Counts plus(Counts other) {
            return new Counts(evaluations + other.evaluations, referenceWords + other.referenceWords,
                    substitutions + other.substitutions, deletions + other.deletions, insertions + other.insertions);
        }
        Counts plus(WordErrorRate.Result result) { return plus(of(result)); }
        double rate() { return (double) (substitutions + deletions + insertions) / referenceWords; }
        String editSummary() { return substitutions + "/" + deletions + "/" + insertions; }
    }

    private static JsonNode read(Path path) throws Exception {
        try (var input = Files.newInputStream(path)) {
            byte[] bytes = input.readNBytes(1_048_577);
            if (bytes.length > 1_048_576) throw new IllegalArgumentException("Inference evidence exceeds its byte budget");
            return new ObjectMapper().readTree(bytes);
        }
    }

    private static boolean sourceTimeline(JsonNode revisions, long frameCount) {
        long previous = 0;
        for (JsonNode revision : revisions) {
            long position = revision.path("audioPositionSamples").asLong(-1);
            double millis = revision.path("audioPositionMillis").asDouble(Double.NaN);
            if (position <= previous || position > frameCount || !Double.isFinite(millis)
                    || Math.abs(millis - position * 1000.0 / 16000) > 0.001
                    || !revision.path("text").isTextual()) return false;
            previous = position;
        }
        return !revisions.isEmpty();
    }
}
