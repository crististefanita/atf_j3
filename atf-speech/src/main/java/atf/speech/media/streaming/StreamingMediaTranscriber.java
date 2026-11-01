package atf.speech.media.streaming;

import atf.speech.SpeechFailure;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.media.FfmpegSettings;
import atf.speech.streaming.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/** Local media -> incremental PCM -> persistent ASR. No full canonical WAV, hidden replay or network resolver. */
public final class StreamingMediaTranscriber {
    private final SpeechStreamEngine engine;
    private final FfmpegSettings media;
    private final MediaStreamSettings limits;
    private final SourceFactory sources;
    public StreamingMediaTranscriber(SpeechStreamEngine engine, FfmpegSettings media, MediaStreamSettings limits) {
        this(engine, media, limits, FfmpegPcmSource::open);
    }
    StreamingMediaTranscriber(SpeechStreamEngine engine, FfmpegSettings media, MediaStreamSettings limits, SourceFactory sources) {
        this.engine = Objects.requireNonNull(engine); this.media = Objects.requireNonNull(media); this.limits = Objects.requireNonNull(limits);
        this.sources = Objects.requireNonNull(sources);
    }
    public StreamingMediaResult transcribe(Path input, Consumer<StreamUpdate> partials) throws IOException {
        Objects.requireNonNull(partials);
        try (var source = sources.open(input, media, limits)) {
            try (var session = engine.open()) {
                boolean livePartial = false;
                for (var next = source.read(); next.isPresent(); next = source.read()) {
                    var update = session.accept(next.orElseThrow());
                    if (!update.text().isBlank() && source.active()) livePartial = true;
                    partials.accept(update);
                }
                long eof = System.nanoTime(); var finalResult = session.finish();
                var result = new StreamingMediaResult(finalResult, source.evidence(), livePartial, Duration.ofNanos(System.nanoTime() - eof));
                Files.writeString(source.directory().resolve("media-stream-receipt.json"), SpeechJsonWriter.write(Map.of("schemaVersion", 1,
                        "status", "FINAL", "sessionId", result.stream().evidence().sessionId(), "media", result.media(),
                        "partialWhileDecoderActive", result.partialWhileDecoderActive(), "decoderEofToFinal", result.decoderEofToFinal())));
                return result;
            } catch (IOException | RuntimeException failure) {
                try { Files.writeString(source.directory().resolve("media-stream-failure.txt"), failure.toString()); } catch (IOException detail) { failure.addSuppressed(detail); }
                throw new SpeechFailure(failure instanceof SpeechFailure typed ? typed.kind() : SpeechFailure.Kind.IO,
                        "Streaming media failed without replay; artifacts: " + source.directory(), failure, source.directory());
            }
        }
    }
    @FunctionalInterface interface SourceFactory { FfmpegPcmSource open(Path input, FfmpegSettings media, MediaStreamSettings limits) throws IOException; }
}
