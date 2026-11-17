package atf.speech.web;

import atf.speech.SpeechFailure;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Local HTTP adapter. The selected media is opaque to HTTP and verified by the speech use case. */
public final class SpeechWebServer implements AutoCloseable {
    private static final Logger LOG = Logger.getLogger(SpeechWebServer.class.getName());
    private static final String API = "/api/v1/transcriptions";
    private static final String MIC = "/api/v1/microphone";
    private static final Map<String, String> ASSETS = Map.of(
            "/", "text/html; charset=utf-8", "/app.css", "text/css; charset=utf-8",
            "/app.mjs", "text/javascript; charset=utf-8",
            "/microphone.mjs", "text/javascript; charset=utf-8",
            "/pcm-worklet.mjs", "text/javascript; charset=utf-8");

    @FunctionalInterface
    public interface Transcriber {
        Result transcribe(Path media, Path work) throws IOException;
    }

    public record Result(String text, String inputSha256, long audioMillis) {
        public Result {
            Objects.requireNonNull(text);
            if (!inputSha256.matches("[0-9a-f]{64}") || audioMillis < 0) {
                throw new IllegalArgumentException("Invalid transcription result");
            }
        }
    }

    private final ObjectMapper json = new ObjectMapper();
    private final HttpServer server;
    private final URI origin;
    private final byte[] key;
    private final Path work;
    private final long maxUploadBytes;
    private final List<String> formats;
    private final Transcriber transcriber;
    private final WebMicrophone microphone;
    private final Semaphore active = new Semaphore(1);
    private final java.util.concurrent.ExecutorService executor = Executors.newFixedThreadPool(4);

    SpeechWebServer(HttpServer server, URI origin, String key, Path work, long maxUploadBytes,
                    List<String> formats, Transcriber transcriber) {
        this(server, origin, key, work, maxUploadBytes, formats, transcriber, null);
    }

    SpeechWebServer(HttpServer server, URI origin, String key, Path work, long maxUploadBytes,
                    List<String> formats, Transcriber transcriber, WebMicrophone microphone) {
        this.server = server;
        this.origin = origin;
        this.key = key.getBytes(StandardCharsets.UTF_8);
        this.work = work;
        this.maxUploadBytes = maxUploadBytes;
        this.formats = List.copyOf(formats);
        this.transcriber = transcriber;
        this.microphone = microphone;
        server.setExecutor(executor);
        server.createContext("/", this::handle);
    }

    void start() { server.start(); }

    private void handle(HttpExchange request) throws IOException {
        try (request) {
            var headers = request.getResponseHeaders();
            headers.set("Cache-Control", "no-store");
            headers.set("X-Content-Type-Options", "nosniff");
            headers.set("Referrer-Policy", "no-referrer");
            headers.set("Content-Security-Policy",
                    "default-src 'none'; script-src 'self'; style-src 'self'; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'none'");
            headers.set("Permissions-Policy", "microphone=(self), camera=()");
            String path = request.getRequestURI().getRawPath();
            if (!origin.getRawAuthority().equalsIgnoreCase(request.getRequestHeaders().getFirst("Host"))) {
                error(request, 403, "ORIGIN_REFUSED");
                return;
            }
            if (API.equals(path) && request.getRequestMethod().equals("POST")) {
                submit(request);
            } else if (path.equals(MIC) || path.startsWith(MIC + "/")) {
                microphone(request, path);
            } else if (request.getRequestMethod().equals("GET") && path.equals("/api/v1/capabilities")) {
                sendJson(request, 200, Map.of("schemaVersion", 1, "language", "en", "formats", formats,
                        "maxUploadBytes", maxUploadBytes, "requiresKey", key.length != 0, "microphone", microphone != null));
            } else if (request.getRequestMethod().equals("GET") && ASSETS.containsKey(path)) {
                staticAsset(request, path);
            } else {
                error(request, 404, "ROUTE_UNKNOWN");
            }
        }
    }

    private boolean authorize(HttpExchange request) throws IOException {
        var headers = request.getRequestHeaders();
        String caller = headers.getFirst("Origin");
        if (!origin.toString().equals(caller) || !"1".equals(headers.getFirst("X-Speech-Lab"))) {
            error(request, 403, "ORIGIN_REFUSED");
            return false;
        }
        String provided = Objects.toString(headers.getFirst("Authorization"), "");
        if (key.length != 0 && (!provided.startsWith("Bearer ")
                || !MessageDigest.isEqual(key, provided.substring(7).getBytes(StandardCharsets.UTF_8)))) {
            error(request, 401, "KEY_REQUIRED");
            return false;
        }
        return true;
    }

    private void microphone(HttpExchange request, String path) throws IOException {
        if (microphone == null) { error(request, 404, "MIC_DISABLED"); return; }
        if (!authorize(request)) return;
        try {
            Map<String, Object> body = microphoneAction(request, path);
            var response = new java.util.LinkedHashMap<>(body);
            response.put("schemaVersion", 1);
            sendJson(request, 200, response);
        } catch (WebMicrophone.Rejected failure) {
            error(request, failure.status, failure.getMessage());
        } catch (SpeechFailure failure) {
            LOG.log(Level.WARNING, "Microphone stream did not complete", failure);
            error(request, switch (failure.kind()) {
                case TIMEOUT -> 504;
                case OUTPUT_LIMIT -> 413;
                default -> 500;
            }, failure.kind().name());
        } catch (IOException | RuntimeException failure) {
            LOG.log(Level.WARNING, "Microphone request failed", failure);
            error(request, 500, "MIC_FAILED");
        }
    }

    private Map<String, Object> microphoneAction(HttpExchange request, String path) throws IOException {
        String method = request.getRequestMethod();
        if (path.equals(MIC) && method.equals("POST")) return microphone.start();
        if (path.equals(MIC)) throw new WebMicrophone.Rejected(404, "ROUTE_UNKNOWN");
        String[] parts = path.substring(MIC.length() + 1).split("/", -1);
        if (parts.length == 1 && method.equals("DELETE")) {
            microphone.cancel(parts[0]);
            return Map.of();
        }
        if (parts.length != 2 || !method.equals("POST")) throw new WebMicrophone.Rejected(404, "ROUTE_UNKNOWN");
        return switch (parts[1]) {
            case "audio" -> {
                if (!"application/octet-stream".equalsIgnoreCase(request.getRequestHeaders().getFirst("Content-Type"))) {
                    throw new WebMicrophone.Rejected(415, "MIC_FRAME");
                }
                long offset = microphoneOffset(request);
                byte[] pcm = request.getRequestBody().readNBytes(microphone.frameBytes() + 1);
                yield microphone.accept(parts[0], offset, pcm);
            }
            case "finish" -> microphone.finish(parts[0], microphoneOffset(request));
            default -> throw new WebMicrophone.Rejected(404, "ROUTE_UNKNOWN");
        };
    }

    private static long microphoneOffset(HttpExchange request) throws WebMicrophone.Rejected {
        try {
            long offset = Long.parseLong(request.getRequestHeaders().getFirst("X-Audio-Offset"));
            if (offset >= 0) return offset;
        } catch (NumberFormatException ignored) {
            // Invalid decimal offset, including a missing header.
        }
        throw new WebMicrophone.Rejected(400, "MIC_OFFSET");
    }

    private void submit(HttpExchange request) throws IOException {
        if (!authorize(request)) return;
        if (transcriber == null) { error(request, 404, "FILE_DISABLED"); return; }
        var headers = request.getRequestHeaders();
        String format = Objects.toString(headers.getFirst("X-Audio-Format"), "").toLowerCase(Locale.ROOT);
        if (!"application/octet-stream".equalsIgnoreCase(headers.getFirst("Content-Type")) || !formats.contains(format)) {
            error(request, 415, "FORMAT_UNSUPPORTED");
            return;
        }
        if (!active.tryAcquire()) {
            error(request, 409, "SERVER_BUSY");
            return;
        }
        Result result;
        try {
            result = process(request, format);
        } catch (UploadFailure failure) {
            error(request, failure.status, failure.getMessage());
            return;
        } catch (SpeechFailure failure) {
            LOG.log(Level.WARNING, "Transcription did not complete", failure);
            error(request, switch (failure.kind()) {
                case AUDIO -> 422;
                case TIMEOUT -> 504;
                case OUTPUT_LIMIT -> 413;
                default -> 500;
            }, failure.kind().name());
            return;
        } catch (IOException | RuntimeException failure) {
            LOG.log(Level.WARNING, "Transcription request failed", failure);
            error(request, 500, "TRANSCRIPTION_FAILED");
            return;
        }
        sendJson(request, 200, Map.of("schemaVersion", 1, "language", "en", "text", result.text(),
                "inputSha256", result.inputSha256(), "audioMillis", result.audioMillis()));
    }

    private Result process(HttpExchange request, String format) throws IOException {
        Path directory = null;
        try {
            directory = Files.createTempDirectory(work, "speech-request-");
            Path uploaded = directory.resolve("input." + format);
            receive(request.getRequestBody(), uploaded);
            return transcriber.transcribe(uploaded, directory);
        } finally {
            if (directory != null) clean(directory);
            active.release();
        }
    }

    private void receive(InputStream body, Path uploaded) throws IOException {
        long received = 0;
        try (body; var target = Files.newOutputStream(uploaded)) {
            byte[] buffer = new byte[65_536];
            for (int size; (size = body.read(buffer)) != -1;) {
                received += size;
                if (received > maxUploadBytes) throw new UploadFailure(413, "UPLOAD_TOO_LARGE");
                target.write(buffer, 0, size);
            }
        }
        if (received == 0) throw new UploadFailure(400, "UPLOAD_EMPTY");
    }

    private static void clean(Path directory) {
        try (var files = Files.walk(directory)) {
            for (var file : files.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(file);
        } catch (IOException failure) {
            LOG.log(Level.WARNING, "Request cleanup failed", failure);
        }
    }

    private void staticAsset(HttpExchange request, String path) throws IOException {
        String name = path.equals("/") ? "index.html" : path.substring(1);
        try (var resource = SpeechWebServer.class.getResourceAsStream("/speech-web/" + name)) {
            if (resource == null) error(request, 500, "ASSET_MISSING");
            else send(request, 200, ASSETS.get(path), resource.readAllBytes());
        }
    }

    private void error(HttpExchange request, int status, String code) throws IOException {
        sendJson(request, status, Map.of("schemaVersion", 1, "error", code));
    }

    private void sendJson(HttpExchange request, int status, Object value) throws IOException {
        send(request, status, "application/json; charset=utf-8", json.writeValueAsBytes(value));
    }

    private static void send(HttpExchange request, int status, String type, byte[] bytes) throws IOException {
        request.getResponseHeaders().set("Content-Type", type);
        request.sendResponseHeaders(status, bytes.length);
        try (var output = request.getResponseBody()) { output.write(bytes); }
    }

    @Override public void close() {
        server.stop(0);
        executor.shutdownNow();
        if (microphone != null) microphone.close();
    }

    private static final class UploadFailure extends IOException {
        private final int status;

        private UploadFailure(int status, String code) {
            super(code);
            this.status = status;
        }
    }
}
