package atf.speech.tests.component.capture;

import atf.speech.*;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.audio.PcmWaveFile;
import atf.speech.capture.PcmFrame;
import atf.speech.capture.live.*;
import atf.speech.streaming.*;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;

@SpeechComponentTest(source = "TEST_FIXTURE / direct microphone orchestration with deterministic PCM and ASR boundaries")
public class LiveMicrophoneFlowComponentTest {
    private Path temporary;

    @BeforeEach
    void prepareEvidenceDirectory() throws IOException {
        var reports = Path.of(System.getProperty("atf.speech.report.directory", "target/speech-reports")).toAbsolutePath();
        temporary = Files.createTempDirectory(Files.createDirectories(reports), "microphone-fixture-");
    }

    @Test
    void readyRecognizerPrecedesMicrophoneAndExplicitStopPublishesFinal(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var fixture = new Fixture(temporary);
        var result = fixture.transcriber().startAndTranscribe(fixture::start, source -> fixture.events.add("ready"), update -> {
            fixture.events.add("partial");
            fixture.microphone.stop();
        });
        observation.recordStreamContract(result.stream());
        observation.recordLiveCapture(result);
        checks.equals("ASR opens before capture and STOP proof precedes FINAL",
                List.of("open", "start", "ready", "accept", "partial", "stop", "proof", "finish", "source close", "session close"), fixture.events);
        checks.equals("Final text is the ASR final update", "Fixture.", result.stream().transcript().text());
        checks.equals("Final binds the accepted PCM SHA-256", fixture.hash, result.capture().pcmSha256());
        var receipt = new ObjectMapper().readTree(temporary.resolve("live-speech-receipt.json").toFile());
        checks.equals("Verified run publishes a final receipt", "FINAL", receipt.path("status").asText());
        checks.equals("Composite receipt identifies the same ASR session", result.stream().evidence().sessionId(), receipt.path("sessionId").asText());
    }

    @Test
    void failedRecognizerOpenNeverStartsTheMicrophone(RecordedAssertions checks) throws Exception {
        var fixture = new Fixture(temporary);
        fixture.openFailure = new IOException("fixture ASR OPEN failed");
        var failure = fixture.runExpectingIoFailure();
        checks.isTrue("Original ASR OPEN failure is preserved", failure == fixture.openFailure);
        checks.equals("Microphone starter and ready callback are never invoked", List.of("open"), fixture.events);
        checks.isTrue("Failed startup has no composite final", Files.notExists(temporary.resolve("live-speech-receipt.json")));
    }

    @Test
    void failedMicrophoneStartClosesTheOpenedRecognizer(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var fixture = new Fixture(temporary);
        fixture.startFailure = new CaptureFailure(CaptureFailure.Kind.DEVICE, "fixture microphone unavailable");
        var failure = fixture.runExpectingIoFailure();
        checks.isTrue("Original device startup failure is preserved", failure == fixture.startFailure);
        checks.equals("Opened ASR cancels without publishing any update", List.of("open", "start", "session close"), fixture.events);
        checks.isTrue("ASR cancellation writes terminal evidence", Files.isRegularFile(fixture.terminalReceipt));
        observation.recordSupportingArtifact("Fixture ASR terminal receipt", fixture.terminalReceipt);
        checks.isTrue("Failed microphone startup has no composite final", Files.notExists(temporary.resolve("live-speech-receipt.json")));
    }

    @ParameterizedTest(name = "Capture fails after the acknowledged prefix with {0}")
    @EnumSource(value = CaptureFailure.Kind.class, names = {"DISCONTINUITY", "OVERFLOW", "TIMEOUT"})
    void nativeFailureAfterAnAcknowledgedFrameNeverFinalizesThePrefix(CaptureFailure.Kind kind, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var fixture = new Fixture(temporary);
        fixture.readFailure = new CaptureFailure(kind, "fixture capture failure");
        var failure = fixture.runExpectingIoFailure();
        checks.isTrue("Original capture failure is preserved", failure == fixture.readFailure);
        checks.equals("The capture failure keeps its classification", kind, ((CaptureFailure) failure).kind());
        checks.equals("One prefix is acknowledged and both resources close without FINISH",
                List.of("open", "start", "ready", "accept", "partial", "source close", "session close"), fixture.events);
        var failureRecord = temporary.resolve("live-speech-failure.txt");
        var diagnostic = Files.readString(failureRecord);
        observation.recordSupportingArtifact("Fixture live capture failure", failureRecord);
        observation.recordSupportingArtifact("Fixture ASR terminal receipt", fixture.terminalReceipt);
        checks.isTrue("Failure records acknowledged samples", diagnostic.contains("ASR acknowledged samples: 160\n"));
        checks.isTrue("Failure names the exact ASR terminal receipt", diagnostic.contains("ASR terminal receipt URI: " + fixture.terminalReceipt.toUri() + "\n"));
        checks.isTrue("Failure binds the terminal receipt SHA-256", diagnostic.contains("ASR terminal receipt SHA-256: " + PcmWaveFile.sha256(fixture.terminalReceipt) + "\n"));
        checks.isTrue("Failed capture has no composite final", Files.notExists(temporary.resolve("live-speech-receipt.json")));
    }

    @Test
    void changedPcmAfterAcknowledgementCannotPublishFinal(RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var fixture = new Fixture(temporary);
        fixture.microphone.corruptDelivery = true;
        var failure = fixture.runExpectingIoFailure(fixture.microphone::stop);
        checks.isTrue("Delivered PCM hash mismatch rejects capture before FINISH",
                failure instanceof SpeechFailure speech && speech.kind() == SpeechFailure.Kind.INVALID_OUTPUT
                        && failure.getMessage().contains("Accepted PCM differs from the verified capture"));
        checks.equals("STOP and proof occur but the acknowledged prefix is cancelled",
                List.of("open", "start", "ready", "accept", "partial", "stop", "proof", "source close", "session close"), fixture.events);
        checks.isTrue("The fixture recognizer received the altered bytes",
                fixture.acceptedPcm != null && !Arrays.equals(fixture.pcm, fixture.acceptedPcm));
        checks.isTrue("An integrity mismatch publishes no composite final", Files.notExists(temporary.resolve("live-speech-receipt.json")));
        observation.recordSupportingArtifact("Fixture live integrity rejection", temporary.resolve("live-speech-failure.txt"));
        observation.recordSupportingArtifact("Fixture ASR terminal receipt", fixture.terminalReceipt);
    }


    @ParameterizedTest(name = "Second PCM frame starts at {0}") @ValueSource(longs = {159, 161})
    void rejectsOverlapOrGapBeforeForwardingTheSecondFrame(long secondStart, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var fixture = new Fixture(temporary);
        fixture.microphone.secondFrameStart = OptionalLong.of(secondStart);
        var failure = fixture.runExpectingIoFailure();
        checks.isTrue("Noncontiguous PCM is rejected as invalid output",
                failure instanceof SpeechFailure speech && speech.kind() == SpeechFailure.Kind.INVALID_OUTPUT);
        checks.equals("Failure identifies expected and actual canonical offsets",
                "Capture PCM is not contiguous / expectedFirstSample=160 / actualFirstSample=" + secondStart, failure.getMessage());
        checks.equals("Second frame reaches the transport but never the recognizer",
                List.of("open", "start", "ready", "accept", "partial", "second frame", "source close", "session close"), fixture.events);
        var diagnostic = temporary.resolve("live-speech-failure.txt");
        checks.isTrue("Only the first 160 samples were acknowledged", Files.readString(diagnostic).contains("ASR acknowledged samples: 160\n"));
        checks.isTrue("Invalid PCM timeline has no final receipt", Files.notExists(temporary.resolve("live-speech-receipt.json")));
        observation.recordSupportingArtifact("Fixture PCM offset rejection", diagnostic);
    }


    private static final class Fixture implements SpeechStreamEngine, SpeechStreamSession {
        private static final int SAMPLES = 160;
        private static final String SESSION = "direct-microphone-fixture";
        private final byte[] pcm = new byte[SAMPLES * Short.BYTES];
        private final Path directory, terminalReceipt;
        private final String hash;
        private final List<String> events = new ArrayList<>();
        private IOException openFailure, startFailure, readFailure;
        private final Microphone microphone = new Microphone();
        private boolean finished;
        private byte[] acceptedPcm;

        private Fixture(Path directory) throws Exception {
            this.directory = directory;
            terminalReceipt = directory.resolve("stream-receipt.json");
            pcm[0] = 42;
            hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(pcm));
        }

        private LiveSpeechTranscriber transcriber() { return new LiveSpeechTranscriber(this); }

        private IOException runExpectingIoFailure() { return runExpectingIoFailure(() -> { }); }

        private IOException runExpectingIoFailure(Runnable onPartial) {
            try {
                transcriber().startAndTranscribe(this::start, source -> events.add("ready"), update -> {
                    events.add("partial");
                    onPartial.run();
                });
                throw new IllegalStateException("Fixture should fail");
            } catch (IOException failure) {
                return failure;
            }
        }

        @Override public SpeechStreamSession open() throws IOException {
            events.add("open");
            if (openFailure != null) throw openFailure;
            return this;
        }

        private DevicePcmSource start() throws IOException {
            events.add("start");
            if (startFailure != null) throw startFailure;
            return microphone;
        }

        private final class Microphone implements DevicePcmSource {
            private boolean delivered, stopped, corruptDelivery;
            private OptionalLong secondFrameStart = OptionalLong.empty();

            @Override public Optional<PcmFrame> read() throws IOException {
                if (!delivered) {
                    delivered = true;
                    byte[] deliveredPcm = pcm.clone();
                    if (corruptDelivery) deliveredPcm[deliveredPcm.length - 1] ^= 0x40;
                    return Optional.of(new PcmFrame(0, deliveredPcm));
                }
                if (secondFrameStart.isPresent()) {
                    long start = secondFrameStart.getAsLong();
                    secondFrameStart = OptionalLong.empty();
                    events.add("second frame");
                    return Optional.of(new PcmFrame(start, pcm));
                }
                if (readFailure != null) throw readFailure;
                if (!stopped) throw new IllegalStateException("No explicit STOP requested");
                return Optional.empty();
            }

            @Override public void stop() { stopped = true; events.add("stop"); }

            @Override public CaptureEvidence evidence() {
                events.add("proof");
                if (!stopped) throw new IllegalStateException("Fixture has no STOP acknowledgement");
                var endpoint = new CaptureEndpoint("fixture", "Fixture microphone", CaptureSettings.Source.MICROPHONE);
                var device = new CaptureEvidence.Device(endpoint, "fixture", "PCM_S16LE / 16000 Hz / mono", "fixture", SAMPLES, "fixture clock", "fixture scheduling");
                var stats = new CaptureEvidence.Statistics(1, SAMPLES, SAMPLES, false, 0, 0, 1, 1, SAMPLES, 0, 0, 0, 0);
                return new CaptureEvidence(directory, CaptureSettings.defaults(endpoint.source(), directory), device, stats, SAMPLES, hash, 1, 1, 1, 1);
            }

            @Override public Path directory() { return directory; }
            @Override public void close() { events.add("source close"); }
        }

        @Override public Optional<DiagnosticReference> diagnosticReference() {
            return Optional.of(new DiagnosticReference(SESSION, terminalReceipt));
        }

        @Override public StreamUpdate accept(PcmFrame frame) {
            events.add("accept");
            acceptedPcm = frame.pcm();
            return new StreamUpdate(SESSION, 1, StreamUpdate.Kind.PARTIAL, frame.endSample(), "Fixture", Duration.ZERO);
        }

        @Override public StreamingTranscript finish() {
            events.add("finish");
            finished = true;
            var update = new StreamUpdate(SESSION, 2, StreamUpdate.Kind.FINAL, SAMPLES, "Fixture.", Duration.ZERO);
            var transcript = new Transcript(update.text(), new EngineIdentity("fixture", "1", "none", EngineIdentity.Origin.TEST_FIXTURE));
            var evidence = new StreamEvidence("fixture-owner", SESSION, "0".repeat(64), SAMPLES, hash, 0, 0, 1,
                    Duration.ZERO, Duration.ZERO, Duration.ZERO, Duration.ZERO, Optional.empty(), Map.of(), directory);
            return new StreamingTranscript(transcript, "Fixture.", update, evidence);
        }

        @Override public void cancel() throws IOException { Files.writeString(terminalReceipt, "cancelled fixture"); }
        @Override public void close() throws IOException {
            events.add("session close");
            if (!finished) cancel();
        }
    }
}
