package atf.speech.tests.probe;

import atf.speech.AudioFile;
import atf.speech.tests.support.*;
import atf.speech.whisper.*;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;

/** Explicit negative acceptance probe. A red JUnit result and red report are expected. */
@SpeechNativeTest
public class SpeechWrongReferenceProbe {
    @Test void wrongReferenceMustRemainFail(RecordedAssertions checks, atf.speech.acceptance.reporting.SpeechObservation observation) throws Exception {
        var sample = SpeechAudioCorpus.samples().stream().filter(value -> value.id().equals("synthetic-en")).findFirst().orElseThrow();
        var settings = WhisperSettings.load(Path.of(System.getProperty("atf.speech.config")));
        var actual = new WhisperCppTranscriber(settings).transcribe(new AudioFile(sample.path()));
        var assessment=atf.speech.quality.TranscriptAssessment.evaluate("This sentence is deliberately wrong.",actual,0);
        observation.record("wrong-reference",assessment);
        checks.isTrue("Negative probe / deliberately wrong independent reference must fail",assessment.accepted());
    }
}

