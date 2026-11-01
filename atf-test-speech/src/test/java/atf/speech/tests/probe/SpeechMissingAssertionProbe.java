package atf.speech.tests.probe;

import atf.speech.AudioFile;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.tests.support.SpeechAudioCorpus;
import atf.speech.tests.support.SpeechNativeTest;
import atf.speech.whisper.WhisperCppTranscriber;
import atf.speech.whisper.WhisperSettings;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;

/** Explicit native negative: real recognition and quality evidence cannot replace body assertion coverage. */
@SpeechNativeTest
public class SpeechMissingAssertionProbe {
    @Test void recognitionWithoutAuditedBodyAssertionsMustFail(SpeechObservation observation) throws Exception {
        var sample = SpeechAudioCorpus.samples().stream().filter(value -> value.id().equals("synthetic-en")).findFirst().orElseThrow();
        var settings = WhisperSettings.load(Path.of(System.getProperty("atf.speech.config")));
        var actual = new WhisperCppTranscriber(settings).transcribe(new AudioFile(sample.path()));
        observation.record("missing-body-assertion", TranscriptAssessment.evaluate(sample.reference(), actual, sample.maximumWer()));
        // Deliberately no body comparison: the strict Kit policy must fail JUnit and publish coverage actual=0.
    }
}
