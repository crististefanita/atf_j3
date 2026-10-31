package atf.speech.acceptance.reporting;

import atf.reporting.model.ReportObservation;
import atf.speech.audio.PcmWaveFile;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.media.PreparedAudio;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Consumer-owned receipt persistence and references; values are never re-evaluated here. */
final class ObservationReceiptStore {
    List<ReportObservation.Artifact> persist(Path directory, Map<String, String> fields,
                                            List<ReportObservation.Body> bodies, PreparedAudio preparation) throws IOException {
        var receipt = new LinkedHashMap<String, Object>();
        receipt.put("schemaVersion", 3);
        receipt.put("fields", fields);
        receipt.put("bodies", bodies);
        if (preparation != null) receipt.put("preparation", preparation);
        Files.writeString(directory.resolve("acceptance-observation.json"), SpeechJsonWriter.write(receipt));
        var artifacts = new ArrayList<ReportObservation.Artifact>();
        for (String name : List.of("acceptance-observation.json", "request.json", "transcript.txt", "transcript.json",
                "process.stdout.log", "process.stderr.log", "version.stdout.log", "version.stderr.log",
                "failure.txt", "input.wav", "arguments.json", "conversion.stderr.log")) {
            Path file = directory.resolve(name);
            if (Files.isRegularFile(file)) artifacts.add(artifact(name, file));
        }
        if (preparation != null) {
            artifacts.add(artifact("Media preparation receipt", preparation.evidence().receipt()));
            artifacts.add(new ReportObservation.Artifact("Canonical PCM", preparation.canonical().toUri(), preparation.canonicalSha256()));
            artifacts.add(new ReportObservation.Artifact("Original media", preparation.original().toUri(), preparation.originalSha256()));
        }
        return List.copyOf(artifacts);
    }

    private static ReportObservation.Artifact artifact(String label, Path file) throws IOException {
        return new ReportObservation.Artifact(label, file.toUri(), PcmWaveFile.sha256(file));
    }
}
