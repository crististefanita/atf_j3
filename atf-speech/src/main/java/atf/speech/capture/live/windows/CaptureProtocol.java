package atf.speech.capture.live.windows;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.core.StreamReadConstraints;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Parent JSON audit projection and strict legacy test replies. The native worker uses the JDK-only wire. */
final class CaptureProtocol {
    private static final ObjectMapper MAPPER = com.fasterxml.jackson.databind.json.JsonMapper.builder()
            .enable(com.fasterxml.jackson.core.JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES).enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT).disable(MapperFeature.ALLOW_COERCION_OF_SCALARS).build();
    static { MAPPER.getFactory().setStreamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(20).maxStringLength(16384).build()); }
    private CaptureProtocol() { }
    static ObjectMapper mapper() { return MAPPER; }
    static String line(InputStream input, int maximum) throws IOException {
        return CaptureWire.line(input, maximum);
    }

    static void write(Path path, Object value) throws IOException {
        Path temporary = path.resolveSibling(path.getFileName() + ".part");
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(), value);
        Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE);
    }
}
