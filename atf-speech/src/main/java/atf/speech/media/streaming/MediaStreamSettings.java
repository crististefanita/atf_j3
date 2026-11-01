package atf.speech.media.streaming;

import java.nio.file.Path;
import java.util.Objects;

/** Explicit local-file decoder budgets. Network acquisition and device capture are separate boundaries. */
public record MediaStreamSettings(Path workDirectory, int frameSamples, long maximumSamples, int maximumDiagnosticBytes, boolean paced) {
    public MediaStreamSettings {
        if (!Objects.requireNonNull(workDirectory).isAbsolute() || frameSamples < 1 || frameSamples > 16000
                || maximumSamples < frameSamples || maximumSamples > 16_000L * 3600
                || maximumDiagnosticBytes < 128 || maximumDiagnosticBytes > 8_000_000)
            throw new IllegalArgumentException("Invalid streaming media budgets");
        workDirectory = workDirectory.normalize();
    }
}
