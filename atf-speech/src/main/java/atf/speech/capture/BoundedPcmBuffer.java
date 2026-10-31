package atf.speech.capture;

import java.util.*;

/** Nonblocking capture hand-off. Overflow makes loss explicit and invalidates this stream. */
public final class BoundedPcmBuffer implements AutoCloseable {
    private final int capacitySamples;
    private final ArrayDeque<PcmFrame> frames=new ArrayDeque<>();
    private int queuedSamples;
    private long nextSample,droppedSamples;
    private boolean closed,failed;
    public BoundedPcmBuffer(int capacitySamples) {
        if(capacitySamples<1 || capacitySamples>16_000*60)throw new IllegalArgumentException("Invalid capture capacity");
        this.capacitySamples=capacitySamples;
    }
    public synchronized void offer(PcmFrame frame) {
        ensureUsable();Objects.requireNonNull(frame);
        if(frame.firstSample()!=nextSample) {failed=true;throw new IllegalArgumentException("PCM gap or duplicate at sample "+nextSample);}
        if(frame.sampleCount()>capacitySamples-queuedSamples) {
            droppedSamples+=frame.sampleCount();failed=true;
            throw new IllegalStateException("PCM buffer overflow; dropped samples="+droppedSamples);
        }
        frames.addLast(frame);queuedSamples+=frame.sampleCount();nextSample=frame.endSample();
    }
    public synchronized Optional<PcmFrame> poll() {
        ensureUsable();var frame=frames.pollFirst();if(frame!=null)queuedSamples-=frame.sampleCount();return Optional.ofNullable(frame);
    }
    public synchronized long droppedSamples(){return droppedSamples;}
    public synchronized int queuedSamples(){return queuedSamples;}
    private void ensureUsable(){if(closed||failed)throw new IllegalStateException("Capture buffer closed or invalid after loss");}
    @Override public synchronized void close(){closed=true;frames.clear();queuedSamples=0;}
}
