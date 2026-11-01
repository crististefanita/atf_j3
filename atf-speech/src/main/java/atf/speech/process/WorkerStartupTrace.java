package atf.speech.process;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/** JDK-only startup markers. A last observed phase is context, never readiness or completion proof. */
public final class WorkerStartupTrace implements Consumer<String> {
    public enum Boundary { SHERPA, CAPTURE }
    private final long began = System.nanoTime();
    private final Boundary boundary;
    private final PrintStream output;
    public WorkerStartupTrace(Boundary boundary, PrintStream output) { this.boundary = Objects.requireNonNull(boundary); this.output = Objects.requireNonNull(output); }
    @Override public void accept(String phase) {
        if (phase.isEmpty() || phase.length() > 40) throw new IllegalArgumentException("Invalid startup phase");
        for (int index = 0; index < phase.length(); index++) {
            char c = phase.charAt(index); if ((c < 'A' || c > 'Z') && c != '_') throw new IllegalArgumentException("Invalid startup phase");
        }
        output.println(boundary + "_STARTUP phase=" + phase + " elapsedNanos=" + (System.nanoTime() - began));
    }
    public static String describe(Boundary boundary, Path stderr, int maximumBytes) throws IOException {
        if (maximumBytes < 1 || maximumBytes > 8_000_000) throw new IllegalArgumentException("Invalid diagnostic budget");
        if (!Files.exists(stderr)) return "not observed";
        String last = "not observed";
        try (var input = Files.newInputStream(stderr)) {
            var text = new String(input.readNBytes(maximumBytes), StandardCharsets.UTF_8);
            var records = Pattern.compile("(?m)^" + boundary + "_STARTUP phase=([A-Z_]{1,40}) elapsedNanos=([0-9]{1,19})\\r?\\n").matcher(text);
            while (records.find()) {
                try { Long.parseLong(records.group(2)); last = records.group(1) + " at worker elapsed ns " + records.group(2); }
                catch (NumberFormatException invalid) { /* Malformed diagnostic text cannot become readiness evidence. */ }
            }
        }
        return last;
    }
}
