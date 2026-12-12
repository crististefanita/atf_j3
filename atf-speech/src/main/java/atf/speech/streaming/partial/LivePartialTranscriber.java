package atf.speech.streaming.partial;

import atf.speech.streaming.SpeechStreamEngine;
import atf.speech.streaming.StreamUpdate;
import atf.speech.SpeechFailure;
import atf.speech.capture.PcmFrameSource;
import java.io.IOException;
import java.util.Objects;
import java.util.function.Consumer;

/** Runs a live feed that has no trusted completion signal. The caller owns the source. */
public final class LivePartialTranscriber {
    private final SpeechStreamEngine engine;
    public LivePartialTranscriber(SpeechStreamEngine engine) { this.engine = Objects.requireNonNull(engine); }
    public void publish(PcmFrameSource source, Consumer<StreamUpdate> observer) throws IOException {
        Objects.requireNonNull(source); Objects.requireNonNull(observer);
        try (var session = engine.open()) {
            for (var next = source.read(); next.isPresent(); next = source.read()) {
                var update = session.accept(next.orElseThrow());
                if (update.kind() != StreamUpdate.Kind.PARTIAL)
                    throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Live input returned an unsolicited terminal update");
                observer.accept(update);
            }
            throw new SpeechFailure(SpeechFailure.Kind.PROCESS_EXIT, "Live source ended without completion proof");
        }
    }
}
