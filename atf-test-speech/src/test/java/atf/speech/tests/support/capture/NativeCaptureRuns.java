package atf.speech.tests.support.capture;

import atf.speech.capture.live.windows.WindowsPcmSource;
import atf.speech.capture.live.*;
import java.nio.file.Path;
import java.util.concurrent.*;

/** Explicit native smoke support only. Hardware is never touched unless the caller's opt-in gate executes. */
public final class NativeCaptureRuns {
    private NativeCaptureRuns() { }
    public static CaptureSettings settings(CaptureSettings.Source source) throws Exception {
        String key = source == CaptureSettings.Source.MICROPHONE ? "atf.speech.capture.microphone.config" : "atf.speech.capture.system.config";
        String path = System.getProperty(key); if (path == null) throw new IllegalArgumentException("Explicit source profile required: " + key);
        var settings = CaptureSettings.load(Path.of(path));
        if (settings.source() != source) throw new IllegalArgumentException("Capture profile belongs to another source");
        return settings;
    }
    public static AutoCloseable stopAfter(WindowsPcmSource source, long milliseconds) {
        var clock = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().daemon().name("capture-smoke-stop").factory());
        clock.schedule(() -> { try { source.stop(); } catch (Exception failure) { try { source.close(); } catch (Exception cleanup) { failure.addSuppressed(cleanup); } } }, milliseconds, TimeUnit.MILLISECONDS);
        return () -> { clock.shutdownNow(); clock.awaitTermination(2, TimeUnit.SECONDS); };
    }
}
