package atf.speech.capture;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class PcmCaptureContractTest {
    @Test void replayPreservesEverySampleIncludingIncompleteFinalChunk() throws Exception {
        byte[] samples=new byte[22];for(int i=0;i<samples.length;i++)samples[i]=(byte)i;
        var recovered=new java.io.ByteArrayOutputStream();
        try(var source=new ReplayPcmSource(samples,4);var buffer=new BoundedPcmBuffer(8)) {
            long next=0;int chunks=0;
            for(var frame=source.read();frame.isPresent();frame=source.read()) {
                assertEquals(next,frame.orElseThrow().firstSample());buffer.offer(frame.orElseThrow());
                var actual=buffer.poll().orElseThrow();recovered.write(actual.pcm());next=actual.endSample();chunks++;
            }
            assertEquals(11,next);assertEquals(3,chunks);assertEquals(0,buffer.droppedSamples());
        }
        assertArrayEquals(samples,recovered.toByteArray());
    }
    @Test void frameAndReplayDoNotExposeMutableBackingAudio() throws Exception {
        byte[] input={1,2,3,4};var frame=new PcmFrame(0,input);input[0]=99;
        assertEquals(1,frame.pcm()[0]);byte[] copy=frame.pcm();copy[0]=44;assertEquals(1,frame.pcm()[0]);
        var source=new ReplayPcmSource(input,1);input[0]=55;assertEquals(99,source.read().orElseThrow().pcm()[0]);source.close();source.close();
        assertThrows(IllegalStateException.class,source::read);
    }
    @Test void overflowIsExplicitAndInvalidatesTheWholeStream() {
        try(var buffer=new BoundedPcmBuffer(2)) {
            buffer.offer(new PcmFrame(0,new byte[4]));
            assertThrows(IllegalStateException.class,()->buffer.offer(new PcmFrame(2,new byte[2])));
            assertEquals(1,buffer.droppedSamples());assertThrows(IllegalStateException.class,buffer::poll);
        }
    }
    @Test void gapsAndDuplicatesCannotBecomeAnApparentlyContinuousStream() {
        for(long start:new long[]{0,2})try(var buffer=new BoundedPcmBuffer(10)) {
            buffer.offer(new PcmFrame(0,new byte[2]));
            assertThrows(IllegalArgumentException.class,()->buffer.offer(new PcmFrame(start,new byte[2])));
            assertThrows(IllegalStateException.class,buffer::poll);
        }
    }
    @Test void malformedUnboundedAndOverflowingFramesAreRejected() {
        assertThrows(IllegalArgumentException.class,()->new PcmFrame(0,new byte[3]));
        assertThrows(ArithmeticException.class,()->new PcmFrame(Long.MAX_VALUE,new byte[2]));
        assertThrows(IllegalArgumentException.class,()->new ReplayPcmSource(new byte[2],0));
    }
}
