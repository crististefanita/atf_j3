package atf.speech.tests.holdout;

import atf.speech.audio.PcmWaveFile;
import atf.speech.configuration.StrictProfileReader;
import atf.speech.quality.WordErrorRate;
import atf.testkit.files.AtfTestResourceReader;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Project-held-out fixture authority. References, selection and prepared hashes are frozen before recognition. */
public final class FrozenHoldout {
    public enum Condition { CLEAN, WHITE_SNR20, WHITE_SNR10 }
    public record Source(String dataset, String revision, String split, String license, String homepage, String trainingOverlap) { }
    public record Selection(String seed, String method, int poolRows, int minimumWords, int maximumWords, int utterancesPerSpeaker,
                            List<String> conditions, double maximumWer, String normalization, String modelTuning) {
        public Selection { conditions = List.copyOf(conditions); }
    }
    public record Sample(String id, int rowIndex, String speaker, String l1, String accent, String gender, String reference,
                         String referenceSha256, String group, String sourceAsset) { }
    public record Spec(int schemaVersion, String id, String createdAtUtc, Source source, Selection selection, List<Sample> samples) {
        public Spec { samples = List.copyOf(samples); }
    }
    public record Pin(String id, String condition, String file, String sha256, long frames, long seed, Map<String, Double> noise,
                      String sourceSha256, String cleanSha256) {
        public Pin { noise = Map.copyOf(noise); }
    }
    public record Pins(int schemaVersion, String specSha256, String sourceRevision, String mediaSha256, List<Pin> samples) {
        public Pins { samples = List.copyOf(samples); }
    }
    public record Case(Sample source, Condition condition, Pin pin, Path path) {
        @Override public String toString() { return source.id() + "-" + condition + "-" + source.l1(); }
    }
    private final Spec spec;
    private final Pins pins;
    private final List<Case> cases;
    private final Path directory;
    FrozenHoldout(Path directory, Spec spec, Pins pins) throws IOException {
        this.directory = directory.toRealPath(); this.spec = spec; this.pins = pins;
        var sources = new LinkedHashMap<String, Sample>();
        for (var sample : spec.samples()) {
            if (!sample.id().matches("edacc-[0-9]{5}") || sources.putIfAbsent(sample.id(), sample) != null
                    || !sample.referenceSha256().equals(textHash(sample.reference())) || sample.reference().isBlank()) throw new IOException("Invalid frozen source identity/reference");
        }
        if (spec.schemaVersion() != 1 || pins.schemaVersion() != 1 || !pins.sourceRevision().equals(spec.source().revision())
                || !pins.specSha256().equals(PcmWaveFile.sha256(specPath())) || spec.selection().maximumWer() != .15
                || !spec.selection().normalization().equals(WordErrorRate.NORMALIZATION_POLICY)) throw new IOException("Frozen corpus contract drift");
        var collected = new ArrayList<Case>(); var seen = new HashSet<String>();
        for (var pin : pins.samples()) {
            var sample = sources.get(pin.id()); Condition condition;
            try { condition = Condition.valueOf(pin.condition()); } catch (RuntimeException failure) { throw new IOException("Unknown noise condition", failure); }
            String folder = condition == Condition.CLEAN ? "clean" : condition == Condition.WHITE_SNR20 ? "snr20" : "snr10";
            if (sample == null || !pin.file().equals(folder + "/" + pin.id() + ".wav") || !seen.add(pin.id() + "|" + condition)
                    || !pin.sha256().matches("[a-f0-9]{64}") || pin.frames() <= 0) throw new IOException("Incomplete, duplicate or escaping corpus case");
            if (condition == Condition.CLEAN && !pin.noise().isEmpty() || condition != Condition.CLEAN
                    && (!pin.noise().keySet().equals(Set.of("targetSnrDb", "measuredSnrDb", "gain"))
                    || !pin.noise().values().stream().allMatch(Double::isFinite)
                    || pin.noise().get("targetSnrDb") != (condition == Condition.WHITE_SNR20 ? 20 : 10)
                    || pin.noise().get("gain") <= 0 || pin.noise().get("gain") > 1
                    || Math.abs(pin.noise().get("measuredSnrDb") - (condition == Condition.WHITE_SNR20 ? 20 : 10)) > .05)) throw new IOException("Invalid noise evidence");
            Path file = this.directory.resolve(pin.file()).normalize();
            if (!file.startsWith(this.directory) || !file.toRealPath().startsWith(this.directory) || !Files.isRegularFile(file)) throw new IOException("Holdout input escapes declared root");
            collected.add(new Case(sample, condition, pin, file));
        }
        if (collected.size() != sources.size() * Condition.values().length) throw new IOException("Incomplete condition matrix");
        for (var item : collected) {
            var clean = collected.stream().filter(candidate -> candidate.source().id().equals(item.source().id()) && candidate.condition() == Condition.CLEAN).findFirst().orElseThrow();
            if (item.pin().frames() != clean.pin().frames() || !item.pin().cleanSha256().equals(clean.pin().sha256())
                    || !item.pin().sourceSha256().equals(clean.pin().sourceSha256())) throw new IOException("Variant lost its original frame/source identity");
        }
        cases = List.copyOf(collected);
    }
    public static Path specPath() { return AtfTestResourceReader.requiredPath(FrozenHoldout.class, "holdout/edacc-en-v1.json"); }
    public static Path pinsPath() { return AtfTestResourceReader.requiredPath(FrozenHoldout.class, "holdout/edacc-en-v1-pins.json"); }
    public static Spec specification() throws IOException { return StrictProfileReader.read(specPath(), Spec.class, "holdout selection"); }
    public static FrozenHoldout load(Path directory) throws IOException {
        Path actual = directory.resolve("manifest.json");
        if (!PcmWaveFile.sha256(actual).equals(PcmWaveFile.sha256(pinsPath()))) throw new IOException("Prepared manifest differs from the pre-inference pinned authority");
        return new FrozenHoldout(directory, specification(), StrictProfileReader.read(actual, Pins.class, "holdout pins"));
    }
    public static FrozenHoldout configured() throws IOException {
        String value = System.getProperty("atf.speech.holdout.directory");
        if (value == null) throw new IOException("Explicit atf.speech.holdout.directory is required"); return load(Path.of(value));
    }
    public Spec spec() { return spec; }
    public List<Case> cases() { return cases; }
    public Path manifestPath() { return directory.resolve("manifest.json"); }
    public static String textHash(String text) {
        try { return HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(text.getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException failure) { throw new IllegalStateException(failure); }
    }
}
