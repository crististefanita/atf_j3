package atf.speech.whisper;

import atf.speech.SpeechFailure;
import atf.speech.TranscriptionEvidence.Segment;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Required fields in the pinned whisper.cpp 1.9.5 CLI JSON protocol. */
final class WhisperJson {
    record Result(String text, List<Segment> segments) { }
    private WhisperJson() { }
    static Result read(Path json, WhisperSettings settings, Duration duration) throws IOException {
        if (!Files.isRegularFile(json) || Files.size(json) > settings.maxOutputBytes()) throw invalid("Missing or oversized structured output");
        JsonNode root;
        try {
            root = new ObjectMapper().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
                    .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS).readTree(json.toFile());
        } catch (IOException failure) { throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Malformed native JSON", failure); }
        if (root == null || !root.isObject() || !root.path("params").path("language").asText().equals("en")
                || !root.path("result").path("language").asText().equals("en")
                || !root.path("params").path("translate").isBoolean() || root.path("params").path("translate").booleanValue()
                || !root.path("params").path("model").asText().equals(settings.model().toString())
                || !root.path("model").path("type").asText().equals(settings.modelName().replace(".en", ""))
                || !root.path("model").path("multilingual").isBoolean() || root.path("model").path("multilingual").booleanValue()
                || !root.path("transcription").isArray()) throw invalid("Wrong language, task, model or transcript shape");
        var segments = new ArrayList<Segment>();
        long previousEnd = 0;
        // Pinned CLI serializes native centiseconds as milliseconds (10 ms quantum).
        long lastTick = Math.floorDiv(Math.addExact(duration.toNanos(), 9_999_999L), 10_000_000L) * 10;
        var text = new StringBuilder();
        for (JsonNode item : root.path("transcription")) {
            JsonNode from = item.path("offsets").path("from"), to = item.path("offsets").path("to"), words = item.path("text");
            if (!from.isIntegralNumber() || !to.isIntegralNumber() || !from.canConvertToLong() || !to.canConvertToLong() || !words.isTextual()) throw invalid("Malformed segment");
            long start = from.longValue(), end = to.longValue();
            if (start < previousEnd || end < start || start % 10 != 0 || end % 10 != 0 || end > lastTick) {
                throw invalid("Segment outside original audio or non-monotone: from=" + start + ", to=" + end + ", audioMs=" + duration.toMillis());
            }
            segments.add(new Segment(start, end, words.textValue()));
            previousEnd = end;
            text.append(words.textValue());
        }
        return new Result(text.toString().strip(), List.copyOf(segments));
    }
    private static SpeechFailure invalid(String message) { return new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, message); }
}

