package atf.speech.media.streaming;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import atf.speech.media.FfmpegSettings;
import atf.speech.process.BoundedProcess;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;

/** Finite owned local input; no URL, playlist, mutable expected transcript or full canonical WAV. */
record MediaInputSnapshot(Path original, Path file, String hash, long bytes, String format, String demuxer) {
    private static final Map<String, String> FORMATS = Map.of("wav", "wav", "mp3", "mp3", "mp4", "mov", "m4a", "mov",
            "flac", "flac", "ogg", "ogg", "aac", "aac", "webm", "matroska");
    static MediaInputSnapshot capture(Path source, FfmpegSettings profile, Path directory) throws IOException {
        Path input = source.toAbsolutePath().normalize();
        if (!Files.isRegularFile(input, LinkOption.NOFOLLOW_LINKS) || Files.size(input) < 1 || Files.size(input) > profile.maximumInputBytes())
            throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Missing, empty or over-budget local media input");
        String name = input.getFileName().toString(); String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!FORMATS.containsKey(extension)) throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Unsupported local streaming media format");
        if (!Files.isRegularFile(profile.executable()) || !PcmWaveFile.sha256(profile.executable()).equalsIgnoreCase(profile.sha256()))
            throw new SpeechFailure(SpeechFailure.Kind.PROVENANCE, "FFmpeg pin mismatch");
        var version = new BoundedProcess().run(List.of(profile.executable().toString(), "-version"), profile.executable().getParent(),
                Duration.ofSeconds(Math.min(10, profile.timeoutSeconds())), 65536);
        Files.writeString(directory.resolve("version.stdout.log"), version.stdout()); Files.writeString(directory.resolve("version.stderr.log"), version.stderr());
        if (version.exit() != 0 || !version.stdout().startsWith("ffmpeg version " + profile.version() + "-"))
            throw new SpeechFailure(SpeechFailure.Kind.PROVENANCE, "FFmpeg version mismatch");
        String hash = PcmWaveFile.sha256(input); Path snapshot = directory.resolve("source." + extension); long count = 0;
        try (var from = Files.newInputStream(input); var to = Files.newOutputStream(snapshot, StandardOpenOption.CREATE_NEW)) {
            byte[] buffer = new byte[65536];
            for (int read; (read = from.read(buffer)) >= 0;) {
                count += read;
                if (count > profile.maximumInputBytes()) throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Media grew beyond snapshot budget");
                to.write(buffer, 0, read);
            }
        }
        if (!PcmWaveFile.sha256(snapshot).equals(hash)) throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Media changed during capture");
        return new MediaInputSnapshot(input, snapshot, hash, count, extension, FORMATS.get(extension));
    }
}
