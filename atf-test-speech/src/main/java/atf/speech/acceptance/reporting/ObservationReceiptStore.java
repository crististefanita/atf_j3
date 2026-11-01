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
                                            List<ReportObservation.Body> bodies, PreparedAudio preparation,
                                            atf.speech.media.streaming.MediaStreamEvidence streamingMedia,
                                            atf.speech.capture.live.CaptureEvidence capture) throws IOException {
        var receipt = new LinkedHashMap<String, Object>();
        receipt.put("schemaVersion", 3);
        receipt.put("fields", fields);
        receipt.put("bodies", bodies);
        if (preparation != null) receipt.put("preparation", preparation);
        if (streamingMedia != null) receipt.put("streamingMedia", streamingMedia);
        if (capture != null) receipt.put("capture", capture);
        Files.writeString(directory.resolve("acceptance-observation.json"), SpeechJsonWriter.write(receipt));
        var artifacts = new ArrayList<ReportObservation.Artifact>();
        for (String name : List.of("acceptance-observation.json", "request.json", "transcript.txt", "transcript.json",
                "process.stdout.log", "process.stderr.log", "version.stdout.log", "version.stderr.log",
                "failure.txt", "input.wav", "arguments.json", "conversion.stderr.log",
                "stream-receipt.json", "stream-events.jsonl", "stream-input.pcm", "transcript.raw.txt",
                "profile.json", "worker-settings.json", "worker-command.json", "worker.stderr.log", "startup-failure.txt",
                "decoder-receipt.json", "decoder.stderr.log", "media-stream-failure.txt", "media-stream-receipt.json",
                "capture-request.json", "capture-request.wire", "capture-command.json", "capture-worker-receipt.wire", "capture-worker-receipt.json", "capture-delivery.json", "capture.stderr.log",
                "capture-failure.txt", "capture-packet-trace.tsv", "live-speech-receipt.json", "live-speech-failure.txt")) {
            Path file = directory.resolve(name);
            if (Files.isRegularFile(file)) artifacts.add(artifact(name, file));
        }
        if (Files.isRegularFile(directory.resolve("stream-receipt.json"))) {
            for (String name : List.of("profile.json", "worker-settings.json", "worker-command.json", "worker.stderr.log")) {
                Path file = directory.getParent().resolve(name);
                if (Files.isRegularFile(file)) artifacts.add(artifact("Worker / " + name, file));
            }
        }
        if (preparation != null) {
            artifacts.add(artifact("Media preparation receipt", preparation.evidence().receipt()));
            artifacts.add(new ReportObservation.Artifact("Canonical PCM", preparation.canonical().toUri(), preparation.canonicalSha256()));
            artifacts.add(new ReportObservation.Artifact("Original media", preparation.original().toUri(), preparation.originalSha256()));
        }
        if (streamingMedia != null) {
            artifacts.add(new ReportObservation.Artifact("Streaming source snapshot", streamingMedia.snapshot().toUri(), streamingMedia.sourceSha256()));
            for (String name : List.of("request.json", "arguments.json", "decoder-receipt.json", "decoder.stderr.log", "media-stream-receipt.json")) {
                Path file = streamingMedia.directory().resolve(name);
                if (Files.isRegularFile(file)) artifacts.add(artifact("Media decoder / " + name, file));
            }
        }
        if (capture != null && !capture.directory().equals(directory)) {
            for (String name : List.of("capture-request.json", "capture-request.wire", "capture-command.json", "capture-worker-receipt.wire", "capture-worker-receipt.json", "capture-delivery.json", "capture.stderr.log", "capture-packet-trace.tsv", "live-speech-receipt.json")) {
                Path file = capture.directory().resolve(name);
                if (Files.isRegularFile(file)) artifacts.add(artifact("Device capture / " + name, file));
            }
        }
        return List.copyOf(artifacts);
    }

    private static ReportObservation.Artifact artifact(String label, Path file) throws IOException {
        return new ReportObservation.Artifact(label, file.toUri(), PcmWaveFile.sha256(file));
    }
}
