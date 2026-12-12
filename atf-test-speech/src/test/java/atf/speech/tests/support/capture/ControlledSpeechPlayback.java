package atf.speech.tests.support.capture;

import javax.sound.sampled.*;
import java.nio.file.Path;
import java.util.concurrent.*;

/** Explicit playback fixture on Java Sound's default output; no volume changes or production playback dependency. */
public final class ControlledSpeechPlayback implements AutoCloseable {
    private final ExecutorService owner = Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().name("capture-fixture-playback").factory());
    private volatile SourceDataLine line;
    private volatile boolean closing;
    private final Future<?> played;
    public ControlledSpeechPlayback(Path verifiedWave) {
        played = owner.submit(() -> {
            try (var input = AudioSystem.getAudioInputStream(verifiedWave.toFile())) {
                var output = (SourceDataLine)AudioSystem.getLine(new DataLine.Info(SourceDataLine.class, input.getFormat()));
                line = output;
                try (output) {
                    if (closing) return;
                    output.open(input.getFormat(), 16000); output.start(); byte[] buffer = new byte[2048];
                    for (int count; !closing && (count = input.read(buffer)) >= 0;) {
                        int offset = 0;
                        while (!closing && offset < count) {
                            int written = output.write(buffer, offset, count - offset);
                            if (written <= 0) throw new java.io.IOException("Controlled playback stopped before complete fixture"); offset += written;
                        }
                    }
                    if (!closing) output.drain();
                }
            } catch (Exception failure) { throw new CompletionException(failure); }
        });
    }
    public void verifyComplete() throws Exception { played.get(2, TimeUnit.SECONDS); }
    @Override public void close() throws Exception {
        closing = true; var output = line;
        if (output != null) { output.stop(); output.flush(); output.close(); }
        owner.shutdownNow(); if (!owner.awaitTermination(2, TimeUnit.SECONDS)) throw new java.io.IOException("Controlled playback cleanup unconfirmed");
    }
}
