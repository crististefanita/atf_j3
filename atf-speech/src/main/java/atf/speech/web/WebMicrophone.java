package atf.speech.web;

import atf.speech.SpeechFailure;
import atf.speech.capture.PcmFrame;
import atf.speech.streaming.SpeechStreamEngine;
import atf.speech.streaming.SpeechStreamSession;
import atf.speech.streaming.partial.StreamTextPatch;
import atf.speech.streaming.StreamUpdate;

import java.io.IOException;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Owns the single browser stream, its PCM acknowledgements and the lease on an idle session. */
final class WebMicrophone implements AutoCloseable {
    static final int SAMPLE_RATE = 16_000;
    private static final Logger LOG = Logger.getLogger(WebMicrophone.class.getName());

    @FunctionalInterface
    interface EngineFactory { SpeechStreamEngine open() throws IOException; }

    static final class Rejected extends IOException {
        final int status;
        Rejected(int status, String code) { super(code); this.status = status; }
    }

    private final EngineFactory factory;
    private final int frameSamples;
    private final long sessionSamples;
    private final int maxFrames;
    private final long idleNanos;
    private final ScheduledExecutorService reaper;
    private SpeechStreamEngine engine;
    private Session active;
    private boolean closed;

    WebMicrophone(EngineFactory factory, int frameSamples, long sessionSamples, int maxFrames, Duration idle) {
        this.factory = factory;
        this.frameSamples = Math.min(3200, frameSamples);
        this.sessionSamples = sessionSamples;
        this.maxFrames = maxFrames;
        idleNanos = idle.toNanos();
        reaper = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().daemon().name("speech-web-mic-idle").factory());
        reaper.scheduleWithFixedDelay(this::expire, 1, 1, TimeUnit.SECONDS);
    }

    int frameBytes() { return frameSamples * 2; }

    synchronized Map<String, Object> start() throws IOException {
        if (closed) throw new Rejected(503, "MIC_DISABLED");
        expire();
        if (active != null) throw new Rejected(409, "MIC_BUSY");
        try {
            if (engine == null) engine = factory.open();
            active = new Session(engine.open());
            return Map.of("id", active.id, "sampleRate", SAMPLE_RATE, "frameSamples", frameSamples);
        } catch (IOException | RuntimeException failure) {
            resetEngine();
            throw failure;
        }
    }

    synchronized Map<String, Object> accept(String id, long offset, byte[] pcm) throws IOException {
        Session session = require(id, offset);
        if (pcm.length == 0 || pcm.length % 2 != 0 || pcm.length > frameBytes()) throw new Rejected(400, "MIC_FRAME");
        if (offset > sessionSamples - pcm.length / 2 || session.frames >= maxFrames) {
            discard();
            throw new Rejected(413, "OUTPUT_LIMIT");
        }
        var frame = new PcmFrame(offset, pcm);
        try {
            var update = session.decoder.accept(frame);
            if (update.kind() != StreamUpdate.Kind.PARTIAL || update.processedSamples() != frame.endSample()) throw invalidAck();
            session.frames++;
            return session.reply(update);
        } catch (IOException | RuntimeException failure) {
            invalidate();
            throw failure;
        }
    }

    synchronized Map<String, Object> finish(String id, long offset) throws IOException {
        Session session = require(id, offset);
        if (offset == 0) {
            discard();
            throw new Rejected(422, "MIC_NO_AUDIO");
        }
        try {
            var update = session.decoder.finish().finalUpdate();
            if (update.processedSamples() != offset) throw invalidAck();
            var reply = session.reply(update);
            active = null;
            return reply;
        } catch (IOException | RuntimeException failure) {
            invalidate();
            throw failure;
        }
    }

    synchronized void cancel(String id) throws Rejected {
        expire();
        if (active == null || !active.id.equals(id)) throw new Rejected(404, "MIC_SESSION");
        discard();
    }

    private Session require(String id, long offset) throws Rejected {
        expire();
        if (active == null || !active.id.equals(id)) throw new Rejected(404, "MIC_SESSION");
        if (active.received != offset) throw new Rejected(409, "MIC_OFFSET");
        return active;
    }

    private synchronized void expire() {
        if (active != null && System.nanoTime() - active.lastActivity >= idleNanos) discard();
    }

    private void discard() {
        Session session = active;
        active = null;
        if (session == null) return;
        try { session.decoder.cancel(); }
        catch (IOException | RuntimeException failure) {
            LOG.log(Level.WARNING, "Could not cancel microphone stream", failure);
            resetEngine();
        }
    }

    private void invalidate() {
        discard();
        resetEngine();
    }

    private void resetEngine() {
        SpeechStreamEngine previous = engine;
        engine = null;
        if (previous == null) return;
        try { previous.close(); }
        catch (IOException | RuntimeException failure) { LOG.log(Level.WARNING, "Could not close microphone engine", failure); }
    }

    @Override public synchronized void close() {
        if (closed) return;
        closed = true;
        reaper.shutdownNow();
        invalidate();
    }

    private static SpeechFailure invalidAck() {
        return new SpeechFailure(SpeechFailure.Kind.IO, "Microphone engine returned an invalid PCM acknowledgement");
    }

    private static final class Session {
        private final SpeechStreamSession decoder;
        private final String id = UUID.randomUUID().toString();
        private long received;
        private int frames;
        private long lastActivity = System.nanoTime();
        private String previous = "";

        private Session(SpeechStreamSession decoder) { this.decoder = decoder; }

        private Map<String, Object> reply(StreamUpdate update) {
            received = update.processedSamples();
            lastActivity = System.nanoTime();
            var reply = new LinkedHashMap<String, Object>();
            reply.put("processedSamples", received);
            reply.put("kind", update.kind().name());
            if (!previous.equals(update.text())) {
                reply.put("patch", StreamTextPatch.between(previous, update.text()));
                previous = update.text();
            }
            return reply;
        }
    }
}
