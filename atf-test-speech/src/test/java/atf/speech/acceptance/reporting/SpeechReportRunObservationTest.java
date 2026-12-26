package atf.speech.acceptance.reporting;

import atf.testkit.AtfUnitTest;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SpeechReportRunObservationTest {
    @TempDir Path temporary;
    @Test void assertionStepNamesFollowTheCategoryAndRetainTheSameVerdict() throws Exception {
        Path evidenceRoot = Path.of(System.getProperty("atf.speech.audit.probe.directory", temporary.toString()));
        for (var renderer : SpeechReportRun.Renderer.values()) {
            for (String category : List.of("component", "e2e")) {
                Path directory = Files.createTempDirectory(Files.createDirectories(evidenceRoot),
                        "assertion-category-" + category + "-");
                Path file;
                try (var report = new SpeechReportRun(directory, renderer)) {
                    file = report.reportPath();
                    var comparison = new AtfAssertion("Controlled source comparison", "original", "different", false);
                    report.publish("CategoryFixture", "atf.speech.fixture", "Category " + category,
                            List.of(new PhaseEvidence("TEST BODY", List.of(comparison), AtfReportStatus.FAIL, "", null)),
                            AtfReportStatus.FAIL, category, "CONTRACT / report category fixture", new SpeechObservation());
                }
                String expected = category.equals("e2e") ? "E2E assertions" : "Component assertions";
                String other = category.equals("e2e") ? "Component assertions" : "E2E assertions";
                var document = Jsoup.parse(Files.readString(file));
                assertTrue(document.text().contains(expected));
                assertFalse(document.text().contains(other));
                var row = document.select("table.helm-validation-table tr, table.assertions tr").stream()
                        .filter(candidate -> candidate.childrenSize() == 4 &&
                                candidate.child(0).text().equals("Controlled source comparison"))
                        .findFirst().orElseThrow();
                assertEquals("original", row.child(1).text());
                assertEquals("different", row.child(2).text());
                assertTrue(row.child(3).text().contains("❌") || row.child(3).text().equalsIgnoreCase("Fail"));
            }
        }
    }

    @Test void setupOnlyAbortStillPublishesHonestMetadataInBothRenderers() throws Exception {
        for(var renderer:SpeechReportRun.Renderer.values()) {
            Path file;
            try(var report=new SpeechReportRun(temporary,renderer)) {
                file=report.reportPath();
                report.publish("SetupOnly","atf.speech.fixture","setup aborted",
                        List.of(new PhaseEvidence("SETUP",List.of(),AtfReportStatus.SKIP,"Prerequisite deliberately unavailable",null)),
                        AtfReportStatus.SKIP,"component","CONTRACT / setup-only; no ASR",new SpeechObservation());
            }
            String html=Files.readString(file);
            assertTrue(html.contains("Speech execution evidence"));
            assertTrue(html.contains("not recorded by this invocation"));
            assertTrue(html.contains("setup-only; no ASR"));
            assertTrue(html.contains("Prerequisite deliberately unavailable"));
        }
    }
}
