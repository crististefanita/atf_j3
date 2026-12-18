package atf.speech.whisper;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Pins executable, adjacent native libraries and model; OS libraries remain platform dependencies. */
final class RuntimeIntegrity {
    // Native files from the official v1.8.6 Windows x64 CPU archive.
    private static final Map<String, String> WINDOWS_1_8_6 = Map.of(
            "ggml-base.dll", "017cd9c859d0da3c6d0e8da120ec5641db7c8d1f266df7ce1f9eca42029186ba",
            "ggml-cpu.dll", "cb5bfd79c0255e282982527fee42d8aa8407b63ae46ef1acd395c3e21d1f52f9",
            "ggml.dll", "722ff1350efe25a1bffa048bef2a8aa7fe7552fce3c38d2c1505f99beb0fb1f7",
            "SDL2.dll", "de23db1694a3c7a4a735e7ecd3d214b2023cc2267922c6c35d30c7fc7370d677",
            "whisper-cli.exe", "111bd344b7bf0356818f2795a525cb5240ed0a99028fa9f3f1c68b4ff5b17b91",
            "whisper.dll", "aecc185550327461d74a7c89436e13a62e12cc408c05719e7a677e1586a9cda3");

    private RuntimeIntegrity() { }

    static boolean usesPinnedWindowsCompatibilityRelease(WhisperSettings settings) {
        return "1.8.6".equals(settings.engineVersion())
                && "whisper-cli.exe".equals(settings.executable())
                && settings.runtimeSha256().size() == WINDOWS_1_8_6.size()
                && WINDOWS_1_8_6.entrySet().stream().allMatch(pin ->
                    pin.getValue().equalsIgnoreCase(settings.runtimeSha256().get(pin.getKey())));
    }
    static void verify(WhisperSettings settings) throws IOException {
        if (!Files.isDirectory(settings.runtimeDirectory(), LinkOption.NOFOLLOW_LINKS)) throw invalid("Missing runtime directory");
        try (var files = Files.list(settings.runtimeDirectory())) {
            Set<String> libraries = files.map(path -> path.getFileName().toString())
                    .filter(name -> name.toLowerCase(Locale.ROOT).matches(".*\\.(dll|so|dylib)")).collect(Collectors.toSet());
            if (!settings.runtimeSha256().keySet().containsAll(libraries)) throw invalid("Unpinned native library in runtime directory");
        }
        for (var entry : settings.runtimeSha256().entrySet()) verifyHash(settings.runtimeDirectory().resolve(entry.getKey()), entry.getValue());
        verifyHash(settings.model(), settings.modelSha256());
        verifyHash(settings.vad().model(), settings.vad().modelSha256());
    }
    static void verifyHash(Path file, String hash) throws IOException {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || !PcmWaveFile.sha256(file).equalsIgnoreCase(hash)) throw invalid("Missing file or SHA-256 mismatch: " + file.getFileName());
    }
    private static SpeechFailure invalid(String message) { return new SpeechFailure(SpeechFailure.Kind.PROVENANCE, message); }
}

