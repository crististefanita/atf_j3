package atf.speech.sherpa;

import atf.speech.configuration.StrictProfileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/** Explicit CPU prototype profile; native/model artifacts are external and never Maven lifecycle downloads. */
public record SherpaSettings(int schemaVersion, String engineVersion, String modelName, Map<Artifact, PinnedSpeechFile> artifacts,
                             Path workDirectory, int threads, String decodingMethod, int activePaths, int prefixSamples, int flushSamples,
                             int maxFrameSamples, long maxSessionSamples, int maxFrames, long maxArtifactBytes,
                             int maxTextCharacters, int maxMessageBytes, int maxDiagnosticBytes,
                             int startupTimeoutMillis, int requestTimeoutMillis, FinalTextMode finalTextMode, ModelType modelType) {
    public enum Artifact { SDK, NATIVE, ENCODER, DECODER, JOINER, TOKENS, PUNCTUATION, PUNCTUATION_VOCAB }
    public enum ModelType {
        AUTO(""), CONFORMER("conformer"), EBRANCHFORMER("ebranchformer"), LSTM("lstm"), ZIPFORMER("zipformer"), ZIPFORMER2("zipformer2");
        private final String nativeName;
        ModelType(String nativeName) { this.nativeName = nativeName; }
        public String nativeName() { return nativeName; }
        @com.fasterxml.jackson.annotation.JsonCreator(mode = com.fasterxml.jackson.annotation.JsonCreator.Mode.DELEGATING)
        public static ModelType parse(com.fasterxml.jackson.databind.JsonNode value) {
            if (value == null || !value.isTextual()) throw new IllegalArgumentException("Model type must be an exact enum name");
            return valueOf(value.textValue());
        }
    }
    public enum FinalTextMode {
        RESTORE_PUNCTUATION, RECOGNIZER_NATIVE;
        @com.fasterxml.jackson.annotation.JsonCreator(mode = com.fasterxml.jackson.annotation.JsonCreator.Mode.DELEGATING)
        public static FinalTextMode parse(com.fasterxml.jackson.databind.JsonNode value) {
            if (value == null || !value.isTextual()) throw new IllegalArgumentException("Final-text mode must be an exact enum name");
            return valueOf(value.textValue());
        }
    }
    /** Existing Java callers retain the original schema-1 punctuation contract. */
    public SherpaSettings(int schemaVersion, String engineVersion, String modelName, Map<Artifact, PinnedSpeechFile> artifacts,
                          Path workDirectory, int threads, String decodingMethod, int activePaths, int prefixSamples, int flushSamples,
                          int maxFrameSamples, long maxSessionSamples, int maxFrames, long maxArtifactBytes,
                          int maxTextCharacters, int maxMessageBytes, int maxDiagnosticBytes, int startupTimeoutMillis, int requestTimeoutMillis) {
        this(schemaVersion, engineVersion, modelName, artifacts, workDirectory, threads, decodingMethod, activePaths, prefixSamples,
                flushSamples, maxFrameSamples, maxSessionSamples, maxFrames, maxArtifactBytes, maxTextCharacters, maxMessageBytes,
                maxDiagnosticBytes, startupTimeoutMillis, requestTimeoutMillis, FinalTextMode.RESTORE_PUNCTUATION);
    }
    /** Schema 1/2 callers retain autodetection; schema 3 requires an explicit native model family. */
    public SherpaSettings(int schemaVersion, String engineVersion, String modelName, Map<Artifact, PinnedSpeechFile> artifacts,
                          Path workDirectory, int threads, String decodingMethod, int activePaths, int prefixSamples, int flushSamples,
                          int maxFrameSamples, long maxSessionSamples, int maxFrames, long maxArtifactBytes,
                          int maxTextCharacters, int maxMessageBytes, int maxDiagnosticBytes, int startupTimeoutMillis, int requestTimeoutMillis, FinalTextMode finalTextMode) {
        this(schemaVersion, engineVersion, modelName, artifacts, workDirectory, threads, decodingMethod, activePaths, prefixSamples,
                flushSamples, maxFrameSamples, maxSessionSamples, maxFrames, maxArtifactBytes, maxTextCharacters, maxMessageBytes,
                maxDiagnosticBytes, startupTimeoutMillis, requestTimeoutMillis, finalTextMode, ModelType.AUTO);
    }
    public SherpaSettings {
        if (schemaVersion < 1 || schemaVersion > 3 || !"1.13.5".equals(engineVersion) || !Objects.requireNonNull(modelName).matches("[A-Za-z0-9._-]{1,100}"))
            throw new IllegalArgumentException("Unsupported sherpa schema/version/model identity");
        Objects.requireNonNull(finalTextMode, "finalTextMode");
        Objects.requireNonNull(modelType, "modelType");
        if ((schemaVersion < 3) != (modelType == ModelType.AUTO))
            throw new IllegalArgumentException("Schema 1/2 retains autodetection; schema 3 requires an explicit model type");
        if (schemaVersion == 1 && finalTextMode != FinalTextMode.RESTORE_PUNCTUATION)
            throw new IllegalArgumentException("Schema 1 retains its original punctuation-model contract; use schema 2 for native text");
        artifacts = Map.copyOf(artifacts);
        var required = EnumSet.allOf(Artifact.class);
        if (finalTextMode == FinalTextMode.RECOGNIZER_NATIVE) required.removeAll(EnumSet.of(Artifact.PUNCTUATION, Artifact.PUNCTUATION_VOCAB));
        if (!artifacts.keySet().equals(required)) throw new IllegalArgumentException("Pin exactly the artifacts required by the explicit final-text mode");
        if (!Objects.requireNonNull(workDirectory).isAbsolute()) throw new IllegalArgumentException("Work directory must be absolute");
        workDirectory = workDirectory.normalize();
        for (var file : artifacts.values()) if (file.path().startsWith(workDirectory) || workDirectory.startsWith(file.path()))
            throw new IllegalArgumentException("Output must be separate from pinned artifacts");
        if (!Set.of("greedy_search", "modified_beam_search").contains(decodingMethod)) throw new IllegalArgumentException("Unsupported decoding method");
        if (threads < 1 || threads > 64 || activePaths < 1 || activePaths > 16 || prefixSamples < 0 || prefixSamples > 16000
                || flushSamples < 0 || flushSamples > 32000 || maxFrameSamples < 1 || maxFrameSamples > 16000
                || maxFrames < 1 || maxFrames > 100000 || maxArtifactBytes < 1024 || maxArtifactBytes > 512_000_000
                || maxSessionSamples < maxFrameSamples || maxSessionSamples > 16_000L * 3600 || maxTextCharacters < 256 || maxTextCharacters > 1_000_000
                || maxMessageBytes < 65536 || maxMessageBytes > 8_000_000 || maxDiagnosticBytes < 128 || maxDiagnosticBytes > 8_000_000
                || startupTimeoutMillis < 100 || startupTimeoutMillis > 120000 || requestTimeoutMillis < 50 || requestTimeoutMillis > 60000)
            throw new IllegalArgumentException("Invalid sherpa resource limits");
    }
    public static SherpaSettings load(Path file) throws IOException {
        var document = StrictProfileReader.read(file, com.fasterxml.jackson.databind.JsonNode.class, "sherpa");
        if (document.isObject() && document.path("schemaVersion").isIntegralNumber() && document.path("schemaVersion").longValue() == 1
                && !document.has("finalTextMode"))
            ((com.fasterxml.jackson.databind.node.ObjectNode) document).put("finalTextMode", FinalTextMode.RESTORE_PUNCTUATION.name());
        if (document.isObject() && document.path("schemaVersion").isIntegralNumber() && document.path("schemaVersion").longValue() >= 1
                && document.path("schemaVersion").longValue() <= 2 && !document.has("modelType"))
            ((com.fasterxml.jackson.databind.node.ObjectNode) document).put("modelType", ModelType.AUTO.name());
        return StrictProfileReader.bind(document, SherpaSettings.class, "sherpa");
    }
    public String file(Artifact artifact) { return artifacts.get(artifact).path().toString(); }
    public void verify() throws IOException { verify(role -> { }); }
    void verify(java.util.function.Consumer<Artifact> beforeArtifact) throws IOException {
        for (var role : Artifact.values()) if (artifacts.containsKey(role)) { beforeArtifact.accept(role); artifacts.get(role).verify(); }
    }
}
