package atf.speech.media;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.process.BoundedProcess;
import atf.speech.whisper.WhisperSettings;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;

/** File-only preparation. Original identity and canonical PCM facts do not require ASR. */
public final class LocalMediaPreparation {
    private final WhisperSettings speech;
    private final Optional<FfmpegSettings> media;

    public LocalMediaPreparation(WhisperSettings speech, Optional<FfmpegSettings> media) {
        this.speech = Objects.requireNonNull(speech);
        this.media = Objects.requireNonNull(media);
    }

    public PreparedAudio prepare(Path file) throws IOException {
        long started = System.nanoTime();
        Path input = file.toAbsolutePath().normalize();
        if (!Files.isRegularFile(input, LinkOption.NOFOLLOW_LINKS)) throw failure(SpeechFailure.Kind.AUDIO, "Local input file is missing");
        var format = format(input);
        PcmWaveFile.Metadata canonical = null;
        if (format == PreparationEvidence.Format.WAV) {
            try { canonical = inspect(input); }
            catch (SpeechFailure unsupported) { if (media.isEmpty()) throw unsupported; }
        }
        FfmpegSettings profile = canonical == null ? media.orElseThrow(() ->
                failure(SpeechFailure.Kind.CONFIGURATION, "MP3/MP4 or non-canonical WAV requires an explicit media profile")) : null;
        if (profile != null) verifyTool(input, profile);
        Files.createDirectories(speech.workDirectory());
        Path run = Files.createTempDirectory(speech.workDirectory(), "media-");
        try {
            if (canonical != null) return complete(input, canonical.sha256(), canonical.bytes(), canonical, format,
                    null, run, Duration.ZERO, started, List.of());
            return convert(input, format, profile, run, started);
        } catch (IOException problem) {
            try { Files.writeString(run.resolve("failure.txt"), problem.toString()); }
            catch (IOException diagnostic) { problem.addSuppressed(diagnostic); }
            throw new SpeechFailure(problem instanceof SpeechFailure typed ? typed.kind() : SpeechFailure.Kind.IO,
                    "Media preparation failed; artifacts: " + run, problem, run);
        }
    }

    private static PreparationEvidence.Format format(Path input) throws SpeechFailure {
        String name = input.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".wav")) return PreparationEvidence.Format.WAV;
        if (name.endsWith(".mp3")) return PreparationEvidence.Format.MP3;
        if (name.endsWith(".mp4")) return PreparationEvidence.Format.MP4;
        throw failure(SpeechFailure.Kind.AUDIO, "Supported input extensions: WAV, MP3, MP4");
    }

    private static void verifyTool(Path input, FfmpegSettings profile) throws IOException {
        if (Files.size(input) > profile.maximumInputBytes()) throw failure(SpeechFailure.Kind.AUDIO, "Media input exceeds byte budget");
        if (!Files.isRegularFile(profile.executable(), LinkOption.NOFOLLOW_LINKS)
                || !PcmWaveFile.sha256(profile.executable()).equalsIgnoreCase(profile.sha256())) {
            throw failure(SpeechFailure.Kind.PROVENANCE, "FFmpeg executable hash mismatch");
        }
    }

    private PreparedAudio convert(Path input, PreparationEvidence.Format format, FfmpegSettings profile,
                                  Path run, long started) throws IOException {
        long deadline = started + Duration.ofSeconds(profile.timeoutSeconds()).toNanos();
        String originalHash = PcmWaveFile.sha256(input);
        Path snapshot = capture(input, format, profile.maximumInputBytes(), run);
        if (!PcmWaveFile.sha256(snapshot).equals(originalHash)) throw failure(SpeechFailure.Kind.AUDIO, "Source changed during capture");
        var process = new BoundedProcess();
        var version = process.run(List.of(profile.executable().toString(), "-version"),
                profile.executable().getParent(), remaining(deadline), 65536);
        Files.writeString(run.resolve("version.stdout.log"), version.stdout());
        if (version.exit() != 0 || !version.stdout().startsWith("ffmpeg version " + profile.version() + "-")) {
            throw failure(SpeechFailure.Kind.PROVENANCE, "FFmpeg version does not match the media profile");
        }
        Path output = run.resolve("canonical.wav");
        String demuxer = format == PreparationEvidence.Format.MP4 ? "mov" : format.name().toLowerCase(Locale.ROOT);
        List<String> command = List.of(profile.executable().toString(), "-nostdin", "-hide_banner", "-loglevel", "error",
                "-protocol_whitelist", "file,pipe", "-f", demuxer, "-i", snapshot.toString(), "-map", "0:a:0", "-vn", "-sn", "-dn",
                "-ac", "1", "-ar", "16000", "-c:a", "pcm_s16le", "-map_metadata", "-1", "-f", "wav", output.toString());
        Files.writeString(run.resolve("arguments.json"), SpeechJsonWriter.write(command));
        var converted = process.run(command, profile.executable().getParent(), remaining(deadline), 1048576, output, speech.maxAudioBytes());
        Files.writeString(run.resolve("conversion.stderr.log"), converted.stderr());
        if (converted.exit() != 0) throw failure(SpeechFailure.Kind.PROCESS_EXIT, "FFmpeg failed or the input has no usable first audio track");
        var prepared = complete(input, originalHash, Files.size(snapshot), inspect(output), format,
                profile, run, converted.elapsed(), started, command);
        remaining(deadline);
        return prepared;
    }

    private static Path capture(Path input, PreparationEvidence.Format format, long maximumBytes, Path run) throws IOException {
        Path snapshot = run.resolve("source." + format.name().toLowerCase(Locale.ROOT));
        try (var source = Files.newInputStream(input); var target = Files.newOutputStream(snapshot)) {
            long copied = 0;
            byte[] buffer = new byte[65536];
            for (int count; (count = source.read(buffer)) >= 0;) {
                copied += count;
                if (copied > maximumBytes) throw failure(SpeechFailure.Kind.AUDIO, "Media input grew beyond byte budget");
                target.write(buffer, 0, count);
            }
        }
        return snapshot;
    }

    private PreparedAudio complete(Path input, String originalHash, long sourceBytes, PcmWaveFile.Metadata audio,
                                   PreparationEvidence.Format format, FfmpegSettings profile, Path run,
                                   Duration conversion, long started, List<String> arguments) throws IOException {
        Duration beforeReceipt = Duration.ofNanos(System.nanoTime() - started);
        var mode = profile == null ? PreparationEvidence.Mode.CANONICAL_WAV : PreparationEvidence.Mode.FFMPEG_NORMALIZATION;
        var tool = profile == null ? null : new PreparationEvidence.Tool("FFmpeg", profile.version(), profile.sha256());
        var evidence = new PreparationEvidence(mode, format, sourceBytes, audio, tool, 0, run, conversion, beforeReceipt);
        var legacy = new LinkedHashMap<String, String>();
        legacy.put("mode", profile == null ? "canonical WAV / no transformation" : "FFmpeg / first audio track / PCM16 mono 16000 Hz / no clipping");
        legacy.put("source format", format.name());
        legacy.put("source SHA-256", originalHash);
        legacy.put("canonical SHA-256", audio.sha256());
        legacy.put("conversion process wall", conversion.toString());
        legacy.put("preparation total wall", beforeReceipt.toString());
        legacy.put("artifacts", run.toString());
        if (tool != null) { legacy.put("ffmpeg version", tool.version()); legacy.put("ffmpeg SHA-256", tool.sha256()); }
        var prepared = new PreparedAudio(input, originalHash, audio.path(), audio.sha256(), legacy, evidence);
        MediaPreparationReceipt.write(prepared, arguments);
        return prepared;
    }

    private PcmWaveFile.Metadata inspect(Path file) throws IOException {
        return PcmWaveFile.inspect(file, speech.maxAudioBytes(), Duration.ofSeconds(speech.maxAudioSeconds()));
    }
    private static SpeechFailure failure(SpeechFailure.Kind kind, String message) { return new SpeechFailure(kind, message); }
    private static Duration remaining(long deadline) throws SpeechFailure {
        long value = deadline - System.nanoTime();
        if (value <= 0) throw failure(SpeechFailure.Kind.TIMEOUT, "Media preparation deadline expired");
        return Duration.ofNanos(value);
    }
}