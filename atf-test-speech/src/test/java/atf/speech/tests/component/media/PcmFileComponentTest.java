package atf.speech.tests.component.media;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.support.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.stream.Stream;
import static atf.testkit.assertions.AuditedAssertions.assertThrows;

@SpeechComponentTest(source = "CONTRACT / actual WAV validation; no ASR model executed")
public class PcmFileComponentTest {
    @TempDir Path temporary;
    static Stream<SpeechAudioCorpus.Sample> corpus() throws Exception { return SpeechAudioCorpus.samples().stream(); }

    @ParameterizedTest(name = "{0}")
    @MethodSource("corpus")
    void localFileMatchesIndependentManifest(SpeechAudioCorpus.Sample sample, RecordedAssertions checks) throws Exception {
        var observed = PcmWaveFile.inspect(sample.path(), 1_000_000, Duration.ofSeconds(20));
        checks.equals("Audio SHA-256", sample.sha256(), observed.sha256());
        checks.equals("PCM frames / mono 16kHz", sample.frames(), observed.frames());
        checks.isTrue("Measured duration is positive", observed.duration().isPositive());
        checks.equals("Corpus split is an integration smoke, not holdout", "integration-smoke", sample.split());
        checks.isFalse("Source provenance is explicit", sample.source().isBlank());
        checks.isFalse("License/provenance is explicit", sample.license().isBlank());
    }

    @Test void missingAndTruncatedFilesAreRejected(RecordedAssertions checks) throws Exception {
        var missing = assertThrows(SpeechFailure.class, () -> PcmWaveFile.inspect(temporary.resolve("missing.wav"), 1000, Duration.ofSeconds(1)));
        checks.equals("Missing audio failure category", SpeechFailure.Kind.AUDIO, missing.kind());
        var bad = temporary.resolve("corrupt.wav");
        Files.write(bad, new byte[48]);
        var corrupt = assertThrows(SpeechFailure.class, () -> PcmWaveFile.inspect(bad, 1000, Duration.ofSeconds(1)));
        checks.equals("Corrupt WAV failure category", SpeechFailure.Kind.AUDIO, corrupt.kind());
    }
}

