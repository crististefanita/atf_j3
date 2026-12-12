package atf.speech.tests.component.corpus;

import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.support.SpeechComponentTest;
import atf.speech.tests.support.captions.CaptionTrack;
import atf.speech.tests.support.captions.FilmDialogueCorpus;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@SpeechComponentTest(source = "CAPTION_FIXTURE / official published EN SRT, pinned film excerpts and provisional speaker/sentence annotations; no ASR or diarization claim")
public class FilmDialogueCorpusComponentTest {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+(?:['’][\\p{L}\\p{N}]+)*");
    @TempDir Path work;

    @ParameterizedTest(name = "{0}: subtitle, timeline and audio bytes are pinned")
    @ValueSource(strings = {"tos-dialogue-opening", "tos-fast-captain-barley", "tos-scene-call-interrupt",
            "tos-fast-celia-thom", "tos-same-speaker-continuation"})
    void pinsEverySelectedDialogueWindowToItsPublishedSrt(String id, RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.load(work);
        JsonNode item = dataset.caseById(id);
        var window = dataset.window(item);
        var pcm = PcmWaveFile.inspect(dataset.audio(item), 1_000_000, Duration.ofSeconds(30));
        long expectedFrames = (item.path("endMillis").asLong() - item.path("startMillis").asLong()) * 16;

        checks.equals("The published EN cue identities remain explicit", strings(item.path("cueIds")), window.cueIds());
        checks.equals("The complete reference equals the selected subtitle text", item.path("referenceText").asText(), window.reference());
        checks.equals("The clip starts on its preselected source timeline", item.path("startMillis").asLong(), window.startMillis());
        checks.equals("The clip ends on its preselected source timeline", item.path("endMillis").asLong(), window.endMillis());
        checks.equals("The PCM16 mono 16 kHz sample count matches the window", expectedFrames, pcm.frames());
        checks.equals("The committed audio fixture remains below one megabyte", true, pcm.bytes() < 1_000_000);
        checks.equals("The audio fixture hash matches its manifest", item.path("audioSha256").asText(), pcm.sha256());
        checks.equals("The original film hash remains pinned", "efa9062d9cdb7a338e40ad530dfdf234806743f29ae6a1a136b97ece4e588e8f",
                dataset.manifest().path("media").path("sha256").asText());
        checks.equals("The source remains under the published license", "CC BY 3.0", dataset.manifest().path("media").path("license").asText());
        checks.equals("The source subtitle bytes remain pinned", "ce9578f6fe098a5821045a38884b229160f9e7ba27890448a92f5be330c6e6fe",
                dataset.manifest().path("captions").path("sha256").asText());
        checks.equals("The published EN subtitle bytes remain pinned", "ce9578f6fe098a5821045a38884b229160f9e7ba27890448a92f5be330c6e6fe",
                PcmWaveFile.sha256(work.resolve("TOS-en.srt")));
        checks.equals("The audio normalizer remains pinned", "1326dde4c84ff1f96fe6b8916c5bed29e163e9b5dccf995f6f3db069d143ec5e",
                dataset.manifest().path("audioPreparation").path("sha256").asText());
        checks.equals("The manually reviewed sentence groups account for every selected cue", window.cueIds(),
                flattened(item.path("sentenceGroups"), "cueIds"));
        if (item.path("speakerStatus").asText().equals("PROVISIONAL_CONTEXT")) {
            checks.equals("Provisional speaker turns account for every selected cue", window.cueIds(),
                    flattened(item.path("speakerTurns"), "cueIds"));
        } else {
            checks.equals("Unresolved dialogue has no invented speaker labels", 0, item.path("speakerTurns").size());
        }
    }

    @Test void speakerTurnsSentenceEndsAndSubtitleCuesRemainSeparate(RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.load(work);
        JsonNode opening = dataset.caseById("tos-dialogue-opening");
        JsonNode continuation = dataset.caseById("tos-same-speaker-continuation");
        int openingSentences = sentenceEnds(opening);
        int openingTransitions = transitions(opening);
        int continuationSentences = sentenceEnds(continuation);

        checks.equals("The official subtitle does not claim speaker labels", false,
                dataset.manifest().path("captions").path("speakerLabels").asBoolean());
        checks.equals("Opening dialogue has four subtitle cues", 4, opening.path("cueIds").size());
        checks.equals("Opening dialogue has two provisional speaker changes", 2, openingTransitions);
        checks.equals("Opening dialogue has three separately annotated sentence ends", 3, openingSentences);
        checks.isTrue("A voice change is not equated with a sentence end", openingTransitions != openingSentences);
        checks.equals("A single sentence can span the semicolon cue boundary", List.of("2", "3"), strings(opening.path("sentenceGroups").get(1).path("cueIds")));
        checks.equals("The same-speaker clip has no annotated speaker transition", 0, transitions(continuation));
        checks.equals("The same-speaker clip contains three complete sentence ends", 3, continuationSentences);
        checks.equals("The deliberately open final utterance is excluded from WER", false, continuation.path("qualityEligible").asBoolean());
        checks.isTrue("The WER exclusion explains the open caption", continuation.path("qualityExclusionReason").asText().contains("open ellipsis"));
        checks.isTrue("The unresolved fast exchange carries no invented speaker labels",
                dataset.caseById("tos-fast-captain-barley").path("speakerTurns").isEmpty());
        checks.equals("The public cue preserves its semicolon continuation", "Look Celia, we have to follow our passions;",
                dataset.captions().cue("2").text());
        checks.equals("The next public cue begins with an ellipsis continuation", "...you have your robotics, and I just want to be awesome in space.",
                dataset.captions().cue("3").text());
        checks.equals("The interrupted phrase keeps its trailing hyphen and ellipsis", "I'm not freaked out by- it's...",
                dataset.captions().cue("5").text());
        checks.equals("The following cue continues the same thought after an ellipsis", "...alright! Fine!",
                dataset.captions().cue("6").text());
    }

    @Test void fastSpeechCandidatesAreSubtitleTimingProxiesOnly(RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.load(work);
        checks.equals("The fast Celia line reaches the independently timed proxy", 260,
                subtitleRate(dataset.captions(), dataset.caseById("tos-fast-celia-thom").path("rateProxyCueIds").get(0).asText()));
        checks.equals("The Barley exchange includes a separately timed rapid cue", 240,
                subtitleRate(dataset.captions(), dataset.caseById("tos-fast-captain-barley").path("rateProxyCueIds").get(1).asText()));
        checks.isTrue("The manifest does not call subtitle timing acoustic speaking-rate ground truth",
                dataset.manifest().path("annotationPolicy").asText().contains("not acoustic speaking rates"));
    }

    @Test void strictSrtReaderRejectsAmbiguousTimingAndIdentity(RecordedAssertions checks) throws Exception {
        for (String body : List.of(
                "1\n00:00:60,000 --> 00:00:61,000\nInvalid second.",
                "1\n00:00:02,000 --> 00:00:01,000\nReversed.",
                "1\n00:00:00,000 --> 00:00:02,000\nFirst.\n\n1\n00:00:01,000 --> 00:00:03,000\nOverlap.",
                "1\n00:00:00,000 --> 00:00:01,000\nFirst.\n\n1\n00:00:01,000 --> 00:00:02,000\nDuplicate id.",
                "one\n00:00:00,000 --> 00:00:01,000\nBad id.")) {
            Path fixture = Files.writeString(work.resolve("invalid-" + Math.abs(body.hashCode()) + ".srt"), body);
            boolean rejected;
            try {
                CaptionTrack.read(fixture, new CaptionTrack.Provenance("en", CaptionTrack.Origin.PUBLISHED_SUBTITLE,
                        PcmWaveFile.sha256(fixture)));
                rejected = false;
            } catch (IllegalArgumentException expected) {
                rejected = true;
            }
            checks.isTrue("Malformed SRT timing or identity is rejected", rejected);
        }
    }

    private static int sentenceEnds(JsonNode item) {
        int count = 0;
        for (JsonNode group : item.path("sentenceGroups")) count += group.path("sentenceEnds").asInt(-1);
        return count;
    }

    private static int transitions(JsonNode item) {
        if (!item.path("speakerStatus").asText().equals("PROVISIONAL_CONTEXT")) return 0;
        return Math.max(0, item.path("speakerTurns").size() - 1);
    }

    private static int subtitleRate(CaptionTrack track, String cueId) {
        var cue = track.cue(cueId);
        var matcher = WORD.matcher(cue.text());
        int words = 0;
        while (matcher.find()) words++;
        return (int) Math.round(words * 60_000.0 / (cue.endMillis() - cue.startMillis()));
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
}
