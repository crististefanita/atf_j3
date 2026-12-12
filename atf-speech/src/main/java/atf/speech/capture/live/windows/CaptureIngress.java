package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureEvidence;
import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.CaptureSettings;
import atf.speech.capture.live.wasapi.CaptureDevice;
import atf.speech.capture.*;
import java.io.IOException;
import java.security.*;
import java.util.*;

/** Nonblocking native producer, bounded consumer hand-off, exact final fragment. Empty queue is never EOF. */
final class CaptureIngress implements AutoCloseable {
    private final BoundedPcmBuffer buffer;
    private final byte[] pending;
    private final MessageDigest digest;
    private int pendingBytes, peakQueue;
    private long packets, captured, offered, silent, firstPosition = -1, lastPosition = -1, firstQpc = -1, lastQpc = -1;
    private boolean initialMarker, complete;
    private long repeatedPositions, qpcRegressions;
    private long lastIngress, maximumIngressGap;
    private IOException failure;
    CaptureIngress(CaptureSettings settings) {
        buffer = new BoundedPcmBuffer(settings.queueSamples()); pending = new byte[settings.frameSamples() * 2];
        try { digest = MessageDigest.getInstance("SHA-256"); } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
        // Initialize frame transport and the digest provider before the native clock starts.
        // These bytes are discarded and never enter the capture queue, hash or ASR session.
        new PcmFrame(0, new byte[2]).pcm(); digest.digest(new byte[64]); digest.reset();
    }
    synchronized void accept(CaptureDevice.Packet packet) throws IOException {
        usable(); byte[] pcm = packet.pcm(); int flags = packet.flags();
        long received = System.nanoTime(); if (lastIngress != 0) maximumIngressGap = Math.max(maximumIngressGap, received - lastIngress); lastIngress = received;
        if (pcm.length == 0 || (pcm.length & 1) != 0 || (flags & ~7) != 0 || packet.devicePosition() < 0 || packet.qpc100ns() < 0)
            throw reject(new CaptureFailure(CaptureFailure.Kind.PROTOCOL, "Malformed native PCM packet"));
        // First-call discontinuity has no prior packet to correlate. Preserve its actual origin; never add a guessed prefix.
        // WASAPI may split a native chunk into packets sharing a device position (see the atlas's Chromium reference).
        if ((flags & 4) != 0 || ((flags & 1) != 0 && packets > 0) || (packets > 0 && packet.devicePosition() < lastPosition)) {
            String reason = (flags & 4) != 0 ? "invalid native timestamp" : (flags & 1) != 0 ? "native discontinuity flag" : "regressed device position";
            throw reject(new CaptureFailure(CaptureFailure.Kind.DISCONTINUITY, reason + " / packetSequence=" + (packets + 1)
                    + " / acceptedPackets=" + packets + " / position=" + packet.devicePosition() + " / flags=" + flags));
        }
        if (packets == 0) { firstPosition = packet.devicePosition(); firstQpc = packet.qpc100ns(); initialMarker = (flags & 1) != 0; }
        else { if (packet.devicePosition() == lastPosition) repeatedPositions++; if (packet.qpc100ns() <= lastQpc) qpcRegressions++; }
        lastPosition = packet.devicePosition(); lastQpc = packet.qpc100ns(); packets++; captured += pcm.length / 2;
        if ((flags & 2) != 0) silent += pcm.length / 2;
        digest.update(pcm);
        for (int offset = 0; offset < pcm.length;) {
            int count = Math.min(pending.length - pendingBytes, pcm.length - offset);
            System.arraycopy(pcm, offset, pending, pendingBytes, count); offset += count; pendingBytes += count;
            if (pendingBytes == pending.length) publish();
        }
    }
    private void publish() throws IOException {
        if (pendingBytes == 0) return;
        try {
            byte[] payload = pendingBytes == pending.length ? pending : Arrays.copyOf(pending, pendingBytes);
            var frame = new PcmFrame(offered, payload);
            buffer.offer(frame);
            offered = frame.endSample(); pendingBytes = 0; peakQueue = Math.max(peakQueue, buffer.queuedSamples()); notifyAll();
        } catch (IllegalArgumentException | IllegalStateException loss) { throw reject(new CaptureFailure(CaptureFailure.Kind.OVERFLOW, "Capture queue invalidated; dropped samples=" + buffer.droppedSamples(), loss)); }
    }
    synchronized void finish() throws IOException { usable(); publish(); complete = true; notifyAll(); }
    synchronized Optional<PcmFrame> take() throws IOException {
        while (true) {
            if (failure != null) throw failure;
            var frame = buffer.poll(); if (frame.isPresent() || complete) return frame;
            try { wait(); } catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); throw reject(new CaptureFailure(CaptureFailure.Kind.INTERRUPTED, "Capture hand-off interrupted", interrupted)); }
        }
    }
    synchronized IOException reject(IOException detail) { if (failure == null) failure = detail; else if (failure != detail) failure.addSuppressed(detail); notifyAll(); return failure; }
    private void usable() throws IOException { if (failure != null) throw failure; if (complete) throw new IOException("Capture ingress is terminal"); }
    synchronized CaptureEvidence.Statistics statistics() {
        return new CaptureEvidence.Statistics(packets, captured, silent, initialMarker, firstPosition, lastPosition, firstQpc,
                lastQpc, peakQueue, buffer.droppedSamples(), repeatedPositions, qpcRegressions, maximumIngressGap);
    }
    synchronized String sha256() { return HexFormat.of().formatHex(digest.digest()); }
    @Override public synchronized void close() { if (failure == null && !complete) reject(new CaptureFailure(CaptureFailure.Kind.CANCELLED, "Capture cancelled")); buffer.close(); notifyAll(); }
}
