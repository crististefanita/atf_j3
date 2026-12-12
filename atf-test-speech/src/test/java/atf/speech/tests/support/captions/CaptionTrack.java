package atf.speech.tests.support.captions;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Restricted WebVTT/SRT reader for independent development references, never ASR-generated text. */
public final class CaptionTrack {
    public enum Origin { PUBLISHED_SUBTITLE, AUTOMATIC, TRANSLATED }
    public record Provenance(String language, Origin origin, String sha256) { }
    public record Cue(String id, long startMillis, long endMillis, String text) { }
    public record Window(long startMillis, long endMillis, List<String> cueIds, String reference) { }
    private static final Pattern WEBVTT_TIMING = Pattern.compile("(\\d{2}:\\d{2}:\\d{2}\\.\\d{3}) --> (\\d{2}:\\d{2}:\\d{2}\\.\\d{3})");
    private static final Pattern SRT_TIMING = Pattern.compile("(\\d{2}:\\d{2}:\\d{2},\\d{3}) --> (\\d{2}:\\d{2}:\\d{2},\\d{3})");
    private final List<Cue> cues;
    private final Provenance provenance;

    private CaptionTrack(List<Cue> cues, Provenance provenance) {
        this.cues = List.copyOf(cues);
        this.provenance = provenance;
    }

    public static CaptionTrack read(Path path, Provenance provenance) throws IOException {
        byte[] bytes;
        try (var input = Files.newInputStream(path)) { bytes = input.readNBytes(1_048_577); }
        if (bytes.length > 1_048_576) throw new IllegalArgumentException("Caption byte budget exceeded");
        if (provenance == null || provenance.origin() == null || !List.of("en", "ro").contains(provenance.language())
                || !sha256(bytes).equals(provenance.sha256())) {
            throw new IllegalArgumentException("Caption provenance or hash mismatch");
        }
        String source = new String(bytes, StandardCharsets.UTF_8).replace("\r\n", "\n");
        if (source.contains("\uFFFD") || source.contains("\r")) throw new IllegalArgumentException("Unsupported caption encoding");
        boolean webVtt = source.startsWith("WEBVTT\n\n");
        String body = webVtt ? source.substring(8) : source;
        var cues = new ArrayList<Cue>();
        long previousEnd = -1;
        for (String block : body.strip().split("\n{2,}")) {
            if (webVtt && (block.equals("NOTE") || block.startsWith("NOTE ") || block.startsWith("NOTE\n"))) continue;
            String[] lines = block.split("\n");
            int timingLine = 1;
            String id = lines.length == 0 ? "" : lines[0];
            if (webVtt) {
                lines = block.split("\n", 3);
                if (lines.length != 3 || !id.matches("[A-Za-z0-9_-]{1,64}")) throw invalid();
            } else if (lines.length < 3 || !id.matches("[0-9]{1,6}")) {
                throw invalid();
            }
            var match = (webVtt ? WEBVTT_TIMING : SRT_TIMING).matcher(lines[timingLine]);
            if (!match.matches()) throw invalid();
            long start = millis(match.group(1)), end = millis(match.group(2));
            String text = webVtt ? lines[2] : java.util.Arrays.stream(lines, 2, lines.length)
                    .map(String::strip).collect(java.util.stream.Collectors.joining(" "));
            if (start < previousEnd || end <= start || text.isBlank() || text.length() > 16384
                    || cues.size() >= 1024 || cues.stream().anyMatch(cue -> cue.id().equals(id))) throw invalid();
            cues.add(new Cue(id, start, end, text.replace('\n', ' ')));
            previousEnd = end;
        }
        if (cues.isEmpty()) throw invalid();
        return new CaptionTrack(cues, provenance);
    }

    /** Boundaries must contain every intersected cue; ambiguous markup is never silently stripped. */
    public Window window(long startMillis, long endMillis, String language) {
        if (provenance.origin() != Origin.PUBLISHED_SUBTITLE || !provenance.language().equals(language)
                || startMillis < 0 || endMillis <= startMillis) throw invalid();
        var selected = cues.stream().filter(cue -> cue.startMillis() < endMillis && cue.endMillis() > startMillis).toList();
        if (selected.isEmpty() || selected.stream().anyMatch(cue -> cue.startMillis() < startMillis
                || cue.endMillis() > endMillis || cue.text().matches("(?s).*[<>\\[\\]♪].*"))) throw invalid();
        return new Window(startMillis, endMillis, selected.stream().map(Cue::id).toList(),
                String.join(" ", selected.stream().map(Cue::text).toList()));
    }

    /** Subtitle timing gap only; it is not a measurement of acoustic silence. */
    public long gapBetweenCuesMillis(String earlierId, String laterId) {
        int earlier = cueIndex(earlierId), later = cueIndex(laterId);
        if (earlier < 0 || later != earlier + 1) throw invalid();
        return cues.get(later).startMillis() - cues.get(earlier).endMillis();
    }

    public Cue cue(String id) {
        int index = cueIndex(id);
        if (index < 0) throw invalid();
        return cues.get(index);
    }

    private int cueIndex(String id) {
        for (int index = 0; index < cues.size(); index++) if (cues.get(index).id().equals(id)) return index;
        return -1;
    }

    private static long millis(String timestamp) {
        String[] values = timestamp.replace(',', '.').split("[:.]");
        long hours = Long.parseLong(values[0]), minutes = Long.parseLong(values[1]), seconds = Long.parseLong(values[2]);
        if (minutes > 59 || seconds > 59) throw invalid();
        return hours * 3_600_000 + minutes * 60_000 + seconds * 1000 + Long.parseLong(values[3]);
    }
    private static IllegalArgumentException invalid() { return new IllegalArgumentException("Unqualified caption window"); }
    private static String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }
}
