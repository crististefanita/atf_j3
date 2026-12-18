import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.links.MarkdownLinkSyntax;
import atf.governance.markdown.MarkdownCodeSpans;
import atf.governance.markdown.MarkdownReferences;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** J3's English/Romanian policy on top of J0's Markdown, Mermaid and local-link rules. */
class CheckDocumentationEdition {
    private static final Pattern LINK_DESTINATION =
            Pattern.compile("\\]\\((?:[^()\\n]|\\([^()\\n]*\\))*\\)");
    private static final Pattern WRAPPED_LINK_LABEL = Pattern.compile(
            "\\[[^\\[\\]\\n]+(?:\\n(?!\\h*\\n)[^\\[\\]\\n]+)+\\]\\(");
    private static final Pattern UNQUOTED_NODE = Pattern.compile(
            "(?<![\\w\\]])[A-Za-z_]\\w*\\s*(?:\\[([^\\[\\]\\\"]+)]|\\{([^{}\\\"]+)})");
    private static final Pattern DIAGRAM_TEXT = Pattern.compile(
            "(?:^\\s*state\\s+\\\"([^\\\"]+)\\\"\\s+as\\b|^\\s*(?:accTitle|accDescr)\\s*:\\s*(.+))");
    private static final Pattern MARKUP = Pattern.compile("<[^>]+>|https?://\\S+|&(?:#\\w+|\\w+);");
    private static final Pattern ROMANIAN_ACCENTS = Pattern.compile("[ăâîșşțţ]", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern ROMANIAN_WORDS = words(
            "acest|această|acesta|aceste|aceasta|acolo|acum|aici|același|astfel|atunci|"
            + "adaugă|afișează|alege|apoi|arată|arhivă|când|cazuri|cerințe|coadă|"
            + "dacă|daca|dintre|dovadă|dovezi|eșec|execuție|fără|fara|fișier|fișierul|"
            + "folosește|fost|guvernanță|inainte|încă|înainte|începe|închide|"
            + "mai jos|modificări|niciun|pentru|păstrează|poate|prag|rămâne|referință|"
            + "rezultatul|rulează|rulare|selectează|sunt|sursă|trebuie|următor|verifică|verificari|"
            + "testare|testare automata|testelor|traseu|trimite|toate|tu|utilizare");
    private static final Pattern ENGLISH_WORDS = words(
            "allow|and|append|before|because|between|both|by the|contains|each|"
            + "fails|file is|first|from|has|have|keeps|missing|must|only|paths|"
            + "preserve|rejects|remains|replace|reports|requires|restore|reuses|returns|"
            + "should|stores|than|that|the|their|them|these|they|this|through|"
            + "under|uses|using|verify|was|were|what|when|where|which|while|with|without|would|your");
    private static final Pattern ENGLISH_PHRASES = words(
            "how to|in short|open the|run the|save the|see also|test results|user guide|verify the|"
            + "without recording|for the|of the|on the|to the|build and test");
    private static final Pattern ROMANIAN_SUFFIX =
            Pattern.compile("(?iu)\\b[\\p{L}]+-(?:ului|urilor|urile|elor)\\b");
    private static final Path WORKSPACE_CONTROLS = Path.of("docs", "governance", "ATF_Workspace_Test_Controls.md");
    private static final Pattern CONTROL_ID = Pattern.compile("^  - id: ([A-Z][A-Z0-9-]+)\\s*$");
    private static final Pattern YAML_DESCRIPTION = Pattern.compile("^\\s+reason:\\s+(.+)$");
    private static final Pattern RAG_QUERY = Pattern.compile(
            "--query\\s+(?:'microfon browser captură PCM'|'neutrino astrophysics quasar')");
    private static final Path RAG_GUIDE = Path.of("docs", "assessment", "ATF_Speech_Rag_Review.md");

    public static void main(String[] args) throws Exception {
        if (args.length != 2 || !Set.of("main", "main_RO").contains(args[1])) {
            throw new IllegalArgumentException("Usage: java -cp <J0 kit> CheckDocumentationEdition.java <checkout> <main|main_RO>");
        }
        Path root = Path.of(args[0]).toRealPath();
        boolean english = args[1].equals("main");
        List<Path> docs = trackedMarkdown(root);
        List<Violation> findings = new ArrayList<>();
        for (Path file : docs) {
            if (!Files.isRegularFile(file) || !file.toRealPath().startsWith(root)) {
                throw new IOException("Markdown source is missing or outside the checkout: " + root.relativize(file));
            }
            String content = Files.readString(file, StandardCharsets.UTF_8);
            inspectLanguage(root, file, content, english, findings);
            inspectLinks(root, file, content, findings);
        }

        for (Violation finding : findings) {
            System.err.printf("%s:%d [%s] %s%n  %s%n", finding.file(), finding.line(), finding.code(),
                    finding.finding(), finding.fix());
        }
        System.out.printf("%s (%s): %d tracked Markdown files, %d findings%n", args[1],
                english ? "EN" : "RO", docs.size(), findings.size());
        if (!findings.isEmpty()) System.exit(1);
    }

    private static List<Path> trackedMarkdown(Path root) throws IOException, InterruptedException {
        Process git = new ProcessBuilder("git", "-C", root.toString(), "ls-files", "-z", "--",
                ":(icase,glob)**/*.md").redirectError(ProcessBuilder.Redirect.INHERIT).start();
        String paths = new String(git.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (git.waitFor() != 0 || paths.isBlank()) throw new IOException("Cannot list tracked Markdown in " + root);
        return Pattern.compile("\u0000").splitAsStream(paths).distinct().map(root::resolve).toList();
    }

    private static void inspectLinks(Path root, Path file, String source, List<Violation> findings) {
        var lines = source.lines().toList();
        DocumentationLocalLinks.validate(file, root, lines, DocumentationLocalLinks.Profile.references(), findings);
        // J0's link parser works on physical lines. Fold only wrapped link labels, keeping diagnostic positions.
        var visible = MarkdownCodeSpans.withoutInlineCode(MarkdownSource.parse(source).visibleLines());
        var text = String.join("\n", visible);
        var wrapped = WRAPPED_LINK_LABEL.matcher(text);
        while (wrapped.find()) {
            int line = (int) text.substring(0, wrapped.start()).chars().filter(character -> character == '\n').count() + 1;
            int destinationEnd = text.indexOf('\n', wrapped.end());
            String candidate = "[label](" + text.substring(wrapped.end(),
                    destinationEnd < 0 ? text.length() : destinationEnd);
            var targets = MarkdownLinkSyntax.extract(List.of(candidate), MarkdownLinkSyntax.Mode.REFERENCES, true, true);
            for (var target : targets.targets())
                DocumentationLocalLinks.validateTarget(file, root, line, target.destination(),
                        DocumentationLocalLinks.Profile.references(), findings);
        }
    }

    private static void inspectLanguage(Path root, Path file, String source, boolean english,
                                        List<Violation> findings) {
        var markdown = MarkdownSource.parse(source);
        var lines = MarkdownCodeSpans.withoutInlineCode(markdown.visibleLines());
        var referenceIds = lines.stream().map(MarkdownLinkSyntax.DEFINITION::matcher)
                .filter(matcher -> matcher.matches()).map(matcher -> MarkdownReferences.referenceId(matcher.group(1)))
                .collect(Collectors.toSet());
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (MarkdownLinkSyntax.DEFINITION.matcher(line).matches()) continue;
            String rendered = MarkdownLinkSyntax.projectLabels(line, referenceIds);
            rendered = LINK_DESTINATION.matcher(rendered).replaceAll(" ");
            if (rendered.stripLeading().startsWith("|")) {
                for (String cell : MarkdownSource.tableCells(rendered)) {
                    inspectText(root, file, index + 1, cell, english, findings);
                }
            } else {
                inspectText(root, file, index + 1, rendered, english, findings);
            }
        }

        for (var block : markdown.blocks()) {
            if (block.language().equals("mermaid")) {
                // Node and edge labels are documentation. Directive names and diagram IDs are syntax.
                for (var statement : MermaidGraph.statements(block.body())) {
                    var text = statement.text();
                    var line = block.start() + statement.line();
                    for (var node : MermaidGraph.quotedNodeLabels(text)) {
                        inspectText(root, file, line, node.label(), english, findings);
                    }
                    for (var edge : MermaidGraph.parse(text).edges()) {
                        inspectText(root, file, line, edge.label(), english, findings);
                    }
                    var unquoted = UNQUOTED_NODE.matcher(text);
                    while (unquoted.find()) {
                        inspectText(root, file, line, firstLabel(unquoted), english, findings);
                    }
                    var directive = DIAGRAM_TEXT.matcher(text);
                    if (directive.find()) inspectText(root, file, line, firstLabel(directive), english, findings);
                }
            } else if (block.language().equals("yaml") || block.language().equals("yml")) {
                var body = block.body().split("\\n");
                var pairedIds = root.relativize(file).equals(WORKSPACE_CONTROLS)
                        ? block.body().lines().map(CONTROL_ID::matcher).filter(match -> match.matches())
                                .map(match -> match.group(1)).collect(Collectors.toSet())
                        : Set.<String>of();
                String ownSuffix = english ? "-EN" : "-RO";
                String otherSuffix = english ? "-RO" : "-EN";
                boolean otherEdition = false;
                for (int index = 0; index < body.length; index++) {
                    var control = CONTROL_ID.matcher(body[index]);
                    if (control.matches()) {
                        String id = control.group(1);
                        // A paired receipt binds its original reason to the control fingerprint.
                        otherEdition = id.endsWith(otherSuffix)
                                && pairedIds.contains(id.substring(0, id.length() - otherSuffix.length()) + ownSuffix);
                    }
                    var description = YAML_DESCRIPTION.matcher(body[index]);
                    if (description.matches() && !otherEdition) {
                        inspectText(root, file, block.start() + index + 1, description.group(1), english, findings);
                    }
                }
            }
        }
    }

    private static String firstLabel(java.util.regex.Matcher match) {
        return match.group(1) != null ? match.group(1) : match.group(2);
    }

    private static void inspectText(Path root, Path file, int line, String source, boolean english,
                                    List<Violation> findings) {
        if (root.relativize(file).equals(RAG_GUIDE)) source = RAG_QUERY.matcher(source).replaceAll(" ");
        String prose = MARKUP.matcher(source).replaceAll(" ").strip();
        long targetMarkers = english ? ENGLISH_WORDS.matcher(prose).results().count()
                : ROMANIAN_WORDS.matcher(prose).results().count();
        boolean romanianAccents = ROMANIAN_ACCENTS.matcher(prose).find();
        boolean wrong = english
                ? romanianAccents || ROMANIAN_SUFFIX.matcher(prose).find() || targetMarkers == 0
                    && ROMANIAN_WORDS.matcher(prose).results().count() >= 2
                : !romanianAccents && targetMarkers == 0 && (ENGLISH_WORDS.matcher(prose).results().count() >= 2
                    || ENGLISH_PHRASES.matcher(prose).find());
        if (wrong) {
            String target = english ? "English on main" : "Romanian on main_RO";
            String preview = prose.length() <= 150 ? prose : prose.substring(0, 147) + "…";
            findings.add(new Violation("DOC-LANGUAGE", root.relativize(file), line,
                    "Expected " + target + ": " + preview, "Translate visible prose in this edition",
                    "Translate the passage and keep technical literals intact"));
        }
    }

    private static Pattern words(String alternatives) {
        return Pattern.compile("(?iu)\\b(?:" + alternatives + ")\\b");
    }
}
