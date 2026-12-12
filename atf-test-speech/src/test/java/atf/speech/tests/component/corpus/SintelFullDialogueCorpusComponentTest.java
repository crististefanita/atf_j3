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
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@SpeechComponentTest(source = "CAPTION_FIXTURE / full-film Sintel EN SRT, independent transcript cross-check and bounded source PCM")
public class SintelFullDialogueCorpusComponentTest {
    private static final String CAPTION_SHA = "4ed7e1f1bc5ff69fe33606960e4c048ba6766237bf33b132fef76e1a92cb64b2";
    private static final String VIDEO_SHA = "93df4e31869e879354a5055a8549fb9335df0f5f73f4963c9bf0db2c888bb704";
    private static final String FFMPEG_SHA = "1326dde4c84ff1f96fe6b8916c5bed29e163e9b5dccf995f6f3db069d143ec5e";
    @TempDir Path work;

    @ParameterizedTest(name = "{0}: source cues, reference and WAV bytes are pinned")
    @ValueSource(strings = {"sintel-long-pause", "sintel-dragonlands-turn"})
    void pinsFullFilmDialogueToCompletePublishedCues(String id, RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadSintelFull(work);
        JsonNode item = dataset.caseById(id);
        var window = dataset.window(item);
        var pcm = PcmWaveFile.inspect(dataset.audio(item), 1_000_000, Duration.ofSeconds(30));
        long duration = item.path("endMillis").asLong() - item.path("startMillis").asLong();

        checks.equals("The source cue IDs remain complete and ordered", strings(item.path("cueIds")), window.cueIds());
        checks.equals("The reference retains the published EN text and punctuation",
                item.path("referenceText").asText(), window.reference());
        checks.equals("The selected source interval starts at its pinned offset", item.path("startMillis").asLong(), window.startMillis());
        checks.equals("The selected source interval ends after every pinned cue", item.path("endMillis").asLong(), window.endMillis());
        checks.equals("PCM16 mono 16 kHz frames match the frozen interval", duration * 16, pcm.frames());
        checks.equals("Manifest sample count agrees with inspected PCM", item.path("samples").asLong(), pcm.frames());
        checks.equals("Each committed WAV remains below one megabyte", true, pcm.bytes() < 1_000_000);
        checks.equals("Fixture bytes match the fixed audio SHA-256", item.path("audioSha256").asText(), pcm.sha256());
        checks.equals("The downloaded film bytes remain pinned", VIDEO_SHA,
                dataset.manifest().path("media").path("sha256").asText());
        checks.equals("The published EN SRT bytes remain pinned", CAPTION_SHA,
                dataset.manifest().path("captions").path("sha256").asText());
        checks.equals("The installed caption fixture matches its pin", CAPTION_SHA,
                PcmWaveFile.sha256(work.resolve("sintel-full-en.srt")));
        checks.equals("The official Blender SRT endpoint remains pinned",
                "https://durian.blender.org/wp-content/content/subtitles/sintel_en.srt",
                dataset.manifest().path("captions").path("sourceUrl").asText());
        checks.equals("The independent transcript revision remains pinned", "13782796",
                dataset.manifest().path("captions").path("independentTranscriptRevision").asText());
        checks.equals("The official project license remains explicit", "CC BY 3.0",
                dataset.manifest().path("media").path("license").asText());
        checks.equals("FFmpeg remains pinned to the verified executable", FFMPEG_SHA,
                dataset.manifest().path("audioPreparation").path("executableSha256").asText());
        checks.equals("The film and subtitle attribution remains explicit",
                "(c) copyright Blender Foundation | durian.blender.org",
                dataset.manifest().path("media").path("attribution").asText());
        checks.equals("Published subtitles do not claim speaker labels", false,
                dataset.manifest().path("captions").path("speakerLabels").asBoolean());
        checks.equals("WER remains at the existing development limit", 0.2, item.path("maximumWer").asDouble());
        checks.equals("Only complete subtitle cues contribute to the window", window.cueIds(),
                flattened(item.path("sentenceGroups"), "cueIds"));
    }

    @Test void separatesLongCaptionGapSentenceEndAndExplicitTranscriptTurn(RecordedAssertions checks) throws Exception {
        var dataset = FilmDialogueCorpus.loadSintelFull(work);
        JsonNode pause = dataset.caseById("sintel-long-pause");
        JsonNode turn = dataset.caseById("sintel-dragonlands-turn");
        CaptionTrack captions = dataset.captions();
        JsonNode turns = turn.path("speakerTurns");
        JsonNode gap = pause.path("captionGapPcm");
        PcmGapEvidence measuredGap = measureCaptionGap(dataset.audio(pause), gap);

        checks.equals("Cue 14 preserves the complete first sentence", "Hey, sit still.", captions.cue("14").text());
        checks.equals("Cue 15 preserves the later sentence", "Good night, Scales.", captions.cue("15").text());
        checks.equals("The subtitle timeline gap is 14.75 seconds", 14750L,
                captions.gapBetweenCuesMillis("14", "15"));
        checks.equals("The caption gap PCM sample range is pinned", gap.path("sampleCount").asLong(), measuredGap.samples());
        checks.isTrue("The measured 100 ms RMS median matches its manifest pin",
                Math.abs(gap.path("medianWindowRms").asDouble() - measuredGap.medianRms()) < 1e-12);
        checks.isTrue("The measured 100 ms RMS p95 matches its manifest pin",
                Math.abs(gap.path("p95WindowRms").asDouble() - measuredGap.p95Rms()) < 1e-12);
        checks.isTrue("The peak PCM amplitude matches its manifest pin",
                Math.abs(gap.path("peakNormalized").asDouble() - measuredGap.peakNormalized()) < 1e-12);
        checks.isTrue("The exact zero-sample percentage matches its manifest pin",
                Math.abs(gap.path("zeroSamplePercent").asDouble() - measuredGap.zeroSamplePercent()) < 1e-12);
        checks.isTrue("The PCM gap is not mislabeled as acoustic silence",
                gap.path("interpretation").asText().contains("not an acoustic silence oracle"));
        checks.equals("The open ellipsis remains on the published cue", "You've only failed to see...",
                captions.cue("21").text());
        checks.equals("The next cue continues the ellipsis without a new speaker label", "These are dragon lands, Sintel.",
                captions.cue("22").text());
        checks.equals("The independent transcript labels the opening role", "Sintel",
                turns.get(0).path("character").asText());
        checks.equals("The independent transcript labels the response role", "Shaman",
                turns.get(1).path("character").asText());
        checks.equals("A transcript turn boundary is attached to cue 20 then cue 21",
                List.of(List.of("20"), List.of("21", "22", "23")), turnCueGroups(turns));
        checks.equals("Character labels remain transcript context only", "SCRIPT_CONTEXT_ONLY",
                turn.path("speakerStatus").asText());
        checks.isTrue("The manifest refuses to call script labels acoustic diarization truth",
                dataset.manifest().path("annotationPolicy").asText().contains("not acoustic diarization truth"));
        checks.equals("Subtitle text still has no embedded speaker IDs", false,
                dataset.manifest().path("captions").path("speakerLabels").asBoolean());
        checks.isTrue("A start one millisecond inside cue 14 is rejected",
                rejects(() -> captions.window(captions.cue("14").startMillis() + 1,
                        pause.path("endMillis").asLong(), "en")));
        checks.isTrue("A translated language cannot authorize the EN reference",
                rejects(() -> captions.window(pause.path("startMillis").asLong(),
                        pause.path("endMillis").asLong(), "ro")));
    }

    private static List<String> strings(JsonNode array) {
        var values = new ArrayList<String>();
        array.forEach(value -> values.add(value.asText()));
        return List.copyOf(values);
    }

    private static List<List<String>> turnCueGroups(JsonNode turns) {
        var result = new ArrayList<List<String>>();
        for (JsonNode turn : turns) result.add(strings(turn.path("cueIds")));
        return List.copyOf(result);
    }

    private static List<String> flattened(JsonNode groups, String field) {
        var values = new ArrayList<String>();
        for (JsonNode group : groups) group.path(field).forEach(value -> values.add(value.asText()));
        return List.copyOf(values);
    }

    private static PcmGapEvidence measureCaptionGap(Path path, JsonNode metadata) throws Exception {
        byte[] bytes = Files.readAllBytes(path);
        ByteBuffer input = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int dataOffset = -1;
        long dataBytes = -1;
        for (int offset = 12; offset + 8 <= bytes.length;) {
            String chunk = new String(bytes, offset, 4, StandardCharsets.US_ASCII);
            long size = Integer.toUnsignedLong(input.getInt(offset + 4));
            if (size > bytes.length || offset + 8L + size > bytes.length) throw new IllegalArgumentException("Invalid WAV chunk");
            if (chunk.equals("data")) {
                dataOffset = offset + 8;
                dataBytes = size;
                break;
            }
            offset += 8 + (int) size + (int) (size & 1);
        }
        int first = Math.toIntExact(metadata.path("startOffsetMillis").asLong() * 16);
        int last = Math.toIntExact(metadata.path("endOffsetMillis").asLong() * 16);
        int block = Math.toIntExact(metadata.path("windowMillis").asLong() * 16);
        if (dataOffset < 0 || last > dataBytes / 2 || first < 0 || last <= first || block <= 0) {
            throw new IllegalArgumentException("Caption gap escapes the pinned PCM data");
        }
        var windows = new ArrayList<Double>();
        long samples = 0;
        long zeros = 0;
        int peak = 0;
        for (int start = first; start < last; start += block) {
            int end = Math.min(last, start + block);
            double sum = 0;
            for (int sample = start; sample < end; sample++) {
                short raw = input.getShort(dataOffset + sample * 2);
                peak = Math.max(peak, Math.abs((int) raw));
                if (raw == 0) zeros++;
                double value = raw / 32768.0;
                sum += value * value;
                samples++;
            }
            windows.add(Math.sqrt(sum / (end - start)));
        }
        windows.sort(Double::compareTo);
        int p95 = (int) Math.ceil(windows.size() * 0.95) - 1;
        return new PcmGapEvidence(samples, windows.get(windows.size() / 2), windows.get(p95),
                peak / 32768.0, 100.0 * zeros / samples);
    }

    private record PcmGapEvidence(long samples, double medianRms, double p95Rms,
                                  double peakNormalized, double zeroSamplePercent) { }

    private interface Action { void run() throws Exception; }

    private static boolean rejects(Action action) throws Exception {
        try { action.run(); return false; }
        catch (IllegalArgumentException expected) { return true; }
    }
}
