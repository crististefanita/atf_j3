package atf.speech.governance.documentation;

import org.commonmark.node.Node;
import org.commonmark.node.SourceSpan;
import org.commonmark.parser.Parser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** One bounded UTF-8 source and its actual CommonMark tree, with physical source positions. */
record MarkdownDocument(Path file, String source, Node tree, List<Node> nodes) {
    static final int MAXIMUM_BYTES = 1_048_576;

    static MarkdownDocument read(Path file, Parser parser) throws IOException {
        byte[] bytes;
        try (var input = Files.newInputStream(file)) { bytes = input.readNBytes(MAXIMUM_BYTES + 1); }
        if (bytes.length > MAXIMUM_BYTES) throw new IOException("Markdown exceeds the declared 1 MiB source budget; no truncated document is accepted");
        String source = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        if (source.startsWith("\uFEFF")) source = source.substring(1);
        source = source.replace("\r\n", "\n").replace('\r', '\n');
        Node tree = parser.parse(source);
        return new MarkdownDocument(file.toAbsolutePath().normalize(), source, tree, descendants(tree));
    }

    static List<Node> descendants(Node root) {
        var result = new ArrayList<Node>();
        var pending = new ArrayDeque<Node>(); pending.push(root);
        while (!pending.isEmpty()) {
            Node node = pending.pop(); result.add(node);
            for (Node child = node.getLastChild(); child != null; child = child.getPrevious()) pending.push(child);
        }
        return List.copyOf(result);
    }

    int line(Node node) { return node.getSourceSpans().isEmpty() ? 1 : node.getSourceSpans().getFirst().getLineIndex() + 1; }
    String slice(SourceSpan span) { return source.substring(span.getInputIndex(), span.getInputIndex() + span.getLength()); }

    int offset(Node html, String literal, int localOffset) {
        int line = 0, column = 0;
        for (int index = 0; index < localOffset; index++) {
            if (literal.charAt(index) == '\n') { line++; column = 0; } else column++;
        }
        List<SourceSpan> spans = html.getSourceSpans();
        if (spans.isEmpty()) throw new IllegalStateException("HTML source positions are required");
        return line < spans.size() ? spans.get(line).getInputIndex() + column : spans.getLast().getInputIndex() + spans.getLast().getLength();
    }

    int lineAt(int offset) {
        int line = 1;
        for (int index = 0; index < offset; index++) if (source.charAt(index) == '\n') line++;
        return line;
    }

    static void mask(StringBuilder text, int from, int to) {
        for (int index = from; index < to; index++) if (text.charAt(index) != '\n') text.setCharAt(index, ' ');
    }
}
