package atf.speech.tests.component;

import atf.speech.*;
import atf.speech.audio.PcmWaveFile;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.tests.support.*;
import atf.speech.whisper.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import static atf.testkit.assertions.AuditedAssertions.assertThrows;

/** A passing rejection guard is not a passing acoustic silence test. */
@SpeechComponentTest(source = "LOCAL_INFERENCE / negative guard; acoustic silence acceptance remains open")
@Tag("speech-native")
@EnabledIfSystemProperty(named = "atf.speech.native", matches = "true")
public class SpeechSilenceGuardComponentTest {
    @Test void invalidNativeSilenceCannotBecomeASuccessfulTranscript(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var sample = SpeechAudioCorpus.samples().stream().filter(value -> value.id().equals("silence")).findFirst().orElseThrow();
        var settings = WhisperSettings.load(Path.of(System.getProperty("atf.speech.config")));
        var failure = assertThrows(SpeechFailure.class, () -> new WhisperCppTranscriber(settings).transcribe(new AudioFile(sample.path())));
        observation.recordRejected(failure);
        checks.equals("Invalid output is rejected", SpeechFailure.Kind.INVALID_OUTPUT, failure.kind());
        Path artifacts = failure.artifactDirectory().orElseThrow();
        checks.isTrue("Complete rejected JSON is retained", Files.isRegularFile(artifacts.resolve("transcript.json")));
        var root = new com.fasterxml.jackson.databind.ObjectMapper().readTree(artifacts.resolve("transcript.json").toFile());
        long nativeEnd = root.path("transcription").get(0).path("offsets").path("to").longValue();
        long audioEnd = PcmWaveFile.inspect(sample.path(),1_000_000,Duration.ofSeconds(20)).duration().toMillis();
        checks.isTrue("Observed invalid end " + nativeEnd + "ms exceeds original " + audioEnd + "ms", nativeEnd > audioEnd);
        checks.isTrue("Raw native content remains observable", root.path("transcription").get(0).path("text").isTextual());
        checks.isTrue("Original parsing cause is retained", failure.getCause() instanceof SpeechFailure);
        checks.isTrue("Failure artifact is retained", Files.isRegularFile(artifacts.resolve("failure.txt")));
    }
}

