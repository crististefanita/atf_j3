package atf.speech.media.streaming;

import atf.speech.SpeechFailure;
import atf.speech.capture.*;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.media.FfmpegSettings;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/** Owned streaming PCM pipe. EOF is valid only after a zero decoder exit and complete bounded diagnostics. */
final class FfmpegPcmSource implements PcmFrameSource {
    private final MediaInputSnapshot input;
    private final FfmpegSettings profile;
    private final MediaStreamSettings limits;
    private final Path directory;
    private final Process process;
    private final ExecutorService reader = Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().name("media-pcm").factory());
    private final AtomicReference<IOException> diagnostic = new AtomicReference<>();
    private final Thread drain;
    private final MessageDigest digest;
    private final long began = System.nanoTime(), deadline;
    private long samples;
    private volatile boolean closed;
    private boolean ended;
    private MediaStreamEvidence evidence;

    static FfmpegPcmSource open(Path source, FfmpegSettings profile, MediaStreamSettings limits) throws IOException {
        Files.createDirectories(limits.workDirectory()); Path directory = Files.createTempDirectory(limits.workDirectory(), "media-stream-");
        try {
            var input = MediaInputSnapshot.capture(source, profile, directory);
            Files.writeString(directory.resolve("request.json"), SpeechJsonWriter.write(Map.of("schemaVersion", 1, "kind", "STREAMING_MEDIA",
                    "source", Map.of("original", input.original(), "snapshot", input.file(), "sha256", input.hash(), "bytes", input.bytes(), "format", input.format()),
                    "decoder", profile, "limits", limits)));
            var command = new ArrayList<>(List.of(profile.executable().toString(), "-nostdin", "-hide_banner", "-loglevel", "error",
                    "-protocol_whitelist", "file,pipe"));
            if (limits.paced()) command.addAll(List.of("-readrate", "1"));
            command.addAll(List.of("-f", input.demuxer(), "-i", input.file().toString(), "-map", "0:a:0", "-vn", "-sn", "-dn",
                    "-ac", "1", "-ar", "16000", "-c:a", "pcm_s16le", "-map_metadata", "-1", "-f", "s16le", "pipe:1"));
            Files.writeString(directory.resolve("arguments.json"), SpeechJsonWriter.write(command));
            return new FfmpegPcmSource(input, profile, limits, directory, command);
        } catch (IOException failure) {
            try { Files.writeString(directory.resolve("failure.txt"), failure.toString()); } catch (IOException detail) { failure.addSuppressed(detail); }
            throw new SpeechFailure(failure instanceof SpeechFailure typed ? typed.kind() : SpeechFailure.Kind.IO, "Media stream startup failed", failure, directory);
        }
    }
    FfmpegPcmSource(MediaInputSnapshot input, FfmpegSettings profile, MediaStreamSettings limits, Path directory, List<String> command) throws IOException {
        this.input = input; this.profile = profile; this.limits = limits; this.directory = directory;
        try { digest = MessageDigest.getInstance("SHA-256"); } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
        deadline = began + TimeUnit.SECONDS.toNanos(profile.timeoutSeconds());
        process = new ProcessBuilder(command).directory(directory.toFile()).start();
        drain = Thread.ofPlatform().daemon().name("media-stderr").start(this::drainDiagnostics);
    }
    boolean active() { return !closed && !ended && process.isAlive(); }
    Path directory() { return directory; }
    @Override public Optional<PcmFrame> read() throws IOException {
        if (closed) throw new IllegalStateException("Decoder source closed");
        if (ended) return Optional.empty();
        try {
            byte[] bytes = await(reader.submit(() -> process.getInputStream().readNBytes(limits.frameSamples() * 2)));
            if ((bytes.length & 1) != 0) throw failure(SpeechFailure.Kind.INVALID_OUTPUT, "Odd PCM byte count");
            if (bytes.length == 0) {
                int exit = await(reader.submit(() -> process.waitFor()));
                drain.join(Math.max(1, remainingMillis()));
                if (drain.isAlive()) throw failure(SpeechFailure.Kind.TIMEOUT, "Decoder diagnostics did not finish");
                if (diagnostic.get() != null) throw diagnostic.get();
                if (exit != 0 || samples == 0) throw failure(SpeechFailure.Kind.PROCESS_EXIT, "Decoder failed or no first audio track was produced");
                evidence = new MediaStreamEvidence(directory, input.original(), input.file(), input.hash(), input.bytes(), input.format(), profile.version(),
                        profile.sha256(), limits.paced(), samples, HexFormat.of().formatHex(digest.digest()), Duration.ofNanos(System.nanoTime() - began));
                Files.writeString(directory.resolve("decoder-receipt.json"), SpeechJsonWriter.write(Map.of("schemaVersion", 1, "status", "DECODER_COMPLETE", "evidence", evidence)));
                ended = true; return Optional.empty();
            }
            if (samples > limits.maximumSamples() - bytes.length / 2) throw failure(SpeechFailure.Kind.OUTPUT_LIMIT, "Decoded PCM sample budget exceeded");
            var frame = new PcmFrame(samples, bytes); digest.update(bytes); samples = frame.endSample(); return Optional.of(frame);
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt(); throw reject(new SpeechFailure(SpeechFailure.Kind.INTERRUPTED, "Media stream interrupted", failure));
        } catch (IOException failure) { throw reject(failure); }
    }
    MediaStreamEvidence evidence() { if (!ended) throw new IllegalStateException("Decoder has no completed evidence"); return evidence; }
    private long remainingMillis() throws SpeechFailure {
        long left = deadline - System.nanoTime();
        if (left <= 0) throw failure(SpeechFailure.Kind.TIMEOUT, "Streaming decoder deadline expired");
        return Math.max(1, TimeUnit.NANOSECONDS.toMillis(left));
    }
    private <T> T await(Future<T> future) throws IOException, InterruptedException {
        try {
            T value = future.get(remainingMillis(), TimeUnit.MILLISECONDS);
            if (diagnostic.get() != null) throw diagnostic.get(); return value;
        } catch (TimeoutException failure) { future.cancel(true); throw failure(SpeechFailure.Kind.TIMEOUT, "Streaming PCM read/exit deadline expired"); }
        catch (ExecutionException failure) {
            if (diagnostic.get() != null) throw diagnostic.get();
            throw new IOException("Decoder pipe failed", failure.getCause());
        }
    }
    private void drainDiagnostics() {
        try (var from = process.getErrorStream(); var to = Files.newOutputStream(directory.resolve("decoder.stderr.log"))) {
            byte[] bytes = new byte[4096]; long total = 0;
            for (int count; (count = from.read(bytes)) >= 0;) {
                int keep = (int)Math.min(count, Math.max(0, limits.maximumDiagnosticBytes() - total));
                to.write(bytes, 0, keep); to.flush(); total += count;
                if (total > limits.maximumDiagnosticBytes()) { diagnostic.compareAndSet(null, failure(SpeechFailure.Kind.OUTPUT_LIMIT, "Decoder stderr budget exceeded")); process.destroyForcibly(); return; }
            }
        } catch (IOException failure) { if (!closed) diagnostic.compareAndSet(null, failure); }
    }
    private SpeechFailure reject(IOException cause) {
        try { close(); } catch (IOException cleanup) { if (cleanup != cause) cause.addSuppressed(cleanup); }
        if (diagnostic.get() != null && diagnostic.get() != cause) cause.addSuppressed(diagnostic.get());
        try { Files.writeString(directory.resolve("failure.txt"), cause.toString()); } catch (IOException detail) { cause.addSuppressed(detail); }
        try { Files.writeString(directory.resolve("decoder-receipt.json"), SpeechJsonWriter.write(Map.of("schemaVersion", 1,
                "status", "FAILED", "decodedSamples", samples, "diagnostic", cause.toString()))); }
        catch (IOException detail) { cause.addSuppressed(detail); }
        return new SpeechFailure(cause instanceof SpeechFailure typed ? typed.kind() : SpeechFailure.Kind.IO, "Media stream rejected; artifacts: " + directory, cause, directory);
    }
    private SpeechFailure failure(SpeechFailure.Kind kind, String message) { return new SpeechFailure(kind, message); }
    @Override public void close() throws IOException {
        if (closed) return; closed = true; boolean interrupted = Thread.interrupted(); IOException problem = null;
        process.descendants().forEach(ProcessHandle::destroyForcibly); if (process.isAlive()) process.destroyForcibly();
        var exited = CompletableFuture.supplyAsync(() -> {
            try { return process.waitFor(); } catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new CompletionException(failure); }
        }, task -> Thread.ofPlatform().daemon().name("media-exit").start(task));
        try { exited.get(2, TimeUnit.SECONDS); drain.join(1000); }
        catch (InterruptedException failure) { interrupted = true; problem = new IOException("Decoder cleanup interrupted", failure); }
        catch (ExecutionException | TimeoutException failure) { problem = new IOException("Decoder cleanup failed", failure); }
        finally { reader.shutdownNow(); if (interrupted) Thread.currentThread().interrupt(); }
        if (!ended) {
            try { Files.writeString(directory.resolve("decoder-receipt.json"), SpeechJsonWriter.write(Map.of("schemaVersion", 1, "status", "CANCELLED", "decodedSamples", samples))); }
            catch (IOException failure) { if (problem == null) problem = failure; else problem.addSuppressed(failure); }
        }
        if (problem != null) throw problem;
    }
}
