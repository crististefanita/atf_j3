package atf.speech.governance;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SpeechWorkspaceGovernanceTest {
    private static Path root() {
        Path directory = Path.of("").toAbsolutePath();
        while (directory != null && !Files.exists(directory.resolve("atf-speech/pom.xml"))) directory = directory.getParent();
        return Objects.requireNonNull(directory, "J3 workspace root");
    }
    @Test void explicitCatalogExcludesProductUiAndReportingSource() throws Exception {
        String pom = Files.readString(root().resolve("pom.xml"));
        var matches = Pattern.compile("<module>([^<]+)</module>").matcher(pom);
        var modules = new ArrayList<String>();
        while (matches.find()) modules.add(matches.group(1));
        assertEquals(List.of("atf-test-kit", "atf-core", "atf-mock", "atf-validation", "atf-console",
                "atf-speech", "atf-test-speech", "atf-tests"), modules);
        for (String excluded : List.of("atf-ui", "atf-debug-ui", "atf-reporting", "atf-reporting-tests",
                "atf-test-auto-ex", "atf-test-practice-shop", "atf-test-eventuate", "atf-setup")) {
            assertFalse(Files.exists(root().resolve(excluded)), excluded);
        }
    }
    @Test void productionSpeechIsIndependentOfJUnitAndRenderers() throws Exception {
        for (String module : List.of("atf-speech", "atf-test-speech")) {
            try (var sources = Files.walk(root().resolve(module + "/src/main/java"))) {
                for (Path source : sources.filter(path -> path.toString().endsWith(".java")).toList()) {
                    String text = Files.readString(source);
                    assertFalse(text.contains("import org.junit"), source.toString());
                    assertFalse(text.contains("import com.microsoft.playwright"), source.toString());
                    if (module.equals("atf-speech")) assertFalse(text.contains("import atf.reporting"), source.toString());
                }
            }
        }
    }
    @Test void deliveredReportingMatchesCurrentProvenance() throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var provenance = mapper.readTree(root().resolve("library-provenance.json").toFile());
        var version = Pattern.compile("<atf.reporting.version>([A-Za-z0-9][A-Za-z0-9._-]*)</atf.reporting.version>")
                .matcher(Files.readString(root().resolve("pom.xml")));
        assertTrue(version.find(), "Root POM declares the Reporting version");
        String coordinateVersion = version.group(1);
        assertFalse(version.find(), "Reporting version has one owner");
        assertEquals("atf.api:atf-reporting:" + coordinateVersion, provenance.path("coordinate").asText());
        for (String extension : List.of("jar", "pom")) {
            Path file = root().resolve("lib/atf-reporting-" + coordinateVersion + "." + extension);
            String actual = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
            String field = extension.equals("jar") ? "binarySha256" : "publishedPomSha256";
            assertEquals(provenance.path(field).asText().toLowerCase(Locale.ROOT), actual);
        }
        try (var files = Files.list(root().resolve("lib"))) { assertEquals(2L, files.count()); }
    }
    @Test void localDocumentationLinksResolve() throws Exception {
        Pattern links = Pattern.compile("\\]\\(([^)]+)\\)");
        try (var files = Files.walk(root())) {
            for (Path file : files.filter(path -> path.toString().endsWith(".md"))
                    .filter(path -> !path.toString().contains("target")).toList()) {
                var matches = links.matcher(Files.readString(file));
                while (matches.find()) {
                    String target = matches.group(1);
                    if (target.startsWith("https://") || target.startsWith("http://") || target.startsWith("#")) continue;
                    assertTrue(Files.exists(file.getParent().resolve(target.split("#", 2)[0])), file + " -> " + target);
                }
            }
        }
    }
}
