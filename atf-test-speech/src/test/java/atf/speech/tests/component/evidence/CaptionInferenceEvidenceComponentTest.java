package atf.speech.tests.component.evidence;

import atf.speech.EngineIdentity;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.Transcript;
import atf.speech.audio.PcmWaveFile;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.tests.support.SpeechComponentTest;
import atf.speech.tests.support.captions.CaptionTrack;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/** Explicit audit of real local WASM receipts. Default tests never download models or access devices. */
@SpeechComponentTest(source = "LOCAL_WASM_RECEIPT / independent published subtitle; development smoke, no physical or holdout acceptance")
@EnabledIfSystemProperty(named = "atf.speech.caption.receipts", matches = ".+")
public class CaptionInferenceEvidenceComponentTest {
    @TempDir Path work;

    @ParameterizedTest(name = "{0}: complete caption-window quality")
    @ValueSource(strings = {"sintel-a", "sintel-b", "sintel-c", "sintel-c-context"})
    void auditsCompleteAudioAgainstIndependentCaptions(String id, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var mapper = new ObjectMapper();
        JsonNode spec;
        try (var input = getClass().getResourceAsStream("/captions/sintel-smoke.json")) { spec = mapper.readTree(input); }
        JsonNode selected = find(spec.path("cases"), id);
        if (selected == null) selected = find(spec.path("contextExperiments"), id);
        if (selected == null) throw new IllegalStateException("Unknown caption fixture");
        Path caption = work.resolve("sintel-en.vtt");
        try (var input = getClass().getResourceAsStream("/captions/sintel-en.vtt")) { Files.copy(input, caption); }
        var track = CaptionTrack.read(caption, new CaptionTrack.Provenance("en", CaptionTrack.Origin.PUBLISHED_SUBTITLE,
                spec.path("captions").path("sha256").asText()));
        var window = track.window(selected.path("startMillis").asLong(), selected.path("endMillis").asLong(), "en");
        Path directory = Path.of(System.getProperty("atf.speech.caption.receipts")).resolve(id);
        var receipt = read(directory.resolve("result.json"));
        var manifest = read(Path.of(System.getProperty("atf.speech.caption.site")).resolve("manifest.json"));
        Path audio = Path.of(System.getProperty("atf.speech.caption.audio")).resolve(selected.path("file").asText());
        var pcm = PcmWaveFile.inspect(audio, 2_000_000, Duration.ofMinutes(1));
        var actual = new Transcript(receipt.path("final").asText(), new EngineIdentity("sherpa-onnx-wasm", "1.13.5",
                "zipformer-en-2023-06-21", EngineIdentity.Origin.LOCAL_INFERENCE));
        var assessment = TranscriptAssessment.evaluate(window.reference(), actual, selected.path("maximumWer").asDouble());
        observation.record(id, assessment);
        observation.recordSupportingArtifact("Local inference receipt", directory.resolve("result.json"));
        checks.equals("The complete source video remains pinned", spec.path("media").path("sha256").asText(),
                PcmWaveFile.sha256(audio.getParent().resolve("sintel-short.mp4")));
        checks.equals("The prepared audio matches the preselected source segment", selected.path("sha256").asText(), pcm.sha256());
        checks.equals("The receipt identifies those exact WAV bytes", pcm.sha256(), receipt.path("fixtureSha256").asText());
        checks.equals("The real decoder uses the qualified site bundle", manifest.path("identity").asText(), receipt.path("identity").asText());
        checks.equals("Every original audio sample is acknowledged", pcm.frames(), receipt.path("acknowledged").asLong(-1));
        checks.equals("The accepted sample count excludes decoder padding", pcm.frames(), receipt.path("samples").asLong(-1));
        checks.equals("TXT preserves the full presented transcript", actual.text(), Files.readString(directory.resolve("transcriere.txt")));
        checks.isTrue("Real inference produced partial revisions", receipt.path("revisions").size() > 0);
        checks.isTrue("Partial revisions map monotonically to acknowledged source audio",
                sourceTimeline(receipt.path("revisions"), pcm.frames()));
        checks.isTrue("STOP respects the unchanged five-second decoder deadline", receipt.path("stopToFinalMs").asDouble(Double.MAX_VALUE) <= 5000);
        checks.equals("The development WER ceiling remains unchanged", 0.2, assessment.maximumWer());
        checks.isTrue("Strict WER " + assessment.edits().rate().orElseThrow() + "; S/D/I=" + assessment.edits().substitutions()
                + "/" + assessment.edits().deletions() + "/" + assessment.edits().insertions() + " <= " + assessment.maximumWer(), assessment.accepted());
    }
    private static JsonNode find(JsonNode items, String id) {
        for (JsonNode item : items) if (item.path("id").asText().equals(id)) return item;
        return null;
    }

    private static JsonNode read(Path path) throws Exception {
        try (var input = Files.newInputStream(path)) {
            byte[] bytes = input.readNBytes(1_048_577);
            if (bytes.length > 1_048_576) throw new IllegalArgumentException("Evidence byte budget exceeded");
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
