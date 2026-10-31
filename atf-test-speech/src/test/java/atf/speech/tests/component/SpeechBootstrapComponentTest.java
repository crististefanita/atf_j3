package atf.speech.tests.component;

import atf.speech.*;
import atf.speech.quality.WordErrorRate;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;

@SpeechComponentTest
public class SpeechBootstrapComponentTest {
    private static final EngineIdentity FIXTURE = new EngineIdentity("scripted-fixture", "1", "none", EngineIdentity.Origin.TEST_FIXTURE);

    @BeforeEach void binaryReportingBoundary(RecordedAssertions checks) throws Exception {
        Path source = Path.of(atf.reporting.configuration.ReportingSettings.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        checks.isTrue("Reporting loaded from the delivered JAR", Files.isRegularFile(source));
        checks.isTrue("Reporting CodeSource is a JAR", source.getFileName().toString().endsWith(".jar"));
    }

    @Test @DisplayName("Port contract / fixture provenance, not acoustic recognition")
    void fixtureCannotBeMistakenForNativeInference(RecordedAssertions checks) throws Exception {
        SpeechTranscriber fixture = input -> new Transcript("send fifteen items", FIXTURE);
        Transcript actual = fixture.transcribe(new AudioFile(Path.of("fixture-only.wav")));
        checks.equals("Language", "en", actual.language());
        checks.equals("Full scripted text", "send fifteen items", actual.text());
        checks.equals("Explicit fixture origin", EngineIdentity.Origin.TEST_FIXTURE, actual.engine().origin());
        checks.isFalse("This result is not a real engine proof", actual.engine().origin() == EngineIdentity.Origin.LOCAL_INFERENCE);
    }

    @Test @DisplayName("Independent reference / substitution and silence controls")
    void rejectsWrongWordAndHallucinatedSilence(RecordedAssertions checks) {
        var observed = WordErrorRate.evaluate("send fifteen items", "send fifty items");
        checks.equals("Independent reference words", 3, observed.referenceWords());
        checks.equals("Substitutions", 1, observed.substitutions());
        checks.equals("Deletions", 0, observed.deletions());
        checks.equals("Insertions", 0, observed.insertions());
        checks.isTrue("Wrong number yields a non-zero WER", observed.rate().orElseThrow() > 0);
        var silence = WordErrorRate.evaluate("", "invented speech");
        checks.isTrue("Silence keeps WER undefined", silence.rate().isEmpty());
        checks.equals("Hallucinated words remain explicit insertions", 2, silence.insertions());
    }

    @Test @DisplayName("Full evaluation / suffix difference beyond the 240-character preview")
    void displayBudgetCannotChangeTheComparison(RecordedAssertions checks) {
        String prefix = "spoken word ".repeat(40);
        String reference = prefix + "fifteen";
        String actual = prefix + "fifty";
        checks.equals("Complete reference before display projection", reference, new Transcript(reference, FIXTURE).text());
        checks.isFalse("Difference beyond the preview remains a difference", reference.equals(actual));
        checks.equals("Suffix substitution counted on complete transcripts", 1, WordErrorRate.evaluate(reference, actual).substitutions());
        checks.equals("Normalization policy", "EN_CASE_WHITESPACE_NFC_V1", WordErrorRate.NORMALIZATION_POLICY);
    }
}
