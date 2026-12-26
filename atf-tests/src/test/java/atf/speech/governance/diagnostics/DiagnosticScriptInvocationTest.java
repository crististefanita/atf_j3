package atf.speech.governance.diagnostics;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class DiagnosticScriptInvocationTest {
    @TempDir Path temporary;

    @Test void nonzeroExitRetainsBoundedOriginalDiagnosticsBeyondTheWorkDirectory() throws Exception {
        Path work = Files.createDirectory(temporary.resolve("work"));
        Path retained = temporary.resolve("failure-evidence");
        Files.writeString(work.resolve("native-exit.phase.json"), "{\"state\":\"TEST_FIXTURE\"}");
        Files.writeString(work.resolve("ignored.txt"), "unrelated");

        var failure = assertThrows(AssertionError.class, () -> DiagnosticScriptInvocation.verify(
                command("error"), work, retained, "nonzero", Duration.ofSeconds(30), null));

        Files.delete(work.resolve("wrapper.stdout.log"));
        Files.delete(work.resolve("wrapper.stderr.log"));
        Files.delete(work.resolve("native-exit.phase.json"));
        Files.delete(work.resolve("ignored.txt"));
        Files.delete(work);
        Path receipt = receipt(retained);
        JsonNode evidence = read(receipt);
        assertTrue(failure.getMessage().contains(receipt.toString()));
        assertEquals("NONZERO_EXIT", evidence.path("state").asText());
        assertEquals(7, evidence.path("exitCode").asInt());
        assertEquals(30_000, evidence.path("budgetMillis").asInt());
        assertEquals(command("error").getFirst(), evidence.path("executable").asText());
        assertEquals(3, evidence.path("artifacts").size());
        assertEquals("fixture stderr", Files.readString(receipt.resolveSibling("wrapper.stderr.log")));
        assertEquals("{\"state\":\"TEST_FIXTURE\"}", Files.readString(receipt.resolveSibling("native-exit.phase.json")));
        for (JsonNode artifact : evidence.path("artifacts")) {
            byte[] bytes = Files.readAllBytes(receipt.resolveSibling(artifact.path("file").asText()));
            assertEquals(artifact.path("retainedBytes").asInt(), bytes.length);
            assertEquals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)),
                    artifact.path("sha256").asText());
            if (artifact.path("file").asText().equals("wrapper.stdout.log")) {
                assertEquals(65_536, bytes.length);
                assertTrue(artifact.path("truncated").asBoolean());
            }
        }
    }

    @Test void wrapperTimeoutRecordsTheObservedChildAndConfirmsItsTermination() throws Exception {
        Path work = Files.createDirectory(temporary.resolve("work"));
        Path recordedPid = work.resolve("child.pid");
        Path retained = temporary.resolve("failure-evidence");

        assertThrows(AssertionError.class, () -> DiagnosticScriptInvocation.verify(
                command("tree", recordedPid.toString()), work, retained, "timeout", Duration.ofSeconds(12), null));

        long child = Long.parseLong(Files.readString(recordedPid));
        JsonNode evidence = read(receipt(retained));
        assertEquals("TIMED_OUT", evidence.path("state").asText());
        assertTrue(evidence.path("exitCode").isNull());
        assertTrue(evidence.path("timedOut").asBoolean());
        var observed = new ArrayList<Long>();
        evidence.path("observedDescendants").forEach(pid -> observed.add(pid.asLong()));
        assertTrue(observed.contains(child), "The receipt must identify the child launched by the fixture");
        assertEquals(0, evidence.path("aliveAfterCleanup").size());
        assertFalse(ProcessHandle.of(child).map(ProcessHandle::isAlive).orElse(false));
    }

    private static Path receipt(Path directory) throws Exception {
        try (var files = Files.list(directory)) {
            return files.findFirst().orElseThrow().resolve("failure.json");
        }
    }
    private static JsonNode read(Path file) throws Exception {
        return new ObjectMapper().readTree(file.toFile());
    }
    private static List<String> command(String... args) {
        String program = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        var command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", program).toString(),
                "-Xmx32m", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1", "-cp",
                System.getProperty("java.class.path"), Probe.class.getName()));
        command.addAll(List.of(args));
        return command;
    }

    public static final class Probe {
        public static void main(String[] args) throws Exception {
            switch (args[0]) {
                case "error" -> {
                    System.out.print("f".repeat(70_000));
                    System.err.print("fixture stderr");
                    System.exit(7);
                }
                case "tree" -> {
                    var child = new ProcessBuilder(command("sleep")).start();
                    Files.writeString(Path.of(args[1]), Long.toString(child.pid()));
                    Thread.sleep(60_000);
                }
                case "sleep" -> Thread.sleep(60_000);
                default -> throw new IllegalArgumentException(args[0]);
            }
        }
    }
}
