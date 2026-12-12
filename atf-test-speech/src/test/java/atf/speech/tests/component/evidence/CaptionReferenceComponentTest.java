package atf.speech.tests.component.evidence;

import atf.speech.audio.PcmWaveFile;
import atf.speech.EngineIdentity;
import atf.speech.Transcript;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.quality.WordErrorRate;
import atf.speech.tests.support.SpeechComponentTest;
import atf.speech.tests.support.captions.CaptionTrack;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@SpeechComponentTest(source = "CAPTION_FIXTURE / published independent development reference; no recognition or acoustic acceptance")
public class CaptionReferenceComponentTest {
    @TempDir Path work;

    @Test void preservesCompletePublishedCuesAndTheirOriginalPunctuation(RecordedAssertions checks) throws Exception {
        var track = fixture();
        var first = track.window(18400, 27200, "en");
        checks.equals("The selected cue identities remain explicit", List.of("1", "2"), first.cueIds());
        checks.equals("Subtitle words and punctuation are preserved", "This blade has a dark past. It has shed much innocent blood.", first.reference());
        checks.equals("The input audio timeline is retained", 18400L, first.startMillis());
        var next = track.window(28600, 37600, "en");
        checks.equals("Multiline captions keep word boundaries and apostrophes",
                "You're a fool for traveling alone, so completely unprepared. You're lucky your blood's still flowing. Thank you.", next.reference());
    }

    @Test void rejectsCutCuesDemoAnnotationsAndLanguageMismatch(RecordedAssertions checks) throws Exception {
        var track = fixture();
        checks.isTrue("A start inside spoken dialogue is rejected", rejects(() -> track.window(19000, 27200, "en")));
        checks.isTrue("An end inside dialogue is rejected", rejects(() -> track.window(18400, 23000, "en")));
        checks.isTrue("The MDN demo Test cue is not an acoustic reference", rejects(() -> track.window(0, 13000, "en")));
        checks.isTrue("A translation language cannot stand in for the original", rejects(() -> track.window(18400, 27200, "ro")));
        checks.isTrue("A window without dialogue is rejected", rejects(() -> track.window(13000, 18000, "en")));
    }

    @Test void keepsVariableSubtitleGapsAsTimelineEvidenceOnly(RecordedAssertions checks) throws Exception {
        var track = fixture();
        checks.equals("Sintel A / published cue gap in milliseconds", 1300L, track.gapBetweenCuesMillis("1", "2"));
        checks.equals("Sintel B / short published cue gap in milliseconds", 300L, track.gapBetweenCuesMillis("3", "4"));
        checks.equals("Sintel B / following published cue gap in milliseconds", 450L, track.gapBetweenCuesMillis("4", "5"));
        checks.equals("Sintel C / first published cue gap in milliseconds", 400L, track.gapBetweenCuesMillis("6", "7"));
        checks.equals("Sintel C / second published cue gap in milliseconds", 1200L, track.gapBetweenCuesMillis("7", "8"));
        checks.equals("Sintel C / third published cue gap in milliseconds", 500L, track.gapBetweenCuesMillis("8", "9"));
        checks.equals("Sintel C / fourth published cue gap in milliseconds", 1200L, track.gapBetweenCuesMillis("9", "10"));
        checks.equals("Sintel C / fifth published cue gap in milliseconds", 2850L, track.gapBetweenCuesMillis("10", "11"));
        checks.isTrue("A non-adjacent cue pair is not reported as one pause", rejects(() -> track.gapBetweenCuesMillis("1", "3")));
    }

    @Test void keepsSintelContextExperimentSeparateAndPinsCompleteCueWindows(RecordedAssertions checks) throws Exception {
        JsonNode manifest;
        try (var input = getClass().getResourceAsStream("/captions/sintel-smoke.json")) {
            manifest = new ObjectMapper().readTree(input);
        }
        JsonNode baseline = findById(manifest.path("cases"), "sintel-c");
        JsonNode experiment = findById(manifest.path("contextExperiments"), "sintel-c-context");
        if (baseline == null || experiment == null) throw new IllegalStateException("Missing Sintel context audit metadata");
        var track = fixture();
        var core = track.window(baseline.path("startMillis").asLong(), baseline.path("endMillis").asLong(), "en");
        var context = track.window(experiment.path("startMillis").asLong(), experiment.path("endMillis").asLong(), "en");
        checks.isTrue("A start inside preceding cue 4 remains rejected", rejects(() -> track.window(35500, context.endMillis(), "en")));

        checks.equals("Context remains an experiment beside the three original cases", 3, manifest.path("cases").size());
        checks.equals("The original C window still selects cues 6-11", List.of("6", "7", "8", "9", "10", "11"), core.cueIds());
        checks.equals("The context interval contains complete adjacent cues 5-12",
                List.of("5", "6", "7", "8", "9", "10", "11", "12"), context.cueIds());
        checks.equals("The experiment identifies the unchanged C core", core.cueIds(), strings(experiment.path("targetCueIds")));
        checks.equals("The pinned original audio keeps its 400 ms pre-cue margin", 400L,
                track.cue("6").startMillis() - core.startMillis());
        checks.equals("The pinned original audio keeps its 200 ms post-cue margin", 200L,
                core.endMillis() - track.cue("11").endMillis());
        checks.equals("Context begins exactly at the end of complete cue 4", track.cue("4").endMillis(), context.startMillis());
        checks.equals("Context begins 450 ms after the complete preceding cue and before cue 5", 450L,
                track.cue("5").startMillis() - context.startMillis());
        checks.equals("Context ends 1630 ms after the adjacent closing cue", 1630L,
                context.endMillis() - track.cue("12").endMillis());
        checks.equals("The paired context WER gate remains unchanged", 0.2, experiment.path("maximumWer").asDouble());
        checks.equals("The paired context uses hash-stable precise seeking", "precise", experiment.path("seekMode").asText());
        checks.equals("The experiment declares the existing C comparison", "sintel-c", experiment.path("comparedCaseId").asText());
    }
    @Test void requiresExactHashesAndRejectsGeneratedOrTranslatedReferences(RecordedAssertions checks) throws Exception {
        Path file = file("WEBVTT\n\n1\n00:00:00.000 --> 00:00:01.000\nA sentence.\n");
        checks.isTrue("Changed caption bytes invalidate the declared source",
                rejects(() -> CaptionTrack.read(file, new CaptionTrack.Provenance("en", CaptionTrack.Origin.PUBLISHED_SUBTITLE, "0".repeat(64)))));
        for (var origin : List.of(CaptionTrack.Origin.AUTOMATIC, CaptionTrack.Origin.TRANSLATED)) {
            var track = CaptionTrack.read(file, new CaptionTrack.Provenance("en", origin, PcmWaveFile.sha256(file)));
            checks.isTrue("The reference refuses origin " + origin, rejects(() -> track.window(0, 1000, "en")));
        }
    }

    @Test void refusesBrokenTimingDuplicateIdsAndOverlappingCues(RecordedAssertions checks) throws Exception {
        for (String body : List.of(
                "1\n00:00:60.000 --> 00:01:01.000\nText.",
                "1\n00:00:02.000 --> 00:00:01.000\nText.",
                "1\n00:00:00.000 --> 00:00:01.000\nText.\n\n1\n00:00:01.000 --> 00:00:02.000\nOther.",
                "1\n00:00:00.000 --> 00:00:02.000\nText.\n\n2\n00:00:01.000 --> 00:00:03.000\nOther.")) {
            Path path = file("WEBVTT\n\n" + body);
            checks.isTrue("Ambiguous caption timing or identity is rejected", rejects(() -> read(path)));
        }
    }

    @Test void retainsFullUnicodeTextAndUsesCanonicalStrictWer(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        String reference = "The label is «Astăzi». ".repeat(15).strip();
        Path path = file("WEBVTT\n\n1\n00:00:00.000 --> 00:00:10.000\n" + reference);
        var selected = CaptionTrack.read(path, new CaptionTrack.Provenance("en", CaptionTrack.Origin.PUBLISHED_SUBTITLE,
                PcmWaveFile.sha256(path))).window(0, 10000, "en");
        observation.record("caption-full-text-fixture", TranscriptAssessment.evaluate(reference,
                new Transcript(selected.reference(), new EngineIdentity("caption-fixture", "1", "none", EngineIdentity.Origin.TEST_FIXTURE)), 0.0));
        checks.equals("References beyond the 240-character report preview are not truncated", reference, selected.reference());
        checks.isTrue("The fixture exercises full text beyond the preview", reference.length() > 240);
        checks.equals("Diacritics remain material to strict WER", 1, WordErrorRate.evaluate("Astăzi începe.", "Astazi începe.").errors());
        checks.equals("Punctuation remains material to strict WER", 1, WordErrorRate.evaluate("A sentence.", "A sentence").errors());
    }

    private CaptionTrack fixture() throws Exception {
        Path destination = work.resolve("sintel-en.vtt");
        try (var input = getClass().getResourceAsStream("/captions/sintel-en.vtt")) { Files.copy(input, destination); }
        return CaptionTrack.read(destination, new CaptionTrack.Provenance("en", CaptionTrack.Origin.PUBLISHED_SUBTITLE,
                "82da8127b0620ec080d99b99f1954783389482add071a896c3251bb88a42c600"));
    }
    private static JsonNode findById(JsonNode items, String id) {
        for (JsonNode item : items) if (item.path("id").asText().equals(id)) return item;
        return null;
    }

    private static List<String> strings(JsonNode array) {
        var values = new java.util.ArrayList<String>();
        array.forEach(value -> values.add(value.asText()));
        return List.copyOf(values);
    }
    private Path file(String text) throws Exception { return Files.writeString(Files.createTempFile(work, "caption-", ".vtt"), text); }
    private CaptionTrack read(Path path) throws Exception {
        return CaptionTrack.read(path, new CaptionTrack.Provenance("en", CaptionTrack.Origin.PUBLISHED_SUBTITLE, PcmWaveFile.sha256(path)));
    }
    private interface Action { void run() throws Exception; }
    private static boolean rejects(Action action) throws Exception {
        try { action.run(); return false; } catch (IllegalArgumentException expected) { return true; }
    }
}
