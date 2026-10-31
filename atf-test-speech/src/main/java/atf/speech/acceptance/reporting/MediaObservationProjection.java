package atf.speech.acceptance.reporting;

import atf.reporting.model.ReportObservation;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.media.PreparedAudio;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Pure display projection of preparation facts. No recognizer or quality verdict is manufactured. */
final class MediaObservationProjection {
    private MediaObservationProjection() { }

    static void append(PreparedAudio prepared, Map<String, String> fields, List<ReportObservation.Body> bodies) throws IOException {
        var evidence = prepared.evidence();
        var audio = evidence.canonicalAudio();
        fields.put("Preparation mode", evidence.mode().name());
        fields.put("Original media", prepared.original().toString());
        fields.put("Original media SHA-256", prepared.originalSha256());
        fields.put("Original media bytes", Long.toString(evidence.sourceBytes()));
        fields.put("Source media format", evidence.sourceFormat().name());
        fields.put("Selected audio track", Integer.toString(evidence.audioTrack()));
        fields.put("Canonical media", prepared.canonical().toString());
        fields.put("Canonical media SHA-256", prepared.canonicalSha256());
        fields.put("Canonical PCM format", "signed PCM16 / mono / 16000 Hz");
        fields.put("Canonical PCM frames", Long.toString(audio.frames()));
        fields.put("Canonical PCM bytes", Long.toString(audio.bytes()));
        fields.put("Canonical audio duration", audio.duration().toString());
        fields.put("Conversion process wall", evidence.conversionWall().toString());
        fields.put("Preparation wall / before receipt", evidence.preparationBeforeReceiptWall().toString());
        fields.put("Preparation receipt", evidence.receipt().toString());
        if (evidence.tool() != null) {
            fields.put("Media tool", evidence.tool().name() + " " + evidence.tool().version());
            fields.put("Media tool SHA-256", evidence.tool().sha256());
        }
        bodies.add(new ReportObservation.Body("Media preparation / complete", SpeechJsonWriter.write(prepared), ReportObservation.Format.JSON));
    }
}
