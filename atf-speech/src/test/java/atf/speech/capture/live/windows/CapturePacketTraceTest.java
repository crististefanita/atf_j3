package atf.speech.capture.live.windows;

import atf.speech.capture.live.wasapi.CaptureDevice;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class CapturePacketTraceTest {
    @TempDir Path temporary;
    @Test void retainsFirstPacketDelayAndTheRejectedRawClockWithoutWritingAudio() throws Exception {
        var clock = new AtomicLong(100);
        var trace = new CapturePacketTrace(clock::get, () -> "2026-11-01T12:00:00Z");
        clock.set(200); trace.starting(); clock.set(250); trace.started();
        long wait = trace.tick(); clock.set(500); trace.waited(wait, 200, 40);
        long read = trace.tick(); clock.set(550); trace.read(read);
        trace.packet(new CaptureDevice.Packet(17, 99, 1, new byte[]{11, 12}), read);
        clock.set(600); trace.processed(true);
        clock.set(650); read = trace.tick(); clock.set(700);
        trace.packet(new CaptureDevice.Packet(14, 88, 5, new byte[]{13, 14}), read);
        clock.set(780); trace.processed(false);
        Path file = temporary.resolve("trace.tsv"); trace.write(file); String text = Files.readString(file);
        assertTrue(text.contains("# firstPacketAfterStartEnteredNanos\t350\n"));
        assertTrue(text.contains("# firstPacketAfterStartReturnedNanos\t300\n"));
        assertTrue(text.contains("# maximumAwaitCallNanos\t250\n"));
        assertTrue(text.contains("# maximumIngressCallNanos\t80\n"));
        assertTrue(text.contains("2\t600\t150\t50\t14\t88\t5\t2\t200\t40\t1\tREJECTED\n"));
        assertTrue(text.contains("# maximumEventWaitCallNanos\t200\n"));
        assertTrue(text.contains("# maximumClockServiceCallNanos\t40\n"));
        assertFalse(text.contains("11, 12")); assertFalse(text.contains("STOPPED"));
        assertThrows(FileAlreadyExistsException.class, () -> trace.write(file));
    }
    @Test void retainsOnlyTheBoundedTailAndMarksEarlierRowsAsOmitted() throws Exception {
        var clock = new AtomicLong(); var trace = new CapturePacketTrace(clock::get, () -> "fixture");
        trace.starting(); trace.started();
        for (int index = 0; index < 100; index++) {
            long read = trace.tick(); clock.addAndGet(10);
            trace.packet(new CaptureDevice.Packet(index, index * 2L, 0, new byte[2]), read); trace.processed(true);
        }
        Path file = temporary.resolve("tail.tsv"); trace.write(file); var lines = Files.readAllLines(file);
        assertEquals(33, lines.stream().filter(line -> !line.startsWith("#")).count());
        assertTrue(lines.contains("# observedPackets\t100")); assertTrue(lines.contains("# earlierRowsOmitted\t68"));
        assertEquals("acceptedPcmFirstSample", lines.stream().filter(line -> line.startsWith("sequence")).findFirst().orElseThrow().split("\t")[10]);
        assertTrue(lines.stream().anyMatch(line -> line.startsWith("69\t") && line.endsWith("\t68\tACCEPTED")));
        assertTrue(lines.getLast().startsWith("100\t") && lines.getLast().endsWith("\t99\tACCEPTED")); assertTrue(Files.size(file) < 16384);
    }
    @Test void emitsBothBoundsForAnOptionalGuestQpcCorrelation() throws Exception {
        var trace = new CapturePacketTrace(() -> 1, () -> "fixture");
        Path file = temporary.resolve("correlated.tsv");
        trace.write(file, Optional.of(new CapturePacketTrace.GuestQpc(3000, 10_000_000, 10, 20)));
        var lines = Files.readAllLines(file);
        assertTrue(lines.contains("# qpcCorrelation\tguest"));
        assertTrue(lines.contains("# anchorQpcTicks\t3000"));
        assertTrue(lines.contains("# qpcFrequency\t10000000"));
        assertTrue(lines.contains("# qpcBeforeNanos\t10"));
        assertTrue(lines.contains("# qpcAfterNanos\t20"));

        Path unavailable = temporary.resolve("unavailable.tsv");
        trace.write(unavailable, Optional.empty());
        var uncorrelated = Files.readAllLines(unavailable);
        assertTrue(uncorrelated.contains("# qpcCorrelation\tunavailable"));
        assertFalse(uncorrelated.stream().anyMatch(line -> line.startsWith("# anchorQpcTicks")));
    }

    @Test void absentNativeStartOrPacketIsExplicitlyUnknownRatherThanZeroLatency() throws Exception {
        var trace = new CapturePacketTrace(() -> 1, () -> "fixture"); Path file = temporary.resolve("empty.tsv"); trace.write(file);
        String text = Files.readString(file);
        assertTrue(text.contains("# startEnteredNanos\t-1\n"));
        assertTrue(text.contains("# firstPacketAfterStartEnteredNanos\t-1\n"));
        assertTrue(text.contains("# observedPackets\t0\n"));
    }
}
