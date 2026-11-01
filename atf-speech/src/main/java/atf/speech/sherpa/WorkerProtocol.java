package atf.speech.sherpa;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.cfg.*;
import com.fasterxml.jackson.databind.type.LogicalType;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Private versioned JSONL protocol. No terminal text, retries or heuristic log filtering. */
final class WorkerProtocol {
    private static final ObjectMapper MAPPER = createMapper();
    private WorkerProtocol() { }
    static ObjectMapper mapper() { return MAPPER; }
    /** The parent writes a complete canonical JSON object; owned workers never parse operator YAML or apply migrations. */
    static SherpaSettings settings(java.nio.file.Path file) throws IOException {
        try (var input = java.nio.file.Files.newInputStream(file)) {
            byte[] snapshot = input.readNBytes(atf.speech.configuration.StrictProfileReader.MAXIMUM_BYTES + 1);
            if (snapshot.length > atf.speech.configuration.StrictProfileReader.MAXIMUM_BYTES)
                throw new IOException("Owned worker profile exceeds its byte budget");
            var profile = MAPPER.readValue(snapshot, SherpaSettings.class);
            if (profile == null) throw new IllegalArgumentException("Worker profile must be an object");
            return profile;
        } catch (IOException | IllegalArgumentException failure) {
            throw new atf.speech.SpeechFailure(atf.speech.SpeechFailure.Kind.CONFIGURATION, "Invalid canonical worker JSON profile", failure);
        }
    }
    private static ObjectMapper createMapper() {
        var mapper = new ObjectMapper().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS, DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES,
                        DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES, DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
                .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT, DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
                .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS);
        for (var shape : new CoercionInputShape[]{CoercionInputShape.Integer, CoercionInputShape.Float, CoercionInputShape.Boolean})
            mapper.coercionConfigFor(LogicalType.Textual).setCoercion(shape, CoercionAction.Fail);
        return mapper;
    }
    static String line(InputStream source, int maximum) throws IOException {
        var bytes = new ByteArrayOutputStream();
        for (int value; (value = source.read()) != -1;) {
            if (value == '\n') return StandardCharsets.UTF_8.newDecoder().onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                    .decode(java.nio.ByteBuffer.wrap(bytes.toByteArray())).toString();
            if (bytes.size() >= maximum) throw new atf.speech.SpeechFailure(atf.speech.SpeechFailure.Kind.OUTPUT_LIMIT, "Worker message exceeds byte budget");
            bytes.write(value);
        }
        throw new EOFException(bytes.size() == 0 ? "Worker closed without a reply" : "Truncated worker message");
    }
    record Request(int version, String type, long sequence, String sessionId, long firstSample, String pcm) { }
    record Reply(int version, String type, long sequence, String sessionId, long processedSamples,
                 String raw, String formatted, long inferenceNanos, long formattingNanos) { }
}
