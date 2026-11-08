package atf.speech.media.live;

import atf.speech.configuration.StrictProfileReader;
import atf.speech.sherpa.PinnedSpeechFile;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.Objects;

/** An operator-selected public watch URL and an explicitly prepared extractor. */
public record YouTubeLiveSettings(int schemaVersion, URI watchUrl, PinnedSpeechFile extractor, PinnedSpeechFile deno,
                                  int idleSeconds, int maximumDiagnosticBytes) {
    public YouTubeLiveSettings {
        Objects.requireNonNull(watchUrl); Objects.requireNonNull(extractor); Objects.requireNonNull(deno);
        if (schemaVersion != 2 || idleSeconds < 1 || idleSeconds > 120
                || maximumDiagnosticBytes < 128 || maximumDiagnosticBytes > 1_048_576
                || !"https".equals(watchUrl.getScheme()) || !"www.youtube.com".equals(watchUrl.getRawAuthority())
                || !"/watch".equals(watchUrl.getRawPath()) || watchUrl.getRawFragment() != null
                || watchUrl.getRawQuery() == null || !watchUrl.getRawQuery().matches("v=[A-Za-z0-9_-]{11}"))
            throw new IllegalArgumentException("Expected schema 2, a canonical public HTTPS YouTube watch URL and bounded live input settings");
    }
    public static YouTubeLiveSettings load(Path path) throws IOException {
        return StrictProfileReader.read(path, YouTubeLiveSettings.class, "YouTube live input");
    }
    public String videoId() { return watchUrl.getRawQuery().substring(2); }
}
