package atf.speech.tests.holdout.study;

import atf.speech.tests.holdout.ControlledNoise;
import atf.speech.tests.holdout.FrozenHoldout;
import atf.speech.tests.holdout.HoldoutPreparation;
import atf.speech.audio.PcmWaveFile;
import atf.speech.json.SpeechJsonWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;

/** Explicit test-data transformation only. No network, ASR, microphone or automatic test lifecycle. */
public final class StudyPreparation {
    private StudyPreparation() { }
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toRealPath(); var spec = FrozenStudy.specification(); var pins = new ArrayList<FrozenStudy.Pin>();
        for (var partition : spec.partitions()) for (var clip : partition.clips()) {
            String prefix = partition.purpose() + "/"; Path clean = root.resolve(prefix + "clean/" + clip.id() + ".wav");
            var meta = PcmWaveFile.inspect(clean, 64_000_000, Duration.ofHours(1));
            if (Math.abs(meta.frames() - clip.intervalSamples()) > 1) throw new IOException("Audio disagrees with the independent original STM interval");
            String sourceHash = PcmWaveFile.sha256(root.resolve(prefix + "source/" + clip.id() + ".wav"));
            pins.add(new FrozenStudy.Pin(partition.purpose(), clip.id(), "CLEAN", prefix + "clean/" + clip.id() + ".wav",
                    meta.sha256(), meta.frames(), sourceHash, 0, Map.of()));
            long seed = Long.parseUnsignedLong(FrozenHoldout.textHash(spec.seed() + "|" + partition.purpose() + "|" + clip.id()).substring(0, 8), 16);
            var samples = HoldoutPreparation.pcm(clean);
            for (int snr : new int[]{20, 10}) {
                var mix = ControlledNoise.white(samples, seed, snr); String name = prefix + "snr" + snr + "/" + clip.id() + ".wav";
                Path output = root.resolve(name); Files.createDirectories(output.getParent()); HoldoutPreparation.write(output, mix.samples());
                pins.add(new FrozenStudy.Pin(partition.purpose(), clip.id(), "WHITE_SNR" + snr, name, PcmWaveFile.sha256(output), meta.frames(), sourceHash, seed,
                        Map.of("targetSnrDb", (double) snr, "measuredSnrDb", mix.measuredSnrDb(), "gain", mix.gain())));
            }
        }
        var manifest = new FrozenStudy.Pins(1, PcmWaveFile.sha256(FrozenStudy.specPath()), pins);
        var authority = atf.speech.configuration.StrictProfileReader.read(FrozenStudy.pinsPath(), FrozenStudy.Pins.class, "frozen study authority");
        if (!manifest.equals(authority)) throw new IOException("Prepared study differs from the pre-inference frozen values");
        Files.copy(FrozenStudy.pinsPath(), root.resolve("manifest.json"));
        System.out.println("STUDY_CASES=" + pins.size()); System.out.println("STUDY_MANIFEST=" + root.resolve("manifest.json"));
    }
}
