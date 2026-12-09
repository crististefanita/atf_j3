package atf.speech.governance;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

/** J0 DocumentedBuildContracts pattern: compare a narrow documented claim with direct Maven declarations. */
@AtfUnitTest
class SpeechBuildFactsTest {
    private static final Pattern CATALOG = Pattern.compile("(?m)^(?:Source modules|Module sursă): ([0-9]+)\\.$");
    private static final Pattern KIT = Pattern.compile("(?m)^(?:Test Speech Kit scope|Domeniul dependenței Test Kit în modulul de acceptanță Speech): `(compile|test|runtime|provided)`\\.$");

    @Test void currentArchitectureFactsMatchTheDeclaredReactor() throws Exception {
        Path root = root();
        assertEquals(List.of(), inspect(root, document(root)));
    }

    @Test void documentationOnlyMutationCannotMasqueradeAsTheCurrentReactor() throws Exception {
        Path root = root();
        byte[] pom = Files.readAllBytes(root.resolve("pom.xml"));
        String original = document(root);
        var observed = CATALOG.matcher(original);
        assertTrue(observed.find());
        String changed = original.substring(0, observed.start(1))
                + (Integer.parseInt(observed.group(1)) + 1) + original.substring(observed.end(1));
        assertEquals(1, inspect(root, changed).size());
        assertArrayEquals(pom, Files.readAllBytes(root.resolve("pom.xml")));
    }

    @Test void missingDuplicateAndWrongScopeClaimsAreRejected() throws Exception {
        Path root = root();
        String original = document(root);
        var declaration = KIT.matcher(original);
        assertTrue(declaration.find());
        assertEquals(1, inspect(root, original.replace(declaration.group(), "")).size());
        assertEquals(1, inspect(root, original + "\n" + declaration.group() + "\n").size());
        String wrong = declaration.group(1).equals("test") ? "compile" : "test";
        String changed = original.substring(0, declaration.start(1)) + wrong + original.substring(declaration.end(1));
        assertEquals(1, inspect(root, changed).size());
    }

    private static List<String> inspect(Path root, String document) throws Exception {
        var errors = new ArrayList<String>();
        var project = pom(root.resolve("pom.xml"));
        var modules = children(child(project, "modules"), "module");
        var testSpeech = pom(root.resolve("atf-test-speech/pom.xml"));
        var kit = children(child(testSpeech, "dependencies"), "dependency").stream()
                .filter(dependency -> "atf-test-kit".equals(value(child(dependency, "artifactId")))).toList();
        if (kit.size() != 1) throw new IllegalStateException("Expected one direct Test Kit dependency");
        var scope = child(kit.getFirst(), "scope");
        verify(CATALOG, document, Integer.toString(modules.size()), "root pom.xml direct modules", errors);
        verify(KIT, document, scope == null ? "compile" : value(scope), "atf-test-speech/pom.xml Test Kit scope", errors);
        return List.copyOf(errors);
    }

    private static void verify(Pattern pattern, String document, String expected, String owner, List<String> errors) {
        var claim = pattern.matcher(document);
        if (!claim.find()) { errors.add("DOC-FACT missing claim for " + owner); return; }
        String observed = claim.group(1);
        if (claim.find()) errors.add("DOC-FACT duplicate claim for " + owner);
        else if (!observed.equals(expected)) errors.add("DOC-FACT " + owner + " / declared=" + observed + " / observed=" + expected);
    }

    private static Element pom(Path path) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory.newDocumentBuilder().parse(path.toFile()).getDocumentElement();
    }
    private static Element child(Element parent, String name) {
        var matches = children(parent, name);
        return matches.isEmpty() ? null : matches.getFirst();
    }
    private static List<Element> children(Element parent, String name) {
        var result = new ArrayList<Element>();
        if (parent != null) for (var node = parent.getFirstChild(); node != null; node = node.getNextSibling())
            if (node instanceof Element element && name.equals(element.getTagName())) result.add(element);
        return result;
    }
    private static String value(Element element) { return element == null ? "" : element.getTextContent().strip(); }
    private static String document(Path root) throws Exception { return Files.readString(root.resolve("docs/architecture/ATF_Speech_Architecture.md")); }
    private static Path root() {
        Path directory = Path.of("").toAbsolutePath();
        while (directory != null && !Files.isRegularFile(directory.resolve("atf-speech/pom.xml"))) directory = directory.getParent();
        return Objects.requireNonNull(directory, "J3 checkout");
    }
}
