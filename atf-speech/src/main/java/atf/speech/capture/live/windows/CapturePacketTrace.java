package atf.speech.capture.live.windows;

import atf.speech.capture.live.wasapi.CaptureDevice;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/** Bounded worker-local timing context. It neither stores audio nor authorizes source completion. */
final class CapturePacketTrace {
    private static final int CAPACITY = 32;
    private final long[][] rows = new long[CAPACITY][11];
    private final LongSupplier clock;
    private final long origin;
    private final String utcAnchor;
    private final long anchorReadNanos;
    private long start = -1, startReturned = -1, count, firstPacket = -1, lastPacket = -1;
    private long maximumGap, maximumWait, maximumRead, maximumIngress, ingressStarted;
    private long eventWait = -1, clockService = -1, maximumEventWait = -1, maximumClockService = -1;

    CapturePacketTrace() { this(System::nanoTime, () -> Instant.now().toString()); }
    CapturePacketTrace(LongSupplier clock, Supplier<String> utcAnchor) {
        this.clock = clock; origin = clock.getAsLong(); this.utcAnchor = utcAnchor.get(); anchorReadNanos = now();
    }
    private long now() { return clock.getAsLong() - origin; }
    long tick() { return now(); }
    void starting() { start = now(); }
    void started() { startReturned = now(); }
    void waited(long began, long eventWait, long clockService) {
        maximumWait = Math.max(maximumWait, now() - began);
        this.eventWait = eventWait; this.clockService = clockService;
        maximumEventWait = Math.max(maximumEventWait, eventWait); maximumClockService = Math.max(maximumClockService, clockService);
    }
    void read(long began) { maximumRead = Math.max(maximumRead, now() - began); }
    void packet(CaptureDevice.Packet packet, long readBegan) {
        long observed = now(), gap = lastPacket < 0 ? 0 : observed - lastPacket;
        if (firstPacket < 0) firstPacket = observed;
        maximumGap = Math.max(maximumGap, gap); lastPacket = observed;
        long[] row = rows[(int)(count++ % CAPACITY)];
        row[0] = count; row[1] = observed; row[2] = gap; row[3] = observed - readBegan;
        row[4] = packet.devicePosition(); row[5] = packet.qpc100ns(); row[6] = packet.flags(); row[7] = packet.pcm() == null ? -1 : packet.pcm().length;
        row[8] = eventWait; row[9] = clockService; row[10] = 0; ingressStarted = now();
    }
    void processed(boolean accepted) {
        maximumIngress = Math.max(maximumIngress, now() - ingressStarted);
        rows[(int)((count - 1) % CAPACITY)][10] = accepted ? 1 : 2;
    }
    void write(Path path) throws IOException {
        var text = new StringBuilder(8192);
        text.append("# capture-packet-trace v1 / diagnostic only; no completion or host-clock claim\n");
        field(text, "utcAnchorWithinOriginBracket", utcAnchor); field(text, "utcAnchorBracketNanos", anchorReadNanos);
        field(text, "startEnteredNanos", start); field(text, "startReturnedNanos", startReturned);
        field(text, "firstPacketAfterStartEnteredNanos", start < 0 || firstPacket < 0 ? -1 : firstPacket - start);
        field(text, "firstPacketAfterStartReturnedNanos", startReturned < 0 || firstPacket < 0 ? -1 : firstPacket - startReturned);
        field(text, "maximumObservedPacketGapNanos", maximumGap); field(text, "maximumAwaitCallNanos", maximumWait);
        field(text, "maximumEventWaitCallNanos", maximumEventWait); field(text, "maximumClockServiceCallNanos", maximumClockService);
        field(text, "maximumPacketReadCallNanos", maximumRead); field(text, "maximumIngressCallNanos", maximumIngress);
        field(text, "observedPackets", count); field(text, "earlierRowsOmitted", Math.max(0, count - CAPACITY));
        text.append("sequence\tobservedNanos\tgapNanos\treadNanos\tdevicePosition\tqpc100ns\tflags\tpcmBytes\tlastEventWaitNanos\tlastClockServiceNanos\tingress\n");
        for (long index = Math.max(0, count - CAPACITY); index < count; index++) {
            var row = rows[(int)(index % CAPACITY)];
            for (int column = 0; column < 10; column++) text.append(row[column]).append('\t');
            text.append(row[10] == 1 ? "ACCEPTED" : row[10] == 2 ? "REJECTED" : "NOT_COMPLETED").append('\n');
        }
        Files.writeString(path, text, StandardOpenOption.CREATE_NEW);
    }
    private static void field(StringBuilder text, String key, Object value) { text.append("# ").append(key).append('\t').append(value).append('\n'); }
}
