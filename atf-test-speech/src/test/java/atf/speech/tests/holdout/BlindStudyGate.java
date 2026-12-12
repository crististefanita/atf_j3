package atf.speech.tests.holdout;

import atf.speech.tests.holdout.study.FrozenStudy;
import atf.speech.audio.PcmWaveFile;
import atf.speech.configuration.StrictProfileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/** Auditable release preconditions. A claimed review is an operator attestation, not automatically verified human listening. */
public final class BlindStudyGate {
    public record Approval(String id, String audioSha256, String referenceSha256, String verdict) { }
    public record Review(String studySha256, String pinsSha256, String reviewer, boolean independentFromAsr, List<Approval> approvals) {
        public Review { approvals = List.copyOf(approvals); }
    }
    public record Candidate(String studySha256, String pinsSha256, String sherpaProfileSha256,
                            Path developmentEvidence, String developmentEvidenceSha256, String decision) { }
    private BlindStudyGate() { }
    public static void require(Path profile, Path candidateFile, Path reviewFile, List<FrozenStudy.Case> cases) throws IOException {
        var candidate = StrictProfileReader.read(candidateFile, Candidate.class, "V2 candidate release");
        var review = StrictProfileReader.read(reviewFile, Review.class, "independent V2 reference review");
        String study = PcmWaveFile.sha256(FrozenStudy.specPath()), pins = PcmWaveFile.sha256(FrozenStudy.pinsPath());
        if (!study.equals(candidate.studySha256()) || !study.equals(review.studySha256()) || !pins.equals(candidate.pinsSha256())
                || !pins.equals(review.pinsSha256()) || !candidate.sherpaProfileSha256().equals(PcmWaveFile.sha256(profile))
                || !candidate.developmentEvidenceSha256().equals(PcmWaveFile.sha256(candidate.developmentEvidence())) || candidate.decision().isBlank()
                || review.reviewer().isBlank() || !review.independentFromAsr()) throw new IOException("V2 release provenance/independence mismatch");
        var expected = new HashMap<String, FrozenStudy.Case>();
        for (var item : cases) {
            if (item.purpose() != FrozenStudy.Purpose.BLIND_V2) throw new IOException("V2 gate received another partition");
            if (item.pin().condition().equals("CLEAN")) expected.put(item.clip().id(), item);
        }
        var seen = new HashSet<String>();
        for (var approval : review.approvals()) {
            var item = expected.get(approval.id());
            if (item == null || !seen.add(approval.id()) || !approval.verdict().equals("APPROVED_EXACT")
                    || !approval.audioSha256().equals(item.pin().sha256()) || !approval.referenceSha256().equals(item.clip().referenceSha256()))
                throw new IOException("Unreviewed, modified or duplicate V2 source/reference");
        }
        if (expected.isEmpty() || seen.size() != expected.size()) throw new IOException("Every V2 source needs independent acoustic/reference approval before inference");
    }
    public static void configured(Path profile, List<FrozenStudy.Case> cases) throws IOException {
        String candidate = System.getProperty("atf.speech.study.candidate.release"), review = System.getProperty("atf.speech.study.reference.review");
        if (candidate == null || review == null) throw new IOException("V2 remains blind: explicit frozen candidate and independent reference review are required before ASR startup");
        require(profile, Path.of(candidate), Path.of(review), cases);
    }
}
