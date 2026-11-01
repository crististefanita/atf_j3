package atf.speech.tests.holdout;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class ControlledNoiseTest {
    @Test void reportsRealizedSnrAndPreservesLengthWithoutClipping() {
        short[] clean = new short[16000]; for (int i = 0; i < clean.length; i++) clean[i] = (short) (32000 * Math.sin(i * .12));
        for (int snr : new int[]{10, 20}) {
            var mixed = ControlledNoise.white(clean, 42, snr);
            assertEquals(clean.length, mixed.samples().length); assertEquals(snr, mixed.measuredSnrDb(), .01);
            assertTrue(mixed.gain() > 0 && mixed.gain() <= 1);
            for (short sample : mixed.samples()) assertTrue(Math.abs((int) sample) < 32767);
            assertArrayEquals(mixed.samples(), ControlledNoise.white(clean, 42, snr).samples());
        }
    }
    @Test void silenceAndInvalidSnrCannotAcquireAnInventedSignalToNoiseRatio() {
        assertThrows(IllegalArgumentException.class, () -> ControlledNoise.white(new short[10], 1, 10));
        for (double snr : new double[]{Double.NaN, Double.POSITIVE_INFINITY, -1, 61})
            assertThrows(IllegalArgumentException.class, () -> ControlledNoise.white(new short[]{1, -1}, 1, snr));
    }
}
