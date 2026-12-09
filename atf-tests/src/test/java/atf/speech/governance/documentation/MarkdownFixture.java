package atf.speech.governance.documentation;

import atf.speech.governance.documentation.DocumentationIssue;
import atf.speech.governance.documentation.SpeechMarkdownGovernance;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Test-only documents, never normative project content or generated live output. */
final class MarkdownFixture {
    private final Path root;
    MarkdownFixture(Path temporary) throws Exception {
        root = temporary.resolve("checkout-with-target");
        write("pom.xml", "<project><modules><module>atf-speech</module></modules></project>");
    }
    Path write(String relative, String content) throws Exception {
        Path file = root.resolve(relative); Files.createDirectories(file.getParent()); Files.writeString(file, content); return file;
    }
    List<DocumentationIssue> inspect() throws Exception { return new SpeechMarkdownGovernance().inspect(root); }
}
