package atf.speech.media.streaming;

import atf.speech.streaming.StreamingTranscript;
import java.time.Duration;
import java.util.Objects;

/** Completed decode plus explicit ASR final; the source decoder cannot manufacture recognition acceptance. */
public record StreamingMediaResult(StreamingTranscript stream, MediaStreamEvidence media, boolean partialWhileDecoderActive, Duration decoderEofToFinal) {
    public StreamingMediaResult {
        Objects.requireNonNull(stream); Objects.requireNonNull(media); Objects.requireNonNull(decoderEofToFinal);
        if (stream.evidence().inputSamples() != media.decodedSamples() || !stream.evidence().pcmSha256().equals(media.pcmSha256()) || decoderEofToFinal.isNegative())
            throw new IllegalArgumentException("Decoder PCM and recognized session do not match");
    }
}
