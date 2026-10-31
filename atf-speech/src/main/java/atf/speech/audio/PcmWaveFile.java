package atf.speech.audio;

import atf.speech.SpeechFailure;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;

/** Bounded, strict PCM16/mono/16kHz WAV acceptance. No implicit decoding or resampling. */
public final class PcmWaveFile {
    private PcmWaveFile() { }
    public record Metadata(Path path, long bytes, long frames, String sha256) {
        public Duration duration() { return Duration.ofNanos(frames * 1_000_000_000L / 16_000); }
    }
    public static Metadata inspect(Path path, long maxBytes, Duration maxDuration) throws IOException {
        if (maxBytes < 44 || maxDuration.isNegative() || maxDuration.isZero()) throw new IllegalArgumentException("Invalid audio limits");
        if (!Files.isRegularFile(path) || Files.size(path) < 44 || Files.size(path) > maxBytes) {
            throw invalid("Missing, empty or oversized WAV");
        }
        long size = Files.size(path);
        long dataBytes = -1;
        boolean format = false;
        try (var file = new RandomAccessFile(path.toFile(), "r")) {
            if (!id(file).equals("RIFF") || uint(file) + 8 != size || !id(file).equals("WAVE")) throw invalid("Invalid RIFF/WAVE length or signature");
            int chunks = 0;
            while (file.getFilePointer() < size) {
                if (++chunks > 1024 || size - file.getFilePointer() < 8) throw invalid("Invalid WAV chunk table");
                String type = id(file);
                long bytes = uint(file), start = file.getFilePointer(), end = start + bytes + (bytes & 1);
                if (end > size) throw invalid("Truncated WAV chunk");
                if (type.equals("fmt ")) {
                    if (format || bytes != 16 || ushort(file) != 1 || ushort(file) != 1 || uint(file) != 16000
                            || uint(file) != 32000 || ushort(file) != 2 || ushort(file) != 16) {
                        throw invalid("Only PCM16 mono 16000Hz with a canonical fmt chunk is supported");
                    }
                    format = true;
                } else if (type.equals("data")) {
                    if (!format || dataBytes >= 0 || bytes == 0 || (bytes & 1) != 0) throw invalid("Invalid or repeated PCM data chunk");
                    dataBytes = bytes;
                }
                file.seek(end);
            }
        } catch (java.io.EOFException failure) { throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Truncated WAV", failure); }
        if (!format || dataBytes < 0) throw invalid("Missing WAV format or PCM data");
        long frames = dataBytes / 2;
        if (Duration.ofNanos(frames * 1_000_000_000L / 16000).compareTo(maxDuration) > 0) throw invalid("Audio duration exceeds limit");
        return new Metadata(path.toAbsolutePath().normalize(), size, frames, sha256(path));
    }
    public static String sha256(Path file) throws IOException {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            try (var input = Files.newInputStream(file)) {
                byte[] buffer = new byte[65536];
                for (int count; (count = input.read(buffer)) >= 0;) if (count > 0) digest.update(buffer, 0, count);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException failure) { throw new IllegalStateException(failure); }
    }
    private static String id(RandomAccessFile file) throws IOException {
        byte[] value = new byte[4];
        file.readFully(value);
        return new String(value, java.nio.charset.StandardCharsets.US_ASCII);
    }
    private static long uint(RandomAccessFile file) throws IOException { return Integer.toUnsignedLong(Integer.reverseBytes(file.readInt())); }
    private static int ushort(RandomAccessFile file) throws IOException { return Short.toUnsignedInt(Short.reverseBytes(file.readShort())); }
    private static SpeechFailure invalid(String message) { return new SpeechFailure(SpeechFailure.Kind.AUDIO, message); }
}

