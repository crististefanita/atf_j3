package atf.speech.media;

import java.nio.file.Path;
import java.util.Map;

/** Original and normalized identities are distinct; recognition uses the canonical file only. */
public record PreparedAudio(Path original, String originalSha256, Path canonical, String canonicalSha256,
                             Map<String,String> conversion) {
    public PreparedAudio { conversion=Map.copyOf(conversion); }
}
