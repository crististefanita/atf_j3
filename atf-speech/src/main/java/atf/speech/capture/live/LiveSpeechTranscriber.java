package atf.speech.capture.live;

import atf.speech.json.SpeechJsonWriter;
import atf.speech.streaming.*;
import java.io.IOException;
import java.nio.file.*;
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
        try (source; var session = engine.open()) {
            for (var next = source.read(); next.isPresent(); next = source.read()) partials.accept(session.accept(next.orElseThrow()));
            var capture = source.evidence(); // Must be authorized before any final ASR flush.
            long eof = System.nanoTime(); var stream = session.finish();
            result = new LiveSpeechResult(stream, capture, Duration.ofNanos(System.nanoTime() - eof));
        } catch (IOException | RuntimeException failure) {
            try { Files.writeString(source.directory().resolve("live-speech-failure.txt"), failure.toString()); } catch (IOException detail) { if (detail != failure) failure.addSuppressed(detail); }
            throw failure;
        }
        Path receipt = source.directory().resolve("live-speech-receipt.json"), pending = receipt.resolveSibling("live-speech-receipt.json.part");
        Files.writeString(pending, SpeechJsonWriter.write(Map.of("schemaVersion", 1, "status", "FINAL",
                "capture", result.capture(), "sessionId", result.stream().evidence().sessionId(), "stoppedSourceToFinal", result.stoppedSourceToFinal())));
        Files.move(pending, receipt, StandardCopyOption.ATOMIC_MOVE);
        return result;
    }
}
