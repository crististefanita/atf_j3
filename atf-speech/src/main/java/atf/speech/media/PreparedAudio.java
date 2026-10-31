package atf.speech.media;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

/** Original and normalized identities are distinct; recognition uses the canonical file only. */
public record PreparedAudio(Path original, String originalSha256, Path canonical, String canonicalSha256,
                             Map<String,String> conversion, PreparationEvidence evidence) {
    public PreparedAudio {
        original = original.toAbsolutePath().normalize();
        canonical = canonical.toAbsolutePath().normalize();
        conversion = Map.copyOf(conversion);
        Objects.requireNonNull(evidence);
        if (!Objects.requireNonNull(originalSha256).matches("[a-fA-F0-9]{64}")
                || !Objects.requireNonNull(canonicalSha256).matches("[a-fA-F0-9]{64}")) throw new IllegalArgumentException("Expected media SHA-256");
        if (!canonical.equals(evidence.canonicalAudio().path())
                || !canonicalSha256.equalsIgnoreCase(evidence.canonicalAudio().sha256())) throw new IllegalArgumentException("Canonical media evidence mismatch");
        if (evidence.mode() == PreparationEvidence.Mode.CANONICAL_WAV
                && (!original.equals(canonical) || !originalSha256.equalsIgnoreCase(canonicalSha256)
                || evidence.sourceBytes() != evidence.canonicalAudio().bytes())) throw new IllegalArgumentException("Canonical passthrough changed identity");
    }
}
