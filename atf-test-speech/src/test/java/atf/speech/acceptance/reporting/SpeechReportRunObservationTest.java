package atf.speech.acceptance.reporting;

import atf.testkit.AtfUnitTest;
import atf.reporting.contract.AtfReportStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SpeechReportRunObservationTest {
    @TempDir Path temporary;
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
