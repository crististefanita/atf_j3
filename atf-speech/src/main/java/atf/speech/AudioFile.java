package atf.speech;

import java.nio.file.Path;
import java.util.Objects;

/** An input reference; the engine adapter must validate and decode the actual audio. */
public record AudioFile(Path path) {
    public AudioFile { path = Objects.requireNonNull(path, "path").toAbsolutePath().normalize(); }
}
