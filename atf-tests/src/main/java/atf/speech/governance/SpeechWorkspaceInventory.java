package atf.speech.governance;

import atf.core.files.AtfFileTree;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

/** J3 layout policy over Core's file discovery; parent names never exclude source. */
public final class SpeechWorkspaceInventory {
    private static final List<String> OUTPUTS = List.of("target", "artifacts", "reports");
    private static final Pattern FORBIDDEN_BINARY = Pattern.compile(".*\\.(bin|exe|dll|pyc)", Pattern.CASE_INSENSITIVE);
    private final Path workspace;
    private final List<Path> generatedRoots;

    public SpeechWorkspaceInventory(Path workspace) throws IOException {
        this.workspace = Objects.requireNonNull(workspace, "workspace").toAbsolutePath().normalize();
        var roots = new ArrayList<Path>();
        for (String name : List.of(".git", ".idea", ".vscode", "target", "artifacts", "reports")) roots.add(Path.of(name));
        for (String module : declaredModules()) for (String output : OUTPUTS) roots.add(Path.of(module, output));
        generatedRoots = List.copyOf(roots);
    }

    public List<Path> forbiddenBinaries() throws IOException {
        return sourceFiles().stream().filter(file -> FORBIDDEN_BINARY.matcher(file.getFileName().toString()).matches()).toList();
    }

    public List<Path> markdownFiles() throws IOException {
        return sourceFiles().stream().filter(file -> file.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".md")).toList();
    }

    private List<Path> sourceFiles() throws IOException {
        return AtfFileTree.regularFiles(workspace, List.of(Path.of("")), file -> {
            Path relative = workspace.relativize(file.toAbsolutePath().normalize());
            return generatedRoots.stream().noneMatch(relative::startsWith);
        });
    }

    private List<String> declaredModules() throws IOException {
        var factory = DocumentBuilderFactory.newInstance();
        try {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            var builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new org.xml.sax.helpers.DefaultHandler() {
                @Override public void fatalError(org.xml.sax.SAXParseException failure) throws org.xml.sax.SAXException { throw failure; }
            });
            var document = builder.parse(workspace.resolve("pom.xml").toFile());
            var nodes = document.getElementsByTagName("module");
            var modules = new ArrayList<String>();
            for (int index = 0; index < nodes.getLength(); index++) {
                String name = nodes.item(index).getTextContent().strip();
                if (!name.matches("[a-z0-9][a-z0-9-]*")) throw new IOException("J3 module must be a direct relative directory: " + name);
                modules.add(name);
            }
            if (modules.isEmpty()) throw new IOException("J3 source inventory requires declared modules");
            return List.copyOf(modules);
        } catch (javax.xml.parsers.ParserConfigurationException | org.xml.sax.SAXException failure) {
            throw new IOException("Cannot read declared J3 module outputs", failure);
        }
    }
}
