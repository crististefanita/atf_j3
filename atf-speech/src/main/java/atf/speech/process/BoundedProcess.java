package atf.speech.process;

import atf.speech.SpeechFailure;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/** Local process boundary with concurrent drains, output budget checks and bounded cancellation. */
public final class BoundedProcess {
    private final java.util.function.Predicate<String> removeEnvironmentKey;
    private final java.util.function.LongSupplier nanoTime;
    private final ProcessStarter startProcess;

    @FunctionalInterface
    interface ProcessStarter {
        Process start(ProcessBuilder builder) throws IOException;
    }

    public BoundedProcess() { this(name -> false); }
    public BoundedProcess(java.util.function.Predicate<String> removeEnvironmentKey) {
        this(removeEnvironmentKey, System::nanoTime);
    }
    BoundedProcess(java.util.function.Predicate<String> removeEnvironmentKey, java.util.function.LongSupplier nanoTime) {
        this(removeEnvironmentKey, nanoTime, ProcessBuilder::start);
    }
    BoundedProcess(java.util.function.Predicate<String> removeEnvironmentKey, java.util.function.LongSupplier nanoTime,
                   ProcessStarter startProcess) {
        this.removeEnvironmentKey = java.util.Objects.requireNonNull(removeEnvironmentKey);
        this.nanoTime = java.util.Objects.requireNonNull(nanoTime);
        this.startProcess = java.util.Objects.requireNonNull(startProcess);
    }
    public record Result(int exit, String stdout, String stderr, Duration elapsed) { }
    public Result run(List<String> command, Path directory, Duration timeout, int maxBytes) throws IOException {
        return run(command, directory, timeout, maxBytes, null);
    }
    public Result run(List<String> command, Path directory, Duration timeout, int maxBytes, Path structuredOutput) throws IOException {
        return run(command, directory, timeout, maxBytes, structuredOutput, maxBytes);
    }
    public Result run(List<String> command, Path directory, Duration timeout, int maxBytes,
                      Path structuredOutput, long maxStructuredBytes) throws IOException {
        return run(command, directory, timeout, maxBytes, structuredOutput, maxStructuredBytes, null);
    }

    /** Retains the captured native streams after drain and cancellation when a log prefix is supplied. */
    public Result run(List<String> command, Path directory, Duration timeout, int maxBytes,
                      Path structuredOutput, long maxStructuredBytes, Path logPrefix) throws IOException {
        if (maxBytes < 1 || maxStructuredBytes < 1) throw new IllegalArgumentException("Positive process output budgets required");
        if (timeout.isNegative() || timeout.isZero()) throw new SpeechFailure(SpeechFailure.Kind.TIMEOUT, "Speech deadline expired");
        long start = nanoTime.getAsLong();
        var builder = new ProcessBuilder(command).directory(directory.toFile());
        builder.environment().keySet().removeIf(removeEnvironmentKey);
        Process process;
        try { process = startProcess.start(builder); }
        catch (IOException failure) { throw new SpeechFailure(SpeechFailure.Kind.PROCESS_START, "Cannot start local speech process", failure); }
        var failure = new AtomicReference<IOException>();
        var stdout = new ByteArrayOutputStream();
        var stderr = new ByteArrayOutputStream();
        var out = drain(process.getInputStream(), stdout, maxBytes, failure);
        var err = drain(process.getErrorStream(), stderr, maxBytes, failure);
        var descendants = new ArrayList<ProcessHandle>();
        IOException primary = null;
        try {
            process.getOutputStream().close();
            while (true) {
                process.descendants().forEach(handle -> { if (!descendants.contains(handle)) descendants.add(handle); });
                if (failure.get() != null) throw failure.get();
                checkStructuredOutput(structuredOutput, maxStructuredBytes);
                if (nanoTime.getAsLong() - start >= timeout.toNanos()) throw new SpeechFailure(SpeechFailure.Kind.TIMEOUT, "Speech process deadline exceeded");
                if (process.waitFor(20, TimeUnit.MILLISECONDS)) {
                    if (out.isDone() && err.isDone()) break;
                    java.util.concurrent.locks.LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(1));
                }
            }
            if (failure.get() != null) throw failure.get();
            int exit = process.exitValue();
            checkStructuredOutput(structuredOutput, maxStructuredBytes);
            return new Result(exit, stdout.toString(StandardCharsets.UTF_8), stderr.toString(StandardCharsets.UTF_8),
                    Duration.ofNanos(nanoTime.getAsLong() - start));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            primary = new SpeechFailure(SpeechFailure.Kind.INTERRUPTED, "Speech process interrupted", interrupted);
            throw primary;
        } catch (IOException problem) { primary = problem; throw problem; }
        finally {
            IOException cleanup = stop(process, descendants);
            try { process.getInputStream().close(); } catch (IOException problem) { if (cleanup == null) cleanup = problem; else cleanup.addSuppressed(problem); }
            try { process.getErrorStream().close(); } catch (IOException problem) { if (cleanup == null) cleanup = problem; else cleanup.addSuppressed(problem); }
            IOException draining = awaitDrains(out, err);
            if (draining != null) { if (cleanup == null) cleanup = draining; else cleanup.addSuppressed(draining); }
            if (logPrefix != null) {
                try {
                    Files.write(logPrefix.resolveSibling(logPrefix.getFileName() + ".stdout.log"),
                            stdout.toByteArray(), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                    Files.write(logPrefix.resolveSibling(logPrefix.getFileName() + ".stderr.log"),
                            stderr.toByteArray(), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                } catch (IOException recording) {
                    if (cleanup == null) cleanup = recording;
                    else cleanup.addSuppressed(recording);
                }
            }
            if (cleanup != null) { if (primary != null) primary.addSuppressed(cleanup); else throw cleanup; }
        }
    }
    private static void checkStructuredOutput(Path file, long byteBudget) throws IOException {
        if (file != null && Files.exists(file) && Files.size(file) > byteBudget) {
            throw new SpeechFailure(SpeechFailure.Kind.OUTPUT_LIMIT, "Native structured output exceeded byte budget");
        }
    }
    private static CompletableFuture<Void> drain(InputStream input, ByteArrayOutputStream output, int maxBytes, AtomicReference<IOException> failure) {
        return CompletableFuture.runAsync(() -> {
            try {
                byte[] buffer = new byte[4096];
                for (int read; (read = input.read(buffer)) >= 0;) {
                    if (read == 0) continue;
                    if (output.size() + read > maxBytes) throw new SpeechFailure(SpeechFailure.Kind.OUTPUT_LIMIT, "Native stdout/stderr exceeded byte budget");
                    output.write(buffer, 0, read);
                }
            } catch (IOException problem) { failure.compareAndSet(null, problem); }
        // Java 21 Windows pipe reads can pin virtual carriers; each owned pipe needs an independent I/O thread.
        }, command -> Thread.ofPlatform().daemon().name("speech-output").start(command));
    }
    private static IOException stop(Process process, List<ProcessHandle> descendants) {
        boolean interrupted = Thread.interrupted();
        try {
            process.descendants().forEach(handle -> { if (!descendants.contains(handle)) descendants.add(handle); });
            for (int i = descendants.size() - 1; i >= 0; i--) if (descendants.get(i).isAlive()) descendants.get(i).destroyForcibly();
            if (process.isAlive()) process.destroyForcibly();
            // Windows timed waitFor may return on exit-code publication before the kernel releases CWD.
            // Bound the caller while an untimed native wait observes actual process termination.
            var termination = CompletableFuture.runAsync(() -> {
                try { process.waitFor(); }
                catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new java.util.concurrent.CompletionException(failure); }
            }, command -> Thread.ofPlatform().daemon().name("speech-termination").start(command));
            long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (System.nanoTime() < end) {
                try { termination.get(Math.max(1, end - System.nanoTime()), TimeUnit.NANOSECONDS); break; }
                catch (InterruptedException ignored) { interrupted = true; }
                catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException failure) {
                    return new IOException("Speech process termination cleanup failed", failure);
                }
            }
            return !termination.isDone() || descendants.stream().anyMatch(ProcessHandle::isAlive)
                    ? new IOException("Speech process tree cleanup incomplete") : null;
        } finally { if (interrupted) Thread.currentThread().interrupt(); }
    }
    private static IOException awaitDrains(CompletableFuture<Void> out, CompletableFuture<Void> err) {
        boolean interrupted = Thread.interrupted();
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(1);
        try {
            var both = CompletableFuture.allOf(out, err);
            while (System.nanoTime() < until) {
                try { both.get(Math.max(1, until - System.nanoTime()), TimeUnit.NANOSECONDS); return null; }
                catch (InterruptedException ignored) { interrupted = true; }
                catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException failure) {
                    return new IOException("Speech output drain cleanup failed", failure);
                }
            }
            return new IOException("Speech output drain cleanup deadline exceeded");
        } finally { if (interrupted) Thread.currentThread().interrupt(); }
    }
}

