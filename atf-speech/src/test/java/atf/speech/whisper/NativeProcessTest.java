package atf.speech.whisper;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class NativeProcessTest {
    @TempDir Path temporary;
    private List<String> command(String... args) {
        var command = new ArrayList<>(List.of(ProcessProbe.java(),"-cp",System.getProperty("java.class.path"),ProcessProbe.class.getName()));
        command.addAll(List.of(args)); return command;
    }
    @Test void concurrentStdoutAndStderrDoNotHideExitCode() throws Exception {
        var actual = new NativeProcess().run(command("exit"),temporary,Duration.ofSeconds(5),4096);
        assertEquals(7,actual.exit()); assertEquals("stdout",actual.stdout()); assertEquals("stderr",actual.stderr());
    }
    @RepeatedTest(10) void outputOverflowIsAnErrorRatherThanATruncatedSuccess() throws Exception {
        Path directory = Files.createDirectory(temporary.resolve("native-cwd"));
        assertEquals(SpeechFailure.Kind.OUTPUT_LIMIT,assertThrows(SpeechFailure.class,
                () -> new NativeProcess().run(command("flood"),directory,Duration.ofSeconds(5),4096)).kind());
        assertDoesNotThrow(() -> Files.delete(directory), "Native working directory must be released before return");
    }
    @Test void missingExecutableHasAStartCategoryAndOriginalCause() {
        var failure = assertThrows(SpeechFailure.class, () -> new NativeProcess().run(List.of(temporary.resolve("missing.exe").toString()),temporary,Duration.ofSeconds(1),4096));
        assertEquals(SpeechFailure.Kind.PROCESS_START, failure.kind());
        assertInstanceOf(java.io.IOException.class, failure.getCause());
    }
    @Test void structuredOutputGrowthIsMonitoredDuringExecution() {
        Path output = temporary.resolve("native.json");
        assertEquals(SpeechFailure.Kind.OUTPUT_LIMIT, assertThrows(SpeechFailure.class,
                () -> new NativeProcess().run(command("jsonflood", output.toString()),temporary,Duration.ofSeconds(5),4096,output)).kind());
    }
    @Test void timeoutKillsAnObservedChildProcess() throws Exception {
        Path pid = temporary.resolve("child.pid");
        var failure = assertThrows(SpeechFailure.class, () -> new NativeProcess().run(command("child",pid.toString()),temporary,Duration.ofSeconds(2),4096));
        assertEquals(SpeechFailure.Kind.TIMEOUT,failure.kind());
        assertTrue(Files.exists(pid),"Child was started, so cleanup was actually exercised");
        long child = Long.parseLong(Files.readString(pid));
        assertFalse(ProcessHandle.of(child).map(ProcessHandle::isAlive).orElse(false));
    }
    @Test void interruptionPreservesFlagAndTerminatesTheTree() throws Exception {
        Path pid=temporary.resolve("child.pid");
        var failure=new AtomicReference<Throwable>();
        var interrupted=new java.util.concurrent.atomic.AtomicBoolean();
        Thread worker=Thread.ofPlatform().start(() -> {
            try { new NativeProcess().run(command("child",pid.toString()),temporary,Duration.ofSeconds(15),4096); }
            catch(Throwable problem) { failure.set(problem); interrupted.set(Thread.currentThread().isInterrupted()); }
        });
        try {
            long until=System.nanoTime()+Duration.ofSeconds(5).toNanos();
            while(!Files.exists(pid) && System.nanoTime()<until) Thread.sleep(10);
            assertTrue(Files.exists(pid),"Interrupt only after the child exists");
            worker.interrupt(); worker.join(5000);
            assertFalse(worker.isAlive());
            assertInstanceOf(SpeechFailure.class,failure.get());
            assertEquals(SpeechFailure.Kind.INTERRUPTED,((SpeechFailure)failure.get()).kind());
            assertTrue(interrupted.get());
            assertFalse(ProcessHandle.of(Long.parseLong(Files.readString(pid))).map(ProcessHandle::isAlive).orElse(false));
        } finally { worker.interrupt(); worker.join(5000); }
    }
}

