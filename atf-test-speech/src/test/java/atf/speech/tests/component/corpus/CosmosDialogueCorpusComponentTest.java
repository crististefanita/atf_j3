package atf.speech.tests.component.corpus;

import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.support.SpeechComponentTest;
import atf.speech.tests.support.captions.FilmDialogueCorpus;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@SpeechComponentTest(source = "CAPTION_FIXTURE / published Cosmos EN captions, curated dialogue window and provisional role tags")
public class CosmosDialogueCorpusComponentTest {
    private static final String CASE_ID = "cosmos-dialogue-turns";
    private static final String RAW_CAPTION_SHA = "240a514e80b70b74d424fdd26c9db2203fadc871318484046ba3b74908f5bbc0";
    private static final String VIDEO_SHA = "2005b86dcfa46a0fb2d78bb9954c56dd4638366d625ac456ad45693f461f2b93";
    private static final String AUDIO_SHA = "d133e12c7ac36132c1346abb22524c4aa220c4276b4101b97bb72b5ad5462a8c";
    @TempDir Path work;

    @Test void pinsCompleteDialogueWindowToPublishedCaptionAndPcm(RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadCosmos(work);
        JsonNode item = dataset.caseById(CASE_ID);
        var window = dataset.window(item);
        var pcm = PcmWaveFile.inspect(dataset.audio(item), 1_000_000, Duration.ofSeconds(30));
        long frames = (item.path("endMillis").asLong() - item.path("startMillis").asLong()) * 16;

        checks.equals("The published cues remain complete and ordered",
                List.of("21", "22", "23", "24", "25", "26", "27", "28"), window.cueIds());
        checks.equals("The reference retains published words and punctuation",
                item.path("referenceText").asText(), window.reference());
        checks.equals("The WAV starts at the frozen source timeline", 139800L, window.startMillis());
        checks.equals("The WAV ends after every selected cue", 159800L, window.endMillis());
        checks.equals("PCM16 mono 16 kHz samples match the complete window", frames, pcm.frames());
        checks.equals("The WAV fixture stays below the one-megabyte limit", true, pcm.bytes() < 1_000_000);
        checks.equals("The audio bytes match their manifest", AUDIO_SHA, pcm.sha256());
        checks.equals("The source video hash is pinned", VIDEO_SHA,
                dataset.manifest().path("media").path("videoSha256").asText());
        checks.equals("The published English caption bytes are pinned", RAW_CAPTION_SHA,
                dataset.manifest().path("captions").path("sha256").asText());
        checks.equals("The locally curated caption excerpt is pinned",
                dataset.manifest().path("captions").path("curatedSha256").asText(),
                PcmWaveFile.sha256(work.resolve("cosmos-laundromat-en-dialogue.srt")));
        checks.equals("The video attribution is retained", "Blender Foundation",
                dataset.manifest().path("media").path("attribution").asText());
        checks.equals("The video license is retained", "CC BY-SA 3.0",
                dataset.manifest().path("media").path("license").asText());
        checks.equals("The subtitle-derived sample remains development-only", true,
                dataset.manifest().path("classification").asText().contains("not a blind holdout"));
    }

    @Test void speakerHintsAndSentenceEndsAreIndependentAnnotations(RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadCosmos(work);
        JsonNode item = dataset.caseById(CASE_ID);
        JsonNode annotations = dataset.manifest().path("speakerAnnotations");
        List<String> labels = new ArrayList<>();
        String previousKnown = null;
        int knownTransitions = 0;
        int unresolved = 0;
        for (JsonNode annotation : annotations) {
            JsonNode label = annotation.path("label");
            if (label.isNull()) {
                labels.add("UNRESOLVED");
                previousKnown = null;
                unresolved++;
            } else {
                String current = label.asText();
                labels.add(current);
                if (previousKnown != null && !previousKnown.equals(current)) knownTransitions++;
                previousKnown = current;
            }
        }
        int sentenceEnds = 0;
        List<String> sentenceCueIds = new ArrayList<>();
        for (JsonNode group : item.path("sentenceGroups")) {
            sentenceEnds += group.path("sentenceEnds").asInt(-1);
            group.path("cueIds").forEach(value -> sentenceCueIds.add(value.asText()));
        }

        checks.equals("Every selected cue has a speaker hint or explicit unresolved state", item.path("cueIds").size(), labels.size());
        checks.equals("Known caption context changes role three times before the unresolved cue", 3, knownTransitions);
        checks.equals("The untagged response is not assigned an invented speaker", 1, unresolved);
        checks.equals("Sentence annotation covers the selected cues independently", List.of("21", "22", "23", "24", "25", "26", "27", "28"), sentenceCueIds);
        checks.equals("Two sentence endings remain inside cue 27", 2,
                item.path("sentenceGroups").get(6).path("sentenceEnds").asInt(-1));
        checks.equals("The dialogue contains nine annotated sentence endings", 9, sentenceEnds);
        checks.isTrue("A caption-role transition is not treated as a sentence boundary", knownTransitions != sentenceEnds);
        checks.isTrue("Role labels are explicitly not acoustic diarization truth",
                dataset.manifest().path("annotationPolicy").asText().contains("not independent acoustic adjudication"));
    }
}
