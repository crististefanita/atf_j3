package atf.speech.governance;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SpeechAssertionSourceRulesTest {
    @TempDir Path temporary;

    @ParameterizedTest @ValueSource(strings = {"import static org.junit.jupiter.api.Assertions.*; class Case {}",
            "class Case {void test(){org.junit.jupiter.api.Assertions.assertEquals(1, 1);}}",
            "class Case {Object test=org . junit . jupiter . api . Assertions::assertTrue;}",
            "class Case {void test(){assert true;}}"})
    void directImportsQualifiedCallsMethodReferencesAndJavaAssertAreRefused(String source) throws Exception {
        Path tests = folders(); Files.writeString(tests.resolve("component/Case.java"), source);
        assertFalse(new SpeechAssertionSourceRules().inspect(tests).isEmpty());
    }

    @Test void unicodeTranslationAndSupportHelpersCannotBypassTheRule() throws Exception {
        Path tests = folders();
        String escape = "\\" + "u006a";
        Files.writeString(tests.resolve("support/Checks.java"), "class Checks {void run(){org." + escape + "unit.jupiter.api.Assertions.assertTrue(true);}}");
        assertEquals(1, new SpeechAssertionSourceRules().inspect(tests).size());
    }

    @Test void commentsStringsAndAuditedComparisonsAreNotFalseDependencies() throws Exception {
        Path tests = folders();
        Files.writeString(tests.resolve("e2e/Case.java"), "// org.junit.jupiter.api.Assertions\nclass Case {"
                + "String example=\"org.junit.jupiter.api.Assertions.assertTrue(false); assert false;\";"
                + "void run(){atf.testkit.assertions.AuditedAssertions.assertEquals(1,1);}}\n");
        assertTrue(new SpeechAssertionSourceRules().inspect(tests).isEmpty());
    }

    private Path folders() throws Exception {
        for (String name : java.util.List.of("component", "e2e", "probe", "support")) Files.createDirectories(temporary.resolve(name));
        return temporary;
    }
}
