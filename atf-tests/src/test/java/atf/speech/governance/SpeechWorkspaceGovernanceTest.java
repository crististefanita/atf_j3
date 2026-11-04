package atf.speech.governance;

import atf.testkit.AtfUnitTest;
import atf.core.json.JsonDocuments;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
        assertEquals(List.of("atf-test-kit", "atf-validation",
                "atf-speech", "atf-test-speech", "atf-tests"), modules);
        for (String excluded : List.of("atf-mock", "atf-console", "atf-core", "atf-ui", "atf-debug-ui", "atf-reporting", "atf-reporting-tests",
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
        var mapper = new ObjectMapper();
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
        assertLibrary("core", provenance.path("coreLibrary"));
        assertLibrary("reporting", provenance);
        try (var files = Files.list(root().resolve("lib"))) { assertEquals(8L, files.count()); }
    }
    @Test void coreIsLoadedFromTheDeclaredPhysicalJar() throws Exception {
        Path loaded = Path.of(JsonDocuments.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        assertEquals("atf-core-" + libraryVersion("core") + ".jar", loaded.getFileName().toString());
        assertEquals(hash(root().resolve("lib").resolve(loaded.getFileName())), hash(loaded));
        assertTrue(JsonDocuments.read("9007199254740993.0").isBigDecimal());
        assertThrows(Exception.class, () -> JsonDocuments.read("{} {}"));
        assertThrows(Exception.class, () -> JsonDocuments.read("{\"a\":1,\"a\":2}"));
    }
    private static String libraryVersion(String artifact) throws Exception {
        var version = Pattern.compile("<atf\\." + artifact + "\\.version>([A-Za-z0-9][A-Za-z0-9._-]*)</atf\\."
                + artifact + "\\.version>").matcher(Files.readString(root().resolve("pom.xml")));
        assertTrue(version.find(), "Root POM declares " + artifact);
        String result = version.group(1);
        assertFalse(version.find(), "One version owner for " + artifact);
        return result;
    }
    private static String hash(Path file) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
    private static void assertLibrary(String artifact, JsonNode provenance) throws Exception {
        String version = libraryVersion(artifact);
        assertEquals("atf.api:atf-" + artifact + ":" + version, provenance.path("coordinate").asText());
        Path jar = root().resolve("lib/atf-" + artifact + "-" + version + ".jar");
        Path pom = root().resolve("lib/atf-" + artifact + "-" + version + ".pom");
        assertEquals(provenance.path("binarySha256").asText().toLowerCase(Locale.ROOT), hash(jar));
        assertEquals(provenance.path("publishedPomSha256").asText().toLowerCase(Locale.ROOT), hash(pom));
        assertFalse(Files.readString(pom).contains("<parent>"));
        try (var archive = new java.util.jar.JarFile(jar.toFile())) {
            var embedded = archive.getJarEntry("META-INF/maven/atf.api/atf-" + artifact + "/pom.xml");
            assertNotNull(embedded);
            assertArrayEquals(Files.readAllBytes(pom), archive.getInputStream(embedded).readAllBytes());
            assertFalse(archive.stream().anyMatch(entry -> entry.getName().endsWith(".java")));
        }
    }
    @Test void localDocumentationLinksResolve() throws Exception {
        var issues = new atf.speech.governance.documentation.SpeechMarkdownGovernance().inspect(root());
        assertTrue(issues.isEmpty(), () -> String.join("\n", issues.stream().map(Object::toString).toList()));
    }
}
