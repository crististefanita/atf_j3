package atf.speech.tests.component.capture;

import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.capture.live.*;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;

@SpeechComponentTest(source = "TEST_FIXTURE / device evidence projection only; no capture or ASR")
public class LiveCaptureContractComponentTest {
    @ParameterizedTest @EnumSource(CaptureSettings.Source.class)
    void bothSourcesPublishTypedDeliveryFactsWithoutAQualityPass(CaptureSettings.Source source, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        Path reports = Path.of(System.getProperty("atf.speech.report.directory", "target/speech-reports")).toAbsolutePath(); Files.createDirectories(reports);
        Path temporary = Files.createTempDirectory(reports, "capture-fixture-");
        var request = CaptureSettings.defaults(source, temporary);
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(new byte[322]));
        var device = new CaptureEvidence.Device(new CaptureEndpoint("fixture-" + source, "Fixture / no physical device", source),
                "fixture mix", "PCM_S16LE / 16000 Hz / mono", "fixture / no conversion", 160, "fixture clock", "fixture scheduling");
        var statistics = new CaptureEvidence.Statistics(2, 161, 161, true, 0, 160, 100, 200, 161, 0, 0, 0, 0);
        var evidence = new CaptureEvidence(temporary, request, device, statistics, 161, hash, 1, 2, 1, 1);
        Files.writeString(temporary.resolve("capture-request.json"), atf.speech.json.SpeechJsonWriter.write(request));
        observation.recordCaptureContract(evidence);
        var report = observation.reportEvidence("component", "TEST_FIXTURE");
        checks.equals("Declared device source remains distinct", source.name(), observation.fields().get("Device source"));
        checks.equals("No inferred quality verdict", 0, observation.comparisons().size());
        checks.isTrue("No acoustic inference claim", observation.fields().get("Quality assessment").contains("no acoustic inference"));
        checks.isTrue("Complete capture body retained", report.bodies().stream().anyMatch(body -> body.text().contains(hash)));
        checks.isTrue("Source request is auditable", report.artifacts().stream().anyMatch(artifact -> artifact.label().equals("capture-request.json")));
    }
}
