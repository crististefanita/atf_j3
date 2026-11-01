package atf.speech.governance.documentation;

import atf.speech.governance.SpeechWorkspaceInventory;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.parser.IncludeSourceSpans;
import org.commonmark.parser.Parser;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** J3 documentation policy; CommonMark owns grammar and the existing inventory owns source selection. */
public final class SpeechMarkdownGovernance {
    public List<DocumentationIssue> inspect(Path workspace) throws IOException {
        Path root = workspace.toAbsolutePath().normalize();
        var parser = Parser.builder().extensions(List.of(TablesExtension.create())).includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build();
        var documents = new ArrayList<MarkdownDocument>();
        var issues = new ArrayList<DocumentationIssue>();
        Map<Path, Set<String>> anchors = new HashMap<>();
        for (Path file : new SpeechWorkspaceInventory(root).markdownFiles()) {
            try {
                var document = MarkdownDocument.read(file, parser); var html = MarkdownHtml.scan(document);
                documents.add(document); issues.addAll(html.issues());
                anchors.put(document.file(), MarkdownAnchors.index(document, html, issues));
                MarkdownStructureRules.validate(document, html, issues);
            } catch (IOException | IllegalArgumentException failure) {
                issues.add(new DocumentationIssue(file, 1, "DOC-READ", "Read the complete valid UTF-8 document: " + failure.getMessage()));
            }
        }
        for (var document : documents) MarkdownLinkRules.validate(root, document, anchors, issues);
        return List.copyOf(issues);
    }
}
