package atf.speech.tests.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Fixed test-only files and references. No model call can update this manifest. */
public final class SpeechAudioCorpus {
    private SpeechAudioCorpus() { }
    public record Sample(String id, String file, String sha256, long frames, String reference, double maximumWer, String source, String license, String split) {
        @Override public String toString() { return id; }
        public Path path() {
            try { return Path.of(SpeechAudioCorpus.class.getResource("/audio/" + file).toURI()); }
            catch (Exception failure) { throw new IllegalStateException("Missing fixture " + id, failure); }
        }
    }
    public record Manifest(int schemaVersion, List<Sample> samples) { }
    public static List<Sample> samples() throws IOException {
        try (var input = SpeechAudioCorpus.class.getResourceAsStream("/audio/manifest.json")) {
            if (input == null) throw new IOException("Missing corpus manifest");
            return new ObjectMapper().readValue(input, Manifest.class).samples();
        }
    }
}

