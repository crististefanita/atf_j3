package atf.speech;

import java.util.Objects;
import java.util.Optional;

/** Complete English transcription, without rendering limits or inferred confidence. */
public record Transcript(String text, EngineIdentity engine, Optional<TranscriptionEvidence> evidence) {
    public Transcript(String text, EngineIdentity engine) { this(text, engine, Optional.empty()); }
    public Transcript {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(engine, "engine");
        Objects.requireNonNull(evidence, "evidence");
    }
    public String language() { return "en"; }
}
