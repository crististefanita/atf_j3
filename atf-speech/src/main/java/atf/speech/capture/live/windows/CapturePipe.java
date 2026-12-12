package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureFailure;
import java.io.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/** Owns blocking publication. Neither READY nor PCM pipe backpressure runs on the native producer. */
final class CapturePipe {
    private final CompletableFuture<Void> started = new CompletableFuture<>();
    private final AtomicLong published = new AtomicLong();
    private final CaptureIngress ingress;
    private final Thread writer;
    private volatile IOException failure;

    CapturePipe(OutputStream output, byte[] readiness, CaptureIngress ingress, java.util.function.Consumer<String> progress) {
        this.ingress = ingress;
        writer = Thread.ofPlatform().daemon().name("capture-pcm-writer").start(() -> {
            try {
                started.get(); progress.accept("PUBLISHING_READY");
                output.write(readiness); output.flush(); progress.accept("READY_PUBLISHED");
                for (var frame = ingress.take(); frame.isPresent(); frame = ingress.take()) {
                    var value = frame.orElseThrow(); output.write(value.pcm()); output.flush(); published.addAndGet(value.sampleCount());
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt(); fail(new CaptureFailure(CaptureFailure.Kind.INTERRUPTED, "Capture pipe interrupted", interrupted));
            } catch (ExecutionException rejected) {
                fail(rejected.getCause() instanceof IOException io ? io : new IOException("Capture did not start", rejected.getCause()));
            } catch (IOException io) { fail(io); }
            catch (RuntimeException invalid) { fail(new IOException("Capture publication failed", invalid)); }
        });
    }
    void sourceStarted() { started.complete(null); }
    void reject(IOException primary) { started.completeExceptionally(primary); ingress.reject(primary); }
    private void fail(IOException primary) { failure = primary; ingress.reject(primary); }
    void check() throws IOException { if (failure != null) throw failure; }
    void await(int milliseconds) throws IOException {
        try { writer.join(milliseconds); }
        catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); throw new CaptureFailure(CaptureFailure.Kind.INTERRUPTED, "Capture pipe drain interrupted", interrupted); }
        if (writer.isAlive()) throw new CaptureFailure(CaptureFailure.Kind.TIMEOUT, "Capture pipe did not drain within the stop budget");
        check();
    }
    long publishedSamples() { return published.get(); }
}
