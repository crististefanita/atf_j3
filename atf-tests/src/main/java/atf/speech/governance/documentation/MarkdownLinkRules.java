package atf.speech.governance.documentation;

import org.commonmark.node.Image;
import org.commonmark.node.Link;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Resolves rendered inline/reference/image links without fetching external URLs or consulting sibling checkouts. */
final class MarkdownLinkRules {
    private MarkdownLinkRules() { }

    static void validate(Path workspace, MarkdownDocument doc, Map<Path, Set<String>> anchors, List<DocumentationIssue> issues) {
        for (var node : doc.nodes()) {
            String target = node instanceof Link link ? link.getDestination() : node instanceof Image image ? image.getDestination() : null;
            if (target == null || target.contains("${") || target.matches("(?i)^(https?|mailto|tel|ftp|data):.*")) continue;
            String code = "DOC-LINK";
            try {
                if (target.matches("(?i)^(file:|[a-z]:[/\\\\]).*") || target.startsWith("\\\\"))
                    throw new IllegalArgumentException("Use a workspace-relative target, not an absolute local URI");
                int separator = target.indexOf('#');
                String file = decode(separator < 0 ? target : target.substring(0, separator));
                String fragment = separator < 0 ? "" : decode(target.substring(separator + 1));
                Path resolved = file.isEmpty() ? doc.file() : doc.file().getParent().resolve(file).normalize();
                if (!resolved.startsWith(workspace) || Files.exists(resolved) && !resolved.toRealPath().startsWith(workspace.toRealPath()))
                    throw new IllegalArgumentException("Keep local documentation inside the declared J3 workspace");
                if (!Files.exists(resolved)) throw new IllegalArgumentException("Restore the target file or correct its relative path");
                if (!workspace.relativize(resolved).toString().equals(workspace.toRealPath().relativize(resolved.toRealPath()).toString()))
                    throw new IllegalArgumentException("Match the target path's exact case for portable repository links");
                if (!fragment.isEmpty() && resolved.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".md")) {
                    code = "DOC-ANCHOR";
                    if (!anchors.getOrDefault(resolved, Set.of()).contains(fragment))
                        throw new IllegalArgumentException("Restore the heading/explicit anchor or correct the case-sensitive fragment");
                }
            } catch (java.io.IOException | IllegalArgumentException failure) {
                issues.add(new DocumentationIssue(doc.file(), doc.line(node), code, failure.getMessage() + ": " + target));
            }
        }
    }

    private static String decode(String value) throws java.nio.charset.CharacterCodingException {
        var result = new StringBuilder();
        for (int index = 0; index < value.length();) {
            if (value.charAt(index) != '%') { result.append(value.charAt(index++)); continue; }
            var bytes = new ByteArrayOutputStream();
            while (index < value.length() && value.charAt(index) == '%') {
                if (index + 2 >= value.length()) throw new IllegalArgumentException("Incomplete percent escape");
                int high = "0123456789abcdef".indexOf(Character.toLowerCase(value.charAt(index + 1)));
                int low = "0123456789abcdef".indexOf(Character.toLowerCase(value.charAt(index + 2)));
                if (high < 0 || low < 0) throw new IllegalArgumentException("Invalid percent escape");
                bytes.write(high * 16 + low); index += 3;
            }
            result.append(StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes.toByteArray())));
        }
        return result.toString();
    }
}
