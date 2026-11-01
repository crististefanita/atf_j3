package atf.speech.streaming;

import atf.speech.Transcript;
import java.util.Objects;

/** Raw ASR and formatted final are both retained. No reference is available to either stage. */
public record StreamingTranscript(Transcript transcript, String rawText, StreamUpdate finalUpdate, StreamEvidence evidence) {
    public StreamingTranscript {
        Objects.requireNonNull(transcript); Objects.requireNonNull(rawText); Objects.requireNonNull(finalUpdate); Objects.requireNonNull(evidence);
        if (finalUpdate.kind() != StreamUpdate.Kind.FINAL || !transcript.text().equals(finalUpdate.text())
                || !evidence.sessionId().equals(finalUpdate.sessionId()) || evidence.inputSamples() != finalUpdate.processedSamples())
            throw new IllegalArgumentException("Final transcript and evidence do not agree");
    }
}
