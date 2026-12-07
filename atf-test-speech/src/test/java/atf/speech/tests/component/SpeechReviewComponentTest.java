package atf.speech.tests.component;

import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

@SpeechComponentTest(source = "LOCAL_LANGGRAPH_RECEIPT / citations checked against the selected documentation snapshot")
@EnabledIfSystemProperty(named = "atf.speech.review.evidence", matches = ".+")
class SpeechReviewComponentTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test void groundsTheAnswerInTheCheckedDocumentation(RecordedAssertions checks) throws Exception {
        var result = JSON.readTree(evidenceDirectory().resolve("grounded.json").toFile());
        var root = Path.of(System.getProperty("atf.speech.review.root")).toRealPath();
        checks.equals("The review returns grounded excerpts", "GROUNDED_EXCERPTS", result.path("disposition").asText());
        var citations = result.path("citations");
        checks.isTrue("The query returns between one and three source citations", citations.size() >= 1 && citations.size() <= 3);
        checks.equals("The answer has one excerpt for each citation", citations.size(), result.path("answer").size());
        for (int index = 0; index < citations.size(); index++) {
            verifyCitation(checks, root, citations.get(index), result.path("answer").path(index));
        }
    }

    @Test void abstainsWhenTheDocumentationHasNoEvidence(RecordedAssertions checks) throws Exception {
        var result = JSON.readTree(evidenceDirectory().resolve("abstained.json").toFile());
        checks.equals("The review records insufficient evidence", "INSUFFICIENT_SOURCE", result.path("disposition").asText());
        checks.equals("The review cites no source", 0, result.path("citations").size());
        checks.equals("The review invents no answer", 0, result.path("answer").size());
    }


    @Test void linksChangedFilesToTheDeclaredChecks(RecordedAssertions checks) throws Exception {
        var result = JSON.readTree(evidenceDirectory().resolve("impact.json").toFile());
        var root = Path.of(System.getProperty("atf.speech.review.root")).toRealPath();
        checks.equals("The impact review returns a grounded selection", "GROUNDED_EXCERPTS", result.path("disposition").asText());
        checks.equals("Web controller and Android manifest are covered", 2, result.path("covered").size());
        checks.equals("The unmapped build descriptor needs manual review", "pom.xml", result.path("needsReview").path(0).asText());
        checks.equals("The result contains exactly one citation per selected contract", 2, result.path("citations").size());
        checks.equals("The Web choice identifies the browser sanity", "browser-microphone-sanity.cjs", result.path("answer").path(0).path("check").asText());
        checks.equals("The Android choice requires a native install probe", "Proba APK pe emulator sau telefon", result.path("answer").path(1).path("check").asText());
        for (int index = 0; index < result.path("citations").size(); index++) {
            verifyCitation(checks, root, result.path("citations").get(index), result.path("answer").path(index));
        }
    }
    private static void verifyCitation(RecordedAssertions checks, Path root, JsonNode citation, JsonNode answer) throws Exception {
        String path = citation.path("path").asText();
        Path origin = root.resolve(path).toRealPath();
        checks.isTrue("The citation resolves inside the snapshot", origin.startsWith(root));
        byte[] source = Files.readAllBytes(origin);
        var sha256 = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source));
        var lines = Files.readAllLines(origin);
        int first = citation.path("firstLine").asInt();
        int last = citation.path("lastLine").asInt();
        checks.isTrue("The citation has a valid source range", first >= 1 && last >= first && last <= lines.size());
        String excerpt = String.join("\n", lines.subList(first - 1, last));
        checks.equals("The source SHA-256 matches " + path, sha256, citation.path("sha256").asText());
        checks.equals("The cited excerpt matches its original lines", excerpt, citation.path("excerpt").asText());
        checks.equals("The answer attributes its excerpt to the source file", path, answer.path("path").asText());
        checks.equals("The answer preserves the first source line", first, answer.path("firstLine").asInt());
        checks.equals("The answer preserves the last source line", last, answer.path("lastLine").asInt());
        checks.equals("The answer contains the exact verified excerpt", excerpt, answer.path("excerpt").asText());
    }

    private static Path evidenceDirectory() {
        return Path.of(System.getProperty("atf.speech.review.evidence")).toAbsolutePath().normalize();
    }
}