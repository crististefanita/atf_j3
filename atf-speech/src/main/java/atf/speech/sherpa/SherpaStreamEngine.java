package atf.speech.sherpa;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import atf.speech.streaming.SpeechStreamEngine;
import atf.speech.streaming.SpeechStreamSession;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** One verified, persistent worker. Completed/cancelled sessions reset native state; failed exchanges never replay. */
public final class SherpaStreamEngine implements SpeechStreamEngine {
    private final SherpaSettings settings;
    private final Path directory;
    private final String profileSha256;
    private final WorkerChannel channel;
    private volatile boolean closed;
    private volatile boolean broken;
    private SherpaStreamSession active;

    public SherpaStreamEngine(SherpaSettings settings) throws IOException { this(settings, SherpaWorkerConnection::start); }
    SherpaStreamEngine(SherpaSettings settings, ChannelFactory factory) throws IOException {
        this.settings = Objects.requireNonNull(settings); settings.verify();
        Files.createDirectories(settings.workDirectory()); directory = Files.createTempDirectory(settings.workDirectory(), "sherpa-engine-");
        Path profile = directory.resolve("profile.json");
        WorkerProtocol.mapper().writerWithDefaultPrettyPrinter().writeValue(profile.toFile(), settings);
        profileSha256 = PcmWaveFile.sha256(profile);
        try { channel = factory.start(settings, directory); }
        catch (IOException failure) {
            try { Files.writeString(directory.resolve("startup-failure.txt"), failure.toString()); } catch (IOException diagnostic) { failure.addSuppressed(diagnostic); }
            throw new SpeechFailure(failure instanceof SpeechFailure typed ? typed.kind() : SpeechFailure.Kind.PROCESS_START,
                    "Sherpa worker startup failed / " + failure.getMessage() + "; artifacts: " + directory, failure, directory);
        }
    }
    @Override public synchronized SpeechStreamSession open() throws IOException {
        requireOpen();
        if (active != null) throw new IllegalStateException("Finish or cancel the current stream before opening another");
        var session = new SherpaStreamSession(this, settings, channel, directory, profileSha256);
        try { session.begin(); active = session; return session; }
        catch (IOException failure) { throw session.reject(failure); }
    }
    void requireOpen() { if (closed || broken) throw new IllegalStateException("Sherpa engine is closed or failed; create an explicit new owner"); }
    void invalidate() { broken = true; }
    synchronized void complete(SherpaStreamSession session) { if (active == session) active = null; }
    public Path artifactDirectory() { return directory; }
    @Override public void close() throws IOException {
        SherpaStreamSession session;
        synchronized (this) { if (closed) return; closed = true; session = active; }
        if (session != null) { channel.abort(); session.cancelFromOwner(); }
        else channel.close();
    }
    @FunctionalInterface interface ChannelFactory { WorkerChannel start(SherpaSettings settings, Path directory) throws IOException; }
}
