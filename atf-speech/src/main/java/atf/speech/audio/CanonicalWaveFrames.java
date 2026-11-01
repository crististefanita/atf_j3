package atf.speech.audio;

import atf.speech.capture.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/** Sequential data-chunk reader for an already verified owned canonical WAV snapshot. */
public final class CanonicalWaveFrames implements PcmFrameSource {
    private final RandomAccessFile input;
    private final int chunkSamples;
    private long nextSample, remaining;
    private boolean closed;

    public CanonicalWaveFrames(PcmWaveFile.Metadata verified, int chunkSamples) throws IOException {
        if (chunkSamples < 1 || chunkSamples > 16000) throw new IllegalArgumentException("Invalid PCM frame size");
        this.chunkSamples = chunkSamples;
        input = new RandomAccessFile(verified.path().toFile(), "r");
        try {
            input.seek(12);
            while (input.getFilePointer() < input.length()) {
                byte[] kind = new byte[4]; input.readFully(kind); long size = Integer.toUnsignedLong(Integer.reverseBytes(input.readInt()));
                if (new String(kind, StandardCharsets.US_ASCII).equals("data")) {
                    if (size != verified.frames() * 2) throw new IOException("PCM snapshot changed after verification");
                    remaining = size; return;
                }
                input.seek(Math.addExact(input.getFilePointer(), size + (size & 1)));
            }
            throw new IOException("Verified snapshot lost its PCM chunk");
        } catch (IOException | RuntimeException failure) { try { input.close(); } catch (IOException close) { failure.addSuppressed(close); } throw failure; }
    }
    @Override public Optional<PcmFrame> read() throws IOException {
        if (closed) throw new IllegalStateException("PCM snapshot source closed");
        if (remaining == 0) return Optional.empty();
        byte[] data = new byte[(int)Math.min(remaining, chunkSamples * 2L)]; input.readFully(data);
        var frame = new PcmFrame(nextSample, data); nextSample = frame.endSample(); remaining -= data.length;
        return Optional.of(frame);
    }
    @Override public void close() throws IOException { if (!closed) { closed = true; input.close(); } }
}
