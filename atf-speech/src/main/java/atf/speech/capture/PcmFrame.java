package atf.speech.capture;

/** Immutable PCM16 mono 16 kHz slice, indexed on the original sample timeline. */
public record PcmFrame(long firstSample, byte[] pcm) {
    public PcmFrame {
        if(firstSample<0 || pcm==null || pcm.length==0 || pcm.length%2!=0 || pcm.length>320000)throw new IllegalArgumentException("Invalid canonical PCM frame");
        pcm=pcm.clone();Math.addExact(firstSample,pcm.length/2);
    }
    @Override public byte[] pcm() {return pcm.clone();}
    @Override public boolean equals(Object other) {
        return other instanceof PcmFrame frame && firstSample==frame.firstSample && java.util.Arrays.equals(pcm,frame.pcm);
    }
    @Override public int hashCode() {return 31*Long.hashCode(firstSample)+java.util.Arrays.hashCode(pcm);}
    public int sampleCount(){return pcm.length/2;}
    public long endSample(){return firstSample+sampleCount();}
}
