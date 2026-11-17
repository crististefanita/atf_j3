package atf.speech.operation;

import atf.speech.AudioFile;
import atf.speech.SpeechFailure;
import atf.speech.Transcript;
import atf.speech.media.FfmpegSettings;
import atf.speech.media.LocalMediaPreparation;
import atf.speech.media.PreparedAudio;
import atf.speech.whisper.WhisperCppTranscriber;
import atf.speech.whisper.WhisperSettings;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;

/** Shared production use case for the command line and local HTTP adapter. */
public final class LocalSpeechTranscription {
    private final LocalMediaPreparation preparation;
    private final WhisperCppTranscriber recognizer;

    public LocalSpeechTranscription(WhisperSettings settings, Optional<FfmpegSettings> media) {
        preparation = new LocalMediaPreparation(settings, media);
        recognizer = new WhisperCppTranscriber(settings);
    }

    public Result transcribe(Path input) throws IOException {
        long started = System.nanoTime();
        var prepared = preparation.prepare(input);
        var transcript = recognizer.transcribe(new AudioFile(prepared.canonical()));
        if (!transcript.evidence().orElseThrow().audio().sha256().equals(prepared.canonicalSha256())) {
            throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Canonical audio changed before recognition");
        }
        return new Result(prepared, transcript, Duration.ofNanos(System.nanoTime() - started));
    }

    public record Result(PreparedAudio preparation, Transcript transcript, Duration wall) { }
}
