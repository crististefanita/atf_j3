package atf.speech.governance;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@AtfComponentTest
class ProjectReferenceGovernanceTest {

    private static final String LOADER = "config/atf-governance-tools/atf-governance-kit-1.0.0-g2-t6-tools-loader.mjs";

    @Test
    void activeReferencesRequireVerifiedLocalProvenance(@TempDir Path proof) throws Exception {
        verify("project-documents", proof, "atf_j3", "crististefanita");
    }

    @Test
    void testMatrixMatchesNativeDeclarations(@TempDir Path proof) throws Exception {
        verify("test-matrix", proof);
    }

    private static void verify(String selection, Path proof, String... projectIdentity) throws Exception {
        var root = SpeechWorkspaceGovernanceTest.root();
        var receipt = proof.resolve(selection + ".txt");
        var command = new ArrayList<>(List.of("node", root.resolve(LOADER).toString(),
                selection, root.toString()));
        command.addAll(List.of(projectIdentity));
        var process = new ProcessBuilder(command)
                .directory(root.toFile()).redirectErrorStream(true).redirectOutput(receipt.toFile()).start();
        try {
            if (!process.waitFor(60, TimeUnit.SECONDS)) {
                throw new AssertionError("Documentation governance timed out: " + selection);
            }
            if (process.exitValue() != 0) {
                throw new AssertionError(Files.readString(receipt));
            }
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }
}
