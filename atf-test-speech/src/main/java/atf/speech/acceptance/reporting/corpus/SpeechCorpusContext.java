package atf.speech.acceptance.reporting.corpus;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

/** Corpus provenance projected by the consumer; references and acceptance remain with their independent owners. */
public record SpeechCorpusContext(String corpusId, String condition, String baseId, String speakerId, String languageBackground,
                                   String population, Map<String, Double> augmentation, Path manifest) {
    public SpeechCorpusContext {
        for (String value : new String[]{corpusId, condition, baseId, speakerId, languageBackground, population})
            if (Objects.requireNonNull(value).isBlank()) throw new IllegalArgumentException("Corpus provenance must be explicit");
        augmentation = Map.copyOf(augmentation); manifest = Objects.requireNonNull(manifest).toAbsolutePath().normalize();
    }
}
