package atf.speech.sherpa;

import atf.speech.streaming.partial.StreamTextPatch;
import atf.speech.sherpa.text.FinalTextIntegrity;
import atf.speech.*;
import atf.speech.capture.PcmFrame;
import atf.speech.streaming.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;

/** Invocation-owned PCM, revisions and terminal receipt. A cancelled/failed prefix never becomes Transcript. */
final class SherpaStreamSession implements SpeechStreamSession {
    private enum State { OPEN, FINAL, CANCELLED, FAILED }
    private final SherpaStreamEngine engine;
    private final SherpaSettings settings;
    private final WorkerChannel channel;
    private final Path directory;
    private final Path receiptPath;
    private final String id = UUID.randomUUID().toString(), profileSha256;
    private final OutputStream pcm;
    private final long began = System.nanoTime();
    private State state = State.OPEN;
    private long processed, offered, revision, artifactBytes;
    private int frames;
    private Duration firstPartial;
    private String previousLoggedText = "";

    SherpaStreamSession(SherpaStreamEngine engine, SherpaSettings settings, WorkerChannel channel, Path engineDirectory, String profileSha256) throws IOException {
        this.engine = engine; this.settings = settings; this.channel = channel; this.profileSha256 = profileSha256;
        directory = Files.createDirectory(engineDirectory.resolve("session-" + id));
        receiptPath = directory.resolve("stream-receipt.json");
        pcm = Files.newOutputStream(directory.resolve("stream-input.pcm"), StandardOpenOption.CREATE_NEW);
    }
    @Override public Optional<DiagnosticReference> diagnosticReference() {
        return Optional.of(new DiagnosticReference(id, receiptPath));
    }
    void begin() throws IOException {
        var reply = channel.exchange("OPEN", id, 0, "");
        if (reply.processedSamples() != 0 || !reply.raw().isEmpty() || !reply.formatted().isEmpty()) throw invalid("OPEN returned unexpected audio/text");
    }
    private void requireOpen() {
        engine.requireOpen(); if (state != State.OPEN) throw new IllegalStateException("Stream already terminal: " + state);
    }
    @Override public synchronized StreamUpdate accept(PcmFrame frame) throws IOException {
        requireOpen(); Objects.requireNonNull(frame);
        try {
            if (frame.firstSample() != processed || frame.sampleCount() > settings.maxFrameSamples()
                    || processed > settings.maxSessionSamples() - frame.sampleCount()) throw invalid("Discontinuous or over-budget stream frame");
            if (frames >= settings.maxFrames()) throw new SpeechFailure(SpeechFailure.Kind.OUTPUT_LIMIT, "Stream frame budget exceeded");
            byte[] bytes = frame.pcm(); offered += frame.sampleCount(); budget(bytes.length); pcm.write(bytes);
            var reply = channel.exchange("AUDIO", id, frame.firstSample(), Base64.getEncoder().encodeToString(bytes));
            engine.requireOpen();
            if (reply.processedSamples() != frame.endSample() || !reply.formatted().isEmpty()) throw invalid("AUDIO returned a foreign sample count or premature final");
            if (reply.raw().length() > settings.maxTextCharacters()) throw new SpeechFailure(SpeechFailure.Kind.OUTPUT_LIMIT, "Partial transcript exceeds text budget");
            processed = reply.processedSamples(); frames++;
            var update = new StreamUpdate(id, ++revision, StreamUpdate.Kind.PARTIAL, processed, reply.raw(), elapsed());
            if (firstPartial == null && !reply.raw().isBlank()) firstPartial = update.emittedAfterStart();
            event(update); return update;
        } catch (IOException failure) { throw reject(failure); }
    }
    @Override public synchronized StreamingTranscript finish() throws IOException {
        requireOpen(); long flushStarted = System.nanoTime();
        try {
            var reply = channel.exchange("FINISH", id, processed, "");
            engine.requireOpen();
            if (reply.processedSamples() != processed) throw invalid("Final reply does not account for all original audio");
            String text = FinalTextIntegrity.requireFormattingOnly(reply.raw(), reply.formatted());
            if (text.length() > settings.maxTextCharacters() || reply.raw().length() > settings.maxTextCharacters())
                throw new SpeechFailure(SpeechFailure.Kind.OUTPUT_LIMIT, "Final transcript exceeds text budget");
            var update = new StreamUpdate(id, ++revision, StreamUpdate.Kind.FINAL, processed, text, elapsed());
            event(update); pcm.close();
            budget((reply.raw() + text).getBytes(java.nio.charset.StandardCharsets.UTF_8).length);
            Files.writeString(directory.resolve("transcript.raw.txt"), reply.raw()); Files.writeString(directory.resolve("transcript.txt"), text);
            var hashes = new TreeMap<String, String>(); settings.artifacts().forEach((role, file) -> hashes.put(role.name(), file.sha256()));
            var evidence = new StreamEvidence(directory.getParent().getFileName().toString(), id, profileSha256, processed,
                    atf.speech.audio.PcmWaveFile.sha256(directory.resolve("stream-input.pcm")), settings.prefixSamples(), settings.flushSamples(), frames,
                    channel.readyWall(), elapsed(), Duration.ofNanos(System.nanoTime() - flushStarted), Duration.ofNanos(reply.formattingNanos()),
                    Optional.ofNullable(firstPartial), hashes, directory, settings.finalTextMode().name(), settings.modelType().name());
            receipt("FINAL", null, evidence);
            state = State.FINAL; engine.complete(this);
            var transcript = new Transcript(text, new EngineIdentity("sherpa-onnx", settings.engineVersion(), settings.modelName(), EngineIdentity.Origin.LOCAL_INFERENCE));
            return new StreamingTranscript(transcript, reply.raw(), update, evidence);
        } catch (IOException failure) { throw reject(failure); }
    }
    @Override public synchronized void cancel() throws IOException {
        if (state != State.OPEN) return;
        try { channel.exchange("CANCEL", id, processed, ""); pcm.close(); receipt("CANCELLED", null, null); state = State.CANCELLED; engine.complete(this); }
        catch (IOException failure) { throw reject(failure); }
    }
    synchronized void cancelFromOwner() throws IOException {
        if (state == State.OPEN) { pcm.close(); receipt("CANCELLED", "Engine closed before finish", null); state = State.CANCELLED; engine.complete(this); }
    }
    SpeechFailure reject(IOException failure) {
        state = State.FAILED; engine.invalidate(); channel.abort(); engine.complete(this);
        try { pcm.close(); } catch (IOException cleanup) { failure.addSuppressed(cleanup); }
        try { receipt("FAILED", failure.toString(), null); } catch (IOException diagnostic) { failure.addSuppressed(diagnostic); }
        return new SpeechFailure(failure instanceof SpeechFailure typed ? typed.kind() : SpeechFailure.Kind.IO,
                failure.getMessage() + "; stream artifacts: " + directory, failure, directory);
    }
    private void event(StreamUpdate update) throws IOException {
        var value = new LinkedHashMap<String, Object>();
        value.put("sessionId", id);
        value.put("revision", update.revision());
        value.put("kind", update.kind().name());
        value.put("processedSamples", update.processedSamples());
        value.put("emittedNanos", update.emittedAfterStart().toNanos());
        boolean partial = update.kind() == StreamUpdate.Kind.PARTIAL;
        if (partial) {
            var patch = StreamTextPatch.between(previousLoggedText, update.text());
            value.put("textEncoding", "prefix-utf16-v1");
            value.put("textPrefixUtf16", patch.keep());
            value.put("textSuffix", patch.tail());
        } else {
            value.put("text", update.text());
        }
        byte[] line = (WorkerProtocol.mapper().writeValueAsString(value) + "\n").getBytes(StandardCharsets.UTF_8);
        budget(line.length);
        Files.write(directory.resolve("stream-events.jsonl"), line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        if (partial) previousLoggedText = update.text();
    }

    private void receipt(String status, String diagnostic, StreamEvidence evidence) throws IOException {
        var value = new LinkedHashMap<String, Object>();
        value.put("schemaVersion", 1); value.put("status", status); value.put("sessionId", id); value.put("profileSha256", profileSha256);
        value.put("offeredSamples", offered); value.put("processedSamples", processed); value.put("frames", frames); value.put("revision", revision);
        value.put("prefixSamples", settings.prefixSamples()); value.put("flushSamples", settings.flushSamples()); value.put("sessionWallNanos", elapsed().toNanos());
        value.put("workerDirectory", directory.getParent().toString()); value.put("diagnostic", diagnostic);
        value.put("finalTextMode", settings.finalTextMode().name());
        value.put("modelType", settings.modelType().name());
        if (evidence != null) {
            value.put("pcmSha256", evidence.pcmSha256()); value.put("artifactSha256", evidence.artifactSha256());
            value.put("readyWallNanos", evidence.readyWall().toNanos()); value.put("finalFlushNanos", evidence.finalFlushWall().toNanos());
            value.put("formattingNanos", evidence.formattingWall().toNanos()); value.put("firstPartialNanos", firstPartial == null ? null : firstPartial.toNanos());
        }
        WorkerProtocol.mapper().writerWithDefaultPrettyPrinter().writeValue(receiptPath.toFile(), value);
    }
    private Duration elapsed() { return Duration.ofNanos(System.nanoTime() - began); }
    private void budget(long extra) throws SpeechFailure {
        if (extra > settings.maxArtifactBytes() - artifactBytes) throw new SpeechFailure(SpeechFailure.Kind.OUTPUT_LIMIT, "Stream artifact byte budget exceeded");
        artifactBytes += extra;
    }
    private SpeechFailure invalid(String message) { return new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, message); }
}
