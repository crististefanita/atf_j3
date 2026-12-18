package atf.speech.whisper;

import atf.speech.*;
import atf.speech.audio.PcmWaveFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/** CPU-only local file adapter. Each call owns a fresh run directory and native process. */
public final class WhisperCppTranscriber implements SpeechTranscriber {
    private final WhisperSettings settings;
    private final NativeProcess runner = new NativeProcess();
    public WhisperCppTranscriber(WhisperSettings settings) { this.settings = java.util.Objects.requireNonNull(settings); }

    @Override public Transcript transcribe(AudioFile input) throws IOException {
        long started = System.nanoTime(), deadline = started + Duration.ofSeconds(settings.timeoutSeconds()).toNanos();
        var original = PcmWaveFile.inspect(input.path(), settings.maxAudioBytes(), Duration.ofSeconds(settings.maxAudioSeconds()));
        RuntimeIntegrity.verify(settings);
        Files.createDirectories(settings.workDirectory());
        Path run = Files.createTempDirectory(settings.workDirectory(), "speech-");
        try {
            return recognize(original, run, started, deadline);
        } catch (IOException failure) {
            try { Files.writeString(run.resolve("failure.txt"), failure.toString()); }
            catch (IOException diagnostic) { failure.addSuppressed(diagnostic); }
            var kind = failure instanceof SpeechFailure typed ? typed.kind() : SpeechFailure.Kind.IO;
            throw new SpeechFailure(kind, failure.getMessage() + "; artifacts: " + run, failure, run);
        }
    }
    private Transcript recognize(PcmWaveFile.Metadata original, Path run, long started, long deadline) throws IOException {
        Path snapshot = run.resolve("input.wav");
        capture(original, snapshot);
        Duration validation = elapsed(started);
        Path executable = settings.runtimeDirectory().resolve(settings.executable());
        boolean compatibility = RuntimeIntegrity.usesPinnedWindowsCompatibilityRelease(settings);
        var version = runner.run(List.of(executable.toString(), compatibility ? "--help" : "--version"),
                settings.runtimeDirectory(), remaining(deadline), settings.maxOutputBytes(), null, run.resolve("version"));
        if (compatibility) {
            String help = version.stdout() + version.stderr();
            if (version.exit() != 0 || !help.contains("--vad-model") || !help.contains("--output-json")) {
                throw new SpeechFailure(SpeechFailure.Kind.PROVENANCE, "Pinned compatibility executable failed its CLI probe");
            }
        } else if (version.exit() != 0 || !version.stdout().strip().equals("whisper.cpp version: " + settings.engineVersion())) {
            throw new SpeechFailure(SpeechFailure.Kind.PROVENANCE, "Engine version probe did not match the pin");
        }
        Path prefix = run.resolve("transcript");
        List<String> command = inferenceCommand(executable, snapshot, prefix);
        Files.writeString(run.resolve("request.json"), new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(
                java.util.Map.of("schemaVersion", 2, "task", "transcribe", "language", "en", "audioSha256", original.sha256(),
                        "modelSha256", settings.modelSha256(), "runtimeSha256", settings.runtimeSha256(), "vad", settings.vad(),
                        "runtimeProbe", compatibility ? "PINNED_RELEASE_HELP" : "CLI_VERSION", "arguments", command)));
        var result = runner.run(command, settings.runtimeDirectory(), remaining(deadline), settings.maxOutputBytes(), Path.of(prefix + ".json"), run.resolve("process"));
        if (result.exit() != 0) throw new SpeechFailure(SpeechFailure.Kind.PROCESS_EXIT, "whisper.cpp exited with code " + result.exit());
        long parseStart = System.nanoTime();
        var parsed = WhisperJson.read(Path.of(prefix + ".json"), settings, original.duration());
        Files.writeString(run.resolve("transcript.txt"), parsed.text());
        Duration parsing = elapsed(parseStart);
        remaining(deadline);
        var evidence = new TranscriptionEvidence(original, settings.modelSha256(), settings.runtimeSha256(), settings.vad().evidence(), parsed.segments(), run,
                settings.threads(), validation, version.elapsed(), result.elapsed(), parsing, elapsed(started));
        return new Transcript(parsed.text(), new EngineIdentity("whisper.cpp", settings.engineVersion(), settings.modelName(),
                EngineIdentity.Origin.LOCAL_INFERENCE), Optional.of(evidence));
    }
    List<String> inferenceCommand(Path executable, Path snapshot, Path prefix) {
        return List.of(executable.toString(), "-m", settings.model().toString(), "-f", snapshot.toString(),
                "-l", "en", "-ng", "-nf", "-t", Integer.toString(settings.threads()), "-bs", "1", "-bo", "1",
                "-tp", "0", "-tpi", "0", "--vad", "-vm", settings.vad().model().toString(),
                "-vt", Double.toString(settings.vad().threshold()),
                "-vspd", Integer.toString(settings.vad().minimumSpeechMilliseconds()),
                "-vsd", Integer.toString(settings.vad().minimumSilenceMilliseconds()),
                "-vp", Integer.toString(settings.vad().speechPaddingMilliseconds()),
                "-oj", "-of", prefix.toString());
    }
    private void capture(PcmWaveFile.Metadata original, Path snapshot) throws IOException {
        try (var source = Files.newInputStream(original.path()); var target = Files.newOutputStream(snapshot)) {
            byte[] buffer = new byte[65536];
            long copied = 0;
            for (int count; (count = source.read(buffer)) >= 0;) {
                copied += count;
                if (copied > settings.maxAudioBytes()) throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Audio grew beyond the capture byte limit");
                target.write(buffer, 0, count);
            }
        }
        var captured = PcmWaveFile.inspect(snapshot, settings.maxAudioBytes(), Duration.ofSeconds(settings.maxAudioSeconds()));
        if (!captured.sha256().equals(original.sha256())) throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "Audio changed while capturing the input");
    }
    private static Duration elapsed(long start) { return Duration.ofNanos(System.nanoTime() - start); }
    private static Duration remaining(long deadline) throws SpeechFailure {
        long value = deadline - System.nanoTime();
        if (value <= 0) throw new SpeechFailure(SpeechFailure.Kind.TIMEOUT, "Transcription deadline expired");
        return Duration.ofNanos(value);
    }
}

