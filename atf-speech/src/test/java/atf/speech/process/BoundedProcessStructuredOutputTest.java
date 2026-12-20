package atf.speech.process;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfUnitTest
class BoundedProcessStructuredOutputTest {
    private static final int STRUCTURED_BUDGET = 64;

    @TempDir Path directory;

    @ParameterizedTest
    @ValueSource(ints = {0, 32})
    void rejectsTerminalCreationAndGrowthAfterThePollingCheck(int initialBytes) throws Exception {
        Path output = directory.resolve("result.json");
        if (initialBytes > 0) Files.write(output, new byte[initialBytes]);
        Path logs = directory.resolve("native");

        var failure = assertThrows(SpeechFailure.class, () -> run(output, STRUCTURED_BUDGET + 1, 0, logs));

        assertEquals(SpeechFailure.Kind.OUTPUT_LIMIT, failure.kind());
        assertEquals("stdout", Files.readString(directory.resolve("native.stdout.log")));
        assertEquals("stderr", Files.readString(directory.resolve("native.stderr.log")));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 7})
    void acceptsTheExactBudgetAndRetainsTheNativeExit(int exit) throws Exception {
        var result = run(directory.resolve("result.json"), STRUCTURED_BUDGET, exit, null);

        assertEquals(exit, result.exit());
        assertEquals("stdout", result.stdout());
        assertEquals("stderr", result.stderr());
    }

    @Test void keepsTheOutputLimitAsPrimaryWhenWritingDiagnosticsFails() throws Exception {
        Path existingLog = Files.writeString(directory.resolve("native.stderr.log"), "previous diagnostic");

        var failure = assertThrows(SpeechFailure.class, () -> run(directory.resolve("result.json"),
                STRUCTURED_BUDGET + 1, 0, directory.resolve("native")));

        assertEquals(SpeechFailure.Kind.OUTPUT_LIMIT, failure.kind());
        assertEquals(1, failure.getSuppressed().length);
        assertInstanceOf(FileAlreadyExistsException.class, failure.getSuppressed()[0]);
        assertEquals("stdout", Files.readString(directory.resolve("native.stdout.log")));
        assertEquals("previous diagnostic", Files.readString(existingLog));
    }

    private BoundedProcess.Result run(Path output, int finalBytes, int exit, Path logs) throws Exception {
        var process = new BoundedProcess(name -> false, System::nanoTime,
                builder -> new TerminalOutput(output, finalBytes, exit));
        return process.run(List.of("controlled-child"), directory, Duration.ofSeconds(5),
                4096, output, STRUCTURED_BUDGET, logs);
    }

    /** Publishes the terminal artifact only when the owner collects the exit status. */
    private static final class TerminalOutput extends Process {
        private final Path output;
        private final int bytes;
        private final int exit;
        private final InputStream stdout = new ByteArrayInputStream("stdout".getBytes(StandardCharsets.UTF_8));
        private final InputStream stderr = new ByteArrayInputStream("stderr".getBytes(StandardCharsets.UTF_8));

        private TerminalOutput(Path output, int bytes, int exit) {
            this.output = output;
            this.bytes = bytes;
            this.exit = exit;
        }

        @Override public OutputStream getOutputStream() { return OutputStream.nullOutputStream(); }
        @Override public InputStream getInputStream() { return stdout; }
        @Override public InputStream getErrorStream() { return stderr; }
        @Override public int waitFor() { return exit; }
        @Override public boolean waitFor(long timeout, TimeUnit unit) { return true; }
        @Override public boolean isAlive() { return false; }
        @Override public Stream<ProcessHandle> descendants() { return Stream.empty(); }
        @Override public void destroy() { }

        @Override public int exitValue() {
            try { Files.write(output, new byte[bytes]); }
            catch (java.io.IOException failure) { throw new UncheckedIOException(failure); }
            return exit;
        }
    }
}
