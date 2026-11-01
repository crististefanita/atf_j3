package atf.speech.sherpa;

import atf.speech.SpeechFailure;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.yaml.snakeyaml.LoaderOptions;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/** Bounded JSONL exchange with a persistent owned child; any protocol uncertainty poisons the connection. */
final class SherpaWorkerConnection implements WorkerChannel {
    private final SherpaSettings settings;
    private final Process process;
    // Java 21 Windows pipe I/O can pin carriers; each persistent owner has dedicated bounded I/O threads.
    private final ExecutorService reader = Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().name("sherpa-stdout").factory());
    private final AtomicReference<IOException> drainFailure = new AtomicReference<>();
    private final Thread drain;
    private final Duration readyWall;
    private volatile boolean closed;
    private long sequence;

    static SherpaWorkerConnection start(SherpaSettings settings, Path directory) throws IOException {
        Path configuration = directory.resolve("worker-settings.json");
        WorkerProtocol.mapper().writerWithDefaultPrettyPrinter().writeValue(configuration.toFile(), settings);
        Path nativeDirectory = Files.createDirectory(directory.resolve("native"));
        var paths = new LinkedHashSet<String>();
        for (Class<?> type : List.of(SherpaWorkerMain.class, ObjectMapper.class, JsonFactory.class, JsonProperty.class, YAMLFactory.class, LoaderOptions.class)) {
            try { paths.add(Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString()); }
            catch (java.net.URISyntaxException failure) { throw new IOException("Invalid worker classpath", failure); }
        }
        paths.add(settings.file(SherpaSettings.Artifact.SDK)); paths.add(settings.file(SherpaSettings.Artifact.NATIVE));
        String executable = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win") ? "java.exe" : "java";
        var command = List.of(Path.of(System.getProperty("java.home"), "bin", executable).toString(), "-Xmx256m", "-XX:ActiveProcessorCount=" + settings.threads(),
                "-Dfile.encoding=UTF-8", "-Djava.io.tmpdir=" + nativeDirectory, "-cp", String.join(File.pathSeparator, paths), SherpaWorkerMain.class.getName(), configuration.toString());
        WorkerProtocol.mapper().writerWithDefaultPrettyPrinter().writeValue(directory.resolve("worker-command.json").toFile(), command);
        return new SherpaWorkerConnection(settings, directory, command);
    }

    SherpaWorkerConnection(SherpaSettings settings, Path directory, List<String> command) throws IOException {
        this.settings = settings; long began = System.nanoTime();
        process = new ProcessBuilder(command).directory(directory.toFile()).start();
        drain = Thread.ofPlatform().daemon().name("sherpa-stderr").start(() -> diagnostics(directory.resolve("worker.stderr.log")));
        Duration ready;
        try {
            var reply = read(settings.startupTimeoutMillis());
            validate(reply, "READY", "", 0);
            ready = Duration.ofNanos(System.nanoTime() - began);
        } catch (IOException failure) { abortPreserving(failure); throw failure; }
        readyWall = ready;
    }

    @Override public synchronized WorkerProtocol.Reply exchange(String type, String sessionId, long firstSample, String pcm) throws IOException {
        if (closed) throw new SpeechFailure(SpeechFailure.Kind.PROCESS_EXIT, "Worker is closed or invalid; audio cannot be replayed");
        try {
            var request = new WorkerProtocol.Request(1, type, ++sequence, sessionId, firstSample, pcm);
            byte[] encoded = (WorkerProtocol.mapper().writeValueAsString(request) + "\n").getBytes(StandardCharsets.UTF_8);
            if (encoded.length > settings.maxMessageBytes()) throw new SpeechFailure(SpeechFailure.Kind.OUTPUT_LIMIT, "Worker request exceeds byte budget");
            // The bounded request and response share one deadline, including a blocked pipe write.
            var operation = reader.submit(() -> {
                process.getOutputStream().write(encoded); process.getOutputStream().flush();
                return parseLine();
            });
            var reply = await(operation, settings.requestTimeoutMillis());
            validate(reply, type, sessionId, sequence);
            return reply;
        } catch (IOException failure) { abortPreserving(failure); throw failure; }
    }

    private WorkerProtocol.Reply read(int timeout) throws IOException { return await(reader.submit(this::parseLine), timeout); }
    private WorkerProtocol.Reply parseLine() throws IOException {
        try {
            String line = WorkerProtocol.line(process.getInputStream(), settings.maxMessageBytes());
            return WorkerProtocol.mapper().readValue(line, WorkerProtocol.Reply.class);
        }
        catch (SpeechFailure | EOFException failure) { throw failure; }
        catch (IOException failure) { throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Invalid worker JSON reply", failure); }
    }
    private <T> T await(Future<T> operation, int timeout) throws IOException {
        try { T value = operation.get(timeout, TimeUnit.MILLISECONDS); if (drainFailure.get() != null) throw drainFailure.get(); return value; }
        catch (InterruptedException failure) {
            operation.cancel(true); Thread.currentThread().interrupt();
            throw new SpeechFailure(SpeechFailure.Kind.INTERRUPTED, "Streaming exchange interrupted; no replay", failure);
        } catch (TimeoutException failure) {
            operation.cancel(true); throw new SpeechFailure(SpeechFailure.Kind.TIMEOUT, "Streaming exchange deadline expired; no replay", failure);
        } catch (ExecutionException failure) {
            if (drainFailure.get() != null) throw drainFailure.get();
            if (failure.getCause() instanceof SpeechFailure typed) throw typed;
            throw new SpeechFailure(SpeechFailure.Kind.PROCESS_EXIT, "Worker ended without a valid reply", failure.getCause());
        }
    }
    private void validate(WorkerProtocol.Reply reply, String type, String sessionId, long expectedSequence) throws IOException {
        if (reply.version() != 1 || !type.equals(reply.type()) || reply.sequence() != expectedSequence || !sessionId.equals(reply.sessionId())
                || reply.processedSamples() < 0 || reply.raw() == null || reply.formatted() == null || reply.raw().length() > settings.maxTextCharacters()
                || reply.formatted().length() > settings.maxTextCharacters() || reply.inferenceNanos() < 0 || reply.formattingNanos() < 0)
            throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Foreign, stale or invalid worker reply");
    }
    private void diagnostics(Path path) {
        try (var input = process.getErrorStream(); var output = Files.newOutputStream(path)) {
            byte[] buffer = new byte[4096]; long count = 0;
            for (int size; (size = input.read(buffer)) >= 0;) {
                int keep = (int)Math.min(size, Math.max(0, settings.maxDiagnosticBytes() - count));
                output.write(buffer, 0, keep); output.flush(); count += size;
                if (count > settings.maxDiagnosticBytes()) {
                    drainFailure.compareAndSet(null, new SpeechFailure(SpeechFailure.Kind.OUTPUT_LIMIT, "Worker diagnostic byte budget exceeded"));
                    process.destroyForcibly(); break;
                }
            }
        } catch (IOException failure) { if (!closed) drainFailure.compareAndSet(null, failure); }
    }
    @Override public Duration readyWall() { return readyWall; }
    private void abortPreserving(IOException primary) {
        abort();
        IOException diagnostic = drainFailure.get();
        if (diagnostic != null && diagnostic != primary) primary.addSuppressed(diagnostic);
    }
    @Override public void abort() {
        closed = true;
        boolean interrupted = Thread.interrupted();
        process.descendants().forEach(ProcessHandle::destroyForcibly); process.destroyForcibly();
        var terminated = CompletableFuture.runAsync(() -> {
            try { process.waitFor(); } catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new CompletionException(failure); }
        }, task -> Thread.ofPlatform().daemon().name("sherpa-termination").start(task));
        try {
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (!terminated.isDone() && System.nanoTime() < deadline) {
                try { terminated.get(Math.max(1, deadline - System.nanoTime()), TimeUnit.NANOSECONDS); }
                catch (InterruptedException failure) { interrupted = true; }
                catch (ExecutionException | TimeoutException failure) { drainFailure.compareAndSet(null, new IOException("Worker termination cleanup failed", failure)); break; }
            }
            try { drain.join(1000); } catch (InterruptedException failure) { interrupted = true; }
        } finally { reader.shutdownNow(); if (interrupted) Thread.currentThread().interrupt(); }
    }
    @Override public void close() throws IOException {
        if (closed) return;
        try {
            exchange("CLOSE", "", 0, "");
            if (!process.waitFor(2, TimeUnit.SECONDS) || process.exitValue() != 0)
                throw new SpeechFailure(SpeechFailure.Kind.PROCESS_EXIT, "Worker did not close cleanly");
        } catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new IOException("Worker close interrupted", failure); }
        finally { abort(); }
    }
}
