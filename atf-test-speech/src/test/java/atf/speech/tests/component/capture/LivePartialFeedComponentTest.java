package atf.speech.tests.component.capture;

import atf.speech.streaming.partial.LivePartialTranscriber;
import atf.speech.SpeechFailure;
import atf.speech.capture.*;
import atf.speech.streaming.*;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.IOException;
import java.time.Duration;
import java.util.*;
import static atf.testkit.assertions.AuditedAssertions.assertThrows;

@SpeechComponentTest(source = "FIXTURE / incremental transport semantics; no ASR, YouTube network or device")
public class LivePartialFeedComponentTest {
    @ParameterizedTest(name = "unconfirmed-end={0}") @ValueSource(booleans = {true, false})
    void endOfLivePrefixCannotFinalizeOrReplay(boolean disconnect, RecordedAssertions checks) throws Exception {
        var engine = new FixtureEngine();
        var source = new PcmFrameSource() {
            int reads;
            @Override public Optional<PcmFrame> read() throws IOException {
                if (reads++ == 0) return Optional.of(new PcmFrame(0, new byte[320]));
                if (disconnect) throw new SpeechFailure(SpeechFailure.Kind.TIMEOUT, "Controlled network idle");
                return Optional.empty();
            }
            @Override public void close() { }
        };
        var revisions = new ArrayList<StreamUpdate>();
        var failure = assertThrows(SpeechFailure.class, () -> new LivePartialTranscriber(engine).publish(source, revisions::add));
        checks.equals("Source failure remains distinct from unconfirmed EOF",
                disconnect ? SpeechFailure.Kind.TIMEOUT : SpeechFailure.Kind.PROCESS_EXIT, failure.kind());
        checks.equals("One partial published before loss", 1, revisions.size());
        checks.equals("Original sample position retained", 160L, revisions.getFirst().processedSamples());
        checks.equals("Single ASR session / no replay", 1, engine.opens);
        checks.equals("Unconfirmed source cannot authorize FINAL", 0, engine.finishes);
        checks.equals("Owned ASR session cancelled", 1, engine.cancels);
    }

    private static final class FixtureEngine implements SpeechStreamEngine, SpeechStreamSession {
        int opens, finishes, cancels;
        @Override public SpeechStreamSession open() { opens++; return this; }
        @Override public StreamUpdate accept(PcmFrame frame) {
            return new StreamUpdate("fixture", 1, StreamUpdate.Kind.PARTIAL, frame.endSample(), "independent fixture", Duration.ZERO);
        }
        @Override public StreamingTranscript finish() { finishes++; throw new AssertionError("FINAL is forbidden"); }
        @Override public void cancel() { cancels++; }
        @Override public void close() { cancel(); }
    }
}
