package atf.speech.media;

import atf.speech.json.SpeechJsonWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

/** Versioned preparation receipt, including the explicit no-transformation case. */
final class MediaPreparationReceipt {
    private MediaPreparationReceipt() { }
    static void write(PreparedAudio prepared, List<String> arguments) throws IOException {
        Files.writeString(prepared.evidence().receipt(), SpeechJsonWriter.write(Map.of(
                "schemaVersion", 2, "original", prepared.original().toString(),
                "canonical", prepared.canonical().toString(), "preparation", prepared,
                "arguments", arguments)));
    }
}
