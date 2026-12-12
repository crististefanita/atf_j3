package atf.speech.tests.support.capture;

import atf.speech.capture.live.windows.WindowsPcmSource;
import atf.speech.tests.support.SpeechAudioCorpus;
import atf.speech.capture.live.*;
import atf.speech.sherpa.*;
import atf.speech.audio.PcmWaveFile;
import atf.speech.quality.TranscriptAssessment;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.testkit.assertions.RecordedAssertions;
import java.nio.file.Path;

/** Actual playback/capture comparison; its independent reference is never supplied to ASR. */
public final class ControlledDeviceSpeechRuns {
    private ControlledDeviceSpeechRuns() { }
    public static void verify(CaptureSettings.Source source, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var sample = SpeechAudioCorpus.samples().stream().filter(item -> item.id().equals("synthetic-en")).findFirst().orElseThrow();
        checks.equals("Independent playback fixture SHA-256", sample.sha256(), PcmWaveFile.sha256(sample.path()));
        var capture = NativeCaptureRuns.settings(source);
        checks.equals("Explicit quality-probe source", source, capture.source());
        if (source == CaptureSettings.Source.SYSTEM_LOOPBACK) {
            checks.equals("Controlled playback uses the requested default output", "", capture.endpointId());
            checks.equals("Controlled playback console role", CaptureSettings.Role.CONSOLE, capture.role());
        }
        var settings = SherpaSettings.load(Path.of(System.getProperty("atf.speech.sherpa.config")));
        try (var engine = new SherpaStreamEngine(settings); var input = WindowsPcmSource.start(capture);
             var stop = NativeCaptureRuns.stopAfter(input, 8000); var playback = new ControlledSpeechPlayback(sample.path())) {
            var result = new LiveSpeechTranscriber(engine).transcribe(input, update -> { }); playback.verifyComplete();
            var assessment = TranscriptAssessment.evaluate(sample.reference(), result.stream().transcript(), sample.maximumWer());
            String prefix = source == CaptureSettings.Source.MICROPHONE ? "microphone-" : "loopback-";
            observation.recordStreaming(prefix + sample.id(), assessment, result.stream()); observation.recordLiveCapture(result);
            checks.equals("Actual captured bytes reach ASR", result.capture().pcmSha256(), result.stream().evidence().pcmSha256());
            checks.isTrue("Original independent WER threshold / no relaxation", assessment.accepted());
        }
    }
}
