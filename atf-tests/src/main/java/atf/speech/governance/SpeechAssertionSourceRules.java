package atf.speech.governance;

import atf.core.files.AtfJavaSourceReferences;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Direct unaudited assertion dependencies in business tests/support; runtime Kit enforces executed coverage. */
public final class SpeechAssertionSourceRules {
    public List<String> inspect(Path tests) throws IOException {
        var violations = new ArrayList<String>();
        for (String folder : List.of("component", "e2e", "probe", "support")) {
            try (var paths = Files.walk(tests.resolve(folder))) {
                for (Path path : paths.filter(file -> file.toString().endsWith(".java")).toList()) {
                    String source = Files.readString(path);
                    if (AtfJavaSourceReferences.containsNamespace(source, "org.junit.jupiter.api.Assertions"))
                        violations.add(path + ": use RecordedAssertions/AuditedAssertions; direct JUnit imports, qualified calls and references are unaudited");
                    if (Pattern.compile("\\bassert\\b").matcher(AtfJavaSourceReferences.codeOnly(source)).find())
                        violations.add(path + ": Java assert has no audit evidence; use the evaluated Kit comparison");
                }
            }
        }
        return List.copyOf(violations);
    }
}
