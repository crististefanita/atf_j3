package atf.speech.media.live;

import atf.speech.media.FfmpegSettings;
import atf.speech.sherpa.PinnedSpeechFile;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

/** Acquisition resolves live HLS and delegates audio decoding to the pinned FFmpeg. */
final class YouTubePipeline {
    private static final String LIVE_HLS_FORMAT = "bestaudio[protocol^=m3u8]/best[protocol^=m3u8]";
    private static final String PCM_OUTPUT = "ffmpeg_o:-nostdin -nostats -loglevel warning -xerror -map 0:a:0 -vn -sn -dn -ac 1 -ar 16000 -c:a pcm_s16le -f s16le";
    private YouTubePipeline() { }

    static LivePcmPipe open(YouTubeLiveSettings settings, FfmpegSettings media, Path directory, int frameSamples) throws IOException {
        settings.extractor().verify();
        settings.deno().verify();
        new PinnedSpeechFile(media.executable(), media.sha256()).verify();
        return new LivePcmPipe(command(settings, media, directory), frameSamples,
                Duration.ofSeconds(settings.idleSeconds()), settings.maximumDiagnosticBytes());
    }

    static ProcessBuilder command(YouTubeLiveSettings settings, FfmpegSettings media, Path directory) {
        return new ProcessBuilder(settings.extractor().path().toString(), "--ignore-config", "--no-plugin-dirs",
                "--no-remote-components", "--no-js-runtimes", "--js-runtimes", "deno:" + settings.deno().path(),
                "--no-playlist", "--no-cache-dir", "--no-live-from-start", "--no-progress",
                "--match-filters", "live_status = is_live", "--downloader", "ffmpeg", "--ffmpeg-location", media.executable().toString(),
                "--hls-use-mpegts", "--downloader-args", PCM_OUTPUT,
                "--abort-on-unavailable-fragments", "--retries", "0", "--fragment-retries", "0",
                "--extractor-retries", "0", "--socket-timeout", Integer.toString(settings.idleSeconds()),
                "-f", LIVE_HLS_FORMAT, "-o", "-", "--", settings.watchUrl().toString()).directory(directory.toFile());
    }
}
