package atf.speech.tests.component.corpus;

import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.support.SpeechComponentTest;
import atf.speech.tests.support.captions.FilmDialogueCorpus;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@SpeechComponentTest(source = "CAPTION_FIXTURE / pinned Blender Sprite Fright EN SRT and bounded PCM dialogue samples")
public class SpriteFrightDialogueCorpusComponentTest {
    private static final String VIDEO_SHA = "7cfc8b8c6eeb19685048a289aca208a01356f5082b470fb9f4d933fe4b2087ef";
    private static final String SOURCE_CAPTION_SHA = "ba6bea9769990ea8e91c9c32d76a6c4f94e93e52627bf7ff9eba4c82dfe8b302";
    private static final String FFMPEG_SHA = "1326dde4c84ff1f96fe6b8916c5bed29e163e9b5dccf995f6f3db069d143ec5e";
    @TempDir Path work;

    @ParameterizedTest(name = "{0}: source cues, transcript reference and WAV bytes are pinned")
    @ValueSource(strings = {"sprite-fright-snail-intro", "sprite-fright-fast-banter",
            "sprite-fright-interruption", "sprite-fright-sprite-exchange", "sprite-fright-distress-run"})
    void pinsCompletePublishedCueWindowsToExactAudioFixtures(String id, RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadSpriteFright(work);
        JsonNode item = dataset.caseById(id);
        var window = dataset.window(item);
        var pcm = PcmWaveFile.inspect(dataset.audio(item), 1_000_000, Duration.ofSeconds(30));
        long durationMillis = item.path("endMillis").asLong() - item.path("startMillis").asLong();

        checks.equals("Published cue IDs remain complete and ordered", strings(item.path("cueIds")), window.cueIds());
        checks.equals("The exact curated EN caption text and punctuation remain pinned",
                item.path("referenceText").asText(), window.reference());
        checks.equals("PCM16 mono 16 kHz frames match the source interval", durationMillis * 16, pcm.frames());
        checks.equals("Manifest sample count matches inspected PCM", item.path("samples").asLong(), pcm.frames());
        checks.equals("Each committed audio fixture remains below one megabyte", true, pcm.bytes() < 1_000_000);
        checks.equals("Fixture bytes match pinned SHA-256", item.path("audioSha256").asText(), pcm.sha256());
        checks.equals("Pinned original film media hash remains explicit", VIDEO_SHA,
                dataset.manifest().path("media").path("sha256").asText());
        checks.equals("Pinned original caption source hash remains explicit", SOURCE_CAPTION_SHA,
                dataset.manifest().path("captions").path("sha256").asText());
        checks.equals("Subtitle license is separate from the film license", "CC BY-SA 4.0",
                dataset.manifest().path("captions").path("license").asText());
        checks.equals("Film license is the official project license", "CC BY 1.0",
                dataset.manifest().path("media").path("license").asText());
        checks.equals("FFmpeg executable remains pinned", FFMPEG_SHA,
                dataset.manifest().path("audioPreparation").path("executableSha256").asText());
        checks.equals("Published subtitles do not claim speaker identity", false,
                dataset.manifest().path("captions").path("speakerLabels").asBoolean());
        checks.equals("All speaker attribution remains unresolved", "UNRESOLVED", item.path("speakerStatus").asText());
        checks.equals("No script-derived speaker turns are used", 0, item.path("speakerTurns").size());

        if (item.path("qualityEligible").asBoolean()) {
            checks.equals("Eligible case keeps the unchanged strict development WER limit", 0.2,
                    item.path("maximumWer").asDouble());
        } else {
            checks.isTrue("Open ellipsis is explicitly excluded from complete-utterance WER",
                    item.path("qualityExclusionReason").asText().contains("open ellipsis"));
        }

        checks.isTrue("A window clipped by one millisecond is rejected",
                rejects(() -> dataset.captions().window(item.path("startMillis").asLong() + 1,
                        item.path("endMillis").asLong(), "en")));
        checks.isTrue("A translated language cannot authorize the English reference",
                rejects(() -> dataset.captions().window(item.path("startMillis").asLong(),
                        item.path("endMillis").asLong(), "ro")));
    }

    @Test void verifiesSourceSrtCurationIsOnlyExactEmphasisMarkupRemoval(RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadSpriteFright(work);
        byte[] source;
        try (InputStream input = getClass().getResourceAsStream("/captions/sprite-fright-en-source.srt")) {
            if (input == null) throw new IllegalStateException("Missing pinned Sprite Fright source SRT");
            source = input.readAllBytes();
        }
        String sourceText = new String(source, java.nio.charset.StandardCharsets.UTF_8);
        byte[] expectedCurated = sourceText.replace("<i>", "").replace("</i>", "")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] actualCurated = Files.readAllBytes(work.resolve("sprite-fright-en-curated.srt"));

        checks.equals("Original published SRT bytes match their revision pin", SOURCE_CAPTION_SHA, sha256(source));
        checks.equals("Parser curation removes no text except literal emphasis tags",
                sha256(expectedCurated), sha256(actualCurated));
        checks.equals("Curated SRT bytes match the manifest pin",
                dataset.manifest().path("captions").path("curatedSha256").asText(), sha256(actualCurated));
        checks.equals("Italic scientific name survives deterministic markup removal",
                "Aw, you cute little Cornu aspersum.", dataset.captions().cue("2").text());
        checks.equals("All five selected excerpts are in the pinned corpus", 5,
                dataset.manifest().path("cases").size());
        checks.isTrue("The official community subtitle revision is pinned",
                dataset.manifest().path("captions").path("revision").asText().equals("1067494470"));
        checks.isTrue("The source quality note warns that caption coverage is incomplete",
                dataset.manifest().path("captions").path("qualityNote").asText().contains("omitted lines"));
        checks.isTrue("Speaker-turn ground truth remains explicitly absent",
                dataset.manifest().path("annotationPolicy").asText().contains("UNRESOLVED"));
    }

    private static List<String> strings(JsonNode values) {
        var result = new ArrayList<String>();
        values.forEach(value -> result.add(value.asText()));
        return List.copyOf(result);
    }

    private interface Action { void run() throws Exception; }

    private static boolean rejects(Action action) throws Exception {
        try { action.run(); return false; }
        catch (IllegalArgumentException expected) { return true; }
    }

    private static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
}
