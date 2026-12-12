package atf.speech.tests.holdout;

/** Deterministic test augmentation in PCM units. A common headroom gain prevents clipping without changing SNR. */
public final class ControlledNoise {
    public record Mix(short[] samples, double gain, double measuredSnrDb) {
        public Mix { samples = samples.clone(); }
        @Override public short[] samples() { return samples.clone(); }
    }
    private ControlledNoise() { }
    public static Mix white(short[] source, long seed, double snrDb) {
        if (source.length == 0 || !Double.isFinite(snrDb) || snrDb < 0 || snrDb > 60) throw new IllegalArgumentException("Invalid fixture SNR");
        var noise = new double[source.length]; double signalEnergy = 0, noiseEnergy = 0; long state = seed & 0xffffffffL;
        for (int i = 0; i < source.length; i++) {
            state = (1664525L * state + 1013904223L) & 0xffffffffL;
            noise[i] = 2.0 * (state >>> 8) / 16777216.0 - 1;
            signalEnergy += (double) source[i] * source[i]; noiseEnergy += noise[i] * noise[i];
        }
        if (signalEnergy == 0) throw new IllegalArgumentException("SNR has no speech denominator for silence");
        double scale = Math.sqrt(signalEnergy / noiseEnergy) / Math.pow(10, snrDb / 20), peak = 0;
        for (int i = 0; i < source.length; i++) peak = Math.max(peak, Math.abs(source[i] + noise[i] * scale));
        double gain = Math.min(1, 0.98 * Short.MAX_VALUE / peak), errorEnergy = 0, finalSignalEnergy = 0;
        short[] mixed = new short[source.length];
        for (int i = 0; i < source.length; i++) {
            mixed[i] = (short) Math.round(gain * (source[i] + noise[i] * scale));
            double clean = gain * source[i], error = mixed[i] - clean;
            finalSignalEnergy += clean * clean; errorEnergy += error * error;
        }
        return new Mix(mixed, gain, 10 * Math.log10(finalSignalEnergy / errorEnergy));
    }
}
