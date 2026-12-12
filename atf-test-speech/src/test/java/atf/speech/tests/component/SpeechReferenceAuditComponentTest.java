package atf.speech.tests.component;

import atf.speech.tests.holdout.reference.OriginalReferenceAuthority;
import atf.speech.tests.holdout.reference.PcmPayloadAudit;
import atf.speech.audio.PcmWaveFile;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.configuration.StrictProfileReader;
import atf.speech.quality.WordErrorRate;
import atf.speech.tests.holdout.*;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.nio.file.*;
import java.util.*;

@SpeechComponentTest(source = "ARTIFACT_REPLAY / original J9 native receipts and independent STM; no new ASR or human listening attestation")
@EnabledIfSystemProperty(named = "atf.speech.reference.audit", matches = "true")
public class SpeechReferenceAuditComponentTest {
    @ParameterizedTest(name = "source-and-receipt-{0}") @EnumSource(FrozenHoldout.Condition.class)
    void originalReferencesAndEverySavedNativeResultKeepTheirIdentity(FrozenHoldout.Condition condition, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var authority = OriginalReferenceAuthority.load(Path.of(System.getProperty("atf.speech.reference.original")));
        var corpus = FrozenHoldout.configured(); var mapper = new ObjectMapper();
        Path saved = Path.of(System.getProperty("atf.speech.reference.saved"));
        if (Files.size(saved) > 1_000_000) throw new IllegalArgumentException("Unexpected saved result inventory size");
        Path root = Path.of(System.getProperty("atf.speech.report.directory", System.getProperty("java.io.tmpdir"))); Files.createDirectories(root);
        Path copy = Files.createTempDirectory(root, "reference-audit-").resolve("archived-native-rows.json"); Files.copy(saved, copy);
        observation.recordSupportingArtifact("Archived V1 native rows / complete; no new ASR", copy);
        observation.recordSupportingArtifact("Frozen V1 selection and independent references", FrozenHoldout.specPath());
        observation.recordSupportingArtifact("Frozen V1 audio pins", FrozenHoldout.pinsPath());
        var rows = new HashMap<String, JsonNode>();
        for (var row : mapper.readTree(copy.toFile())) if (rows.putIfAbsent(row.path("id").textValue(), row) != null) throw new IllegalArgumentException("Duplicate saved native result");
        checks.equals("All original 96 native results retained", 96, rows.size());
        var cases = corpus.cases().stream().filter(c -> c.condition() == condition).toList(); checks.equals("All 32 independent source cases", 32, cases.size());
        for (var item : cases) {
            var original = authority.find(item.source().speaker(), item.source().reference()); var row = Objects.requireNonNull(rows.get(item.toString()));
            checks.equals(item + " / independently bound speaker", item.source().speaker(), original.speaker());
            checks.isTrue(item + " / original interval within one resampled sample", Math.abs(original.samples() - item.pin().frames()) <= 1);
            checks.equals(item + " / unchanged pinned audio", item.pin().sha256(), PcmWaveFile.sha256(item.path()));
            checks.equals(item + " / unchanged independent reference", item.source().reference(), row.path("reference").textValue());
            Path receipt = Path.of(row.path("path").textValue());
            var observed = StrictProfileReader.read(receipt, JsonNode.class, "saved original native receipt"); var fields = observed.path("fields");
            checks.equals(item + " / complete original transcript", row.path("actual").textValue(), fields.path("Transcript / complete").textValue());
            checks.equals(item + " / all PCM samples delivered", Long.toString(item.pin().frames()), fields.path("Original PCM samples").textValue());
            checks.equals(item + " / PCM bytes retained", fields.path("Original PCM SHA-256").textValue(), PcmWaveFile.sha256(receipt.getParent().resolve("stream-input.pcm")));
            checks.equals(item + " / original WAV payload reached native unchanged", PcmPayloadAudit.sha256(item.path()), fields.path("Original PCM SHA-256").textValue());
            checks.equals(item + " / verified WAV identity", item.pin().sha256(), fields.path("Source WAV SHA-256").textValue());
            var edits = WordErrorRate.evaluate(item.source().reference(), row.path("actual").textValue());
            checks.equals(item + " / original strict WER reproduced", Double.parseDouble(row.path("wer").textValue()), edits.rate().orElseThrow());
            checks.equals(item + " / original quality verdict preserved", Double.parseDouble(row.path("wer").textValue()) <= .15, edits.rate().orElseThrow() <= .15);
        }
    }
}
