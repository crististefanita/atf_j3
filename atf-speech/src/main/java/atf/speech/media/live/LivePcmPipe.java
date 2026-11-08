package atf.speech.media.live;

import atf.speech.SpeechFailure;
import atf.speech.capture.PcmFrame;
import atf.speech.capture.PcmFrameSource;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Owned acquisition process and descendants. The idle budget applies to a PCM read, not to the length of the stream. */
final class LivePcmPipe implements PcmFrameSource {
    static final class Stopped extends IOException {
        Stopped() { super("Live acquisition cancelled by operator"); }
    }
    private final Process process;
    private final ExecutorService workers;
    private final Duration idle;
    private final int frameBytes;
    private final AtomicReference<IOException> terminal = new AtomicReference<>();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final Future<?> diagnostics;
    private final Set<ProcessHandle> children = ConcurrentHashMap.newKeySet();
    private long samples;
    private Long firstPcmReadNanos;

    LivePcmPipe(ProcessBuilder command, int frameSamples, Duration idle, int diagnosticBytes) throws IOException {
        if (frameSamples < 1 || frameSamples > 16000 || idle.isNegative() || idle.isZero() || diagnosticBytes < 1)
            throw new IllegalArgumentException("Invalid live PCM pipe budgets");
        this.idle = idle; frameBytes = frameSamples * 2;
        try { process = command.start(); }
        catch (IOException problem) { throw new SpeechFailure(SpeechFailure.Kind.PROCESS_START, "Cannot start live acquisition", problem); }
        workers = Executors.newFixedThreadPool(2, Thread.ofPlatform().daemon().name("live-pcm-", 0).factory());
        diagnostics = workers.submit(() -> drain(diagnosticBytes));
        try { process.getOutputStream().close(); }
        catch (IOException problem) {
            try { close(); } catch (IOException cleanup) { problem.addSuppressed(cleanup); }
            throw new SpeechFailure(SpeechFailure.Kind.PROCESS_START, "Cannot close extractor stdin", problem);
        }
    }

    long samples() { return samples; }
    Long firstPcmReadNanos() { return firstPcmReadNanos; }

    @Override public Optional<PcmFrame> read() throws IOException {
        checkTerminal();
        observeChildren();
        var next = workers.submit(() -> process.getInputStream().readNBytes(frameBytes));
        byte[] bytes;
        try { bytes = next.get(idle.toNanos(), TimeUnit.NANOSECONDS); }
        catch (TimeoutException problem) {
            next.cancel(true);
            throw fail(new SpeechFailure(SpeechFailure.Kind.TIMEOUT, "Live input did not deliver a PCM frame within the idle budget", problem));
        } catch (InterruptedException problem) {
            next.cancel(true); Thread.currentThread().interrupt();
            throw fail(new SpeechFailure(SpeechFailure.Kind.INTERRUPTED, "Live PCM read interrupted", problem));
        } catch (ExecutionException problem) {
            throw fail(new SpeechFailure(SpeechFailure.Kind.IO, "Live PCM pipe failed", problem.getCause()));
        }
        checkTerminal();
        if (bytes.length == 0) settleDiagnostics();
        if (!process.isAlive() && process.exitValue() != 0)
            throw fail(new SpeechFailure(SpeechFailure.Kind.PROCESS_EXIT, "Live acquisition exited " + process.exitValue()));
        if (bytes.length == 0) throw fail(new SpeechFailure(SpeechFailure.Kind.PROCESS_EXIT, "Live input ended without source completion proof"));
        if ((bytes.length & 1) != 0) throw fail(new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Odd live PCM byte count"));
        var frame = new PcmFrame(samples, bytes);
        if (firstPcmReadNanos == null) firstPcmReadNanos = System.nanoTime();
        samples = frame.endSample();
        return Optional.of(frame);
    }

    private void settleDiagnostics() throws IOException {
        try {
            diagnostics.get(idle.toNanos(), TimeUnit.NANOSECONDS);
        } catch (TimeoutException ignored) {
            // EOF is still a failure; an open producer must not prolong it indefinitely.
        } catch (InterruptedException problem) {
            Thread.currentThread().interrupt();
            throw fail(new SpeechFailure(SpeechFailure.Kind.INTERRUPTED, "Live diagnostic wait interrupted", problem));
        } catch (ExecutionException problem) {
            throw fail(new SpeechFailure(SpeechFailure.Kind.IO, "Live diagnostic drain failed", problem.getCause()));
        }
        checkTerminal();
    }

    private void drain(int maximumBytes) {
        try (var stream = process.getErrorStream()) {
            byte[] buffer = new byte[4096];
            long total = 0;
            for (int size; (size = stream.read(buffer)) != -1;) {
                total += size;
                if (total > maximumBytes) {
                    fail(new SpeechFailure(SpeechFailure.Kind.OUTPUT_LIMIT, "Live acquisition stderr exceeded its budget"));
                    return;
                }
            }
        } catch (IOException problem) {
            if (!closed.get() && terminal.get() == null)
                fail(new SpeechFailure(SpeechFailure.Kind.IO, "Cannot drain live acquisition diagnostics", problem));
        }
    }

    void requestStop() { fail(new Stopped()); }
    private void checkTerminal() throws IOException {
        var error = terminal.get();
        if (error != null) throw error;
        if (closed.get()) throw new IOException("Live PCM source closed");
    }
    private IOException fail(IOException error) {
        if (terminal.compareAndSet(null, error)) terminate();
        return terminal.get();
    }
    private void terminate() {
        observeChildren();
        children.forEach(child -> { if (child.isAlive()) child.destroyForcibly(); });
        if (process.isAlive()) process.destroyForcibly();
    }
    private void observeChildren() {
        process.descendants().forEach(children::add);
    }
    @Override public void close() throws IOException {
        if (!closed.compareAndSet(false, true)) return;
        boolean interrupted = Thread.interrupted();
        try {
            terminate(); workers.shutdownNow();
            var owned = new ArrayList<>(children);
            owned.add(process.toHandle());
            var exits = owned.stream().map(ProcessHandle::onExit).toArray(CompletableFuture<?>[]::new);
            CompletableFuture.allOf(exits).get(2, TimeUnit.SECONDS);
            if (!workers.awaitTermination(1, TimeUnit.SECONDS)) throw new IOException("Live PCM workers did not terminate");
        } catch (InterruptedException problem) {
            interrupted = true; throw new IOException("Live PCM cleanup interrupted", problem);
        } catch (ExecutionException | TimeoutException problem) {
            throw new IOException("Live process cleanup unconfirmed", problem);
        } finally {
            if (interrupted) Thread.currentThread().interrupt();
        }
    }
}
