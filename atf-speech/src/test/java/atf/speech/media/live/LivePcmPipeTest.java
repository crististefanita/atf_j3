package atf.speech.media.live;

import atf.speech.SpeechFailure;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.media.FfmpegSettings;
import atf.speech.sherpa.PinnedSpeechFile;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class LivePcmPipeTest {
    @TempDir Path root;

    @Test void realPipeDeliversFramesBeforeEofAndRejectsEvenCleanExit() throws Exception {
        Path gate = root.resolve("release");
        try (var pipe = pipe("produce", Duration.ofSeconds(10), gate.toString())) {
            var frame = pipe.read().orElseThrow();
            assertEquals(0, frame.firstSample());
            assertArrayEquals(new byte[]{1, 0, 2, 0, 3, 0, 4, 0}, frame.pcm());
            assertEquals(4, pipe.samples());
            Files.createFile(gate);
            assertEquals(SpeechFailure.Kind.PROCESS_EXIT, assertThrows(SpeechFailure.class, pipe::read).kind());
        }
    }

    @Test void oddPcmCannotEnterSession() throws Exception {
        try (var pipe = pipe("odd", Duration.ofSeconds(10))) {
            assertEquals(SpeechFailure.Kind.INVALID_OUTPUT, assertThrows(SpeechFailure.class, pipe::read).kind());
            assertEquals(0, pipe.samples());
        }
    }

    @Test void idleAndStopHaveDistinctTerminalOutcomes() throws Exception {
        try (var pipe = pipe("silent", Duration.ofMillis(300))) {
            assertEquals(SpeechFailure.Kind.TIMEOUT, assertThrows(SpeechFailure.class, pipe::read).kind());
            pipe.requestStop();
            assertEquals(SpeechFailure.Kind.TIMEOUT, assertThrows(SpeechFailure.class, pipe::read).kind());
        }
        try (var pipe = pipe("silent", Duration.ofSeconds(10))) {
            pipe.requestStop();
            assertThrows(LivePcmPipe.Stopped.class, pipe::read);
        }
    }

    @Test void diagnosticOverflowCannotBeReclassifiedAsEof() throws Exception {
        try (var pipe = pipe("overflow", Duration.ofSeconds(10))) {
            assertEquals(SpeechFailure.Kind.OUTPUT_LIMIT, assertThrows(SpeechFailure.class, pipe::read).kind());
        }
    }

    @Test void onlyCanonicalWatchUrlsReachThePinnedArgumentBoundary() {
        for (String value : List.of("http://www.youtube.com/watch?v=abcdefghijk", "https://www.youtube.com.evil/watch?v=abcdefghijk",
                "https://www.youtube.com/watch?v=abcdefghijk&list=example", "https://user@www.youtube.com/watch?v=abcdefghijk")) {
            assertThrows(IllegalArgumentException.class, () -> profile(value));
        }
        var settings = profile("https://www.youtube.com/watch?v=abcdefghijk");
        var media = new FfmpegSettings(1, root.resolve("ffmpeg.exe"), "b".repeat(64), "8.1.2", 100, 5);
        var extractor = YouTubePipeline.command(settings, media, root).command();
        assertEquals(List.of("--", settings.watchUrl().toString()), extractor.subList(extractor.size() - 2, extractor.size()));
        assertTrue(extractor.containsAll(List.of("--ignore-config", "--no-remote-components", "--abort-on-unavailable-fragments")));
        assertTrue(extractor.indexOf("--no-js-runtimes") >= 0 && extractor.indexOf("--no-js-runtimes") < extractor.indexOf("--js-runtimes"));
        assertEquals("deno:" + settings.deno().path(), extractor.get(extractor.indexOf("--js-runtimes") + 1));
        assertEquals("live_status = is_live", extractor.get(extractor.indexOf("--match-filters") + 1));
        assertEquals("ffmpeg", extractor.get(extractor.indexOf("--downloader") + 1));
        assertEquals(media.executable().toString(), extractor.get(extractor.indexOf("--ffmpeg-location") + 1));
        assertEquals("bestaudio[protocol^=m3u8]/best[protocol^=m3u8]", extractor.get(extractor.indexOf("-f") + 1));
        var output = extractor.get(extractor.indexOf("--downloader-args") + 1);
        assertTrue(output.startsWith("ffmpeg_o:") && output.contains("-xerror") && output.endsWith("-ac 1 -ar 16000 -c:a pcm_s16le -f s16le"));
        assertEquals("-", extractor.get(extractor.indexOf("-o") + 1));
    }

    @Test void profileRoundTripAndPinRefusalRequireNoProcess() throws Exception {
        var settings = profile("https://www.youtube.com/watch?v=abcdefghijk");
        Path file = Files.writeString(root.resolve("youtube.yaml"), SpeechJsonWriter.write(settings));
        assertEquals(settings, YouTubeLiveSettings.load(file));
        Files.writeString(settings.extractor().path(), "not an executable");
        var media = new FfmpegSettings(1, root.resolve("ffmpeg.exe"), "b".repeat(64), "8.1.2", 100, 5);
        var failure = assertThrows(SpeechFailure.class, () -> YouTubePipeline.open(settings, media, root, 4));
        assertEquals(SpeechFailure.Kind.PROVENANCE, failure.kind());
        var extractor = new PinnedSpeechFile(settings.extractor().path(), atf.speech.audio.PcmWaveFile.sha256(settings.extractor().path()));
        var missingDeno = new YouTubeLiveSettings(2, settings.watchUrl(), extractor, settings.deno(), 5, 512);
        Files.writeString(settings.deno().path(), "changed runtime bytes");
        var denoFailure = assertThrows(SpeechFailure.class, () -> YouTubePipeline.open(missingDeno, media, root, 4));
        assertEquals(SpeechFailure.Kind.PROVENANCE, denoFailure.kind());
        assertTrue(denoFailure.getMessage().contains("deno.exe"));
    }

    @Test @EnabledIfSystemProperty(named = "atf.speech.live.decoder.config", matches = ".+")
    void realPinnedDecoderPublishesAndRetainsTheCompletePcmTail() throws Exception {
        var media = FfmpegSettings.load(Path.of(System.getProperty("atf.speech.live.decoder.config")));
        new PinnedSpeechFile(media.executable(), media.sha256()).verify();
        byte[] pcm = new byte[8194];
        for (int i = 0; i < pcm.length; i++) pcm[i] = (byte)(i % 127);
        var wav = ByteBuffer.allocate(44 + pcm.length).order(ByteOrder.LITTLE_ENDIAN);
        wav.put(new byte[]{'R','I','F','F'}).putInt(36 + pcm.length).put(new byte[]{'W','A','V','E','f','m','t',' '});
        wav.putInt(16).putShort((short)1).putShort((short)1).putInt(16000).putInt(32000).putShort((short)2).putShort((short)16);
        wav.put(new byte[]{'d','a','t','a'}).putInt(pcm.length).put(pcm);
        Path source = Files.write(root.resolve("input.wav"), wav.array());
        var decoder = new ProcessBuilder(media.executable().toString(), "-nostdin", "-loglevel", "error",
                "-xerror", "-i", source.toString(), "-ac", "1", "-ar", "16000", "-c:a", "pcm_s16le", "-f", "s16le", "pipe:1");
        var captured = new ByteArrayOutputStream();
        try (var pipe = new LivePcmPipe(decoder, 2560, Duration.ofSeconds(10), 4096)) {
            for (int index = 0; index < 2; index++) {
                var frame = pipe.read().orElseThrow();
                assertEquals(captured.size() / 2L, frame.firstSample());
                captured.writeBytes(frame.pcm());
            }
            assertArrayEquals(pcm, captured.toByteArray());
            assertEquals(SpeechFailure.Kind.PROCESS_EXIT, assertThrows(SpeechFailure.class, pipe::read).kind());
        }
    }

    private YouTubeLiveSettings profile(String url) {
        return new YouTubeLiveSettings(2, URI.create(url), new PinnedSpeechFile(root.resolve("yt-dlp.exe"), "a".repeat(64)),
                new PinnedSpeechFile(root.resolve("deno.exe"), "c".repeat(64)), 5, 512);
    }
    private LivePcmPipe pipe(String fixture, Duration idle, String... extra) throws Exception {
        return new LivePcmPipe(child(fixture, extra), 4, idle, 512);
    }
    private ProcessBuilder child(String mode, String... extra) throws Exception {
        Path java = Path.of(System.getProperty("java.home"), "bin", "java.exe");
        Path classes = Path.of(LivePipeChild.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        var command = new ArrayList<>(List.of(java.toString(), "-Xmx32m", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1",
                "-cp", classes.toString(), LivePipeChild.class.getName(), mode));
        command.addAll(List.of(extra));
        return new ProcessBuilder(command).directory(root.toFile());
    }
}
