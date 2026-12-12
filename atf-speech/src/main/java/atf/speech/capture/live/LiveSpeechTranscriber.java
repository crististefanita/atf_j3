package atf.speech.capture.live;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.streaming.*;
import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.*;
import java.util.function.Consumer;

/** Both devices replace only the PCM source. Failed/cancelled acquisition never calls finish and never replays. */
public final class LiveSpeechTranscriber {
    private final SpeechStreamEngine engine;
    public LiveSpeechTranscriber(SpeechStreamEngine engine) { this.engine = Objects.requireNonNull(engine); }
    @FunctionalInterface
    public interface DeviceStarter<S extends DevicePcmSource> {
        S start() throws IOException;
    }

    /** Owns a device that the caller has already started. */
    public LiveSpeechResult transcribe(DevicePcmSource source, Consumer<StreamUpdate> partials) throws IOException {
        Objects.requireNonNull(source);
        Objects.requireNonNull(partials);
        var attempt = new CaptureAttempt();
        LiveSpeechResult result;
        try (source; var session = engine.open()) {
            attempt.attach(session);
            result = attempt.consume(source, session, partials);
        } catch (IOException | RuntimeException failure) {
            attempt.retainFailure(source, failure);
            throw failure;
        }
        return publishFinal(source.directory(), result);
    }

    /** Waits for the ASR OPEN acknowledgement before starting the owned device. */
    public <S extends DevicePcmSource> LiveSpeechResult startAndTranscribe(DeviceStarter<S> starter, Consumer<? super S> onReady,
            Consumer<StreamUpdate> partials) throws IOException {
        Objects.requireNonNull(starter);
        Objects.requireNonNull(onReady);
        Objects.requireNonNull(partials);
        var attempt = new CaptureAttempt();
        S source = null;
        LiveSpeechResult result;
        try (var session = engine.open()) {
            attempt.attach(session);
            source = Objects.requireNonNull(starter.start());
            try (var owned = source) {
                onReady.accept(owned);
                result = attempt.consume(owned, session, partials);
            }
        } catch (IOException | RuntimeException failure) {
            attempt.retainFailure(source, failure);
            throw failure;
        }
        return publishFinal(source.directory(), result);
    }

    private static final class CaptureAttempt {
        private Optional<SpeechStreamSession.DiagnosticReference> asr = Optional.empty();
        private long samples;

        private void attach(SpeechStreamSession session) { asr = session.diagnosticReference(); }

        private LiveSpeechResult consume(DevicePcmSource source, SpeechStreamSession session, Consumer<StreamUpdate> partials) throws IOException {
            var digest = pcmDigest();
            for (var next = source.read(); next.isPresent(); next = source.read()) {
                var frame = next.orElseThrow();
                if (frame.firstSample() != samples)
                    throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Capture PCM is not contiguous / expectedFirstSample=" + samples
                            + " / actualFirstSample=" + frame.firstSample());
                var update = session.accept(frame);
                digest.update(frame.pcm());
                samples = frame.endSample();
                partials.accept(update);
            }
            var capture = source.evidence();
            if (samples != capture.deliveredSamples() || !HexFormat.of().formatHex(digest.digest()).equals(capture.pcmSha256()))
                throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Accepted PCM differs from the verified capture");
            long eof = System.nanoTime();
            var stream = session.finish();
            return new LiveSpeechResult(stream, capture, Duration.ofNanos(System.nanoTime() - eof));
        }

        private void retainFailure(DevicePcmSource source, Throwable failure) {
            try {
                Path directory = source == null ? null : source.directory();
                if (directory == null && failure instanceof CaptureFailure capture) directory = capture.artifactDirectory().orElse(null);
                if (directory != null) writeFailure(directory, asr, samples, failure);
            } catch (IOException | RuntimeException detail) {
                if (detail != failure) failure.addSuppressed(detail);
            }
        }
    }

    private static LiveSpeechResult publishFinal(Path directory, LiveSpeechResult result) throws IOException {
        Path receipt = directory.resolve("live-speech-receipt.json"), pending = receipt.resolveSibling("live-speech-receipt.json.part");
        Files.writeString(pending, SpeechJsonWriter.write(Map.of("schemaVersion", 1, "status", "FINAL",
                "capture", result.capture(), "sessionId", result.stream().evidence().sessionId(), "stoppedSourceToFinal", result.stoppedSourceToFinal())));
        Files.move(pending, receipt, StandardCopyOption.ATOMIC_MOVE);
        return result;
    }

    private static void writeFailure(Path directory, Optional<SpeechStreamSession.DiagnosticReference> asr, long samples, Throwable failure) throws IOException {
        var diagnostic = new StringBuilder(failure.toString()).append("\nASR acknowledged samples: ").append(samples).append('\n');
        if (asr.isPresent()) {
            var reference = asr.orElseThrow();
            diagnostic.append("ASR session ID: ").append(reference.sessionId()).append('\n');
            diagnostic.append("ASR terminal receipt URI: ").append(reference.terminalReceipt().toUri()).append('\n');
            diagnostic.append("ASR terminal receipt SHA-256: ");
            try { diagnostic.append(Files.isRegularFile(reference.terminalReceipt()) ? PcmWaveFile.sha256(reference.terminalReceipt()) : "unavailable"); }
            catch (IOException detail) { diagnostic.append("unavailable"); failure.addSuppressed(detail); }
            diagnostic.append('\n');
        }
        try { Files.writeString(directory.resolve("live-speech-failure.txt"), diagnostic); }
        catch (IOException | RuntimeException detail) { if (detail != failure) failure.addSuppressed(detail); }
    }

    private static MessageDigest pcmDigest() {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }
}
