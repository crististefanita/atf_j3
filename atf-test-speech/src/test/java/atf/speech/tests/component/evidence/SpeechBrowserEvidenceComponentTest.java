package atf.speech.tests.component.evidence;

import atf.speech.EngineIdentity;
import atf.speech.Transcript;
import atf.speech.audio.PcmWaveFile;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.tests.support.SpeechAudioCorpus;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Audits an explicitly supplied browser inference receipt; this class does not access a microphone. */
@SpeechComponentTest(source = "BROWSER_WASM_RECEIPT / real Sherpa inference over the pinned audio fixture; no physical acceptance")
@EnabledIfSystemProperty(named = "atf.speech.browser.receipt", matches = ".+")
public class SpeechBrowserEvidenceComponentTest {
    @Test void browserInferenceRetainsTheIndependentQualityAndFinalExportContract(RecordedAssertions checks) throws Exception {
        var directory = Path.of(System.getProperty("atf.speech.browser.receipt")).toAbsolutePath().normalize();
        var receipt = read(directory.resolve("result.json"));
        var manifest = read(Path.of(System.getProperty("atf.speech.browser.manifest")));
        var sample = SpeechAudioCorpus.samples().stream().filter(value -> value.id().equals("jfk-en")).findFirst().orElseThrow();
        var actual = new Transcript(receipt.path("final").asText(), new EngineIdentity("sherpa-onnx-wasm", "1.13.5",
                "zipformer-en-2023-06-21", EngineIdentity.Origin.LOCAL_INFERENCE));
        var assessment = TranscriptAssessment.evaluate(sample.reference(), actual, sample.maximumWer());
        checks.equals("The receipt identifies the independent audio fixture", sample.sha256(), receipt.path("fixtureSha256").asText());
        checks.equals("The deployed identity matches the qualified package", manifest.path("identity").asText(), receipt.path("identity").asText());
        checks.equals("The reference is not produced by recognition", sample.reference(), receipt.path("reference").asText());
        checks.equals("The original quality threshold is unchanged", sample.maximumWer(), receipt.path("maximumWer").asDouble());
        var capture = receipt.path("capture");
        checks.equals("Every captured sample is acknowledged by the worker", capture.path("samples").asLong(), capture.path("acknowledged").asLong(-1));
        checks.equals("The captured PCM matches the stored receipt", PcmWaveFile.sha256(directory.resolve("captured.pcm")), capture.path("sha256").asText());
        checks.equals("The PCM byte count matches the acknowledged signed samples", Files.size(directory.resolve("captured.pcm")), capture.path("samples").asLong() * 2);
        checks.isTrue("The capture rate is explicit and valid", capture.path("sampleRate").asInt() >= 8000 && capture.path("sampleRate").asInt() <= 96000);
        checks.isTrue("A partial appears before STOP", receipt.path("revisions").size() > 0);
        checks.isTrue("The first partial has measured positive latency", receipt.path("revisions").path(0).path("milliseconds").asLong() > 0);
        checks.isTrue("STOP finishes within the original decoder deadline", receipt.path("stopToFinalMs").asLong(Long.MAX_VALUE) <= 5000);
        checks.equals("The final TXT preserves all transcript characters", actual.text(), Files.readString(directory.resolve("transcriere.txt")));
        checks.equals("Java and browser retain the same complete-text edit distance", assessment.edits().errors(), receipt.path("quality").path("distance").asInt(-1));
        checks.isTrue("The canonical Java WER gate accepts the complete transcript", assessment.accepted());
        checks.equals("The static profile identifies its native decoder", "sherpa-onnx 1.13.5 WebAssembly SIMD", manifest.path("upstream").path("engine").asText());
    }

    private static JsonNode read(Path path) throws IOException {
        try (var input = Files.newInputStream(path)) {
            byte[] bytes = input.readNBytes(1_048_577);
            if (bytes.length > 1_048_576) throw new IOException("Browser evidence exceeds the declared byte budget");
            return new ObjectMapper().readTree(bytes);
        }
    }
}
