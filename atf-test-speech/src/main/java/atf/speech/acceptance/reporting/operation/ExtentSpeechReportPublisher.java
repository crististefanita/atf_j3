package atf.speech.acceptance.reporting.operation;

import atf.reporting.contract.*;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.model.*;
import atf.speech.Transcript;
import atf.speech.audio.PcmWaveFile;
import atf.speech.media.PreparedAudio;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Operational INFO evidence has no independent quality oracle and never claims a JUnit PASS. */
public final class ExtentSpeechReportPublisher implements atf.speech.operation.SpeechReportPublisher {
    public ExtentSpeechReportPublisher() { }
    @Override public void publish(Path file,Path text,Optional<Path> metadata,PreparedAudio input,Transcript result,String json,java.time.Duration execution) throws IOException {
        var fields=List.of(new ReportField("Run kind","operational transcription / no independent reference"),
                new ReportField("Quality verdict","not evaluated / no WER oracle"),
                new ReportField("Engine",result.engine().engine()+" "+result.engine().version()+" / "+result.engine().model()),
                new ReportField("Original input",input.original().toString()),new ReportField("Original SHA-256",input.originalSha256()),
                new ReportField("Canonical SHA-256",input.canonicalSha256()),new ReportField("Origin",result.engine().origin().name()),
                new ReportField("VAD",result.evidence().orElseThrow().voiceActivity().modelName()));
        var artifacts=new ArrayList<ReportObservation.Artifact>();
        artifacts.add(artifact(text));if(metadata.isPresent())artifacts.add(artifact(metadata.orElseThrow()));
        var raw=result.evidence().orElseThrow().artifactDirectory();
        for (String name : List.of("request.json", "transcript.json", "input.wav",
                "version.stdout.log", "version.stderr.log", "process.stdout.log", "process.stderr.log")) {
            artifacts.add(artifact(raw.resolve(name)));
        }
        artifacts.add(artifact(input.evidence().receipt()));
        try(var session=new ExtentReportSession(file,new ReportingSettings(240,12000));
            var scenario=session.startScenario("Speech transcription",input.original().getFileName().toString(),List.of("operation","local_inference","speech"));
            var phase=scenario.startPhase("TRANSCRIPTION")) {
            phase.executionTiming(new atf.reporting.model.timing.ReportPhaseTiming(execution,1));
            phase.observation(new ReportObservation("Transcription evidence",fields,
                    List.of(new ReportObservation.Body("Transcript / complete",result.text(),ReportObservation.Format.TEXT),
                            new ReportObservation.Body("Run metadata",json,ReportObservation.Format.JSON)),artifacts));
            phase.complete(AtfReportStatus.INFO);scenario.complete(AtfReportStatus.INFO);
        }
    }
    private static ReportObservation.Artifact artifact(Path file) throws IOException {
        return new ReportObservation.Artifact(file.getFileName().toString(),file.toUri(),PcmWaveFile.sha256(file));
    }
}
