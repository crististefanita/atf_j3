import atf.governance.reports.NativeTestDocument;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/** Checks the original Surefire results against the selected classes and checked commit. */
class CheckNativeGovernanceReports {
    private static final String COMMIT_PROPERTY = "atf.j3.governance.commit";

    public static void main(String[] args) throws IOException {
        if (args.length < 3 || !args[1].matches("[a-f0-9]{40}|[a-f0-9]{64}")) {
            throw new IllegalArgumentException("Usage: CheckNativeGovernanceReports.java <reports> <commit> <suite>...");
        }
        Path reports = Path.of(args[0]);
        String commit = args[1];
        for (String expected : Arrays.copyOfRange(args, 2, args.length)) {
            if (!expected.matches("(?:[A-Za-z_$][\\w$]*\\.)+[A-Za-z_$][\\w$]*")) {
                throw new IllegalArgumentException("Use fully qualified suite names: " + expected);
            }
            Path file = reports.resolve("TEST-" + expected + ".xml");
            var report = NativeTestDocument.read(file);
            var commits = report.properties().stream()
                    .filter(property -> COMMIT_PROPERTY.equals(property.name()))
                    .map(NativeTestDocument.Property::value).toList();
            if (!expected.equals(report.suite()) || !report.passed()
                    || !commits.equals(List.of(commit))
                    || report.cases().stream().anyMatch(test -> !expected.equals(test.className()))) {
                throw new IOException("GOV-NATIVE-REPORT: expected a passing, non-skipped suite at " + commit + " in " + file);
            }
            System.out.printf("%s: %d tests passed at %s%n", expected, report.tests(), commit);
        }
    }
}
