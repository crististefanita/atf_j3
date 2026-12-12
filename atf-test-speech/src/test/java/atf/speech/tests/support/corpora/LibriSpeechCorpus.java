package atf.speech.tests.support.corpora;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Loads a small, pinned LibriSpeech development sample without network or ASR access. */
public final class LibriSpeechCorpus {
    private static final String MANIFEST = "/audio/librispeech/manifest.json";
    private static final Pattern ID = Pattern.compile("\\d+-\\d+-\\d+");
    private static final Pattern SHA256 = Pattern.compile("[a-f0-9]{64}");

    private LibriSpeechCorpus() { }

    public record Sample(String id, String split, String speakerId, String chapterId,
                         String reference, int wordCount, String sourceFlacSha256,
                         String audioFile, String audioSha256, long audioBytes,
                         long frameCount, double maximumWer) {
        public Sample {
            if (id == null || !ID.matcher(id).matches()
                    || split == null || !Set.of("clean/validation", "other/validation").contains(split)
                    || speakerId == null || !speakerId.matches("\\d+")
                    || chapterId == null || !chapterId.matches("\\d+")
                    || reference == null || reference.isBlank()
                    || wordCount != reference.trim().split("\\s+").length
                    || !SHA256.matcher(sourceFlacSha256).matches()
                    || !audioFile.equals(id + ".wav")
                    || !SHA256.matcher(audioSha256).matches()
                    || audioBytes < 44 || audioBytes >= 1_000_000
                    || frameCount <= 0 || maximumWer != 0.15) {
                throw new IllegalArgumentException("Unqualified LibriSpeech sample");
            }
        }

        static Sample from(JsonNode item) {
            return new Sample(item.path("id").asText(), item.path("split").asText(),
                    item.path("speakerId").asText(), item.path("chapterId").asText(),
                    item.path("reference").asText(), item.path("wordCount").asInt(-1),
                    item.path("sourceFlacSha256").asText(), item.path("audioFile").asText(),
                    item.path("audioSha256").asText(), item.path("audioBytes").asLong(-1),
                    item.path("frameCount").asLong(-1), item.path("maximumWer").asDouble(Double.NaN));
        }

        @Override public String toString() { return id; }
    }

    public record Dataset(JsonNode manifest, List<Sample> samples) {
        public Dataset {
            samples = List.copyOf(samples);
        }

        public Sample sample(String id) {
            return samples.stream().filter(item -> item.id().equals(id)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown LibriSpeech sample: " + id));
        }

        public Path audio(Sample sample) {
            try {
                var resource = LibriSpeechCorpus.class.getResource("/audio/librispeech/" + sample.audioFile());
                if (resource == null) throw new IllegalStateException("Missing audio fixture: " + sample.id());
                return Path.of(resource.toURI());
            } catch (URISyntaxException failure) {
                throw new IllegalStateException("Invalid audio fixture URI: " + sample.id(), failure);
            }
        }

        public Path manifestPath() {
            try {
                var resource = LibriSpeechCorpus.class.getResource(MANIFEST);
                if (resource == null) throw new IllegalStateException("Missing LibriSpeech manifest");
                return Path.of(resource.toURI());
            } catch (URISyntaxException failure) {
                throw new IllegalStateException("Invalid manifest URI", failure);
            }
        }
    }

    public static Dataset load() throws IOException {
        JsonNode manifest;
        try (var input = LibriSpeechCorpus.class.getResourceAsStream(MANIFEST)) {
            if (input == null) throw new IOException("Missing pinned LibriSpeech manifest");
            byte[] bytes = input.readNBytes(1_048_577);
            if (bytes.length > 1_048_576) throw new IOException("LibriSpeech manifest exceeds its byte budget");
            manifest = new ObjectMapper().readTree(bytes);
        }
        if (manifest.path("schemaVersion").asInt(-1) != 1
                || !manifest.path("datasetUrl").asText().equals("https://www.openslr.org/12/")
                || !manifest.path("mirrorRevision").asText().equals("71cacbfb7e2354c4226d01e70d77d5fca3d04ba1")
                || !manifest.path("license").asText().equals("CC BY 4.0")
                || !manifest.path("classification").asText().contains("not blind holdout")) {
            throw new IllegalArgumentException("LibriSpeech provenance or split classification drift");
        }
        var samples = new ArrayList<Sample>();
        for (JsonNode item : manifest.path("cases")) samples.add(Sample.from(item));
        var uniqueIds = new HashSet<String>();
        var uniqueSpeakers = new HashSet<String>();
        int clean = 0, other = 0;
        for (Sample sample : samples) {
            if (!uniqueIds.add(sample.id()) || !uniqueSpeakers.add(sample.speakerId())) {
                throw new IllegalArgumentException("LibriSpeech sample IDs and speakers must be unique");
            }
            if (sample.split().equals("clean/validation")) clean++;
            if (sample.split().equals("other/validation")) other++;
        }
        if (samples.size() != 6 || clean != 3 || other != 3) {
            throw new IllegalArgumentException("Expected three clean and three other development speakers");
        }
        return new Dataset(manifest, samples);
    }
}
