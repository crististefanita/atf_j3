package atf.speech.tests.support.captions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Loads the pinned Tears of Steel subtitle, clip selection and local audio fixtures. */
public final class FilmDialogueCorpus {
    private static final String MANIFEST_RESOURCE = "/captions/tears-of-steel-dialogue.json";
    private static final String SUBTITLE_RESOURCE = "/captions/TOS-en.srt";

    private FilmDialogueCorpus() { }

    public record Dataset(JsonNode manifest, CaptionTrack captions) {
        public JsonNode caseById(String id) {
            for (JsonNode item : manifest.path("cases")) {
                if (item.path("id").asText().equals(id)) return item;
            }
            throw new IllegalArgumentException("Unknown film dialogue case: " + id);
        }

        public CaptionTrack.Window window(JsonNode item) {
            return captions.window(item.path("startMillis").asLong(-1), item.path("endMillis").asLong(-1), "en");
        }

        public Path audio(JsonNode item) {
            try {
                return Path.of(FilmDialogueCorpus.class.getResource("/audio/film-dialogue/" + item.path("audioFile").asText()).toURI());
            } catch (Exception failure) {
                throw new IllegalStateException("Missing film dialogue fixture " + item.path("id").asText(), failure);
            }
        }
    }

    public static Dataset load(Path work) throws IOException {
        return load(work, MANIFEST_RESOURCE, SUBTITLE_RESOURCE, "TOS-en.srt");
    }

    public static Dataset loadCosmos(Path work) throws IOException {
        return load(work, "/captions/cosmos-laundromat-dialogue.json",
                "/captions/cosmos-laundromat-en-dialogue.srt", "cosmos-laundromat-en-dialogue.srt");
    }

    public static Dataset loadElephantsDream(Path work) throws IOException {
        return load(work, "/captions/elephants-dream-dialogue.json",
                "/captions/elephants-dream-en.srt", "elephants-dream-en.srt");
    }

    public static Dataset loadSintelFull(Path work) throws IOException {
        return load(work, "/captions/sintel-full-dialogue.json",
                "/captions/sintel-full-en.srt", "sintel-full-en.srt");
    }

    public static Dataset loadSpriteFright(Path work) throws IOException {
        String manifestResource = "/captions/sprite-fright-dialogue.json";
        JsonNode manifest = readManifest(manifestResource);
        byte[] source = readResource("/captions/sprite-fright-en-source.srt");
        JsonNode pin = manifest.path("captions");
        if (!sha256(source).equals(pin.path("sha256").asText())) {
            throw new IOException("Sprite Fright source subtitle hash mismatch");
        }
        String sourceText = new String(source, StandardCharsets.UTF_8);
        byte[] curated = sourceText.replace("<i>", "").replace("</i>", "")
                .getBytes(StandardCharsets.UTF_8);
        if (!sha256(curated).equals(pin.path("curatedSha256").asText())) {
            throw new IOException("Sprite Fright parser-prepared subtitle hash mismatch");
        }
        Path subtitle = work.resolve(pin.path("curatedFile").asText());
        Files.write(subtitle, curated);
        var captions = CaptionTrack.read(subtitle, new CaptionTrack.Provenance("en",
                CaptionTrack.Origin.PUBLISHED_SUBTITLE, pin.path("curatedSha256").asText()));
        return new Dataset(manifest, captions);
    }

    private static JsonNode readManifest(String resource) throws IOException {
        try (var input = FilmDialogueCorpus.class.getResourceAsStream(resource)) {
            if (input == null) throw new IOException("Missing film dialogue manifest");
            return new ObjectMapper().readTree(input);
        }
    }

    private static byte[] readResource(String resource) throws IOException {
        try (var input = FilmDialogueCorpus.class.getResourceAsStream(resource)) {
            if (input == null) throw new IOException("Missing film dialogue resource " + resource);
            return input.readAllBytes();
        }
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static Dataset load(Path work, String manifestResource, String subtitleResource,
                                String subtitleFileName) throws IOException {
        JsonNode manifest;
        try (var input = FilmDialogueCorpus.class.getResourceAsStream(manifestResource)) {
            if (input == null) throw new IOException("Missing film dialogue manifest");
            manifest = new ObjectMapper().readTree(input);
        }
        Path subtitle = work.resolve(subtitleFileName);
        try (var input = FilmDialogueCorpus.class.getResourceAsStream(subtitleResource)) {
            if (input == null) throw new IOException("Missing published English subtitle fixture");
            Files.copy(input, subtitle, StandardCopyOption.REPLACE_EXISTING);
        }
        JsonNode captionPin = manifest.path("captions");
        String captionSha = captionPin.path("curatedSha256").asText(captionPin.path("sha256").asText());
        var captions = CaptionTrack.read(subtitle, new CaptionTrack.Provenance("en", CaptionTrack.Origin.PUBLISHED_SUBTITLE,
                captionSha));
        return new Dataset(manifest, captions);
    }
}
