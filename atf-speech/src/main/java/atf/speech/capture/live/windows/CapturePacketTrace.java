package atf.speech.capture.live.windows;

import atf.speech.capture.live.wasapi.CaptureDevice;
import com.sun.jna.Native;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.win32.StdCallLibrary;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.Optional;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/** Bounded worker-local timing context. It neither stores audio nor authorizes source completion. */
final class CapturePacketTrace {
    private static final int CAPACITY = 32;
    private final long[][] rows = new long[CAPACITY][12];
    private final LongSupplier clock;
    private final long origin;
    private final String utcAnchor;
    private final long anchorReadNanos;
    private final boolean nativeClock;
    private long start = -1, startReturned = -1, count, firstPacket = -1, lastPacket = -1;
    private long acceptedSamples;
    private long maximumGap, maximumWait, maximumRead, maximumIngress, ingressStarted;
    private long eventWait = -1, clockService = -1, maximumEventWait = -1, maximumClockService = -1;

    CapturePacketTrace() { this(System::nanoTime, () -> Instant.now().toString(), true); }
    CapturePacketTrace(LongSupplier clock, Supplier<String> utcAnchor) { this(clock, utcAnchor, false); }
    private CapturePacketTrace(LongSupplier clock, Supplier<String> utcAnchor, boolean nativeClock) {
        this.nativeClock = nativeClock;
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
        row[8] = eventWait; row[9] = clockService; row[10] = 0; row[11] = acceptedSamples; ingressStarted = now();
    }
    void processed(boolean accepted) {
        maximumIngress = Math.max(maximumIngress, now() - ingressStarted);
        long[] row = rows[(int)((count - 1) % CAPACITY)];
        row[10] = accepted ? 1 : 2;
        if (accepted) acceptedSamples += row[7] / Short.BYTES;
    }
    void write(Path path) throws IOException {
        write(path, nativeClock ? GuestQpc.sample(this::now) : Optional.empty());
    }

    void write(Path path, Optional<GuestQpc> correlation) throws IOException {
        var text = new StringBuilder(8192);
        text.append("# capture-packet-trace v2 / diagnostic only; no completion or host-clock claim\n");
        field(text, "utcAnchorWithinOriginBracket", utcAnchor); field(text, "utcAnchorBracketNanos", anchorReadNanos);
        field(text, "startEnteredNanos", start); field(text, "startReturnedNanos", startReturned);
        field(text, "firstPacketAfterStartEnteredNanos", start < 0 || firstPacket < 0 ? -1 : firstPacket - start);
        field(text, "firstPacketAfterStartReturnedNanos", startReturned < 0 || firstPacket < 0 ? -1 : firstPacket - startReturned);
        field(text, "maximumObservedPacketGapNanos", maximumGap); field(text, "maximumAwaitCallNanos", maximumWait);
        field(text, "maximumEventWaitCallNanos", maximumEventWait); field(text, "maximumClockServiceCallNanos", maximumClockService);
        field(text, "maximumPacketReadCallNanos", maximumRead); field(text, "maximumIngressCallNanos", maximumIngress);
        field(text, "qpcCorrelation", correlation.isPresent() ? "guest" : "unavailable");
        correlation.ifPresent(anchor -> {
            field(text, "anchorQpcTicks", anchor.ticks());
            field(text, "qpcFrequency", anchor.frequency());
            field(text, "qpcBeforeNanos", anchor.beforeNanos());
            field(text, "qpcAfterNanos", anchor.afterNanos());
        });
        field(text, "observedPackets", count); field(text, "earlierRowsOmitted", Math.max(0, count - CAPACITY));
        text.append("sequence\tobservedNanos\tgapNanos\treadNanos\tdevicePosition\tqpc100ns\tflags\tpcmBytes\tlastEventWaitNanos\tlastClockServiceNanos\tacceptedPcmFirstSample\tingress\n");
        for (long index = Math.max(0, count - CAPACITY); index < count; index++) {
            var row = rows[(int)(index % CAPACITY)];
            for (int column = 0; column < 10; column++) text.append(row[column]).append('\t');
            text.append(row[11]).append('\t');
            text.append(row[10] == 1 ? "ACCEPTED" : row[10] == 2 ? "REJECTED" : "NOT_COMPLETED").append('\n');
        }
        Files.writeString(path, text, StandardOpenOption.CREATE_NEW);
    }
    record GuestQpc(long ticks, long frequency, long beforeNanos, long afterNanos) {
        private static Optional<GuestQpc> sample(LongSupplier nanos) {
            if (!System.getProperty("os.name").startsWith("Windows")) return Optional.empty();
            try {
                var frequency = new LongByReference();
                var ticks = new LongByReference();
                var counter = Counter.INSTANCE;
                if (!counter.QueryPerformanceFrequency(frequency) || frequency.getValue() <= 0) return Optional.empty();
                long before = nanos.getAsLong();
                boolean sampled = counter.QueryPerformanceCounter(ticks);
                long after = nanos.getAsLong();
                return sampled && after >= before
                        ? Optional.of(new GuestQpc(ticks.getValue(), frequency.getValue(), before, after))
                        : Optional.empty();
            } catch (RuntimeException | LinkageError unavailable) {
                return Optional.empty();
            }
        }
    }

    private interface Counter extends StdCallLibrary {
        Counter INSTANCE = Native.load("kernel32", Counter.class);
        boolean QueryPerformanceFrequency(LongByReference frequency);
        boolean QueryPerformanceCounter(LongByReference ticks);
    }

    private static void field(StringBuilder text, String key, Object value) { text.append("# ").append(key).append('\t').append(value).append('\n'); }
}
