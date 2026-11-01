package atf.speech.governance.documentation;

import org.commonmark.node.Code;
import org.commonmark.node.Heading;
import org.commonmark.node.SoftLineBreak;
import org.commonmark.node.Text;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** GitHub-style ATX/Setext identifiers from rendered heading text, plus actual HTML id/name attributes. */
final class MarkdownAnchors {
    private MarkdownAnchors() { }

    static Set<String> index(MarkdownDocument document, MarkdownHtml.Scan html, List<DocumentationIssue> issues) {
        var identifiers = new HashSet<String>();
        for (var node : document.nodes()) if (node instanceof Heading heading) {
            var text = new StringBuilder();
            for (var child : MarkdownDocument.descendants(heading)) {
                if (child instanceof Text word) text.append(word.getLiteral());
                else if (child instanceof Code code) text.append(code.getLiteral());
                else if (child instanceof SoftLineBreak) text.append(' ');
            }
            String base = text.toString().strip().toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}\\p{M}_ -]", "").replace(' ', '-');
            String identifier = base;
            for (int suffix = 1; !identifiers.add(identifier); suffix++) identifier = base + "-" + suffix;
        }
        for (var tag : html.tags()) for (String anchor : tag.anchors()) {
            if (anchor.isEmpty() || !identifiers.add(anchor)) issues.add(new DocumentationIssue(document.file(), document.lineAt(tag.from()),
                    "DOC-ANCHOR-DUPLICATE", "Give explicit HTML anchors a non-empty unique id/name: " + anchor));
        }
        return Set.copyOf(identifiers);
    }
}
