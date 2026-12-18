package atf.speech.tests.component.corpus;

import atf.speech.EngineIdentity;
import atf.speech.Transcript;
import atf.speech.TranscriptionEvidence;
import atf.speech.VoiceActivityEvidence;
import atf.speech.audio.PcmWaveFile;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.tests.support.SpeechComponentTest;
import atf.speech.tests.support.captions.CaptionTrack;
import atf.speech.tests.support.captions.FilmDialogueCorpus;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@SpeechComponentTest(source = "CAPTION_FIXTURE / published Wikimedia EN captions, pinned film PCM and unresolved speaker identity")
public class ElephantsDreamDialogueCorpusComponentTest {
    private static final String CAPTION_SHA = "8b1d6e46bf7b1161f08c296a008c36f45f1c3a3d26e0a36b411f72c5a4eba62a";
    private static final String VIDEO_SHA = "9766c83b135ef10df2d7f5b232058e93cef9199556b2cc44ca234b75e39b1e30";
    private static final String FFMPEG_SHA = "1326dde4c84ff1f96fe6b8916c5bed29e163e9b5dccf995f6f3db069d143ec5e";
    @TempDir Path work;

    @ParameterizedTest(name = "{0}: caption interval, reference and PCM are pinned")
    @ValueSource(strings = {"ed-clockwork-warning", "ed-eyes-command", "ed-left-right-dialogue", "ed-safety-interruption"})
    void pinsPublishedDialogueReferenceToBoundedSourceAlignedAudio(String id, RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadElephantsDream(work);
        JsonNode item = dataset.caseById(id);
        var window = dataset.window(item);
        var pcm = PcmWaveFile.inspect(dataset.audio(item), 1_000_000, Duration.ofSeconds(30));
        long expectedFrames = (item.path("endMillis").asLong() - item.path("startMillis").asLong()) * 16;

        checks.equals("The pinned cue IDs remain in source order", strings(item.path("cueIds")), window.cueIds());
        checks.equals("The published EN reference remains complete", item.path("referenceText").asText(), window.reference());
        checks.equals("The WAV begins on the selected caption interval", item.path("startMillis").asLong(), window.startMillis());
        checks.equals("The WAV ends on the selected caption interval", item.path("endMillis").asLong(), window.endMillis());
        checks.equals("PCM16 mono 16 kHz sample count matches its interval", expectedFrames, pcm.frames());
        checks.equals("Manifest and WAV sample counts agree", item.path("samples").asLong(), pcm.frames());
        checks.equals("Every local excerpt remains under one megabyte", true, pcm.bytes() < 1_000_000);
        checks.equals("The excerpt bytes match their fixed SHA-256", item.path("audioSha256").asText(), pcm.sha256());
        checks.equals("The original source video hash remains recorded", VIDEO_SHA,
                dataset.manifest().path("media").path("sha256").asText());
        checks.equals("The published caption source hash remains fixed", CAPTION_SHA,
                dataset.manifest().path("captions").path("sha256").asText());
        checks.equals("The EN TimedText page is pinned",
                "https://commons.wikimedia.org/wiki/TimedText:Elephants_Dream(HQ).webm.en.srt",
                dataset.manifest().path("captions").path("sourceUrl").asText());
        checks.equals("The Commons subtitle revision remains pinned", "180598373",
                dataset.manifest().path("captions").path("sourceRevisionId").asText());
        checks.equals("TimedText uses its recorded CC BY-SA 4.0 terms",
                "CC BY-SA 4.0 (Wikimedia Commons terms for unstructured text)",
                dataset.manifest().path("captions").path("license").asText());
        checks.equals("The TimedText license URL is recorded",
                "https://creativecommons.org/licenses/by-sa/4.0/",
                dataset.manifest().path("captions").path("licenseUrl").asText());
        checks.equals("The parent Commons video source is recorded",
                "https://commons.wikimedia.org/wiki/File:Elephants_Dream(HQ).webm",
                dataset.manifest().path("captions").path("sourceMediaFilePage").asText());
        checks.equals("The parent Commons video license stays separately recorded", "CC BY-SA 2.5",
                dataset.manifest().path("captions").path("sourceMediaLicense").asText());
        checks.equals("The FFmpeg executable remains pinned", FFMPEG_SHA,
                dataset.manifest().path("audioPreparation").path("executableSha256").asText());
        checks.equals("The source film attribution remains explicit",
                "(c) copyright 2006, Blender Foundation / Netherlands Media Art Institute / www.elephantsdream.org",
                dataset.manifest().path("media").path("attribution").asText());
        checks.equals("The strict development WER threshold stays at 0.20", 0.2, item.path("maximumWer").asDouble());
        checks.equals("The published subtitle does not provide speaker IDs", false,
                dataset.manifest().path("captions").path("speakerLabels").asBoolean());
        checks.equals("Unreviewed acoustic speaker identity stays unresolved", "UNRESOLVED",
                item.path("speakerStatus").asText());
        checks.equals("No speaker identity is invented from caption layout", 0, item.path("speakerTurns").size());
        checks.equals("Sentence annotations cover every cue exactly once", window.cueIds(),
                flattened(item.path("sentenceGroups"), "cueIds"));
    }

    @Test void keepsCueContinuationSentencePunctuationAndSpeakerEvidenceSeparate(RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadElephantsDream(work);
        JsonNode warning = dataset.caseById("ed-clockwork-warning");
        JsonNode command = dataset.caseById("ed-eyes-command");
        CaptionTrack track = dataset.captions();

        checks.equals("An ellipsis cue opens a sentence continuation", "One move out of place...", track.cue("28").text());
        checks.equals("The following cue explicitly continues that sentence", "...and you're ground to a pulp.", track.cue("29").text());
        checks.equals("The continuation spans two cues but has one sentence end", List.of("28", "29"),
                strings(warning.path("sentenceGroups").get(3).path("cueIds")));
        checks.equals("The cue with two dialogue lines preserves the published hyphen", "Why? - Now!", track.cue("35").text());
        checks.equals("Two punctuation ends can occur inside one subtitle cue", 2,
                command.path("sentenceGroups").get(1).path("sentenceEnds").asInt(-1));
        checks.equals("No speaker transition is inferred from the same multi-line cue", 0,
                command.path("speakerTurns").size());
        checks.isTrue("The manifest says captions are not acoustic boundary truth",
                dataset.manifest().path("annotationPolicy").asText().contains("not acoustic sentence-boundary truth"));
        checks.isTrue("The caption source does not claim verified word-level alignment",
                dataset.manifest().path("captions").path("qualityNote").asText().contains("no claim of exact acoustic punctuation"));
    }

    @Test void refusesPartialCaptionCuesAndTranslatedReferences(RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadElephantsDream(work);
        checks.isTrue("A window that starts inside a published cue is rejected",
                rejects(() -> dataset.captions().window(267002, 288995, "en")));
        checks.isTrue("A translated subtitle language cannot authorize this EN reference",
                rejects(() -> dataset.captions().window(267001, 288995, "ro")));
    }

    @Test void serializesLateRepliesWithoutTurningTheirPreservationIntoQualityAcceptance(RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadElephantsDream(work);
        JsonNode item = dataset.caseById("ed-eyes-command");
        var audio = PcmWaveFile.inspect(dataset.audio(item), 1_000_000, Duration.ofSeconds(30));
        var segments = List.of(
                new TranscriptionEvidence.Segment(0, 2210, "Emo, close your eyes. Why? Now!"),
                new TranscriptionEvidence.Segment(10020, 10520, " Okay."),
                new TranscriptionEvidence.Segment(11920, 12420, " Good."));
        String fixtureHash = "0".repeat(64);
        var voiceActivity = new VoiceActivityEvidence("controlled-vad", fixtureHash, 0.30, 80, 4000, 1000);
        var evidence = new TranscriptionEvidence(audio, fixtureHash, Map.of(), voiceActivity, segments, work, 1,
                Duration.ZERO, Duration.ZERO, Duration.ZERO, Duration.ZERO, Duration.ZERO);
        String controlledText = "Emo, close your eyes. Why? Now! Okay. Good.";
        var observed = new Transcript(controlledText,
                new EngineIdentity("controlled-dialogue", "1", "fixture", EngineIdentity.Origin.TEST_FIXTURE),
                Optional.of(evidence));

        String json = SpeechJsonWriter.write(Map.of("transcript", observed.text(), "evidence", observed.evidence().orElseThrow()));
        var serialized = new ObjectMapper().readTree(json);
        var serializedEvidence = serialized.path("evidence");
        var serializedSegments = new ArrayList<TranscriptionEvidence.Segment>();
        for (JsonNode segment : serializedEvidence.path("segments")) {
            serializedSegments.add(new TranscriptionEvidence.Segment(segment.path("fromMilliseconds").asLong(-1),
                    segment.path("toMilliseconds").asLong(-1), segment.path("text").asText()));
        }

        checks.equals("The complete transcript retains both late replies", controlledText, serialized.path("transcript").asText());
        checks.equals("All replies keep their original intervals and text", segments, serializedSegments);
        checks.equals("The serialized evidence identifies the pinned source WAV", item.path("audioSha256").asText(),
                serializedEvidence.path("audio").path("sha256").asText());
        var assessment = TranscriptAssessment.evaluate(dataset.window(item).reference(), observed, item.path("maximumWer").asDouble());
        var edits = assessment.edits();
        checks.equals("Strict WER still counts the caption spelling and missing dash", List.of(1, 1, 0),
                List.of(edits.substitutions(), edits.deletions(), edits.insertions()));
        checks.isFalse("Preserving the late replies does not meet the unchanged strict WER gate", assessment.accepted());
    }

    private static List<String> strings(JsonNode array) {
        var values = new ArrayList<String>();
        array.forEach(value -> values.add(value.asText()));
        return List.copyOf(values);
    }

    private static List<String> flattened(JsonNode groups, String field) {
        var values = new ArrayList<String>();
        for (JsonNode group : groups) group.path(field).forEach(value -> values.add(value.asText()));
        return List.copyOf(values);
    }

    private interface Action { void run() throws Exception; }

    private static boolean rejects(Action action) throws Exception {
        try { action.run(); return false; }
        catch (IllegalArgumentException expected) { return true; }
    }
}
