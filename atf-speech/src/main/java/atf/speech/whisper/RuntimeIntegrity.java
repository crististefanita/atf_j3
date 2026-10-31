package atf.speech.whisper;

import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** Pins executable, adjacent native libraries and model; OS libraries remain platform dependencies. */
final class RuntimeIntegrity {
    private RuntimeIntegrity() { }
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

