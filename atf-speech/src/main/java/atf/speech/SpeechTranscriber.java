package atf.speech;

import java.io.IOException;

/** English audio to English text; a fixture implementation never certifies acoustic recognition. */
@FunctionalInterface
public interface SpeechTranscriber {
    Transcript transcribe(AudioFile input) throws IOException;
}
