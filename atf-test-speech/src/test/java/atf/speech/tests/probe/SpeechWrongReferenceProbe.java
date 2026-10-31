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
    @Test void wrongReferenceMustRemainFail(RecordedAssertions checks) throws Exception {
        var sample = SpeechAudioCorpus.samples().stream().filter(value -> value.id().equals("synthetic-en")).findFirst().orElseThrow();
        var settings = WhisperSettings.load(Path.of(System.getProperty("atf.speech.config")));
        var actual = new WhisperCppTranscriber(settings).transcribe(new AudioFile(sample.path()));
        checks.equals("Negative probe / independent wrong reference", "This sentence is deliberately wrong.", actual.text());
    }
}

