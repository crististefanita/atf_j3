package atf.speech.governance.documentation;

import org.commonmark.node.HtmlBlock;
import org.commonmark.node.HtmlInline;
import org.jsoup.Jsoup;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** HTML tags that CommonMark actually renders; quoted attributes/comments cannot invent anchors or closures. */
final class MarkdownHtml {
    record Tag(String name, boolean closing, String raw, int from, int to) {
        List<String> anchors() {
            if (closing) return List.of();
            var anchors = new ArrayList<String>();
            for (var element : Jsoup.parseBodyFragment(raw).getAllElements()) {
                if (element.hasAttr("id")) anchors.add(element.id());
                if (element.normalName().equals("a") && element.hasAttr("name")) anchors.add(element.attr("name"));
            }
            return anchors.stream().distinct().toList();
        }
    }
    record Range(int from, int to) { }
    record Scan(List<Tag> tags, List<Range> opaque, List<DocumentationIssue> issues) { }
    private static final Set<String> RAW = Set.of("script", "style", "textarea", "pre");
    private MarkdownHtml() { }

    static Scan scan(MarkdownDocument document) {
        var tags = new ArrayList<Tag>(); var opaque = new ArrayList<Range>(); var issues = new ArrayList<DocumentationIssue>();
        for (var node : document.nodes()) {
            String literal = node instanceof HtmlBlock html ? html.getLiteral() : node instanceof HtmlInline inline ? inline.getLiteral() : null;
            if (literal == null) continue;
            for (int cursor = 0; cursor < literal.length();) {
                int start = literal.indexOf('<', cursor); if (start < 0) break;
                if (literal.startsWith("<!--", start)) {
                    int end = literal.indexOf("-->", start + 4);
                    if (end < 0) issues.add(issue(document, node, "DOC-HTML-COMMENT", "Close the HTML comment; hidden text is not an anchor or table"));
                    int stop = end < 0 ? literal.length() : end + 3;
                    opaque.add(new Range(document.offset(node, literal, start), document.offset(node, literal, stop)));
                    cursor = stop; continue;
                }
                int end = tagEnd(literal, start);
                if (end < 0) break;
                String raw = literal.substring(start, end + 1);
                var matcher = Pattern.compile("^</?([A-Za-z][A-Za-z0-9:-]*)\\b").matcher(raw);
                if (!matcher.find()) { cursor = end + 1; continue; }
                String name = matcher.group(1).toLowerCase(Locale.ROOT);
                boolean closing = raw.startsWith("</");
                tags.add(new Tag(name, closing, raw, document.offset(node, literal, start), document.offset(node, literal, end + 1)));
                if (!closing && RAW.contains(name)) {
                    var close = Pattern.compile("(?i)</" + name + "\\s*>").matcher(literal);
                    if (close.find(end + 1)) {
                        opaque.add(new Range(document.offset(node, literal, end + 1), document.offset(node, literal, close.start())));
                        cursor = close.start(); continue;
                    }
                    opaque.add(new Range(document.offset(node, literal, end + 1), document.offset(node, literal, literal.length())));
                    cursor = literal.length(); continue;
                }
                cursor = end + 1;
            }
        }
        tags.sort(Comparator.comparingInt(Tag::from));
        return new Scan(List.copyOf(tags), List.copyOf(opaque), List.copyOf(issues));
    }

    private static int tagEnd(String text, int start) {
        char quote = 0;
        for (int index = start + 1; index < text.length(); index++) {
            char value = text.charAt(index);
            if (quote != 0) { if (value == quote) quote = 0; }
            else if (value == '\'' || value == '"') quote = value;
            else if (value == '>') return index;
        }
        return -1;
    }

    private static DocumentationIssue issue(MarkdownDocument doc, org.commonmark.node.Node node, String code, String message) {
        return new DocumentationIssue(doc.file(), doc.line(node), code, message);
    }
}
