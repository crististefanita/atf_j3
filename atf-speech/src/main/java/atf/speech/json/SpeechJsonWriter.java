package atf.speech.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.io.IOException;
import java.time.Duration;

/** Immutable writer for speech receipts. Duration is an explicit ISO-8601 wall interval. */
public final class SpeechJsonWriter {
    private static final ObjectWriter WRITER = new ObjectMapper()
            .registerModule(new SimpleModule().addSerializer(Duration.class, ToStringSerializer.instance))
            .writerWithDefaultPrettyPrinter();

    private SpeechJsonWriter() { }
    public static String write(Object value) throws IOException { return WRITER.writeValueAsString(value); }
}
