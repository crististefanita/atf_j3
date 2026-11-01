package atf.speech.configuration;

import atf.speech.SpeechFailure;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.type.LogicalType;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** One bounded YAML/JSON document bound to a canonical typed profile. Never starts a runtime. */
public final class StrictProfileReader {
    public static final int MAXIMUM_BYTES = 65_536;
    private static final ObjectMapper MAPPER = mapper();

    private StrictProfileReader() { }

    private static ObjectMapper mapper() {
        var mapper = YAMLMapper.builder()
                .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
                .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
                .build();
        for (var shape : new CoercionInputShape[]{CoercionInputShape.Integer,
                CoercionInputShape.Float, CoercionInputShape.Boolean}) {
            mapper.coercionConfigFor(LogicalType.Textual).setCoercion(shape, CoercionAction.Fail);
        }
        return mapper;
    }

    public static <T> T read(Path file, Class<T> type, String profile) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new SpeechFailure(SpeechFailure.Kind.CONFIGURATION, "Missing " + profile + " profile");
        }
        try (var input = Files.newInputStream(file)) {
            byte[] snapshot = input.readNBytes(MAXIMUM_BYTES + 1);
            if (snapshot.length > MAXIMUM_BYTES) {
                throw new SpeechFailure(SpeechFailure.Kind.CONFIGURATION, "Oversized " + profile + " profile");
            }
            return MAPPER.readValue(snapshot, type);
        } catch (IOException | IllegalArgumentException failure) {
            throw new SpeechFailure(SpeechFailure.Kind.CONFIGURATION, "Invalid " + profile + " profile", failure);
        }
    }

    /** Binds an already strictly parsed document after a consumer's explicit version migration. */
    public static <T> T bind(com.fasterxml.jackson.databind.JsonNode document, Class<T> type, String profile) throws IOException {
        try {
            if (document == null || !document.isObject()) throw new IllegalArgumentException("A typed profile must be an object");
            return MAPPER.treeToValue(document, type);
        }
        catch (IOException | IllegalArgumentException failure) {
            throw new SpeechFailure(SpeechFailure.Kind.CONFIGURATION, "Invalid " + profile + " profile", failure);
        }
    }
}
