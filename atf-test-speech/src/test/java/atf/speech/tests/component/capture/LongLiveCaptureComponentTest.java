package atf.speech.tests.component.capture;

import atf.speech.EngineIdentity;
import atf.speech.SpeechFailure;
import atf.speech.Transcript;
import atf.speech.acceptance.reporting.SpeechObservation;
import atf.speech.capture.PcmFrame;
import atf.speech.capture.live.CaptureEndpoint;
import atf.speech.capture.live.CaptureEvidence;
import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.CaptureSettings;
import atf.speech.capture.live.DevicePcmSource;
import atf.speech.capture.live.LiveSpeechTranscriber;
import atf.speech.streaming.SpeechStreamEngine;
import atf.speech.streaming.SpeechStreamSession;
import atf.speech.streaming.StreamEvidence;
import atf.speech.streaming.StreamUpdate;
import atf.speech.streaming.StreamingTranscript;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@SpeechComponentTest(source = "TEST_FIXTURE / long canonical PCM with mocked device and recognizer")
public class LongLiveCaptureComponentTest {
    private static final int FRAME_SAMPLES = 2560;
    private static final int SAMPLE_RATE = 16_000;
    private static final int TAIL_ADJUSTMENT = 123;
    private static final String SESSION = "long-device-fixture";
    private Path directory;

    @BeforeEach
    void prepareEvidence() throws IOException {
        var reports = Path.of(System.getProperty("atf.speech.report.directory", "target/speech-reports")).toAbsolutePath();
        directory = Files.createTempDirectory(Files.createDirectories(reports), "long-capture-fixture-");
    }

    @ParameterizedTest(name = "{0} minutes of canonical PCM")
    @ValueSource(ints = {10, 30, 60})
    void verifiesEverySampleAndTheFinalFragment(int minutes, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var source = new Source(directory, minutes, Fault.NONE);
        var recognizer = new Recognizer(directory);
        long start = System.nanoTime();
        var result = new LiveSpeechTranscriber(recognizer).startAndTranscribe(
                () -> source, ignored -> { }, update -> source.stopAt(update.processedSamples()));
        long elapsed = System.nanoTime() - start;

        checks.equals("All generated samples reach the mock recognizer", source.total, result.stream().evidence().inputSamples());
        checks.equals("Recognizer observed the shortened final PCM frame", FRAME_SAMPLES - TAIL_ADJUSTMENT, recognizer.lastFrame);
        checks.equals("Independent capture and recognizer PCM digests agree", result.capture().pcmSha256(), recognizer.finalHash);
        checks.isTrue("Verified STOP precedes finalization", source.stopVerified && recognizer.finishes == 1);
        checks.isTrue("Mock source and recognizer close", source.closed && recognizer.closed);
        var metrics = directory.resolve("mock-long-capture-metrics.txt");
        Files.writeString(metrics, "audioSamples=" + source.total + "\nacceptedFrames=" + recognizer.frames
                + "\nelapsedNanos=" + elapsed + "\nfinalFrameSamples=" + recognizer.lastFrame + "\n");
        observation.recordStreamContract(result.stream());
        observation.recordLiveCapture(result);
        observation.recordSupportingArtifact("Mock long-capture throughput and tail size", metrics);
    }

    @ParameterizedTest(name = "30-minute mock followed by {0}")
    @EnumSource(value = Fault.class, names = {"PCM_SUBSTITUTION", "STOP_TIMEOUT"})
    void rejectsLateLossOrStopTimeoutWithoutFinal(Fault fault, RecordedAssertions checks, SpeechObservation observation) throws Exception {
        var source = new Source(directory, 30, fault);
        var recognizer = new Recognizer(directory);
        IOException failure;
        try {
            new LiveSpeechTranscriber(recognizer).startAndTranscribe(
                    () -> source, ignored -> { }, update -> source.stopAt(update.processedSamples()));
            throw new IllegalStateException("Expected a failed capture");
        } catch (IOException expected) {
            failure = expected;
        }

        if (fault == Fault.STOP_TIMEOUT) {
            checks.isTrue("Original STOP transport failure reaches the caller", failure == source.timeout);
        } else {
            checks.isTrue("Same-count altered PCM fails capture proof",
                    failure instanceof SpeechFailure speech && speech.kind() == SpeechFailure.Kind.INVALID_OUTPUT
                            && failure.getMessage().contains("Accepted PCM differs from the verified capture"));
        }
        checks.equals("Acknowledged PCM count is exact before rejection", source.total, recognizer.accepted);
        checks.equals("Recognizer never finalizes the rejected capture", 0, recognizer.finishes);
        checks.isTrue("Both resources close after rejection", source.closed && recognizer.closed);
        checks.isTrue("Rejected capture has no final receipt", Files.notExists(directory.resolve("live-speech-receipt.json")));
        var evidence = directory.resolve("live-speech-failure.txt");
        checks.isTrue("Failure evidence retains the acknowledged prefix count",
                Files.readString(evidence).contains("ASR acknowledged samples: " + source.total + "\n"));
        observation.recordSupportingArtifact("Mock late capture rejection", evidence);
    }

    enum Fault { NONE, PCM_SUBSTITUTION, STOP_TIMEOUT }

    private static final class Source implements DevicePcmSource {
        private final Path directory;
        private final long total;
        private final Fault fault;
        private final MessageDigest digest;
        private final CaptureFailure timeout = new CaptureFailure(CaptureFailure.Kind.TIMEOUT, "Mock STOP transport deadline");
        private long sent, packets;
        private int lastFrame;
        private boolean stopped, stopVerified, closed;

        Source(Path directory, int minutes, Fault fault) throws Exception {
            this.directory = directory;
            this.total = minutes * 60L * SAMPLE_RATE - TAIL_ADJUSTMENT;
            this.fault = fault;
            digest = MessageDigest.getInstance("SHA-256");
        }

        void stopAt(long acknowledged) { if (acknowledged == total) stop(); }

        @Override public Optional<PcmFrame> read() throws IOException {
            if (sent == total) {
                if (!stopped) throw new IllegalStateException("Expected explicit STOP");
                if (fault == Fault.STOP_TIMEOUT) throw timeout;
                return Optional.empty();
            }
            lastFrame = (int) Math.min(FRAME_SAMPLES, total - sent);
            byte[] pcm = new byte[lastFrame * Short.BYTES];
            for (int i = 0; i < lastFrame; i++) {
                int value = (int) ((sent + i) * 40503L) ^ (int) ((sent + i) >>> 7);
                pcm[i * 2] = (byte) value;
                pcm[i * 2 + 1] = (byte) (value >>> 8);
            }
            digest.update(pcm);
            if (fault == Fault.PCM_SUBSTITUTION && sent + lastFrame == total) Arrays.fill(pcm, 0, 163 * Short.BYTES, (byte) 0);
            var frame = new PcmFrame(sent, pcm);
            sent = frame.endSample();
            packets++;
            return Optional.of(frame);
        }

        @Override public CaptureEvidence evidence() {
            if (!stopped || sent != total) throw new IllegalStateException("Incomplete STOP evidence");
            stopVerified = true;
            var endpoint = new CaptureEndpoint("mock", "Mock endpoint", CaptureSettings.Source.SYSTEM_LOOPBACK);
            var settings = new CaptureSettings(endpoint.source(), "", CaptureSettings.Role.CONSOLE, directory, FRAME_SAMPLES,
                    32_000, 100, 3_600_000, 10_000, 5_000);
            var device = new CaptureEvidence.Device(endpoint, "mock", "PCM_S16LE / 16000 Hz / mono", "mock", FRAME_SAMPLES, "mock", "mock");
            var statistics = new CaptureEvidence.Statistics(packets, total, 0, false, 0, total - lastFrame, 1,
                    1 + (total - lastFrame) * 625, FRAME_SAMPLES, 0, 0, 0, 0);
            return new CaptureEvidence(directory, settings, device, statistics, total, hex(digest), 0, 0, 0, 0);
        }

        @Override public Path directory() { return directory; }
        @Override public void stop() { stopped = true; }
        @Override public void close() { closed = true; }
    }

    private static final class Recognizer implements SpeechStreamEngine, SpeechStreamSession {
        private final Path directory;
        private final MessageDigest digest;
        private long accepted, frames;
        private int finishes, lastFrame;
        private boolean closed;
        private String finalHash;

        Recognizer(Path directory) throws Exception {
            this.directory = directory;
            digest = MessageDigest.getInstance("SHA-256");
        }

        @Override public SpeechStreamSession open() { return this; }

        @Override public StreamUpdate accept(PcmFrame frame) {
            if (frame.firstSample() != accepted) throw new IllegalStateException("Mock recognizer received noncontiguous PCM");
            digest.update(frame.pcm());
            lastFrame = frame.sampleCount();
            accepted = frame.endSample();
            return new StreamUpdate(SESSION, ++frames, StreamUpdate.Kind.PARTIAL, accepted, "Fixture", Duration.ZERO);
        }

        @Override public StreamingTranscript finish() {
            finishes++;
            finalHash = hex(digest);
            var update = new StreamUpdate(SESSION, frames + 1, StreamUpdate.Kind.FINAL, accepted, "Fixture.", Duration.ZERO);
            var transcript = new Transcript(update.text(), new EngineIdentity("mock", "1", "none", EngineIdentity.Origin.TEST_FIXTURE));
            var evidence = new StreamEvidence("fixture-owner", SESSION, "0".repeat(64), accepted, finalHash, 0, 0, 1,
                    Duration.ZERO, Duration.ZERO, Duration.ZERO, Duration.ZERO, Optional.empty(), Map.of(), directory);
            return new StreamingTranscript(transcript, update.text(), update, evidence);
        }

        @Override public void cancel() { }
        @Override public void close() { closed = true; }
    }

    private static String hex(MessageDigest digest) { return HexFormat.of().formatHex(digest.digest()); }
}
