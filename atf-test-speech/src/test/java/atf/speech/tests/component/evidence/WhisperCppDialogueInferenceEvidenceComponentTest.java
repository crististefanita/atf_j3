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
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/** Reports one pinned local candidate separately from Sherpa WebAssembly and the published reference. */
@SpeechComponentTest(source = "LOCAL_ENGINE_RECEIPT / whisper.cpp base.en candidate on pinned EN dialogue; diagnostic only")
@EnabledIfSystemProperty(named = "atf.speech.whisper.receipts", matches = ".+")
public class WhisperCppDialogueInferenceEvidenceComponentTest {
    private static final String MODEL_SHA = "a03779c86df3323075f5e796cb2ce5029f00ec8869eee3fdfb897afe36c6d002";
    private static final String EXECUTABLE_SHA = "331dba46d6427105d2b802cdbc7eae916ea1c5abf9b0d3b5cfe460d8db8e4366";
    @TempDir Path work;

    @ParameterizedTest(name = "{0}: candidate receipt against unchanged strict WER")
    @ValueSource(strings = {"ed-clockwork-warning", "ed-eyes-command", "ed-left-right-dialogue", "ed-safety-interruption"})
    void auditsWhisperCppCandidateWithoutChangingTheAcceptanceGate(String id, RecordedAssertions checks,
                                                                    SpeechObservation observation) throws Exception {
        var dataset = FilmDialogueCorpus.loadElephantsDream(work);
        JsonNode item = dataset.caseById(id);
        var pcm = PcmWaveFile.inspect(dataset.audio(item), 1_000_000, Duration.ofSeconds(30));
        Path directory = Path.of(System.getProperty("atf.speech.whisper.receipts")).resolve(id);
        JsonNode receipt = read(directory.resolve("result.json"));
        String hypothesis = receipt.path("final").asText();
        String output = Files.readString(directory.resolve("transcript.txt")).trim();

        checks.equals("The candidate identifies the pinned Whisper.cpp model", "1.9.5 / b5454",
                receipt.path("engineVersion").asText());
        checks.equals("The model bytes match the runtime pin", MODEL_SHA, receipt.path("modelSha256").asText());
        checks.equals("The executable bytes match the runtime pin", EXECUTABLE_SHA,
                receipt.path("executableSha256").asText());
        checks.equals("The source fixture bytes match the manifest", pcm.sha256(), receipt.path("fixtureSha256").asText());
        checks.equals("The saved TXT contains the complete candidate result", hypothesis, output);
        checks.isTrue("The candidate run has a measured duration", receipt.path("inferenceMs").asLong(-1) > 0);

        var actual = new Transcript(hypothesis, new EngineIdentity("whisper.cpp", "1.9.5 / b5454",
                "base.en", EngineIdentity.Origin.LOCAL_INFERENCE));
        var assessment = TranscriptAssessment.evaluate(dataset.window(item).reference(), actual, 0.2);
        observation.record(id, assessment);
        observation.recordSupportingArtifact("Whisper.cpp candidate receipt", directory.resolve("result.json"));
        observation.recordSupportingArtifact("Whisper.cpp full transcript TXT", directory.resolve("transcript.txt"));
        checks.equals("The original strict development threshold remains unchanged", 0.2, assessment.maximumWer());
        checks.isTrue("Strict WER " + assessment.edits().rate().orElseThrow() + "; S/D/I="
                + assessment.edits().substitutions() + "/" + assessment.edits().deletions() + "/"
                + assessment.edits().insertions() + " <= " + assessment.maximumWer(), assessment.accepted());
    }

    private static JsonNode read(Path path) throws Exception {
        try (var input = Files.newInputStream(path)) {
            byte[] bytes = input.readNBytes(1_048_577);
            if (bytes.length > 1_048_576) throw new IllegalArgumentException("Evidence byte budget exceeded");
            return new ObjectMapper().readTree(bytes);
        }
    }
}