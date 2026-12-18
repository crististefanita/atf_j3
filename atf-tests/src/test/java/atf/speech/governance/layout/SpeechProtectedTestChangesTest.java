package atf.speech.governance.layout;

import atf.governance.changes.TestChangeGate;
import atf.testkit.AtfUnitTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
@EnabledIfSystemProperty(named = "atf.governance.testChanges.baseRef", matches = "[a-f0-9]{40}|[a-f0-9]{64}")
class SpeechProtectedTestChangesTest {
    @Test void protectedChangesHaveAnEligibleControl() throws Exception {
        Path root = Path.of("").toAbsolutePath().normalize();
        while (root != null && !Files.isRegularFile(root.resolve("atf-speech/pom.xml"))) {
            root = root.getParent();
        }
        if (root == null) throw new IllegalStateException("Select the J3 workspace");
        var protectedPaths = Files.readAllLines(root.resolve("config/test-change-paths.txt"));
        String base = TestChangeGate.baseRef(System.getProperty(TestChangeGate.BASE_PROPERTY), System.getenv());
        String archive = System.getProperty(TestChangeGate.EVIDENCE_DIRECTORY_PROPERTY, "");
        var result = TestChangeGate.evaluate(root, base, Path.of("docs/feedback"),
                Path.of("docs/governance/ATF_Workspace_Test_Controls.md"),
                protectedPaths, LocalDate.now(Clock.systemUTC()), archive.isBlank() ? null : Path.of(archive));
        assertTrue(result.accepted(), () -> String.join(System.lineSeparator(), result.violations()));
        if (!archive.isBlank()) {
            assertTrue(result.controls().stream().anyMatch(control -> "VERIFIED".equals(control.status())),
                    "TEST-PROOF-SCOPE: the supplied archive must qualify a verified control for this base");
        }
    }
}
