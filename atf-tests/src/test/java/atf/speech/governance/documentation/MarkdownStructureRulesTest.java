package atf.speech.governance.documentation;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class MarkdownStructureRulesTest {
    @TempDir Path temporary;

    @Test void validEscapedColumnsAndNestedDisclosuresAreAccepted() throws Exception {
        var fixture = new MarkdownFixture(temporary);
        fixture.write("README.md", "# Owner\n\n<details data-label=\"</details>\">\n<summary>Evidence</summary>\n\n"
                + "| Key | Value |\n|:---|---:|\n| code | `a\\|b` |\n| prose | a \\| b |\n\n"
                + "<details><summary>Nested</summary>\n\nText.\n\n</details>\n</details>\n"
                + "\n<!-- <details>\n| fake table |\n-->\n\n`<details>`\n\n```md\n<details>\n| example |\n```\n");
        assertTrue(fixture.inspect().isEmpty(), fixture.inspect()::toString);
    }

    @ParameterizedTest @ValueSource(strings = {"| A | B |\n\n|---|---|\n| x | y |", "| A | B |\n|---|---|\n\n| tail | detached |",
            "| A | B |\n|---|---|\n| x | y | discarded |", "| A | B |\n|---|---|\n| padded |",
            "| A | B |\n|---|---|---|\n| x | y |", "| A | B |\n|---|---|\n| code | `a|b` |", "| orphan | row |"})
    void detachedRaggedAndSilentlyDiscardedColumnsAreRejected(String table) throws Exception {
        var fixture = new MarkdownFixture(temporary); fixture.write("README.md", "# Owner\n\n" + table + "\n");
        var issues = fixture.inspect(); assertFalse(issues.isEmpty());
        assertTrue(issues.stream().anyMatch(issue -> issue.code().startsWith("DOC-TABLE")), issues::toString);
    }

    @Test void detachedTailHasTheExactSourceLineAndGeneratedOutputIsExcluded() throws Exception {
        var fixture = new MarkdownFixture(temporary);
        fixture.write("README.md", "| A | B |\n|---|---|\n| first | row |\n\n| detached | row |\n");
        fixture.write("atf-speech/target/broken.md", "<details>\n| broken |\n[bad](#missing)\n");
        var issues = fixture.inspect(); assertEquals(1, issues.size(), issues::toString);
        assertEquals(5, issues.getFirst().line()); assertEquals("DOC-TABLE-DETACHED", issues.getFirst().code());
    }

    @ParameterizedTest @ValueSource(strings = {"<details><summary>Open</summary>", "</details>", "<summary>Orphan</summary>",
            "<details>\n\nText\n\n</details>", "<details><summary></summary></details>",
            "<details><summary>One</summary><summary>Two</summary></details>", "<details><summary>Broken</details>"})
    void disclosuresRequireBalancedNestingAndOneVisibleSummary(String source) throws Exception {
        var fixture = new MarkdownFixture(temporary); fixture.write("README.md", source + "\n");
        assertTrue(fixture.inspect().stream().anyMatch(issue -> issue.code().startsWith("DOC-DETAILS")), fixture.inspect()::toString);
    }

    @Test void unclosedFencesAndCommentsCannotHideTheRestOfTheDocument() throws Exception {
        var fixture = new MarkdownFixture(temporary); fixture.write("README.md", "```md\n# Printed\n");
        assertTrue(fixture.inspect().stream().anyMatch(issue -> issue.code().equals("DOC-FENCE")));
        fixture.write("README.md", "<!-- unfinished\n");
        assertTrue(fixture.inspect().stream().anyMatch(issue -> issue.code().equals("DOC-HTML-COMMENT")));
    }

    @Test void gfmTablesWithoutBorderPipesAndLiteralPipesInExamplesAreAccepted() throws Exception {
        var fixture = new MarkdownFixture(temporary);
        fixture.write("README.md", "A | B\n---|---\nx | y\n\nThe pipe | is prose.\n\n    | indented | example |\n");
        assertTrue(fixture.inspect().isEmpty(), fixture.inspect()::toString);
    }
}
