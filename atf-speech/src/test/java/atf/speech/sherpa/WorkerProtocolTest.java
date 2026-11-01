package atf.speech.sherpa;

import atf.speech.SpeechFailure;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class WorkerProtocolTest {
    private static final String REPLY = "{\"version\":1,\"type\":\"AUDIO\",\"sequence\":1,\"sessionId\":\"a\",\"processedSamples\":2,\"raw\":\"HI\",\"formatted\":\"\",\"inferenceNanos\":0,\"formattingNanos\":0}";

    @Test void scalarsMissingFieldsDuplicatesAndTrailingDocumentsCannotBecomeTypedReplies() {
        for (String value : new String[]{REPLY.replace("\"version\":1", "\"version\":\"1\""),
                REPLY.replace("\"raw\":\"HI\"", "\"raw\":17"), REPLY.replace("\"raw\":\"HI\"", "\"raw\":null"),
                REPLY.replace("\"processedSamples\":2", "\"processedSamples\":2.5"),
                REPLY.replace("\"version\":1,", ""), REPLY.replace("\"version\":1,", "\"version\":1,\"version\":1,"), REPLY + " {}"}) {
            assertThrows(IOException.class, () -> WorkerProtocol.mapper().readValue(value, WorkerProtocol.Reply.class), value);
        }
    }
    @Test void newlineUtf8AndByteBudgetAreMandatory() throws Exception {
        assertEquals(REPLY, WorkerProtocol.line(input(REPLY + "\n"), REPLY.length()));
        assertThrows(EOFException.class, () -> WorkerProtocol.line(input(REPLY), 4096));
        assertEquals(SpeechFailure.Kind.OUTPUT_LIMIT,
                assertThrows(SpeechFailure.class, () -> WorkerProtocol.line(input(REPLY + "\n"), 8)).kind());
        assertThrows(IOException.class, () -> WorkerProtocol.line(new ByteArrayInputStream(new byte[]{(byte)0xc3, 0x28, 10}), 4096));
    }
    private InputStream input(String value) { return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8)); }
}
