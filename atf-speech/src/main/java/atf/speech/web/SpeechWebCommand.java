package atf.speech.web;

import atf.speech.media.FfmpegSettings;
import atf.speech.operation.LocalSpeechTranscription;
import atf.speech.sherpa.SherpaSettings;
import atf.speech.sherpa.SherpaStreamEngine;
import atf.speech.whisper.WhisperSettings;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;

/** Explicit server entry point. Runtime and profile preparation remain external. */
public final class SpeechWebCommand {
    private static final List<String> OPTIONS = List.of("--configuration", "--media-configuration", "--work",
            "--port", "--bind", "--https-origin", "--keystore", "--sherpa-configuration");

    private SpeechWebCommand() { }

    public static void main(String[] args) throws Exception {
        var options = options(args);
        var settings = options.containsKey("--configuration") ? WhisperSettings.load(Path.of(options.get("--configuration"))) : null;
        var sherpa = options.containsKey("--sherpa-configuration") ? SherpaSettings.load(Path.of(options.get("--sherpa-configuration"))) : null;
        if (settings == null && sherpa == null) throw new IllegalArgumentException("Supply a file or microphone profile");
        if (settings == null && options.containsKey("--media-configuration")) {
            throw new IllegalArgumentException("Media conversion requires the file profile");
        }
        var media = optional(options, "--media-configuration");
        var mediaSettings = media.isPresent() ? Optional.of(FfmpegSettings.load(Path.of(media.orElseThrow())))
                : Optional.<FfmpegSettings>empty();
        Path work = Files.createDirectories(Path.of(required(options, "--work")).toAbsolutePath().normalize());
        int port = Integer.parseInt(options.getOrDefault("--port", "8765"));
        if (port < 1024 || port > 65535) throw new IllegalArgumentException("Expected a port between 1024 and 65535");
        boolean https = options.containsKey("--https-origin");
        String key = https ? System.getenv("ATF_SPEECH_WEB_KEY") : "";
        if (https && (key == null || !key.matches("[A-Za-z0-9_-]{32,128}"))) {
            throw new IllegalArgumentException("Set ATF_SPEECH_WEB_KEY to a random, URL-safe access key of 32 to 128 characters");
        }
        if (!https && (options.containsKey("--bind") || options.containsKey("--keystore"))) {
            throw new IllegalArgumentException("A non-loopback binding requires HTTPS");
        }
        URI origin = https ? URI.create(required(options, "--https-origin")) : URI.create("http://127.0.0.1:" + port);
        if (https && (!"https".equals(origin.getScheme()) || origin.getHost() == null || origin.getUserInfo() != null
                || !origin.getRawPath().isEmpty() || origin.getQuery() != null || origin.getFragment() != null
                || (origin.getPort() == -1 ? 443 : origin.getPort()) != port)) {
            throw new IllegalArgumentException("HTTPS origin must be a canonical origin with the listening port");
        }
        var address = new InetSocketAddress(InetAddress.getByName(https ? required(options, "--bind") : "127.0.0.1"), port);
        var server = https ? secureServer(address, Path.of(required(options, "--keystore"))) : HttpServer.create(address, 8);
        long uploadLimit = settings == null ? 0 : Math.max(settings.maxAudioBytes(), mediaSettings.map(FfmpegSettings::maximumInputBytes).orElse(0L));
        var formats = settings == null ? List.<String>of() : mediaSettings.isPresent() ? List.of("wav", "mp3", "mp4") : List.of("wav");
        SpeechWebServer.Transcriber files = settings == null ? null : (input, scratch) -> {
            var result = new LocalSpeechTranscription(settings.withWorkDirectory(scratch), mediaSettings).transcribe(input);
            return new SpeechWebServer.Result(result.transcript().text(), result.preparation().originalSha256(),
                    result.preparation().evidence().canonicalAudio().duration().toMillis());
        };
        WebMicrophone mic = sherpa == null ? null : new WebMicrophone(() -> new SherpaStreamEngine(sherpa),
                sherpa.maxFrameSamples(), sherpa.maxSessionSamples(), sherpa.maxFrames(), Duration.ofSeconds(45));
        var web = new SpeechWebServer(server, origin, key, work, uploadLimit, formats, files, mic);
        var shutdown = new Thread(web::close, "speech-web-shutdown");
        Runtime.getRuntime().addShutdownHook(shutdown);
        try (web) {
            web.start();
            System.out.println("SPEECH_WEB_URL=" + origin + "/");
            new CountDownLatch(1).await();
        } finally {
            try { Runtime.getRuntime().removeShutdownHook(shutdown); }
            catch (IllegalStateException shutdownInProgress) { /* The hook owns server cleanup. */ }
        }

    }

    private static HttpServer secureServer(InetSocketAddress address, Path keyStore) throws Exception {
        String secret = System.getenv("ATF_SPEECH_WEB_KEYSTORE_PASSWORD");
        if (secret == null) throw new IllegalArgumentException("Set ATF_SPEECH_WEB_KEYSTORE_PASSWORD");
        char[] password = secret.toCharArray();
        try {
            var store = KeyStore.getInstance("PKCS12");
            try (var input = Files.newInputStream(keyStore)) { store.load(input, password); }
            var keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            keys.init(store, password);
            var context = SSLContext.getInstance("TLS");
            context.init(keys.getKeyManagers(), null, null);
            var server = HttpsServer.create(address, 8);
            server.setHttpsConfigurator(new HttpsConfigurator(context));
            return server;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static LinkedHashMap<String, String> options(String[] args) {
        if (args.length % 2 != 0) throw new IllegalArgumentException("Expected option and value pairs");
        var options = new LinkedHashMap<String, String>();
        for (int i = 0; i < args.length; i += 2) {
            if (!OPTIONS.contains(args[i]) || args[i + 1].isBlank() || options.putIfAbsent(args[i], args[i + 1]) != null) {
                throw new IllegalArgumentException("Unknown, duplicate or empty option " + args[i]);
            }
        }
        return options;
    }

    private static String required(java.util.Map<String, String> options, String name) {
        return optional(options, name).orElseThrow(() -> new IllegalArgumentException("Missing option " + name));
    }

    private static Optional<String> optional(java.util.Map<String, String> options, String name) {
        return Optional.ofNullable(options.get(name));
    }
}
