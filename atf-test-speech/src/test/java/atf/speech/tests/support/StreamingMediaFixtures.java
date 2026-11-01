package atf.speech.tests.support;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.*;

/** External generated codec fixtures keep the independently pinned source, never an ASR-produced reference. */
public final class StreamingMediaFixtures {
    private StreamingMediaFixtures() { }
    public static Path verified(String name) throws Exception {
        if (!name.matches("[A-Za-z0-9.-]+")) throw new IllegalArgumentException("Fixture basename required");
        Path directory = Path.of(System.getProperty("atf.speech.media.inputs")); Path file = directory.resolve(name);
        var manifest = new ObjectMapper().readTree(directory.resolve("streaming-manifest.json").toFile());
        var original = SpeechAudioCorpus.samples().stream().filter(item -> item.id().equals("synthetic-en")).findFirst().orElseThrow();
        if (manifest.path("schemaVersion").asInt() != 1 || !manifest.path("sourceSha256").asText().equals(original.sha256())
                || !manifest.path("files").path(name).path("sha256").asText().equals(PcmWaveFile.sha256(file)))
            throw new SpeechFailure(SpeechFailure.Kind.PROVENANCE, "Streaming codec fixture does not match independent source provenance");
        return file;
    }
}
