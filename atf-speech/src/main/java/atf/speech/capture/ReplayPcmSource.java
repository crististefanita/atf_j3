package atf.speech.capture;

import java.util.*;

/** Controlled replay of canonical samples; wall-clock speed cannot alter indexing. No device is opened. */
public final class ReplayPcmSource implements PcmFrameSource {
    private final byte[] pcm;
    private final int chunkBytes;
    private int position;
    private boolean closed;
    public ReplayPcmSource(byte[] pcm,int chunkSamples) {
        if(pcm==null || pcm.length%2!=0 || pcm.length>64_000_000 || chunkSamples<1 || chunkSamples>160000)throw new IllegalArgumentException("Invalid bounded replay");
        this.pcm=pcm.clone();chunkBytes=chunkSamples*2;
    }
    @Override public Optional<PcmFrame> read() {
        if(closed)throw new IllegalStateException("PCM source closed");
        if(position==pcm.length)return Optional.empty();
        int end=Math.min(pcm.length,position+chunkBytes);
        var frame=new PcmFrame(position/2,Arrays.copyOfRange(pcm,position,end));position=end;return Optional.of(frame);
    }
    @Override public void close(){closed=true;}
}
