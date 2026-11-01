package atf.speech.acceptance.reporting;

import atf.reporting.model.ReportObservation;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.media.streaming.StreamingMediaResult;
import java.io.IOException;
import java.util.*;

/** Decoder facts remain separate from the existing ASR assessment and quality verdict. */
final class StreamingMediaObservationProjection {
    private StreamingMediaObservationProjection() { }
    static void append(StreamingMediaResult result, Map<String, String> fields, List<ReportObservation.Body> bodies) throws IOException {
        var media = result.media();
        fields.put("Streaming media source", "LOCAL_FILE / first audio track / no network resolver");
        fields.put("Source media format", media.format()); fields.put("Source media SHA-256", media.sourceSha256());
        fields.put("Source media bytes", Long.toString(media.sourceBytes()));
        fields.put("FFmpeg version / SHA-256", media.ffmpegVersion() + " / " + media.ffmpegSha256());
        fields.put("Media ingress mode", media.paced() ? "paced / FFmpeg readrate 1" : "accelerated / no live latency claim");
        fields.put("Decoded PCM samples", Long.toString(media.decodedSamples())); fields.put("Decoded PCM SHA-256", media.pcmSha256());
        fields.put("Partial observed while decoder active", Boolean.toString(result.partialWhileDecoderActive()));
        fields.put("Decoder process through EOF wall", media.decoderWall().toString());
        fields.put("Decoder EOF to ASR final receipt wall", result.decoderEofToFinal().toString());
        fields.put("Media timeline", "decoded PCM coordinates / original PTS and live-edge delay not measured");
        bodies.add(new ReportObservation.Body("Streaming media / complete", SpeechJsonWriter.write(media), ReportObservation.Format.JSON));
    }
}
