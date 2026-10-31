package atf.speech.governance;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SpeechCorpusGovernanceTest {
    private static Path root() {
        Path path=Path.of("").toAbsolutePath();
        while(path!=null && !Files.exists(path.resolve("atf-speech/pom.xml"))) path=path.getParent();
        return Objects.requireNonNull(path);
    }
    @Test void fixtureManifestPinsAllSmallLocalAudioAndItsIndependentReferences() throws Exception {
        Path audio=root().resolve("atf-test-speech/src/test/resources/audio");
        var manifest=new ObjectMapper().readTree(audio.resolve("manifest.json").toFile());
        assertEquals(1,manifest.path("schemaVersion").intValue());
        assertEquals(6,manifest.path("samples").size());
        var names=new HashSet<String>();
        for(var item:manifest.path("samples")) {
            String name=item.path("file").asText();
            assertTrue(name.matches("[a-z0-9-]+\\.wav"));
            assertTrue(names.add(name),"Unique fixture path");
            Path file=audio.resolve(name);
            assertTrue(Files.size(file)<1_000_000);
            assertEquals(item.path("sha256").asText(),HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))));
            assertTrue(item.path("frames").longValue()>0);
            assertTrue(item.path("frames").longValue()<=20*16000);
            assertTrue(item.path("reference").isTextual());
            assertFalse(item.path("source").asText().isBlank());
            assertFalse(item.path("license").asText().isBlank());
            assertEquals("integration-smoke",item.path("split").asText());
            assertTrue(item.path("maximumWer").doubleValue()>=0 && item.path("maximumWer").doubleValue()<=0.2);
        }
        try(var files=Files.list(audio)) {
            assertEquals(names,files.map(path->path.getFileName().toString()).filter(name->name.endsWith(".wav")).collect(Collectors.toSet()));
        }
    }
    @Test void nativeExecutionIsExplicitAndNegativeProbeIsOutsideDefaultTestNames() throws Exception {
        Path tests=root().resolve("atf-test-speech/src/test/java/atf/speech/tests");
        String annotation=Files.readString(tests.resolve("support/SpeechNativeTest.java"));
        assertTrue(annotation.contains("@EnabledIfSystemProperty(named = \"atf.speech.native\", matches = \"true\")"));
        assertTrue(Files.exists(tests.resolve("probe/SpeechWrongReferenceProbe.java")));
        assertFalse(Files.exists(tests.resolve("probe/SpeechWrongReferenceTest.java")));
        String pom=Files.readString(root().resolve("pom.xml"));
        assertFalse(pom.contains("Prepare-SpeechRuntime"));
        assertFalse(pom.contains("download-model"));
        for (String folder : List.of("component", "e2e", "probe")) {
            try (var files = Files.walk(tests.resolve(folder))) {
                for (Path source : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                    assertFalse(Files.readString(source).contains("org.junit.jupiter.api.Assertions"),
                            source + " must use RecordedAssertions/AuditedAssertions; plain JUnit belongs to unit tests");
                }
            }
        }
    }
    @Test void operationalModelsAndNativeBinariesAreNotSourceDeliverables() throws Exception {
        try(var files=Files.walk(root())) {
            for(Path file:files.filter(Files::isRegularFile).filter(path->!path.toString().contains("target")).toList()) {
                String name=file.getFileName().toString().toLowerCase(Locale.ROOT);
                assertFalse(name.matches(".*\\.(bin|exe|dll|pyc)"),file.toString());
            }
        }
    }
}

