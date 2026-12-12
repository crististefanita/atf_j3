package atf.speech.tests.component.corpus;

import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.w3c.dom.Element;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;

@SpeechComponentTest(source = "AMI / manually transcribed English meeting; PCM and reference components")
public class AmiDialogueCorpusComponentTest {
    private static final String CAPTIONS = "/captions/ami/";
    private static final String AUDIO = "/audio/ami-dialogue/";
    private static final String NITE = "http://nite.sourceforge.net/";
    @TempDir Path work;

    @ParameterizedTest(name = "{0}: original AMI words, PCM and speaker order")
    @ValueSource(strings = {"ami-short-handoff", "ami-complete-handoff", "ami-overlapping-introductions"})
    void matchesPublishedWordTracksAndPinsAudio(String id, RecordedAssertions checks) throws Exception {
        var manifest = new ObjectMapper().readTree(resource(CAPTIONS + "es2002a-development.json"));
        var sample = list(manifest.path("samples")).stream()
                .filter(row -> id.equals(row.path("id").asText())).findFirst().orElseThrow();
        var words = sourceWords(manifest.path("source").path("xml"), checks);
        var selected = new HashSet<String>();
        var lines = new ArrayList<String>();
        var speakers = new HashSet<String>();
        long start = sample.path("startMillis").asLong();
        long end = sample.path("endMillis").asLong();
        long previous = start;
        for (JsonNode turn : sample.path("expectedTurns")) {
            String speaker = turn.path("speaker").asText();
            var track = words.stream().filter(word -> word.speaker().equals(speaker)).toList();
            int first = indexOf(track, turn.path("firstWordId").asText());
            int last = indexOf(track, turn.path("lastWordId").asText());
            var span = track.subList(first, last + 1);
            var spoken = span.stream().filter(word -> !word.punctuation()).toList();
            long begin = spoken.getFirst().start();
            long finish = spoken.getLast().end();
            checks.equals("Start time from original AMI words", begin, turn.path("startMillis").asLong());
            checks.equals("End time from original AMI words", finish, turn.path("endMillis").asLong());
            checks.isTrue("Turn is ordered and contained in the selected PCM window", begin >= previous && finish <= end);
            previous = begin;
            for (Word word : spoken) checks.isTrue("Each expected word appears once: " + word.id(), selected.add(word.id()));
            String text = render(span);
            checks.equals("Exact turn from manual annotation: " + speaker, text, turn.path("text").asText());
            lines.add(text);
            speakers.add(speaker);
        }

        var covered = words.stream().filter(word -> !word.punctuation() && word.start() < end && word.end() > start).toList();
        var coveredIds = covered.stream().map(Word::id).collect(Collectors.toSet());
        checks.equals("The reference covers every word intersecting the window", coveredIds, selected);
        checks.isTrue("The selected window does not clip any annotated word",
                covered.stream().allMatch(word -> word.start() >= start && word.end() <= end));
        checks.isTrue("At least two corpus speaker tracks are present", speakers.size() >= 2);
        auditQualityPolicy(sample, covered, lines, checks);

        Path wave = Files.write(work.resolve(id + ".wav"), resource(AUDIO + sample.path("file").asText()));
        var inspected = PcmWaveFile.inspect(wave, 1_000_000, Duration.ofSeconds(30));
        checks.equals("Extracted WAV matches pinned SHA-256", sample.path("sha256").asText(), inspected.sha256());
        checks.equals("Declared sample count matches inspected PCM", sample.path("frames").asLong(), inspected.frames());
        checks.equals("PCM matches original time boundaries at 16 kHz", (end - start) * 16, inspected.frames());
    }


    @Test
    void contextControlChangesOnlyTheAudioOutsideThePinnedTarget(RecordedAssertions checks) throws Exception {
        var manifest = new ObjectMapper().readTree(resource(CAPTIONS + "es2002a-development.json"));
        var control = manifest.path("contextControl");
        var target = list(manifest.path("samples")).stream()
                .filter(row -> row.path("id").asText().equals(control.path("targetId").asText())).findFirst().orElseThrow();
        byte[] targetWave = resource(AUDIO + target.path("file").asText());
        byte[] contextWave = resource(AUDIO + control.path("file").asText());
        Path wave = Files.write(work.resolve("context.wav"), contextWave);
        var inspected = PcmWaveFile.inspect(wave, 1_000_000, Duration.ofSeconds(30));
        int prefix = control.path("prefixFrames").asInt();
        int suffix = control.path("suffixFrames").asInt();
        int targetFrames = target.path("frames").asInt();
        checks.equals("Context WAV matches the pinned source slice", control.path("sha256").asText(), inspected.sha256());
        checks.equals("Context PCM contains the prefix, unchanged target, and suffix", prefix + (long) targetFrames + suffix, inspected.frames());
        checks.equals("Context PCM frame count matches the manifest", control.path("frames").asLong(), inspected.frames());
        checks.equals("Prefix starts on the same WASM frame grid as the target", 0, prefix % 2560);
        checks.equals("Prefix starts at the documented source time", prefix,
                (target.path("startMillis").asInt() - control.path("startMillis").asInt()) * 16);
        checks.equals("Suffix ends at the documented source time", suffix,
                (control.path("endMillis").asInt() - target.path("endMillis").asInt()) * 16);
        int targetStart = 44 + prefix * 2;
        byte[] shared = Arrays.copyOfRange(contextWave, targetStart, targetStart + targetFrames * 2);
        checks.equals("The frame slice in the context has identical PCM bytes", sha(Arrays.copyOfRange(targetWave, 44, targetWave.length)), sha(shared));
        checks.equals("The shared PCM matches the frozen comparison", control.path("targetPcmSha256").asText(), sha(shared));
        checks.equals("Only the original target retains the strict WER gate", 0.20, target.path("maximumWer").asDouble());
        checks.isTrue("The extended window is diagnostic and supplies no linear quality score",
                "DIAGNOSTIC_ONLY".equals(control.path("scorePolicy").asText()) && !control.has("reference") && !control.has("maximumWer"));
    }

    private static void auditQualityPolicy(JsonNode sample, List<Word> words, List<String> lines, RecordedAssertions checks) {
        boolean overlap = words.stream().anyMatch(a -> words.stream().anyMatch(b ->
                !a.speaker().equals(b.speaker()) && a.start() < b.end() && b.start() < a.end()));
        checks.equals("Only linear speaker turns are scored with ordinary WER", !overlap, sample.has("reference"));
        if (overlap) {
            checks.isTrue("Overlapping voices retain per-speaker references and an explicit exclusion",
                    !sample.has("maximumWer") && !sample.path("qualityExclusion").asText().isBlank());
        } else {
            checks.equals("Linear reference comes from complete ordered turns", String.join(" ", lines), sample.path("reference").asText());
            checks.equals("Development comparison retains the 20% threshold", 0.20, sample.path("maximumWer").asDouble());
        }
    }

    private static List<Word> sourceWords(JsonNode hashes, RecordedAssertions checks) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        var words = new ArrayList<Word>();
        for (String speaker : List.of("A", "B", "C", "D")) {
            String file = "ES2002a." + speaker + ".words.xml";
            byte[] xml = resource(CAPTIONS + file);
            checks.equals("Original word track SHA-256: " + speaker, hashes.path(file).asText(), sha(xml));
            var nodes = factory.newDocumentBuilder().parse(new ByteArrayInputStream(xml)).getElementsByTagName("w");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element w = (Element) nodes.item(i);
                if (w.hasAttribute("starttime") && w.hasAttribute("endtime")) {
                    words.add(new Word(speaker, w.getAttributeNS(NITE, "id"), millis(w, "starttime"), millis(w, "endtime"),
                            "true".equals(w.getAttribute("punc")), w.getTextContent()));
                }
            }
        }
        return words;
    }

    private static long millis(Element value, String attribute) {
        return new BigDecimal(value.getAttribute(attribute)).movePointRight(3).longValueExact();
    }

    private static int indexOf(List<Word> words, String id) {
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).id().equals(id)) return i;
        }
        throw new IllegalArgumentException("Unknown AMI word ID: " + id);
    }

    private static String render(List<Word> words) {
        var result = new StringBuilder();
        for (Word word : words) {
            if (!result.isEmpty() && !word.punctuation()) result.append(' ');
            result.append(word.text());
        }
        return result.toString();
    }

    private static List<JsonNode> list(JsonNode values) {
        var result = new ArrayList<JsonNode>();
        values.forEach(result::add);
        return result;
    }

    private static byte[] resource(String name) throws IOException {
        try (var input = AmiDialogueCorpusComponentTest.class.getResourceAsStream(name)) {
            if (input == null) throw new IOException("Missing AMI fixture: " + name);
            return input.readAllBytes();
        }
    }

    private static String sha(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private record Word(String speaker, String id, long start, long end, boolean punctuation, String text) { }
}
