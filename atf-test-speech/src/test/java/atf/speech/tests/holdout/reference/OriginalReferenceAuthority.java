package atf.speech.tests.holdout.reference;

import atf.speech.audio.PcmWaveFile;
import atf.speech.configuration.StrictProfileReader;
import atf.testkit.files.AtfTestResourceReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.text.Normalizer;
import java.util.*;

/** Independent original STM/segment/speaker authority; structural correspondence is not human listening. */
public final class OriginalReferenceAuthority {
    public record Provenance(String source, String boundedArchiveSha256, Map<String, String> files) { public Provenance { files = Map.copyOf(files); } }
    public record Interval(String utteranceId, String recording, String speaker, String startSeconds, String endSeconds) {
        public long samples() { return new BigDecimal(endSeconds).subtract(new BigDecimal(startSeconds)).multiply(BigDecimal.valueOf(16000)).longValueExact(); }
    }
    private record Segment(String id, String recording, String start, String end) { }
    private record Stamp(String recording, String speaker, String start, String end, String text) { }
    private final List<Segment> segments;
    private final List<Stamp> stamps;
    private final Map<String, String> speakers;
    private OriginalReferenceAuthority(List<Segment> segments, List<Stamp> stamps, Map<String, String> speakers) {
        this.segments = List.copyOf(segments); this.stamps = List.copyOf(stamps); this.speakers = Map.copyOf(speakers);
    }
    public static OriginalReferenceAuthority load(Path directory) throws IOException {
        Path manifest = AtfTestResourceReader.requiredPath(OriginalReferenceAuthority.class, "study/edacc-original-authority.json");
        var pins = StrictProfileReader.read(manifest, Provenance.class, "original reference authority");
        if (!pins.files().keySet().equals(Set.of("stm", "segments", "utt2spk"))) throw new IOException("Unknown original authority files");
        for (var entry : pins.files().entrySet()) {
            Path input = directory.resolve(entry.getKey());
            if (Files.size(input) > 8_000_000 || !PcmWaveFile.sha256(input).equals(entry.getValue())) throw new IOException("Original authority bytes changed");
        }
        return parse(Files.readString(directory.resolve("stm")), Files.readString(directory.resolve("segments")), Files.readString(directory.resolve("utt2spk")));
    }
    static OriginalReferenceAuthority parse(String stm, String segmentText, String speakerText) throws IOException {
        var segments = new ArrayList<Segment>(); var stamps = new ArrayList<Stamp>(); var speakers = new HashMap<String, String>(); var seen = new HashSet<String>();
        for (String line : speakerText.lines().filter(l -> !l.isBlank()).toList()) {
            var p = line.trim().split("\\s+"); if (p.length != 2 || speakers.putIfAbsent(p[0], p[1]) != null) throw new IOException("Duplicate/invalid original speaker binding");
        }
        for (String line : segmentText.lines().filter(l -> !l.isBlank()).toList()) {
            var p = line.trim().split("\\s+");
            if (p.length != 4 || !seen.add(p[0]) || new BigDecimal(p[2]).signum() < 0 || new BigDecimal(p[3]).compareTo(new BigDecimal(p[2])) <= 0)
                throw new IOException("Invalid/duplicate original interval");
            segments.add(new Segment(p[0], p[1], p[2], p[3]));
        }
        for (String line : stm.lines().filter(l -> !l.isBlank() && !l.startsWith(";;")).toList()) {
            var p = line.trim().split("\\s+", 7);
            if (p.length != 7 || !p[1].equals("1")) throw new IOException("Invalid original STM/channel");
            stamps.add(new Stamp(p[0], p[2], p[3], p[4], p[6]));
        }
        return new OriginalReferenceAuthority(segments, stamps, speakers);
    }
    public Interval find(String speaker, String reference) throws IOException {
        var matches = stamps.stream().filter(s -> s.speaker().equals(speaker) && identity(s.text()).equals(identity(reference))).toList();
        if (matches.size() != 1) throw new IOException("Reference/speaker has no unique original STM row"); var stamp = matches.getFirst();
        var source = segments.stream().filter(s -> s.recording().equals(stamp.recording()) && sameClock(s.start(), stamp.start())
                && sameClock(s.end(), stamp.end()) && speaker.equals(speakers.get(s.id()))).toList();
        if (source.size() != 1) throw new IOException("Original STM/segment/speaker disagree"); var segment = source.getFirst();
        return new Interval(segment.id(), segment.recording(), speaker, stamp.start(), stamp.end());
    }
    private static boolean sameClock(String a, String b) { return new BigDecimal(a).compareTo(new BigDecimal(b)) == 0; }
    private static String identity(String text) { return Normalizer.normalize(text, Normalizer.Form.NFC).toUpperCase(Locale.ROOT); }
}
