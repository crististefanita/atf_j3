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
    public LiveSpeechResult transcribe(DevicePcmSource source, Consumer<StreamUpdate> partials) throws IOException {
        Objects.requireNonNull(source); Objects.requireNonNull(partials);
        LiveSpeechResult result;
        Optional<SpeechStreamSession.DiagnosticReference> asr = Optional.empty();
        long samples = 0;
        try (source; var session = engine.open()) {
            asr = session.diagnosticReference();
            var digest = pcmDigest();
            for (var next = source.read(); next.isPresent(); next = source.read()) {
                var frame = next.orElseThrow();
                if (frame.firstSample() != samples)
                    throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Capture PCM is not contiguous");
                var update = session.accept(frame);
                digest.update(frame.pcm()); samples = frame.endSample();
                partials.accept(update);
            }
            var capture = source.evidence(); // Must be authorized before any final ASR flush.
            if (samples != capture.deliveredSamples() || !HexFormat.of().formatHex(digest.digest()).equals(capture.pcmSha256()))
                throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Accepted PCM differs from the verified capture");
            long eof = System.nanoTime(); var stream = session.finish();
            result = new LiveSpeechResult(stream, capture, Duration.ofNanos(System.nanoTime() - eof));
        } catch (IOException | RuntimeException failure) {
            retainFailure(source, asr, samples, failure);
            throw failure;
        }
        Path receipt = source.directory().resolve("live-speech-receipt.json"), pending = receipt.resolveSibling("live-speech-receipt.json.part");
        Files.writeString(pending, SpeechJsonWriter.write(Map.of("schemaVersion", 1, "status", "FINAL",
                "capture", result.capture(), "sessionId", result.stream().evidence().sessionId(), "stoppedSourceToFinal", result.stoppedSourceToFinal())));
        Files.move(pending, receipt, StandardCopyOption.ATOMIC_MOVE);
        return result;
    }

    private static void retainFailure(DevicePcmSource source, Optional<SpeechStreamSession.DiagnosticReference> asr, long samples, Throwable failure) {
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
        try { Files.writeString(source.directory().resolve("live-speech-failure.txt"), diagnostic); }
        catch (IOException | RuntimeException detail) { if (detail != failure) failure.addSuppressed(detail); }
    }

    private static MessageDigest pcmDigest() {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }
}
