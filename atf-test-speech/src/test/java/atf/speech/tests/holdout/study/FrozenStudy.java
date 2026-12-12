package atf.speech.tests.holdout.study;

import atf.speech.tests.holdout.FrozenHoldout;
import atf.speech.audio.PcmWaveFile;
import atf.speech.configuration.StrictProfileReader;
import atf.speech.quality.WordErrorRate;
import atf.testkit.files.AtfTestResourceReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

/** Test-owned, preregistered study. V1 remains immutable; conversations are the partition boundary. */
public final class FrozenStudy {
    public enum Purpose { DEVELOPMENT, BLIND_V2 }
    public record Candidate(String id, int flushSamples) { }
    public record Clip(String id, int rowIndex, String speaker, String conversation, String l1, String gender, String reference,
                       String referenceSha256, String recording, String startSeconds, String endSeconds, String sourceAsset) {
        public long intervalSamples() { return new BigDecimal(endSeconds).subtract(new BigDecimal(startSeconds)).multiply(BigDecimal.valueOf(16000)).longValueExact(); }
    }
    public record Partition(Purpose purpose, List<Clip> clips) { public Partition { clips = List.copyOf(clips); } }
    public record Spec(int schemaVersion, String id, String createdAtUtc, String sourceRevision, String seed, String v1SpecSha256,
                       double maximumWer, String normalization, List<String> conditions, List<Candidate> developmentCandidates,
                       String selection, List<Partition> partitions) {
        public Spec { conditions = List.copyOf(conditions); developmentCandidates = List.copyOf(developmentCandidates); partitions = List.copyOf(partitions); }
    }
    public record Pin(Purpose purpose, String id, String condition, String file, String sha256, long frames,
                      String sourceSha256, long seed, Map<String, Double> noise) { public Pin { noise = Map.copyOf(noise); } }
    public record Pins(int schemaVersion, String studySha256, List<Pin> cases) { public Pins { cases = List.copyOf(cases); } }
    public record Case(Purpose purpose, Clip clip, Pin pin, Path path) {
        @Override public String toString() { return purpose + "/" + clip.id() + "/" + pin.condition() + "/" + clip.l1(); }
    }
    private FrozenStudy() { }
    public static Path specPath() { return AtfTestResourceReader.requiredPath(FrozenStudy.class, "study/edacc-study-v2.json"); }
    public static Path pinsPath() { return AtfTestResourceReader.requiredPath(FrozenStudy.class, "study/edacc-study-v2-pins.json"); }
    public static Spec specification() throws IOException {
        var spec = StrictProfileReader.read(specPath(), Spec.class, "disjoint study"); validate(spec); return spec;
    }
    static void validate(Spec spec) throws IOException {
        if (spec.schemaVersion() != 1 || spec.maximumWer() != .15 || !spec.normalization().equals(WordErrorRate.NORMALIZATION_POLICY)
                || !spec.v1SpecSha256().equals(PcmWaveFile.sha256(FrozenHoldout.specPath()))
                || !spec.sourceRevision().equals(FrozenHoldout.specification().source().revision())
                || !spec.conditions().equals(List.of("CLEAN", "WHITE_SNR20", "WHITE_SNR10"))) throw new IOException("Frozen study policy drift");
        var owners = new HashMap<String, Purpose>(); var ids = new HashSet<String>(); var purposes = EnumSet.noneOf(Purpose.class);
        var oldConversations = new HashSet<String>();
        for (var sample : FrozenHoldout.specification().samples()) oldConversations.add(conversation(sample.speaker()));
        for (var partition : spec.partitions()) {
            if (!purposes.add(partition.purpose()) || partition.clips().isEmpty()) throw new IOException("Empty or duplicate partition");
            for (var clip : partition.clips()) {
                String derived = conversation(clip.speaker());
                if (!clip.conversation().equals(derived) || oldConversations.contains(derived) || !ids.add(clip.id())
                        || !clip.id().equals("edacc-" + String.format(Locale.ROOT, "%05d", clip.rowIndex()))
                        || !clip.recording().matches(java.util.regex.Pattern.quote(derived) + "(_P[0-9]+)?")
                        || !FrozenHoldout.textHash(clip.reference()).equals(clip.referenceSha256()) || clip.reference().isBlank()
                        || new BigDecimal(clip.startSeconds()).signum() < 0 || clip.intervalSamples() <= 0) throw new IOException("Invalid independent source identity/reference");
                Purpose previous = owners.putIfAbsent(derived, partition.purpose());
                if (previous != null && previous != partition.purpose()) throw new IOException("Conversation leakage between development and V2");
                String asset = "https://datasets-server.huggingface.co/cached-assets/edinburghcstr/edacc/--/" + spec.sourceRevision()
                        + "/--/default/test/" + clip.rowIndex() + "/audio/audio.wav";
                if (!asset.equals(clip.sourceAsset())) throw new IOException("Source revision/row drift");
            }
        }
        if (!purposes.equals(EnumSet.allOf(Purpose.class))) throw new IOException("Missing study partition");
        var candidates = new HashSet<String>();
        for (var candidate : spec.developmentCandidates()) if (!candidates.add(candidate.id()) || candidate.flushSamples() < 0
                || candidate.flushSamples() > 32000) throw new IOException("Invalid or duplicate declared candidate");
    }
    private static String conversation(String speaker) throws IOException {
        if (!speaker.matches("EDACC-C[0-9]{2}-[AB]")) throw new IOException("Unknown speaker identity"); return speaker.substring(0, speaker.length() - 2);
    }
    public static List<Case> load(Path directory, Purpose purpose) throws IOException {
        var spec = specification();
        if (!PcmWaveFile.sha256(directory.resolve("manifest.json")).equals(PcmWaveFile.sha256(pinsPath()))) throw new IOException("Prepared study authority drift");
        var pins = StrictProfileReader.read(pinsPath(), Pins.class, "study pins");
        if (pins.schemaVersion() != 1 || !pins.studySha256().equals(PcmWaveFile.sha256(specPath()))) throw new IOException("Study pin/selection drift");
        var root = directory.toRealPath(); var result = new ArrayList<Case>(); var seen = new HashSet<String>();
        var clips = new HashMap<String, Clip>(); for (var p : spec.partitions()) for (var c : p.clips()) clips.put(p.purpose() + "/" + c.id(), c);
        for (var pin : pins.cases()) {
            var clip = clips.get(pin.purpose() + "/" + pin.id());
            String folder = switch (pin.condition()) { case "CLEAN" -> "clean"; case "WHITE_SNR20" -> "snr20"; case "WHITE_SNR10" -> "snr10"; default -> throw new IOException("Unknown condition"); };
            String file = pin.purpose() + "/" + folder + "/" + pin.id() + ".wav";
            if (clip == null || !seen.add(file) || !file.equals(pin.file()) || !pin.sha256().matches("[a-f0-9]{64}")
                    || !pin.sourceSha256().matches("[a-f0-9]{64}") || Math.abs(pin.frames() - clip.intervalSamples()) > 1) throw new IOException("Invalid study audio identity/interval");
            if (pin.condition().equals("CLEAN") && (!pin.noise().isEmpty() || pin.seed() != 0)
                    || !pin.condition().equals("CLEAN") && (!pin.noise().keySet().equals(Set.of("targetSnrDb", "measuredSnrDb", "gain"))
                    || !pin.noise().values().stream().allMatch(Double::isFinite) || pin.noise().get("gain") <= 0 || pin.noise().get("gain") > 1
                    || pin.noise().get("targetSnrDb") != (pin.condition().equals("WHITE_SNR20") ? 20 : 10)
                    || Math.abs(pin.noise().get("measuredSnrDb") - pin.noise().get("targetSnrDb")) > .05)) throw new IOException("Invalid study noise evidence");
            var clean = pins.cases().stream().filter(p -> p.purpose() == pin.purpose() && p.id().equals(pin.id()) && p.condition().equals("CLEAN")).findFirst().orElseThrow();
            if (pin.frames() != clean.frames() || !pin.sourceSha256().equals(clean.sourceSha256())) throw new IOException("Variant lost its complete source identity");
            Path input = root.resolve(file).normalize();
            if (!input.toRealPath().startsWith(root) || !PcmWaveFile.sha256(input).equals(pin.sha256())) throw new IOException("Escaping or modified study audio");
            if (pin.purpose() == purpose) result.add(new Case(purpose, clip, pin, input));
        }
        if (seen.size() != clips.size() * 3) throw new IOException("Incomplete study matrix");
        return List.copyOf(result);
    }
    public static List<Case> configured() throws IOException {
        return load(Path.of(System.getProperty("atf.speech.study.directory")), Purpose.valueOf(System.getProperty("atf.speech.study.partition", "DEVELOPMENT")));
    }
}
