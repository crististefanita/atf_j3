package atf.speech.governance;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SpeechWorkspaceInventoryTest {
    @TempDir Path temporary;

    @ParameterizedTest
    @ValueSource(strings = {"src/main/resources/audio/foreign.bin", "src/main/resources/target-audio/foreign.bin",
            "src/main/resources/target/foreign.bin", "atf-speech/src/test/resources/target/foreign.dll",
            "foreign-module/target/foreign.exe", "target-audio/foreign.BIN", "nested/target/foreign.pyc"})
    void sourceBinariesCannotHideBehindTargetInAnyAncestor(String relative) throws Exception {
        for (String checkout : List.of("source-checkout", "checkout-with-target")) {
            Path root = workspace(checkout), file = write(root, relative, "harmless source fixture");
            assertEquals(List.of(file), new SpeechWorkspaceInventory(root).forbiddenBinaries(), root.toString());
        }
    }

    @Test void onlyDeclaredGeneratedRootsAreExcluded() throws Exception {
        Path root = workspace("checkout-with-target");
        for (String relative : List.of("target/native.bin", "artifacts/native.exe", "reports/cache.pyc",
                ".git/native.bin", ".idea/native.dll", ".vscode/native.bin", "atf-speech/target/native.bin",
                "atf-speech/artifacts/native.exe", "atf-speech/reports/cache.pyc")) write(root, relative, "generated fixture");
        assertEquals(List.of(), new SpeechWorkspaceInventory(root).forbiddenBinaries());
        Path source = write(root, "atf-speech/src/main/resources/artifacts/foreign.bin", "source fixture");
        assertEquals(List.of(source), new SpeechWorkspaceInventory(root).forbiddenBinaries());
    }

    @Test void documentationUsesTheSameRelativeInventory() throws Exception {
        Path root = workspace("checkout-with-target");
        Path readme = write(root, "README.md", "# Source");
        Path misleading = write(root, "docs/target-audio/README.md", "[Broken](absent.md)");
        Path nested = write(root, "atf-speech/src/main/resources/target/README.md", "# Source resource");
        write(root, "atf-speech/target/README.md", "[Generated](absent.md)");
        write(root, "target/README.md", "# Generated");
        assertEquals(List.of(readme, nested, misleading), new SpeechWorkspaceInventory(root).markdownFiles());
    }

    @ParameterizedTest @ValueSource(strings = {"", "../outside", "C:/outside", "atf-speech/../outside"})
    void ambiguousModuleRootsCannotWidenOutputExclusions(String module) throws Exception {
        Path root = workspace("invalid-module");
        write(root, "pom.xml", "<project><modules><module>" + module + "</module></modules></project>");
        assertThrows(java.io.IOException.class, () -> new SpeechWorkspaceInventory(root));
    }

    @Test void anEmptyModuleCatalogCannotSilentlyPass() throws Exception {
        Path root = workspace("empty-catalog");
        write(root, "pom.xml", "<project/>");
        assertThrows(java.io.IOException.class, () -> new SpeechWorkspaceInventory(root));
    }

    @Test void externalXmlEntitiesCannotChangeTheCatalog() throws Exception {
        Path root = workspace("external-entity");
        Path entity = write(root, "module-name.txt", "atf-speech");
        write(root, "pom.xml", "<!DOCTYPE project [<!ENTITY module SYSTEM '" + entity.toUri() + "'>]>"
                + "<project><modules><module>&module;</module></modules></project>");
        assertThrows(java.io.IOException.class, () -> new SpeechWorkspaceInventory(root));
    }

    private Path workspace(String name) throws Exception {
        Path root = temporary.resolve(name);
        write(root, "pom.xml", "<project><modules><module>atf-speech</module></modules></project>");
        return root;
    }

    private static Path write(Path root, String relative, String content) throws Exception {
        Path file = root.resolve(relative).toAbsolutePath().normalize();
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
        return file;
    }
}
