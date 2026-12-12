package atf.speech.capture.live;

import java.nio.file.Path;
import java.util.Objects;

/** Explicit bounded device request. Constructing it never opens a device. */
public record CaptureSettings(Source source, String endpointId, Role role, Path workDirectory,
                              int frameSamples, int queueSamples, int nativeBufferMillis, int maximumWallMillis,
                              int startupTimeoutMillis, int stopTimeoutMillis) {
    private static final String PROCESS_PREFIX = "process:";
    public enum Source { MICROPHONE, SYSTEM_LOOPBACK }
    public enum Role { CONSOLE, MULTIMEDIA, COMMUNICATIONS }
    public CaptureSettings {
        Objects.requireNonNull(source); Objects.requireNonNull(endpointId); Objects.requireNonNull(role);
        if (!Objects.requireNonNull(workDirectory).isAbsolute() || endpointId.length() > 4096 || endpointId.indexOf('\0') >= 0
                || frameSamples < 160 || frameSamples > 16000 || queueSamples < frameSamples || queueSamples > 960000
                || nativeBufferMillis < 20 || nativeBufferMillis > 1000 || maximumWallMillis < 1000 || maximumWallMillis > 3600000 || startupTimeoutMillis < 100 || startupTimeoutMillis > 60000
                || stopTimeoutMillis < 100 || stopTimeoutMillis > 30000)
            throw new IllegalArgumentException("Invalid explicit capture request or budgets");
        if (endpointId.startsWith(PROCESS_PREFIX)) {
            String pid = endpointId.substring(PROCESS_PREFIX.length());
            if (source != Source.SYSTEM_LOOPBACK || !pid.matches("[1-9][0-9]{0,9}"))
                throw new IllegalArgumentException("Process loopback requires SYSTEM_LOOPBACK and a positive PID");
            Integer.parseInt(pid);
        }
        workDirectory = workDirectory.normalize();
    }
    public int renderProcessId() {
        return endpointId.startsWith(PROCESS_PREFIX) ? Integer.parseInt(endpointId.substring(PROCESS_PREFIX.length())) : 0;
    }
    public static CaptureSettings defaults(Source source, Path workDirectory) {
        return new CaptureSettings(source, "", Role.CONSOLE, workDirectory, 2560, 32000, 100, 60000, 10000, 5000);
    }
    public static CaptureSettings load(Path path) throws java.io.IOException {
        return atf.speech.configuration.StrictProfileReader.read(path, CaptureSettings.class, "device capture");
    }
}
