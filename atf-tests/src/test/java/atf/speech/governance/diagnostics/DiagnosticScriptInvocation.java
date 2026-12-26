package atf.speech.governance.diagnostics;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;

/** Owns the fixture process and the evidence retained on a failed script check. */
public final class DiagnosticScriptInvocation {
    private static final String STDOUT = "wrapper.stdout.log";
    private static final String STDERR = "wrapper.stderr.log";
    private static final int EVIDENCE_BYTES = 64 * 1024;
    private static final Duration CLEANUP_BUDGET = Duration.ofSeconds(5);
    private static final Duration DRAIN_BUDGET = Duration.ofSeconds(5);
    private static final Pattern NATIVE_EVIDENCE = Pattern.compile(
            "(literal-arguments|native-exit|native-timeout)(\\.phase\\.json|-[a-f0-9]{32}\\.(stdout|stderr)\\.log)");

    private DiagnosticScriptInvocation() { }

    public static void verify(List<String> command, Path work, Path evidenceRoot, String stage,
                              Duration budget, String requiredOutputPrefix) {
        if (evidenceRoot.toAbsolutePath().normalize().startsWith(work.toAbsolutePath().normalize())) {
            throw new IllegalArgumentException("Retain diagnostic failures outside the fixture work directory");
        }
        long start = System.nanoTime();
        Process process;
        try {
            process = new ProcessBuilder(command).start();
        } catch (IOException failure) {
            throw retainFailure(command, work, evidenceRoot, stage, budget, 0, millisSince(start),
                    null, "START_FAILED", List.of(), List.of(), failure);
        }

        long launched = System.nanoTime();
        var stdout = new ByteArrayOutputStream();
        var stderr = new ByteArrayOutputStream();
        var streams = CompletableFuture.allOf(drain(process.getInputStream(), stdout), drain(process.getErrorStream(), stderr));
        var owned = new LinkedHashSet<ProcessHandle>();
        Integer exit = null;
        String state;
        Throwable cause = null;
        try {
            process.getOutputStream().close();
            long deadline = launched + budget.toNanos();
            while (true) {
                process.descendants().forEach(owned::add);
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) break;
                if (process.waitFor(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(25)), TimeUnit.NANOSECONDS)) {
                    exit = process.exitValue();
                    break;
                }
            }
            if (exit == null) state = "TIMED_OUT";
            else if (exit != 0) state = "NONZERO_EXIT";
            else state = "PASSED";
        } catch (InterruptedException interrupted) {
            state = "INTERRUPTED";
            cause = interrupted;
        } catch (IOException failure) {
            state = "PROCESS_IO_FAILED";
            cause = failure;
        }
        long elapsed = millisSince(launched);
        process.descendants().forEach(owned::add);
        List<Long> observed = owned.stream().map(ProcessHandle::pid).toList();
        owned.add(process.toHandle());
        var cleanup = terminate(owned);
        if (state.equals("PASSED") && !cleanup.alive().isEmpty()) state = "CLEANUP_INCOMPLETE";
        boolean interrupted = cleanup.interrupted() || cause instanceof InterruptedException;
        try {
            // Only Java owns the log files. The child receives pipes and cannot inherit a file handle in @TempDir.
            streams.get(DRAIN_BUDGET.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException stopped) {
            interrupted = true;
            if (cause == null) cause = stopped;
            else cause.addSuppressed(stopped);
        } catch (ExecutionException | TimeoutException drainFailure) {
            if (state.equals("PASSED")) state = "STREAM_DRAIN_FAILED";
            if (cause == null) cause = drainFailure;
            else cause.addSuppressed(drainFailure);
        }
        try {
            Files.write(work.resolve(STDOUT), stdout.toByteArray());
            Files.write(work.resolve(STDERR), stderr.toByteArray());
            if (state.equals("PASSED") && requiredOutputPrefix != null && !outputContains(work.resolve(STDOUT), requiredOutputPrefix)) {
                state = "EXPECTED_OUTPUT_MISSING";
            }
        } catch (IOException writeFailure) {
            if (state.equals("PASSED")) state = "OUTPUT_WRITE_FAILED";
            if (cause == null) cause = writeFailure;
            else cause.addSuppressed(writeFailure);
        }
        if (state.equals("PASSED") && !interrupted) return;
        if (state.equals("PASSED")) state = "INTERRUPTED";
        var failure = retainFailure(command, work, evidenceRoot, stage, budget,
                TimeUnit.NANOSECONDS.toMillis(launched - start), elapsed, exit, state, observed, cleanup.alive(), cause);
        if (interrupted) Thread.currentThread().interrupt();
        throw failure;
    }

    private record Cleanup(List<Long> alive, boolean interrupted) { }

    private static CompletableFuture<Void> drain(InputStream input, ByteArrayOutputStream captured) {
        return CompletableFuture.runAsync(() -> {
            try (input) {
                byte[] buffer = new byte[4096];
                for (int read; (read = input.read(buffer)) != -1;) {
                    // Retain one extra byte so the receipt can distinguish exactly-at-limit from truncated.
                    int remaining = EVIDENCE_BYTES + 1 - captured.size();
                    if (remaining > 0) captured.write(buffer, 0, Math.min(remaining, read));
                }
            } catch (IOException failure) {
                throw new UncheckedIOException(failure);
            }
        }, task -> Thread.ofPlatform().daemon().name("diagnostic-script-output").start(task));
    }

    private static Cleanup terminate(LinkedHashSet<ProcessHandle> owned) {
        var order = new ArrayList<>(owned);
        // Stop the parent first to prevent new launches, then stop the descendants already observed.
        for (var handle : order.reversed()) {
            if (handle.isAlive()) handle.destroyForcibly();
        }
        boolean interrupted = false;
        long deadline = System.nanoTime() + CLEANUP_BUDGET.toNanos();
        while (order.stream().anyMatch(ProcessHandle::isAlive) && System.nanoTime() < deadline) {
            try { Thread.sleep(25); }
            catch (InterruptedException ignored) { interrupted = true; }
        }
        return new Cleanup(order.stream().filter(ProcessHandle::isAlive).map(ProcessHandle::pid).toList(), interrupted);
    }

    private static boolean outputContains(Path output, String prefix) throws IOException {
        try (var stream = Files.newInputStream(output)) {
            return new String(stream.readNBytes(EVIDENCE_BYTES), StandardCharsets.UTF_8)
                    .lines().anyMatch(line -> line.startsWith(prefix));
        }
    }

    private static AssertionError retainFailure(List<String> command, Path work, Path evidenceRoot, String stage,
                                                Duration budget, long launchMillis, long elapsedMillis, Integer exit,
                                                String state, List<Long> observed, List<Long> alive, Throwable cause) {
        String summary = stage + " " + state + " / exit=" + exit + " / live owned processes=" + alive;
        try {
            Path directory = Files.createTempDirectory(Files.createDirectories(evidenceRoot), stage + "-");
            var receipt = new LinkedHashMap<String, Object>();
            receipt.put("schemaVersion", 1);
            receipt.put("scope", "CONTROLLED_SCRIPT_FIXTURE");
            receipt.put("stage", stage);
            receipt.put("executable", command.getFirst());
            receipt.put("budgetMillis", budget.toMillis());
            receipt.put("cleanupBudgetMillis", CLEANUP_BUDGET.toMillis());
            receipt.put("drainBudgetMillis", DRAIN_BUDGET.toMillis());
            receipt.put("launchMillis", launchMillis);
            receipt.put("elapsedMillis", elapsedMillis);
            receipt.put("state", state);
            receipt.put("timedOut", state.equals("TIMED_OUT"));
            receipt.put("exitCode", exit);
            receipt.put("observedDescendants", observed);
            receipt.put("aliveAfterCleanup", alive);
            if (cause != null) receipt.put("cause", cause.toString());
            var artifacts = new ArrayList<Artifact>();
            try (var files = Files.list(work)) {
                var candidates = files.filter(path -> {
                    String name = path.getFileName().toString();
                    return name.equals(STDOUT) || name.equals(STDERR) || NATIVE_EVIDENCE.matcher(name).matches();
                }).filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)).sorted().limit(11).toList();
                for (Path file : candidates) artifacts.add(copyEvidence(file, directory));
            }
            receipt.put("artifacts", artifacts);
            Path manifest = directory.resolve("failure.json");
            new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(manifest.toFile(), receipt);
            return new AssertionError(summary + " / evidence=" + manifest, cause);
        } catch (IOException | RuntimeException recordingFailure) {
            var failure = new AssertionError(summary + " / evidence recording failed at " + evidenceRoot, cause);
            failure.addSuppressed(recordingFailure);
            return failure;
        }
    }

    private record Artifact(String file, int retainedBytes, boolean truncated, String sha256) { }

    private static Artifact copyEvidence(Path source, Path directory) throws IOException {
        byte[] retained;
        boolean truncated;
        try (var input = Files.newInputStream(source)) {
            retained = input.readNBytes(EVIDENCE_BYTES);
            truncated = input.read() != -1;
        }
        String name = source.getFileName().toString();
        Files.write(directory.resolve(name), retained);
        try {
            String sha256 = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(retained));
            return new Artifact(name, retained.length, truncated, sha256);
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException(unavailable);
        }
    }

    private static long millisSince(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }
}
