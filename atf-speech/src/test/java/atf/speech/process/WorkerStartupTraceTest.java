package atf.speech.process;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class WorkerStartupTraceTest {
    @TempDir Path temporary;
    @Test void markersRemainBoundedAndCannotBeConfusedWithAnotherWorkerOrReadinessProof() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var trace = new WorkerStartupTrace(WorkerStartupTrace.Boundary.SHERPA, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        trace.accept("VERIFYING_ENCODER"); trace.accept("READY_PUBLISHED");
        Path log = temporary.resolve("stderr"); Files.write(log, bytes.toByteArray());
        assertTrue(WorkerStartupTrace.describe(WorkerStartupTrace.Boundary.SHERPA, log, 4096).startsWith("READY_PUBLISHED at worker elapsed ns "));
        assertEquals("not observed", WorkerStartupTrace.describe(WorkerStartupTrace.Boundary.CAPTURE, log, 4096));
        assertThrows(IllegalArgumentException.class, () -> trace.accept("READY\nPUBLISHED"));
        assertThrows(IllegalArgumentException.class, () -> trace.accept("X".repeat(41)));
    }
    @Test void truncatedMalformedOrOutOfBudgetMarkersCannotReplaceTheLastCompleteRecord() throws Exception {
        Path log = temporary.resolve("stderr");
        String valid = "SHERPA_STARTUP phase=LOADING_NATIVE elapsedNanos=123\n";
        Files.writeString(log, valid + "SHERPA_STARTUP phase=READY_PUBLISHED elapsedNanos=9999999999999999999\n"
                + "SHERPA_STARTUP phase=FORGED elapsedNanos=7x\nSHERPA_STARTUP phase=CREATING_RECOGNIZER elapsedNanos=");
        assertEquals("LOADING_NATIVE at worker elapsed ns 123", WorkerStartupTrace.describe(WorkerStartupTrace.Boundary.SHERPA, log, 4096));
        assertEquals("not observed", WorkerStartupTrace.describe(WorkerStartupTrace.Boundary.SHERPA, log, 10));
        assertEquals("not observed", WorkerStartupTrace.describe(WorkerStartupTrace.Boundary.SHERPA, log, valid.length() - 1));
        assertEquals("not observed", WorkerStartupTrace.describe(WorkerStartupTrace.Boundary.SHERPA, temporary.resolve("missing"), 128));
    }
}
