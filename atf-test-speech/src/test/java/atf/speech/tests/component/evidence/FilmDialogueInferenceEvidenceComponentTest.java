package atf.speech.tests.component.evidence;

import atf.speech.EngineIdentity;
import atf.speech.Transcript;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.audio.PcmWaveFile;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.tests.support.SpeechComponentTest;
import atf.speech.tests.support.captions.FilmDialogueCorpus;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/** Audits externally generated receipts from the actual pinned production WASM worker. */
@SpeechComponentTest(source = "LOCAL_WASM_RECEIPT / pinned Sherpa WebAssembly against published EN film subtitles; development quality only")
@EnabledIfSystemProperty(named = "atf.speech.film.receipts", matches = ".+")
public class FilmDialogueInferenceEvidenceComponentTest {
    @TempDir Path work;

    @ParameterizedTest(name = "{0}: exact WASM receipt and unchanged quality gate")
    @ValueSource(strings = {"tos-dialogue-opening", "tos-fast-captain-barley", "tos-scene-call-interrupt",
            "tos-fast-celia-thom", "tos-same-speaker-continuation"})
    void auditsRealWorkerReceiptAgainstPinnedFilmAudio(String id, RecordedAssertions checks,
                                                       SpeechObservation observation) throws Exception {
        audit(id, FilmDialogueCorpus.load(work), checks, observation);
    }

    @Test void auditsCosmosSpeakerTurnReceiptWithTheSameQualityGate(RecordedAssertions checks,
                                                                    SpeechObservation observation) throws Exception {
        audit("cosmos-dialogue-turns", FilmDialogueCorpus.loadCosmos(work), checks, observation);
    }

    @ParameterizedTest(name = "{0}: exact WASM receipt and unchanged quality gate")
    @ValueSource(strings = {"ed-clockwork-warning", "ed-eyes-command", "ed-left-right-dialogue", "ed-safety-interruption"})
    void auditsElephantsDreamReceiptsWithTheExistingDevelopmentGate(String id, RecordedAssertions checks,
                                                                    SpeechObservation observation) throws Exception {
        audit(id, FilmDialogueCorpus.loadElephantsDream(work), checks, observation);
    }

    @ParameterizedTest(name = "{0}: full-film Sintel receipt and unchanged development gate")
    @ValueSource(strings = {"sintel-long-pause", "sintel-dragonlands-turn"})
    void auditsFullFilmSintelReceiptsWithTheExistingDevelopmentGate(String id, RecordedAssertions checks,
                                                                     SpeechObservation observation) throws Exception {
        audit(id, FilmDialogueCorpus.loadSintelFull(work), checks, observation);
    }

    @ParameterizedTest(name = "{0}: Sprite Fright real-worker receipt and unchanged development gate")
    @ValueSource(strings = {"sprite-fright-snail-intro", "sprite-fright-fast-banter",
            "sprite-fright-interruption", "sprite-fright-sprite-exchange", "sprite-fright-distress-run"})
    void auditsSpriteFrightReceiptsWithTheSameDevelopmentGate(String id, RecordedAssertions checks,
                                                                SpeechObservation observation) throws Exception {
        audit(id, FilmDialogueCorpus.loadSpriteFright(work), checks, observation);
    }

    private void audit(String id, FilmDialogueCorpus.Dataset dataset, RecordedAssertions checks,
                       SpeechObservation observation) throws Exception {
        JsonNode item = dataset.caseById(id);
        var pcm = PcmWaveFile.inspect(dataset.audio(item), 1_000_000, Duration.ofSeconds(30));
        var receiptDirectory = Path.of(System.getProperty("atf.speech.film.receipts")).resolve(id);
        JsonNode receipt = read(receiptDirectory.resolve("result.json"));
        JsonNode site = read(Path.of(System.getProperty("atf.speech.film.site")).resolve("manifest.json"));
        String hypothesis = receipt.path("final").asText();
        String txt = Files.readString(receiptDirectory.resolve("transcriere.txt"));
        var window = dataset.window(item);

        checks.equals("The real decoder acknowledges each original sample", pcm.frames(), receipt.path("acknowledged").asLong(-1));
        checks.equals("The accepted sample count excludes decoder padding", pcm.frames(), receipt.path("samples").asLong(-1));
        checks.equals("The receipt identifies the exact pinned WAV bytes", pcm.sha256(), receipt.path("fixtureSha256").asText());
        checks.equals("The worker is the qualified built site bundle", site.path("identity").asText(), receipt.path("identity").asText());
        checks.equals("TXT preserves the full final transcript", hypothesis, txt);
        checks.isTrue("Real inference produced incremental revisions", receipt.path("revisions").size() > 0);
        checks.isTrue("Revision positions map monotonically to acknowledged PCM", sourceTimeline(receipt.path("revisions"), pcm.frames()));
        checks.isTrue("STOP remains below the unchanged five-second deadline",
                receipt.path("stopToFinalMs").asDouble(Double.MAX_VALUE) <= 5000);
        checks.isTrue("READY and complete inference timings are present",
                finitePositive(receipt.path("readyMs").asDouble(Double.NaN))
                        && finitePositive(receipt.path("inferenceMs").asDouble(Double.NaN)));

        if (item.path("qualityEligible").asBoolean()) {
            double maximumWer = item.path("maximumWer").asDouble(Double.NaN);
            var actual = new Transcript(hypothesis, new EngineIdentity("sherpa-onnx-wasm", "1.13.5",
                    "zipformer-en-2023-06-21", EngineIdentity.Origin.LOCAL_INFERENCE));
            var assessment = TranscriptAssessment.evaluate(window.reference(), actual, maximumWer);
            observation.record(id, assessment);
            observation.recordSupportingArtifact("Local inference receipt", receiptDirectory.resolve("result.json"));
            observation.recordSupportingArtifact("Full transcript TXT", receiptDirectory.resolve("transcriere.txt"));
            checks.equals("The development WER threshold remains unchanged", 0.2, assessment.maximumWer());
            checks.isTrue("Strict WER " + assessment.edits().rate().orElseThrow() + "; S/D/I="
                    + assessment.edits().substitutions() + "/" + assessment.edits().deletions() + "/"
                    + assessment.edits().insertions() + " <= " + assessment.maximumWer(), assessment.accepted());
        } else {
            checks.isTrue("An open final caption is deliberately not scored as a complete utterance",
                    item.path("qualityExclusionReason").asText().contains("open ellipsis"));
        }
    }

    private static JsonNode read(Path path) throws Exception {
        try (var input = Files.newInputStream(path)) {
            byte[] bytes = input.readNBytes(1_048_577);
            if (bytes.length > 1_048_576) throw new IllegalArgumentException("Evidence byte budget exceeded");
            return new ObjectMapper().readTree(bytes);
        }
    }

    private static boolean finitePositive(double value) { return Double.isFinite(value) && value > 0; }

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
