package atf.speech.tests.holdout;

import atf.speech.audio.PcmWaveFile;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class FrozenHoldoutTest {
    @TempDir Path temporary;
    private FrozenHoldout.Spec minimalSpec() throws Exception {
        var actual = FrozenHoldout.specification();
        return new FrozenHoldout.Spec(actual.schemaVersion(), actual.id(), actual.createdAtUtc(), actual.source(), actual.selection(), List.of(actual.samples().getFirst()));
    }
    private List<FrozenHoldout.Pin> fixturePins() throws Exception {
        var sample = minimalSpec().samples().getFirst(); var pins = new ArrayList<FrozenHoldout.Pin>();
        for (var condition : FrozenHoldout.Condition.values()) {
            String folder = condition == FrozenHoldout.Condition.CLEAN ? "clean" : condition == FrozenHoldout.Condition.WHITE_SNR20 ? "snr20" : "snr10";
            String file = folder + "/" + sample.id() + ".wav"; Path path = temporary.resolve(file); Files.createDirectories(path.getParent());
            Files.writeString(path, "structural fixture only; no valid audio or native execution");
            double snr = condition == FrozenHoldout.Condition.WHITE_SNR20 ? 20 : 10;
            pins.add(new FrozenHoldout.Pin(sample.id(), condition.name(), file, "a".repeat(64), 100, 1,
                    condition == FrozenHoldout.Condition.CLEAN ? Map.of() : Map.of("targetSnrDb", snr, "measuredSnrDb", snr, "gain", 1.0), "b".repeat(64), "a".repeat(64)));
        }
        return pins;
    }
    private FrozenHoldout.Pins authority(List<FrozenHoldout.Pin> pins) throws Exception {
        return new FrozenHoldout.Pins(1, PcmWaveFile.sha256(FrozenHoldout.specPath()), minimalSpec().source().revision(), "c".repeat(64), pins);
    }
    @Test void structuralMatrixAndItsCollectionsRemainImmutable() throws Exception {
        var corpus = new FrozenHoldout(temporary, minimalSpec(), authority(fixturePins()));
        assertEquals(3, corpus.cases().size());
        assertThrows(UnsupportedOperationException.class, () -> corpus.spec().samples().clear());
        assertThrows(UnsupportedOperationException.class, () -> corpus.cases().get(1).pin().noise().put("gain", .5));
    }
    @Test void editedExternalManifestCannotReplaceTheFrozenAuthority() throws Exception {
        Files.copy(FrozenHoldout.pinsPath(), temporary.resolve("manifest.json"));
        Files.writeString(temporary.resolve("manifest.json"), "{}\n");
        var error = assertThrows(java.io.IOException.class, () -> FrozenHoldout.load(temporary));
        assertTrue(error.getMessage().contains("pre-inference pinned authority"));
    }
    @Test void missingDuplicateAndEscapingCasesAreRejected() throws Exception {
        var pins = fixturePins();
        assertThrows(java.io.IOException.class, () -> new FrozenHoldout(temporary, minimalSpec(), authority(pins.subList(0, 2))));
        var repeated = new ArrayList<>(pins); repeated.add(pins.getFirst());
        assertThrows(java.io.IOException.class, () -> new FrozenHoldout(temporary, minimalSpec(), authority(repeated)));
        var clean = pins.getFirst();
        pins.set(0, new FrozenHoldout.Pin(clean.id(), clean.condition(), "../outside.wav", clean.sha256(), clean.frames(), clean.seed(), clean.noise(), clean.sourceSha256(), clean.cleanSha256()));
        var error = assertThrows(java.io.IOException.class, () -> new FrozenHoldout(temporary, minimalSpec(), authority(pins)));
        assertTrue(error.getMessage().contains("escaping"));
    }
    @Test void variantCannotClaimDifferentSourceFramesOrUnmeasuredNoise() throws Exception {
        var pins = fixturePins(); var noise = pins.get(1);
        pins.set(1, new FrozenHoldout.Pin(noise.id(), noise.condition(), noise.file(), noise.sha256(), 99, noise.seed(), noise.noise(), noise.sourceSha256(), noise.cleanSha256()));
        final var changedFrames = pins;
        var error = assertThrows(java.io.IOException.class, () -> new FrozenHoldout(temporary, minimalSpec(), authority(changedFrames)));
        assertTrue(error.getMessage().contains("frame/source identity"));
        pins = fixturePins(); noise = pins.get(1);
        pins.set(1, new FrozenHoldout.Pin(noise.id(), noise.condition(), noise.file(), noise.sha256(), 100, noise.seed(), Map.of("targetSnrDb", 20.0, "measuredSnrDb", 10.0, "gain", 1.0), noise.sourceSha256(), noise.cleanSha256()));
        final var invalid = pins;
        assertThrows(java.io.IOException.class, () -> new FrozenHoldout(temporary, minimalSpec(), authority(invalid)));
    }
}
