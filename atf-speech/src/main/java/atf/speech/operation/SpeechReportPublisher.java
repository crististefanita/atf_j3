package atf.speech.operation;

import atf.speech.Transcript;
import atf.speech.media.PreparedAudio;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;

/** Optional presentation port. Speech stays independent of Reporting, JUnit and any renderer. */
public interface SpeechReportPublisher {
    void publish(Path report, Path transcript, Optional<Path> metadata, PreparedAudio input,
                 Transcript result, String metadataJson, Duration preparationAndRecognition) throws IOException;
}
