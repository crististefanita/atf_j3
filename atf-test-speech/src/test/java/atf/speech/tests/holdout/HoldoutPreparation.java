package atf.speech.tests.holdout;

import atf.speech.audio.PcmWaveFile;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;

/** Explicit fixture preparation entry point, never called by default tests. No model, network or microphone. */
public final class HoldoutPreparation {
    private HoldoutPreparation() { }
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath(); var spec = FrozenHoldout.specification(); var pins = new ArrayList<FrozenHoldout.Pin>();
        var acquisition = new ObjectMapper().readTree(Path.of(args[1]).toFile());
        for (var sample : spec.samples()) {
            Path clean = root.resolve("clean/" + sample.id() + ".wav"); var metadata = PcmWaveFile.inspect(clean, 64_000_000, Duration.ofHours(1));
            var source = acquisition.path("assets").findValues("id").stream().filter(id -> id.asText().equals(sample.id())).findFirst();
            if (source.isEmpty()) throw new IOException("Missing independently downloaded source");
            com.fasterxml.jackson.databind.JsonNode asset = null;
            for (var candidate : acquisition.path("assets")) if (candidate.path("id").asText().equals(sample.id())) asset = candidate;
            String originalHash = Objects.requireNonNull(asset).path("sourceSha256").asText();
            if (!metadata.sha256().equals(asset.path("canonicalSha256").asText())) throw new IOException("Canonical input drift");
            short[] samples = pcm(clean);
            pins.add(new FrozenHoldout.Pin(sample.id(), "CLEAN", "clean/" + sample.id() + ".wav", metadata.sha256(), metadata.frames(), 0, Map.of(), originalHash, metadata.sha256()));
            long seed = Long.parseUnsignedLong(FrozenHoldout.textHash(spec.selection().seed() + "|" + sample.id()).substring(0, 8), 16);
            for (int snr : new int[]{20, 10}) {
                var mix = ControlledNoise.white(samples, seed, snr); String name = "snr" + snr + "/" + sample.id() + ".wav";
                Path target = root.resolve(name); Files.createDirectories(target.getParent()); write(target, mix.samples());
                pins.add(new FrozenHoldout.Pin(sample.id(), "WHITE_SNR" + snr, name, PcmWaveFile.sha256(target), metadata.frames(), seed,
                        Map.of("targetSnrDb", (double) snr, "measuredSnrDb", mix.measuredSnrDb(), "gain", mix.gain()), originalHash, metadata.sha256()));
            }
        }
        var result = new FrozenHoldout.Pins(1, PcmWaveFile.sha256(FrozenHoldout.specPath()), spec.source().revision(), acquisition.path("mediaPin").asText(), List.copyOf(pins));
        Path manifest = root.resolve("manifest.json");
        if (Files.exists(manifest)) throw new IOException("Choose a fresh prepared manifest; overwrite is forbidden");
        Files.writeString(manifest, new ObjectMapper().enable(com.fasterxml.jackson.databind.SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
                .writerWithDefaultPrettyPrinter().writeValueAsString(result) + "\n", StandardOpenOption.CREATE_NEW);
        System.out.println("HOLDOUT_MANIFEST=" + manifest); System.out.println("HOLDOUT_CASES=" + pins.size());
    }
    public static short[] pcm(Path file) throws IOException {
        try (var input = new RandomAccessFile(file.toFile(), "r")) {
            input.seek(12);
            while (input.getFilePointer() < input.length()) {
                byte[] name = new byte[4]; input.readFully(name); long length = Integer.toUnsignedLong(Integer.reverseBytes(input.readInt()));
                if (new String(name, java.nio.charset.StandardCharsets.US_ASCII).equals("data")) {
                    short[] samples = new short[Math.toIntExact(length / 2)]; for (int i = 0; i < samples.length; i++) samples[i] = Short.reverseBytes(input.readShort()); return samples;
                }
                input.seek(input.getFilePointer() + length + (length & 1));
            }
        }
        throw new IOException("Missing PCM data");
    }
    public static void write(Path file, short[] samples) throws IOException {
        var bytes = ByteBuffer.allocate(Math.addExact(44, Math.multiplyExact(samples.length, 2))).order(ByteOrder.LITTLE_ENDIAN);
        bytes.put("RIFF".getBytes()).putInt(bytes.capacity() - 8).put("WAVEfmt ".getBytes()).putInt(16).putShort((short) 1).putShort((short) 1);
        bytes.putInt(16000).putInt(32000).putShort((short) 2).putShort((short) 16).put("data".getBytes()).putInt(samples.length * 2);
        for (short sample : samples) bytes.putShort(sample); Files.write(file, bytes.array(), StandardOpenOption.CREATE_NEW);
    }
}
