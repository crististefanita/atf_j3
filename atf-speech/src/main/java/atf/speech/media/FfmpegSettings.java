package atf.speech.media;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import atf.speech.SpeechFailure;
import java.nio.file.*;
import java.io.IOException;
import java.util.Objects;

/** Separate media profile: never weakens the strict Whisper configuration schema. */
public record FfmpegSettings(int schemaVersion, Path executable, String sha256, String version,
                             long maximumInputBytes, int timeoutSeconds) {
    public FfmpegSettings {
        if(schemaVersion!=1 || !Objects.requireNonNull(executable).isAbsolute()
                || !Objects.requireNonNull(sha256).matches("[a-fA-F0-9]{64}")
                || !Objects.requireNonNull(version).matches("[0-9]+[.][0-9]+[.][0-9]+")
                || maximumInputBytes<44 || maximumInputBytes>2_000_000_000L
                || timeoutSeconds<1 || timeoutSeconds>3600) throw new IllegalArgumentException("Invalid pinned media profile");
        executable=executable.normalize();
    }
    public static FfmpegSettings load(Path file) throws IOException {
        if(!Files.isRegularFile(file)||Files.size(file)>65536) throw new SpeechFailure(SpeechFailure.Kind.CONFIGURATION,"Missing or oversized media profile");
        try { return new ObjectMapper(new YAMLFactory().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION))
                .readValue(file.toFile(),FfmpegSettings.class); }
        catch(IOException|IllegalArgumentException failure) {throw new SpeechFailure(SpeechFailure.Kind.CONFIGURATION,"Invalid media profile",failure);}
    }
}
