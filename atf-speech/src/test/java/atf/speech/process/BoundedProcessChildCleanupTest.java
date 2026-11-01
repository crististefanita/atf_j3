package atf.speech.process;

import atf.speech.SpeechFailure;
import atf.speech.whisper.ProcessProbe;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class BoundedProcessChildCleanupTest {
    @TempDir Path temporary;
    private List<String> command(String... arguments) {
        String java = Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString();
        var command = new ArrayList<>(List.of(java, "-Xmx32m", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1", "-cp", System.getProperty("java.class.path"), ProcessProbe.class.getName()));
        command.addAll(List.of(arguments)); return command;
    }
    @Test void deadlineAfterChildReadinessStillKillsTheRealObservedProcessTree() throws Exception {
        Path pid = temporary.resolve("child.pid"); long began = System.nanoTime(); var childReady = new AtomicBoolean();
        var process = new BoundedProcess(name -> false, () -> {
            if (Files.isRegularFile(pid)) childReady.set(true);
            // Test-only monotonic clock: exercise timeout after the real child exists.
            // The wall guard bounds a broken fixture; it cannot turn missing readiness into PASS.
            return childReady.get() || System.nanoTime() - began > Duration.ofSeconds(10).toNanos() ? Duration.ofSeconds(2).toNanos() : 0;
        });
        var failure = assertThrows(SpeechFailure.class, () -> process.run(command("child", pid.toString()), temporary, Duration.ofSeconds(2), 4096));
        assertEquals(SpeechFailure.Kind.TIMEOUT, failure.kind()); assertTrue(childReady.get(), "Real child readiness is required to exercise tree cleanup");
        assertFalse(ProcessHandle.of(Long.parseLong(Files.readString(pid))).map(ProcessHandle::isAlive).orElse(false));
    }
    @Test void productionClockStillEnforcesTheRealDeadlineWithoutAChildStartupAssumption() {
        long began = System.nanoTime();
        var failure = assertThrows(SpeechFailure.class, () -> new BoundedProcess().run(command("sleep"), temporary, Duration.ofMillis(150), 4096));
        assertEquals(SpeechFailure.Kind.TIMEOUT, failure.kind());
        assertTrue(Duration.ofNanos(System.nanoTime() - began).compareTo(Duration.ofSeconds(5)) < 0, "Real deadline plus bounded cleanup / no ready-child assumption");
    }
}
