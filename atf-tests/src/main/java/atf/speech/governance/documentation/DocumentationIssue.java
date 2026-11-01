package atf.speech.governance.documentation;

import java.nio.file.Path;

/** A source position, failed contract and actionable remediation; never a renderer verdict. */
public record DocumentationIssue(Path file, int line, String code, String message) {
    @Override public String toString() { return file + ":" + line + " [" + code + "] " + message; }
}
