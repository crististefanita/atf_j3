package atf.speech.governance;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SpeechCorpusGovernanceTest {
    private static Path root() {
        Path path=Path.of("").toAbsolutePath();
        while(path!=null && !Files.exists(path.resolve("atf-speech/pom.xml"))) path=path.getParent();
        return Objects.requireNonNull(path);
    }
    @Test void fixtureManifestPinsAllSmallLocalAudioAndItsIndependentReferences() throws Exception {
        Path audio=root().resolve("atf-test-speech/src/test/resources/audio");
        var manifest=new ObjectMapper().readTree(audio.resolve("manifest.json").toFile());
        assertEquals(1,manifest.path("schemaVersion").intValue());
        assertEquals(6,manifest.path("samples").size());
        var names=new HashSet<String>();
        for(var item:manifest.path("samples")) {
            String name=item.path("file").asText();
            assertTrue(name.matches("[a-z0-9-]+\\.wav"));
            assertTrue(names.add(name),"Unique fixture path");
            Path file=audio.resolve(name);
            assertTrue(Files.size(file)<1_000_000);
            assertEquals(item.path("sha256").asText(),HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))));
            assertTrue(item.path("frames").longValue()>0);
            assertTrue(item.path("frames").longValue()<=20*16000);
            assertTrue(item.path("reference").isTextual());
            assertFalse(item.path("source").asText().isBlank());
            assertFalse(item.path("license").asText().isBlank());
            assertEquals("integration-smoke",item.path("split").asText());
            assertTrue(item.path("maximumWer").doubleValue()>=0 && item.path("maximumWer").doubleValue()<=0.2);
        }
        try(var files=Files.list(audio)) {
            assertEquals(names,files.map(path->path.getFileName().toString()).filter(name->name.endsWith(".wav")).collect(Collectors.toSet()));
        }
    }

    @Test void filmDialogueCorpusPinsPublishedSrtAndSmallSourceAlignedAudio() throws Exception {
        Path base = root();
        Path captions = base.resolve("atf-test-speech/src/test/resources/captions");
        Path audio = base.resolve("atf-test-speech/src/test/resources/audio/film-dialogue");
        var manifest = new ObjectMapper().readTree(captions.resolve("tears-of-steel-dialogue.json").toFile());
        assertEquals("CC BY 3.0", manifest.path("media").path("license").asText());
        assertTrue(manifest.path("media").path("url").asText().startsWith("https://download.blender.org/"));
        assertEquals("en", manifest.path("captions").path("language").asText());

        assertFalse(manifest.path("captions").path("speakerLabels").asBoolean());
        assertEquals("ce9578f6fe098a5821045a38884b229160f9e7ba27890448a92f5be330c6e6fe",
                manifest.path("captions").path("sha256").asText());
        Path subtitle = captions.resolve("TOS-en.srt");
        assertTrue(Files.size(subtitle) < 1_000_000);
        assertEquals(manifest.path("captions").path("sha256").asText(),
                HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(subtitle))));

        var names = new HashSet<String>();
        for (var item : manifest.path("cases")) {
            String name = item.path("audioFile").asText();
            assertTrue(name.matches("tos-[a-z-]+\\.wav"));
            assertTrue(names.add(name), "Unique dialogue fixture");
            Path file = audio.resolve(name);
            assertTrue(Files.size(file) < 1_000_000, "Small committed audio fixture: " + name);
            assertEquals(item.path("audioSha256").asText(),
                    HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))));
            long duration = item.path("endMillis").asLong() - item.path("startMillis").asLong();
            assertTrue(duration > 0 && duration <= 30_000, "Bounded source interval: " + name);
            assertFalse(item.path("cueIds").isEmpty(), "Published reference cues exist: " + name);
            if (item.path("qualityEligible").asBoolean()) {
                assertEquals(0.2, item.path("maximumWer").asDouble(), "The unchanged development gate is explicit");
            } else {
                assertFalse(item.path("qualityExclusionReason").asText().isBlank(), "An incomplete utterance is not scored");
            }
            if (item.path("speakerStatus").asText().equals("UNRESOLVED")) {
                assertTrue(item.path("speakerTurns").isEmpty(), "Unresolved speakers are not guessed");
            }
        }
        try (var files = Files.list(audio)) {
            assertEquals(names, files.map(path -> path.getFileName().toString())
                    .filter(name -> name.startsWith("tos-") && name.endsWith(".wav")).collect(Collectors.toSet()));
        }
        assertFalse(Files.exists(audio.resolve("tears_of_steel_720p.mov")), "The full film remains outside source resources");
    }

    @Test void cosmosDialogueFixturePinsPublishedCaptionCurationAndSmallPcm() throws Exception {
        Path base = root();
        Path captions = base.resolve("atf-test-speech/src/test/resources/captions");
        Path audio = base.resolve("atf-test-speech/src/test/resources/audio/film-dialogue");
        var manifest = new ObjectMapper().readTree(captions.resolve("cosmos-laundromat-dialogue.json").toFile());
        assertEquals("CC BY-SA 3.0", manifest.path("media").path("license").asText());
        assertEquals("Blender Foundation", manifest.path("media").path("attribution").asText());
        assertEquals("2005b86dcfa46a0fb2d78bb9954c56dd4638366d625ac456ad45693f461f2b93",
                manifest.path("media").path("videoSha256").asText());
        assertEquals("PUBLISHED_SUBTITLE", manifest.path("captions").path("origin").asText());
        assertEquals("240a514e80b70b74d424fdd26c9db2203fadc871318484046ba3b74908f5bbc0",
                manifest.path("captions").path("sha256").asText());
        Path curated = captions.resolve(manifest.path("captions").path("curatedFile").asText());
        assertEquals(manifest.path("captions").path("curatedSha256").asText(),
                HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(curated))));
        var item = manifest.path("cases").get(0);
        assertEquals(0.2, item.path("maximumWer").asDouble());
        assertEquals(139800, item.path("startMillis").asLong());
        assertEquals(159800, item.path("endMillis").asLong());
        Path clip = audio.resolve(item.path("audioFile").asText());
        assertTrue(Files.size(clip) < 1_000_000);
        assertEquals(item.path("audioSha256").asText(), HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(clip))));
        assertEquals(320000, manifest.path("audioPreparation").path("samples").asLong());
        assertTrue(manifest.path("annotationPolicy").asText().contains("not independent acoustic adjudication"));
        assertEquals(8, manifest.path("speakerAnnotations").size());
        assertTrue(manifest.path("speakerAnnotations").get(6).path("label").isNull(),
                "An untagged cue remains unresolved");
        try (var files = Files.list(audio)) {
            assertEquals(1, files.map(path -> path.getFileName().toString())
                    .filter(name -> name.startsWith("cosmos-") && name.endsWith(".wav")).collect(Collectors.toSet()).size());
        }
    }
    @Test void elephantsDreamDialogueReferencesAndPcmRemainPinnedDevelopmentOnly() throws Exception {
        Path base = root();
        Path captions = base.resolve("atf-test-speech/src/test/resources/captions");
        Path audio = base.resolve("atf-test-speech/src/test/resources/audio/film-dialogue");
        var manifest = new ObjectMapper().readTree(captions.resolve("elephants-dream-dialogue.json").toFile());
        assertEquals("CC BY 2.5 (official film release)", manifest.path("media").path("license").asText());
        assertTrue(manifest.path("media").path("attribution").asText().contains("Blender Foundation"));
        assertTrue(manifest.path("media").path("sha256").asText().matches("[a-f0-9]{64}"));
        assertEquals("PUBLISHED_SUBTITLE", manifest.path("captions").path("origin").asText());
        assertEquals("en", manifest.path("captions").path("language").asText());
        assertEquals("https://commons.wikimedia.org/wiki/TimedText:Elephants_Dream(HQ).webm.en.srt",
                manifest.path("captions").path("sourceUrl").asText());
        assertEquals("CC BY-SA 4.0 (Wikimedia Commons terms for unstructured text)",
                manifest.path("captions").path("license").asText());
        assertEquals("https://creativecommons.org/licenses/by-sa/4.0/",
                manifest.path("captions").path("licenseUrl").asText());
        assertEquals("180598373", manifest.path("captions").path("sourceRevisionId").asText());
        assertEquals("https://commons.wikimedia.org/wiki/File:Elephants_Dream(HQ).webm",
                manifest.path("captions").path("sourceMediaFilePage").asText());
        assertEquals("CC BY-SA 2.5", manifest.path("captions").path("sourceMediaLicense").asText());
        assertEquals("8b1d6e46bf7b1161f08c296a008c36f45f1c3a3d26e0a36b411f72c5a4eba62a",
                manifest.path("captions").path("sha256").asText());
        Path subtitle = captions.resolve("elephants-dream-en.srt");
        assertEquals(manifest.path("captions").path("sha256").asText(), HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(subtitle))));
        assertEquals(4, manifest.path("cases").size());
        assertEquals(0.2, manifest.path("cases").get(0).path("maximumWer").asDouble());

        var names = new HashSet<String>();
        for (var item : manifest.path("cases")) {
            String name = item.path("audioFile").asText();
            assertTrue(name.matches("ed-[a-z-]+\\.wav"));
            assertTrue(names.add(name), "Each dialogue excerpt has a unique file");
            Path file = audio.resolve(name);
            assertTrue(Files.size(file) < 1_000_000, "Dialogue audio remains a small fixture");
            assertEquals(item.path("audioSha256").asText(), HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))));
            long duration = item.path("endMillis").asLong() - item.path("startMillis").asLong();
            assertTrue(duration > 0 && duration <= 30_000);
            assertEquals(duration * 16, item.path("samples").asLong());
            assertEquals(0.2, item.path("maximumWer").asDouble());
            assertEquals("UNRESOLVED", item.path("speakerStatus").asText());
            assertTrue(item.path("speakerTurns").isEmpty(), "No voice identity is guessed from captions");
            assertFalse(item.path("cueIds").isEmpty());
        }
        try (var files = Files.list(audio)) {
            assertEquals(names, files.map(path -> path.getFileName().toString())
                    .filter(name -> name.startsWith("ed-") && name.endsWith(".wav")).collect(Collectors.toSet()));
        }
        assertFalse(Files.exists(audio.resolve("ed_hd.mp4")), "The complete film remains external to source resources");
    }
    @Test void sintelFullFilmFixturesPinOfficialCaptionAndIndependentTurnHints() throws Exception {
        Path base = root();
        Path captions = base.resolve("atf-test-speech/src/test/resources/captions");
        Path audio = base.resolve("atf-test-speech/src/test/resources/audio/film-dialogue");
        var manifest = new ObjectMapper().readTree(captions.resolve("sintel-full-dialogue.json").toFile());
        assertEquals("CC BY 3.0", manifest.path("media").path("license").asText());
        assertEquals("1918a22b3e9829605a3656949b0b5e2b96a4583b", manifest.path("media").path("sha1").asText());
        assertEquals("https://durian.blender.org/wp-content/content/subtitles/sintel_en.srt",
                manifest.path("captions").path("sourceUrl").asText());
        assertEquals("4ed7e1f1bc5ff69fe33606960e4c048ba6766237bf33b132fef76e1a92cb64b2",
                manifest.path("captions").path("sha256").asText());
        assertEquals("13782796", manifest.path("captions").path("independentTranscriptRevision").asText());
        assertEquals("SCRIPT_CONTEXT_ONLY", manifest.path("cases").get(1).path("speakerStatus").asText());
        assertTrue(manifest.path("annotationPolicy").asText().contains("not acoustic diarization truth"));

        Path subtitle = captions.resolve("sintel-full-en.srt");
        assertEquals(1514, Files.size(subtitle));
        assertEquals(manifest.path("captions").path("sha256").asText(), HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(subtitle))));
        var names = new HashSet<String>();
        for (var item : manifest.path("cases")) {
            String name = item.path("audioFile").asText();
            assertTrue(name.matches("sintel-[a-z-]+\\.wav"));
            assertTrue(names.add(name), "Unique full-film dialogue fixture");
            assertTrue(Files.size(audio.resolve(name)) < 1_000_000);
            assertEquals(item.path("audioSha256").asText(), HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(audio.resolve(name)))));
            long duration = item.path("endMillis").asLong() - item.path("startMillis").asLong();
            assertEquals(duration * 16, item.path("samples").asLong());
            assertEquals(0.2, item.path("maximumWer").asDouble());
            assertFalse(item.path("cueIds").isEmpty());
        }
        try (var files = Files.list(audio)) {
            assertEquals(names, files.map(path -> path.getFileName().toString())
                    .filter(name -> name.startsWith("sintel-") && name.endsWith(".wav"))
                    .collect(Collectors.toSet()));
        }
        assertFalse(Files.exists(audio.resolve("sintel-2048-stereo_512kb.mp4")),
                "The complete film remains outside test resources");
    }


    @Test void spriteFrightDialoguePinsDistinctLicensesSubtitleTransformAndSmallAudio() throws Exception {
        Path base = root();
        Path captions = base.resolve("atf-test-speech/src/test/resources/captions");
        Path audio = base.resolve("atf-test-speech/src/test/resources/audio/film-dialogue");
        var manifest = new ObjectMapper().readTree(captions.resolve("sprite-fright-dialogue.json").toFile());
        assertEquals("CC BY 1.0", manifest.path("media").path("license").asText());
        assertEquals("(CC) Blender Foundation | studio.blender.org",
                manifest.path("media").path("attribution").asText());
        assertEquals("7cfc8b8c6eeb19685048a289aca208a01356f5082b470fb9f4d933fe4b2087ef",
                manifest.path("media").path("sha256").asText());
        assertEquals("CC BY-SA 4.0", manifest.path("captions").path("license").asText());
        assertEquals("1067494470", manifest.path("captions").path("revision").asText());
        assertEquals("PUBLISHED_SUBTITLE", manifest.path("captions").path("origin").asText());
        assertFalse(manifest.path("captions").path("speakerLabels").asBoolean());

        Path source = captions.resolve("sprite-fright-en-source.srt");
        byte[] sourceBytes = Files.readAllBytes(source);
        assertEquals(5548, sourceBytes.length);
        assertEquals(manifest.path("captions").path("sha256").asText(),
                HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(sourceBytes)));
        byte[] curated = new String(sourceBytes, StandardCharsets.UTF_8)
                .replace("<i>", "").replace("</i>", "").getBytes(StandardCharsets.UTF_8);
        assertEquals(manifest.path("captions").path("curatedBytes").asInt(), curated.length);
        assertEquals(manifest.path("captions").path("curatedSha256").asText(),
                HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(curated)));

        var names = new HashSet<String>();
        assertEquals(5, manifest.path("cases").size());
        for (var item : manifest.path("cases")) {
            String name = item.path("audioFile").asText();
            assertTrue(name.matches("sprite-fright-[a-z-]+\\.wav"));
            assertTrue(names.add(name), "Unique bounded dialogue WAV");
            Path file = audio.resolve(name);
            assertTrue(Files.size(file) < 1_000_000, "Small committed source excerpt: " + name);
            assertEquals(item.path("audioSha256").asText(), HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))));
            long duration = item.path("endMillis").asLong() - item.path("startMillis").asLong();
            assertTrue(duration > 0 && duration <= 30_000, "Bounded selected subtitle interval: " + name);
            assertEquals(duration * 16, item.path("samples").asLong(), "PCM16 mono 16 kHz sample count");
            assertFalse(item.path("cueIds").isEmpty());
            assertEquals("UNRESOLVED", item.path("speakerStatus").asText());
            assertTrue(item.path("speakerTurns").isEmpty(), "Captions do not provide acoustic speaker labels");
            if (item.path("qualityEligible").asBoolean()) {
                assertEquals(0.2, item.path("maximumWer").asDouble(), "Keep the strict development WER threshold");
            } else {
                assertTrue(item.path("qualityExclusionReason").asText().contains("open ellipsis"));
            }
        }
        try (var files = Files.list(audio)) {
            assertEquals(names, files.map(path -> path.getFileName().toString())
                    .filter(name -> name.startsWith("sprite-fright-") && name.endsWith(".wav"))
                    .collect(Collectors.toSet()));
        }
        assertFalse(Files.exists(audio.resolve("sprite-fright-720p.mp4")),
                "The complete film remains outside source test resources");
    }

    @Test void libriSpeechReferencesRemainPinnedDevelopmentOnlyAndSmall() throws Exception {
        Path audio = root().resolve("atf-test-speech/src/test/resources/audio/librispeech");
        var manifest = new ObjectMapper().readTree(audio.resolve("manifest.json").toFile());
        assertEquals(1, manifest.path("schemaVersion").intValue());
        assertEquals("LibriSpeech ASR", manifest.path("dataset").asText());
        assertEquals("https://www.openslr.org/12/", manifest.path("datasetUrl").asText());
        assertEquals("71cacbfb7e2354c4226d01e70d77d5fca3d04ba1", manifest.path("mirrorRevision").asText());
        assertEquals("CC BY 4.0", manifest.path("license").asText());
        assertTrue(manifest.path("attribution").asText().contains("V. Panayotov"));
        assertTrue(manifest.path("classification").asText().contains("not blind holdout"));

        var names = new HashSet<String>();
        var utterances = new HashSet<String>();
        var speakers = new HashSet<String>();
        var splits = new HashMap<String, Integer>();
        for (var item : manifest.path("cases")) {
            String id = item.path("id").asText();
            assertTrue(id.matches("\\d+-\\d+-\\d+"));
            assertTrue(utterances.add(id), "Unique source utterance ID");
            assertTrue(speakers.add(item.path("speakerId").asText()), "Distinct source speaker");
            assertTrue(item.path("sourceFlacSha256").asText().matches("[a-f0-9]{64}"));
            String split = item.path("split").asText();
            assertTrue(Set.of("clean/validation", "other/validation").contains(split));
            splits.merge(split, 1, Integer::sum);
            String name = item.path("audioFile").asText();
            assertEquals(id + ".wav", name);
            assertTrue(names.add(name), "Unique source-aligned WAV");
            Path file = audio.resolve(name);
            assertTrue(Files.size(file) < 1_000_000);
            assertEquals(item.path("audioSha256").asText(), HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))));
            assertTrue(item.path("frameCount").longValue() > 0);
            assertEquals(0.15, item.path("maximumWer").doubleValue());
            assertTrue(item.path("reference").isTextual() && !item.path("reference").asText().isBlank());
        }
        assertEquals(6, utterances.size());
        assertEquals(6, speakers.size());
        assertEquals(Map.of("clean/validation", 3, "other/validation", 3), splits);
        try (var files = Files.list(audio)) {
            assertEquals(names, files.map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".wav")).collect(Collectors.toSet()));
        }
    }

    @Test void nativeExecutionIsExplicitAndNegativeProbeIsOutsideDefaultTestNames() throws Exception {
        Path tests=root().resolve("atf-test-speech/src/test/java/atf/speech/tests");
        String annotation=Files.readString(tests.resolve("support/SpeechNativeTest.java"));
        assertTrue(annotation.contains("@EnabledIfSystemProperty(named = \"atf.speech.native\", matches = \"true\")"));
        assertTrue(Files.exists(tests.resolve("probe/SpeechWrongReferenceProbe.java")));
        assertFalse(Files.exists(tests.resolve("probe/SpeechWrongReferenceTest.java")));
        String pom=Files.readString(root().resolve("pom.xml"));
        assertFalse(pom.contains("Prepare-SpeechRuntime"));
        assertFalse(pom.contains("download-model"));
        assertEquals(List.of(), new SpeechAssertionSourceRules().inspect(tests));
    }
    @Test void operationalModelsAndNativeBinariesAreNotSourceDeliverables() throws Exception {
        assertEquals(List.of(), new SpeechWorkspaceInventory(root()).forbiddenBinaries(), "Forbidden source binary extensions");
    }
}

