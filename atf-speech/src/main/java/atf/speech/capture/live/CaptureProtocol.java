package atf.speech.capture.live;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.core.StreamReadConstraints;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Small bounded control/receipt messages; stdout after READY contains only PCM bytes. */
final class CaptureProtocol {
    private static final ObjectMapper MAPPER = com.fasterxml.jackson.databind.json.JsonMapper.builder()
            .enable(com.fasterxml.jackson.core.JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES).enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT).disable(MapperFeature.ALLOW_COERCION_OF_SCALARS).build();
    static { MAPPER.getFactory().setStreamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(20).maxStringLength(16384).build()); }
    record Ready(int version, CaptureEvidence.Device device) { }
    record Receipt(int version, String status, CaptureFailure.Kind failureKind, String diagnostic, CaptureEvidence.Device device,
                   CaptureEvidence.Statistics statistics, long publishedSamples, String pcmSha256, long captureNanos, long stopDrainNanos, long workerCpuNanos) { }
    private CaptureProtocol() { }
    static ObjectMapper mapper() { return MAPPER; }
    static String line(InputStream input, int maximum) throws IOException {
        var bytes = new ByteArrayOutputStream();
        for (int value; (value = input.read()) != -1;) {
            if (value == '\n') {
                try { return StandardCharsets.UTF_8.newDecoder().onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                        .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT).decode(java.nio.ByteBuffer.wrap(bytes.toByteArray())).toString(); }
                catch (java.nio.charset.CharacterCodingException failure) { throw new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Invalid UTF-8 capture control message", failure); }
            }
            if (bytes.size() >= maximum) throw new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Capture control line budget exceeded");
            bytes.write(value);
        }
        throw new EOFException("Capture control ended without a complete line");
    }
    static void write(Path path, Object value) throws IOException {
        Path temporary = path.resolveSibling(path.getFileName() + ".part");
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(), value);
        Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE);
    }
}
