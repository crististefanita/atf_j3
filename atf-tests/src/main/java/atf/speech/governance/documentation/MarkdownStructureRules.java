package atf.speech.governance.documentation;

import org.commonmark.ext.gfm.tables.TableBlock;
import org.commonmark.ext.gfm.tables.TableRow;
import org.commonmark.node.FencedCodeBlock;
import org.commonmark.node.IndentedCodeBlock;
import org.jsoup.Jsoup;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;

/** Strict ATF shape over GFM nodes: no discarded/padded columns, detached rows or repaired disclosures. */
final class MarkdownStructureRules {
    private MarkdownStructureRules() { }

    static void validate(MarkdownDocument doc, MarkdownHtml.Scan html, List<DocumentationIssue> issues) {
        var masked = new StringBuilder(doc.source());
        var tableLines = new HashSet<Integer>();
        for (var node : doc.nodes()) {
            if (node instanceof FencedCodeBlock || node instanceof IndentedCodeBlock) {
                for (var span : node.getSourceSpans()) MarkdownDocument.mask(masked, span.getInputIndex(), span.getInputIndex() + span.getLength());
                if (node instanceof FencedCodeBlock fence && fence.getClosingFenceLength() == null)
                    issues.add(issue(doc, doc.line(node), "DOC-FENCE", "Close the fenced example; its content is not a heading, link or table"));
            }
            if (node instanceof TableBlock table) validateTable(doc, table, tableLines, issues);
        }
        for (var range : html.opaque()) MarkdownDocument.mask(masked, range.from(), range.to());
        String[] lines = masked.toString().split("\n", -1);
        for (int index = 0; index < lines.length; index++) {
            String line = lines[index].stripLeading();
            if (line.startsWith("|") && !tableLines.contains(index))
                issues.add(issue(doc, index + 1, "DOC-TABLE-DETACHED", "Restore a contiguous GFM header/separator/body; this pipe-leading row is rendered as prose"));
        }
        disclosures(doc, html.tags(), issues);
    }

    private static void validateTable(MarkdownDocument doc, TableBlock table, HashSet<Integer> lines, List<DocumentationIssue> issues) {
        var spans = table.getSourceSpans();
        if (spans.size() < 2) throw new IllegalStateException("GFM table source positions are required");
        int columns = cells(doc.slice(spans.getFirst()));
        for (var span : spans) lines.add(span.getLineIndex());
        if (cells(doc.slice(spans.get(1))) != columns)
            issues.add(issue(doc, spans.get(1).getLineIndex() + 1, "DOC-TABLE-COLUMNS", "Match the separator to the " + columns + " declared header columns"));
        for (var row : MarkdownDocument.descendants(table)) if (row instanceof TableRow && !row.getSourceSpans().isEmpty()) {
            var span = row.getSourceSpans().getFirst();
            int actual = cells(doc.slice(span));
            if (actual != columns) issues.add(issue(doc, span.getLineIndex() + 1, "DOC-TABLE-COLUMNS",
                    "Expected " + columns + " source cells, observed " + actual + "; do not rely on GFM discarding or padding cells"));
        }
    }

    private static int cells(String text) {
        String row = text.strip(); int pipes = 0; boolean trailing = false;
        for (int index = 0; index < row.length(); index++) {
            char value = row.charAt(index);
            if (value == '\\' && index + 1 < row.length() && row.charAt(index + 1) == '|') { index++; trailing = false; }
            else { trailing = value == '|'; if (trailing) pipes++; }
        }
        return pipes + 1 - (row.startsWith("|") ? 1 : 0) - (trailing ? 1 : 0);
    }

    private static final class Disclosure {
        private final MarkdownHtml.Tag opening;
        private boolean summary;
        private Disclosure(MarkdownHtml.Tag opening) { this.opening = opening; }
    }

    private static void disclosures(MarkdownDocument doc, List<MarkdownHtml.Tag> tags, List<DocumentationIssue> issues) {
        var stack = new ArrayDeque<Disclosure>();
        for (var tag : tags) {
            if (!tag.name().equals("details") && !tag.name().equals("summary")) continue;
            if (!tag.closing()) {
                if (tag.name().equals("summary")) {
                    if (stack.isEmpty() || !stack.peek().opening.name().equals("details") || stack.peek().summary)
                        issues.add(issue(doc, doc.lineAt(tag.from()), "DOC-DETAILS-SUMMARY", "Use one direct summary per details disclosure"));
                    else stack.peek().summary = true;
                }
                stack.push(new Disclosure(tag));
            } else if (stack.isEmpty() || !stack.peek().opening.name().equals(tag.name())) {
                issues.add(issue(doc, doc.lineAt(tag.from()), "DOC-DETAILS-BALANCE", "Restore matching details/summary nesting for " + tag.raw()));
            } else {
                var opening = stack.pop();
                if (tag.name().equals("details") && !opening.summary)
                    issues.add(issue(doc, doc.lineAt(opening.opening.from()), "DOC-DETAILS-SUMMARY", "Add a visible summary to this disclosure"));
                if (tag.name().equals("summary") && Jsoup.parseBodyFragment(doc.source().substring(opening.opening.to(), tag.from())).text().isBlank())
                    issues.add(issue(doc, doc.lineAt(opening.opening.from()), "DOC-DETAILS-SUMMARY", "Give this summary a non-empty visible label"));
            }
        }
        for (var opening : stack) issues.add(issue(doc, doc.lineAt(opening.opening.from()), "DOC-DETAILS-BALANCE", "Close <" + opening.opening.name() + "> explicitly"));
    }

    private static DocumentationIssue issue(MarkdownDocument doc, int line, String code, String message) {
        return new DocumentationIssue(doc.file(), line, code, message);
    }
}
