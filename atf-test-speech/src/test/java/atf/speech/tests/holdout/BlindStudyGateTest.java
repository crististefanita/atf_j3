package atf.speech.tests.holdout;

import atf.speech.tests.holdout.study.FrozenStudy;
import atf.speech.audio.PcmWaveFile;
import atf.speech.configuration.StrictProfileReader;
import atf.speech.json.SpeechJsonWriter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** DTO binding fixtures only. No clip is listened to, no model is opened and no real V2 approval is issued. */
class BlindStudyGateTest {
    @TempDir Path root;
    private record Fixture(Path profile, Path candidate, Path review, List<FrozenStudy.Case> cases) { }
    private Fixture fixture() throws Exception {
        Path profile = Files.writeString(root.resolve("profile.json"), "DTO fixture; not a runnable ASR profile");
        Path evidence = Files.writeString(root.resolve("development.json"), "DTO fixture; not native development evidence");
        String study = PcmWaveFile.sha256(FrozenStudy.specPath()), pinsHash = PcmWaveFile.sha256(FrozenStudy.pinsPath());
        var spec = FrozenStudy.specification(); var pins = StrictProfileReader.read(FrozenStudy.pinsPath(), FrozenStudy.Pins.class, "fixture pins");
        var cases = new ArrayList<FrozenStudy.Case>(); var approvals = new ArrayList<BlindStudyGate.Approval>();
        for (var partition : spec.partitions()) if (partition.purpose() == FrozenStudy.Purpose.BLIND_V2) for (var clip : partition.clips()) {
            var pin = pins.cases().stream().filter(p -> p.id().equals(clip.id()) && p.condition().equals("CLEAN")).findFirst().orElseThrow();
            cases.add(new FrozenStudy.Case(partition.purpose(), clip, pin, root.resolve("never-opened.wav")));
            approvals.add(new BlindStudyGate.Approval(clip.id(), pin.sha256(), clip.referenceSha256(), "APPROVED_EXACT"));
        }
        var candidate = new BlindStudyGate.Candidate(study, pinsHash, PcmWaveFile.sha256(profile), evidence, PcmWaveFile.sha256(evidence), "DTO binding fixture only");
        var review = new BlindStudyGate.Review(study, pinsHash, "TEST_FIXTURE / no real listening", true, approvals);
        Path candidateFile = Files.writeString(root.resolve("candidate.json"), SpeechJsonWriter.write(candidate));
        Path reviewFile = Files.writeString(root.resolve("review.json"), SpeechJsonWriter.write(review));
        return new Fixture(profile, candidateFile, reviewFile, List.copyOf(cases));
    }
    @Test void completeBindingFixtureAndLaterProfileDriftRemainDistinct() throws Exception {
        var f = fixture(); assertDoesNotThrow(() -> BlindStudyGate.require(f.profile(), f.candidate(), f.review(), f.cases()));
        Files.writeString(f.profile(), "changed profile");
        assertThrows(Exception.class, () -> BlindStudyGate.require(f.profile(), f.candidate(), f.review(), f.cases()));
    }
    @Test void unreviewedOrIncompleteReferencesCannotOpenV2() throws Exception {
        var f = fixture(); var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var tree = (com.fasterxml.jackson.databind.node.ObjectNode)mapper.readTree(f.review().toFile());
        ((com.fasterxml.jackson.databind.node.ObjectNode)tree.path("approvals").get(0)).put("verdict", "UNREVIEWED");
        Files.writeString(f.review(), tree.toString());
        assertThrows(Exception.class, () -> BlindStudyGate.require(f.profile(), f.candidate(), f.review(), f.cases()));
        tree = (com.fasterxml.jackson.databind.node.ObjectNode)mapper.readTree(f.review().toFile()); tree.withArray("approvals").remove(0);
        Files.writeString(f.review(), tree.toString());
        assertThrows(Exception.class, () -> BlindStudyGate.require(f.profile(), f.candidate(), f.review(), f.cases()));
    }
    @Test void asrDependentReviewAndAlteredDevelopmentEvidenceAreRejected() throws Exception {
        var f = fixture(); var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var tree = (com.fasterxml.jackson.databind.node.ObjectNode)mapper.readTree(f.review().toFile()); tree.put("independentFromAsr", false);
        Files.writeString(f.review(), tree.toString());
        assertThrows(Exception.class, () -> BlindStudyGate.require(f.profile(), f.candidate(), f.review(), f.cases()));
        tree.put("independentFromAsr", true); Files.writeString(f.review(), tree.toString());
        Files.writeString(root.resolve("development.json"), "modified result");
        assertThrows(Exception.class, () -> BlindStudyGate.require(f.profile(), f.candidate(), f.review(), f.cases()));
    }
    @Test void missingReleaseCannotStartBlindInference() throws Exception {
        assertThrows(Exception.class, () -> BlindStudyGate.require(root.resolve("profile"), root.resolve("missing"), root.resolve("missing-review"), List.of()));
    }
}
