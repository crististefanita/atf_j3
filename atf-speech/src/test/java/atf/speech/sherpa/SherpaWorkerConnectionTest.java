package atf.speech.sherpa;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.*;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SherpaWorkerConnectionTest {
    @TempDir Path temporary;
    private List<String> command(String mode) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString();
        return List.of(java, "-Xmx64m", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1", "-cp",
                Path.of(FakeSherpaWorker.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString(), FakeSherpaWorker.class.getName(), mode);
    }
    @ParameterizedTest @ValueSource(strings = {"wrong-sequence", "foreign-session", "truncated", "duplicate", "invalid-utf8", "overflow", "stderr-overflow"})
    void malformedForeignAndOverBudgetResponsesCannotBecomeSuccess(String mode) throws Exception {
        var settings = SherpaTestProfiles.settings(temporary); Path run = Files.createDirectory(temporary.resolve("worker"));
        try (var connection = new SherpaWorkerConnection(settings, run, command(mode))) {
            var failure = assertThrows(SpeechFailure.class, () -> connection.exchange("OPEN", "session-a", 0, ""));
            assertNotEquals(SpeechFailure.Kind.TIMEOUT, failure.kind(), "A negative protocol reply must execute, not time out during fake-worker initialization");
            assertThrows(SpeechFailure.class, () -> connection.exchange("OPEN", "session-a", 0, ""));
        }
        assertTrue(Files.readString(run.resolve("worker.stderr.log")).contains("diagnostic-before-OPEN"));
        Path renamed = run.resolveSibling("released-cwd"); Files.move(run, renamed); assertTrue(Files.isDirectory(renamed));
    }
    @Test void requestTimeoutPreservesPartialDiagnosticsAndDoesNotReplay() throws Exception {
        var settings = SherpaTestProfiles.settings(temporary); Path run = Files.createDirectory(temporary.resolve("worker"));
        try (var connection = new SherpaWorkerConnection(settings, run, command("stall"))) {
            var failure = assertThrows(SpeechFailure.class, () -> connection.exchange("OPEN", "session-a", 0, ""));
            assertEquals(SpeechFailure.Kind.TIMEOUT, failure.kind()); assertTrue(failure.getMessage().contains("OPEN #1"));
            assertThrows(SpeechFailure.class, () -> connection.exchange("OPEN", "session-a", 0, ""));
        }
        assertEquals(1, Files.readString(run.resolve("worker.stderr.log")).lines().filter(line -> line.equals("diagnostic-before-OPEN")).count());
    }
    @Test void startupTimeoutCannotReturnAnOwner() throws Exception {
        var settings = SherpaTestProfiles.change(SherpaTestProfiles.settings(temporary), "startupTimeoutMillis", 150);
        Path run = Files.createDirectory(temporary.resolve("worker"));
        assertEquals(SpeechFailure.Kind.TIMEOUT, assertThrows(SpeechFailure.class, () -> new SherpaWorkerConnection(settings, run, command("startup-stall"))).kind());
        Files.move(run, run.resolveSibling("closed-startup"));
    }
    @Test void interruptIsPreservedAndCleanupFinishes() throws Exception {
        var settings = SherpaTestProfiles.settings(temporary); Path run = Files.createDirectory(temporary.resolve("worker"));
        try (var connection = new SherpaWorkerConnection(settings, run, command("stall"))) {
            Thread.currentThread().interrupt();
            try {
                assertEquals(SpeechFailure.Kind.INTERRUPTED, assertThrows(SpeechFailure.class, () -> connection.exchange("OPEN", "session-a", 0, "")).kind());
                assertTrue(Thread.currentThread().isInterrupted());
            } finally { Thread.interrupted(); }
        }
    }
    @Test void normalCloseIsExplicitAndIdempotent() throws Exception {
        Path run = Files.createDirectory(temporary.resolve("worker"));
        var connection = new SherpaWorkerConnection(SherpaTestProfiles.settings(temporary), run, command("normal"));
        connection.exchange("OPEN", "a", 0, ""); connection.exchange("CANCEL", "a", 0, ""); connection.close(); connection.close();
        assertTrue(Files.readString(run.resolve("worker.stderr.log")).contains("diagnostic-before-CLOSE"));
    }
    @Test void startupExitRetainsTheLastObservedPhaseAndItsCause() throws Exception {
        Path run = Files.createDirectory(temporary.resolve("worker"));
        var failure = assertThrows(SpeechFailure.class, () -> new SherpaWorkerConnection(SherpaTestProfiles.settings(temporary), run, command("startup-phase-exit")));
        assertEquals(SpeechFailure.Kind.PROCESS_EXIT, failure.kind()); assertTrue(failure.getMessage().contains("VERIFYING_ENCODER at worker elapsed ns 123"));
        assertNotNull(failure.getCause()); Files.move(run, run.resolveSibling("released-startup"));
    }
    @Test void missingRuntimeCannotReturnAnOwnerOrLeaveAnIoExecutorActive() throws Exception {
        Path run = Files.createDirectory(temporary.resolve("worker"));
        var failure = assertThrows(SpeechFailure.class, () -> new SherpaWorkerConnection(SherpaTestProfiles.settings(temporary), run, List.of(run.resolve("missing.exe").toString())));
        assertEquals(SpeechFailure.Kind.PROCESS_START, failure.kind()); Files.move(run, run.resolveSibling("released-runtime"));
    }
    @Test void lateDiagnosticOverflowCannotBecomeASuccessfulClose() throws Exception {
        Path run = Files.createDirectory(temporary.resolve("worker"));
        var connection = new SherpaWorkerConnection(SherpaTestProfiles.settings(temporary), run, command("close-stderr-overflow"));
        var failure = assertThrows(java.io.IOException.class, connection::close);
        assertTrue(hasOutputLimit(failure), "The original diagnostic-budget failure must survive close/termination races");
        connection.close(); Files.move(run, run.resolveSibling("released-close"));
    }
    private static boolean hasOutputLimit(Throwable failure) {
        if (failure instanceof SpeechFailure typed && typed.kind() == SpeechFailure.Kind.OUTPUT_LIMIT) return true;
        if (failure.getCause() != null && hasOutputLimit(failure.getCause())) return true;
        for (var suppressed : failure.getSuppressed()) if (hasOutputLimit(suppressed)) return true;
        return false;
    }
}
