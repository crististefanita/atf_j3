package atf.speech.governance.documentation;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class MarkdownAnchorRulesTest {
    @TempDir Path temporary;

    @Test void renderedUnicodeHeadingsDuplicatesSetextAndReferenceLinksResolve() throws Exception {
        var fixture = new MarkdownFixture(temporary);
        fixture.write("other file.md", "# **Validări** și `API`\n# Validări și API\n# Validări și API-1\n\nSetext API\n==========\n\n"
                + "<a id='compat+v1' name='compat+v1'></a>\n<span id='alpha&amp;beta'></span>\n");
        fixture.write("README.md", "# Guide\n\n[unicode](other%20file.md#valid%C4%83ri-%C8%99i-api)\n"
                + "[duplicate](other%20file.md#validări-și-api-1)\n[collision](other%20file.md#validări-și-api-1-1)\n"
                + "[setext](other%20file.md#setext-api)\n[explicit](<other%20file.md#compat+v1>)\n"
                + "[entity](other%20file.md#alpha&beta)\n[reference][owner]\n\n[owner]: <other%20file.md#setext-api> \"Reference title\"\n");
        assertTrue(fixture.inspect().isEmpty(), fixture.inspect()::toString);
    }

    @ParameterizedTest @ValueSource(strings = {"owner.md#missing", "owner.md#Owner", "absent.md#owner", "owner.md#%xx",
            "owner.md#%C3%28", "owner.md#%ＦＦ", "../outside.md#owner", "file:///C:/outside.md", "C:/outside.md", "OWNER.md#owner"})
    void invalidTargetsFailAtTheirOriginalLinkLine(String destination) throws Exception {
        var fixture = new MarkdownFixture(temporary); fixture.write("owner.md", "# Owner\n");
        Path source = fixture.write("README.md", "# Guide\n\n[contract](" + destination + ")\n");
        var issues = fixture.inspect();
        assertFalse(issues.isEmpty(), destination);
        assertTrue(issues.stream().anyMatch(issue -> issue.file().equals(source) && issue.line() == 3), issues::toString);
    }

    @Test void aRemovedHeadingIsNotRescuedByItsFencedPrintedExample() throws Exception {
        var fixture = new MarkdownFixture(temporary);
        fixture.write("owner.md", "# Stable\n"); fixture.write("README.md", "[owner](owner.md#stable)\n");
        assertTrue(fixture.inspect().isEmpty());
        fixture.write("owner.md", "````md\n# Stable\n```\n# Still fake\n````\n\n~~~md\n# Stable\n~~~\n\n    # Stable\n\n# Renamed\n");
        var issues = fixture.inspect();
        assertEquals(1, issues.size(), issues::toString);
        assertEquals("DOC-ANCHOR", issues.getFirst().code());
    }

    @ParameterizedTest @ValueSource(strings = {"<!-- <a id='fake'></a> -->", "<span title=\"id='fake'\"></span>",
            "`<a id='fake'></a>`", "<script>var code = \"<a id='fake'></a>\";</script>"})
    void commentsAttributesAndCodeCannotInventExplicitAnchors(String fake) throws Exception {
        var fixture = new MarkdownFixture(temporary);
        fixture.write("README.md", fake + "\n\n[owner](#fake)\n");
        assertTrue(fixture.inspect().stream().anyMatch(issue -> issue.code().equals("DOC-ANCHOR")));
    }

    @Test void duplicateExplicitAnchorsAreAmbiguousButHeadingSuffixesAreValid() throws Exception {
        var fixture = new MarkdownFixture(temporary); fixture.write("README.md", "<a id='same'></a>\n<a id='same'></a>\n");
        assertTrue(fixture.inspect().stream().anyMatch(issue -> issue.code().equals("DOC-ANCHOR-DUPLICATE")));
    }

    @Test void imagesParenthesesExternalUrlsAndCodeExamplesKeepTheirOwnMeaning() throws Exception {
        var fixture = new MarkdownFixture(temporary); fixture.write("owner (new).md", "# Owner\n"); fixture.write("diagram.svg", "<svg/>");
        fixture.write("README.md", "[owner](<owner (new).md#owner> \"Title\")\n![diagram](diagram.svg)\n"
                + "[external](https://example.invalid/#missing)\n[mail](mailto:owner@example.invalid)\n"
                + "`[printed](absent.md#absent)`\n\n```md\n[example](absent.md)\n```\n");
        assertTrue(fixture.inspect().isEmpty(), fixture.inspect()::toString);
        fixture.write("README.md", "![missing](absent.svg)\n");
        assertEquals("DOC-LINK", fixture.inspect().getFirst().code());
    }

    @Test void upperCaseMarkdownAndCrLfBomSourcesAreGoverned() throws Exception {
        var fixture = new MarkdownFixture(temporary); Path source = fixture.write("README.MD", "\uFEFF# Owner\r\n\r\n[missing](#absent)\r\n");
        var issue = fixture.inspect().getFirst(); assertEquals(source, issue.file()); assertEquals(3, issue.line());
    }

    @Test void invalidUtf8AndOversizedDocumentsFailInsteadOfBeingTruncated() throws Exception {
        var fixture = new MarkdownFixture(temporary); Path source = fixture.write("README.md", "");
        Files.write(source, new byte[]{(byte) 0xC3, 0x28}); assertEquals("DOC-READ", fixture.inspect().getFirst().code());
        Files.writeString(source, "x".repeat(1_048_577)); assertEquals("DOC-READ", fixture.inspect().getFirst().code());
    }
}
