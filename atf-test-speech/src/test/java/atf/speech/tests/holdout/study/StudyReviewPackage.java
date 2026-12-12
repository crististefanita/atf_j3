package atf.speech.tests.holdout.study;

import atf.speech.tests.holdout.BlindStudyGate;
import atf.speech.tests.holdout.FrozenHoldout;
import atf.speech.tests.holdout.reference.OriginalReferenceAuthority;
import atf.speech.audio.PcmWaveFile;
import atf.speech.json.SpeechJsonWriter;
import java.nio.file.*;
import java.util.*;

/** Explicit independent-oracle review package. Never runs ASR, plays audio or grants approval. */
public final class StudyReviewPackage {
    private record Item(String id, String speaker, String l1, String reference, String referenceSha256, Path audio, String audioSha256, String interval) { }
    private record Inputs(String name, String selectionSha256, String pinsSha256, List<Item> items) { }
    private StudyReviewPackage() { }
    public static void main(String[] args) throws Exception {
        Path corpus = Path.of(args[0]), output = Path.of(args[1]).toAbsolutePath();
        String kind = args.length > 2 ? args[2] : "BLIND_V2";
        var inputs = switch (kind) {
            case "BLIND_V2" -> blindInputs(corpus);
            case "V1" -> originalInputs(corpus, Path.of(args[3]));
            default -> throw new IllegalArgumentException("Review kind must be V1 or BLIND_V2");
        };
        Files.createDirectory(output); Files.createDirectory(output.resolve("audio"));
        var approvals = new ArrayList<BlindStudyGate.Approval>();
        var html = new StringBuilder("<!doctype html><html lang='en'><meta charset='utf-8'><title>J3 independent reference review</title>");
        html.append("<style>body{font:16px/1.55 system-ui;max-width:900px;margin:36px auto;padding:0 20px;background:#f6f8fc;color:#172133}");
        html.append("article{background:white;padding:24px;margin:22px 0;border:1px solid #ccd3df;border-radius:12px}code{overflow-wrap:anywhere}audio{width:100%}</style>");
        html.append("<h1>Independent reference review / ").append(escape(inputs.name())).append("</h1><p>All sources are UNREVIEWED. No ASR hypotheses are shown. No audio autoplays.</p>");
        html.append("<p>Listen to each complete source independently. Compare the exact reference, speaker scope and beginning/end. Do not repair references from ASR.</p>");
        html.append("<p>Only an exact, independently attested match can become APPROVED_EXACT in review-template.json. Any uncertainty keeps V2 closed. A corrected corpus needs a new version.</p>");
        for (var item : inputs.items()) {
            Path copy = output.resolve("audio/" + item.id() + ".wav"); Files.copy(item.audio(), copy);
            if (!PcmWaveFile.sha256(copy).equals(item.audioSha256())) throw new java.io.IOException("Review copy drift");
            approvals.add(new BlindStudyGate.Approval(item.id(), item.audioSha256(), item.referenceSha256(), "UNREVIEWED"));
            html.append("<article><h2>").append(escape(item.id())).append("</h2><p>").append(escape(item.speaker() + " / L1 metadata: " + item.l1())).append("</p>");
            html.append("<audio controls preload='none' src='audio/").append(item.id()).append(".wav'></audio><p>").append(escape(item.reference())).append("</p>");
            html.append("<p>Original STM: ").append(escape(item.interval())).append("</p><code>WAV SHA-256: ").append(item.audioSha256()).append("</code></article>");
        }
        var review = new BlindStudyGate.Review(inputs.selectionSha256(), inputs.pinsSha256(), "", false, approvals);
        Files.writeString(output.resolve("review-template.json"), SpeechJsonWriter.write(review), StandardOpenOption.CREATE_NEW);
        Files.writeString(output.resolve("index.html"), html.append("</html>").toString(), StandardOpenOption.CREATE_NEW);
        System.out.println("REFERENCE_REVIEW=" + output.resolve("index.html")); System.out.println("REFERENCE_REVIEW_STATUS=" + inputs.name() + " / UNREVIEWED / no inference or approval performed");
    }
    private static Inputs blindInputs(Path corpus) throws Exception {
        var items = new ArrayList<Item>();
        for (var c : FrozenStudy.load(corpus, FrozenStudy.Purpose.BLIND_V2)) if (c.pin().condition().equals("CLEAN"))
            items.add(new Item(c.clip().id(), c.clip().speaker(), c.clip().l1(), c.clip().reference(), c.clip().referenceSha256(), c.path(), c.pin().sha256(),
                    c.clip().recording() + " / " + c.clip().startSeconds() + "–" + c.clip().endSeconds() + " seconds"));
        return new Inputs("BLIND_V2", PcmWaveFile.sha256(FrozenStudy.specPath()), PcmWaveFile.sha256(FrozenStudy.pinsPath()), List.copyOf(items));
    }
    private static Inputs originalInputs(Path corpus, Path original) throws Exception {
        var items = new ArrayList<Item>(); var authority = OriginalReferenceAuthority.load(original);
        for (var c : FrozenHoldout.load(corpus).cases()) if (c.condition() == FrozenHoldout.Condition.CLEAN) {
            if (!PcmWaveFile.sha256(c.path()).equals(c.pin().sha256())) throw new java.io.IOException("Original V1 review source drift");
            var interval = authority.find(c.source().speaker(), c.source().reference());
            items.add(new Item(c.source().id(), c.source().speaker(), c.source().l1(), c.source().reference(), c.source().referenceSha256(), c.path(), c.pin().sha256(),
                    interval.recording() + " / " + interval.startSeconds() + "–" + interval.endSeconds() + " seconds"));
        }
        return new Inputs("V1 / immutable regression", PcmWaveFile.sha256(FrozenHoldout.specPath()), PcmWaveFile.sha256(FrozenHoldout.pinsPath()), List.copyOf(items));
    }
    private static String escape(String text) { return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;"); }
}
