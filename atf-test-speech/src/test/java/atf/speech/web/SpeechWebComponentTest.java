package atf.speech.web;

import atf.speech.EngineIdentity;
import atf.speech.Transcript;
import atf.speech.capture.PcmFrame;
import atf.speech.streaming.SpeechStreamEngine;
import atf.speech.streaming.SpeechStreamSession;
import atf.speech.streaming.StreamEvidence;
import atf.speech.streaming.StreamingTranscript;
import atf.speech.streaming.StreamUpdate;
import atf.speech.SpeechFailure;
import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@SpeechComponentTest(source = "TEST_FIXTURE / contract HTTP local cu motor injectat")
public class SpeechWebComponentTest {
    private static final String TEXT = "Ready.\n" + "A complete sentence. ".repeat(20) + "🗣";
    @TempDir Path work;

    @Test void servesTheEnglishPageAndReturnsTheCompleteText(RecordedAssertions checks) throws Exception {
        try (var client = new Client(work, "", 64, (input, scratch) -> {
            Files.writeString(scratch.resolve("trace.txt"), "temporary");
            return new SpeechWebServer.Result(TEXT, PcmWaveFile.sha256(input), 1500);
        })) {
            var index = client.get("/");
            var capabilities = client.json.readTree(client.get("/api/v1/capabilities").body());
            var reply = client.upload("1", "wav", client.origin, "", "application/octet-stream", "wav-content");
            var result = client.json.readTree(reply.body());
            checks.equals("The browser loads the English language shell", 200, index.statusCode());
            checks.isTrue("The response identifies the English interface", index.body().contains("lang=\"en\""));
            checks.equals("The same-origin result is not cached", "no-store", reply.headers().firstValue("Cache-Control").orElse(""));
            checks.equals("The capabilities identify the speech language", "en", capabilities.path("language").asText());
            checks.equals("A successful upload returns HTTP OK", 200, reply.statusCode());
            checks.equals("The adapter returns the full transcript", TEXT, result.path("text").asText());
            checks.equals("Recognition duration is shown in milliseconds", 1500L, result.path("audioMillis").asLong());
            checks.equals("The hash identifies the exact bytes of the upload",
                    "779688d1c82260cce0a1d5e17a9408d56629f4bdfa43c8dff6d4c2fb39572cb4", result.path("inputSha256").asText());
            checks.equals("Media and scratch files are removed after the response", 0L, entries());
        }
    }

    @Test void exposesCumulativeMicrophoneControlsAndKeepsTextReadOnly(RecordedAssertions checks) throws Exception {
        try (var client = new Client(work, "", 64, (input, scratch) ->
                new SpeechWebServer.Result("unused", PcmWaveFile.sha256(input), 0))) {
            var page = client.get("/");
            checks.equals("The microphone page is served", 200, page.statusCode());
            checks.isTrue("A separate pause/resume control is available", page.body().contains("id=\"mic-pause\""));
            checks.isTrue("Pause state is exposed accessibly as a toggle", page.body().contains("aria-pressed=\"false\""));
            checks.isTrue("The transcript has an explicit clear control", page.body().contains("id=\"mic-clear\"")
                    && page.body().contains("Clear text"));
            checks.isTrue("The live transcript remains a read-only text area", page.body().contains("id=\"live-text\"")
                    && page.body().contains("readonly"));
        }
    }

    @Test void placesClearTextBelowTheLiveTranscript(RecordedAssertions checks) throws Exception {
        try (var client = new Client(work, "", 64, (input, scratch) ->
                new SpeechWebServer.Result("unused", PcmWaveFile.sha256(input), 0))) {
            var page = client.get("/");
            var html = page.body();
            var transcript = html.indexOf("id=\"live-text\"");
            var toolbar = html.indexOf("class=\"home-tools\"", transcript);
            var clear = html.indexOf("id=\"mic-clear\"", toolbar);
            var liveEnd = html.indexOf("</section>", transcript);
            checks.equals("The speech shell is available", 200, page.statusCode());
            checks.isTrue("The live toolbar follows the read-only transcript", transcript >= 0 && toolbar > transcript);
            checks.isTrue("Clear text belongs to the toolbar below the live textarea", clear > toolbar && clear < liveEnd);
            checks.isTrue("Clear text is a disabled native button before there is a result",
                    html.contains("<button id=\"mic-clear\" type=\"button\" disabled>Clear text</button>"));
            checks.isTrue("Stop and Clear text have separate button identities",
                    html.contains("<button id=\"mic-stop\" type=\"button\" disabled>Stop</button>") && clear > 0);
        }
    }

    @Test void gatesOriginKeyFormatAndSizeBeforeInvokingTheEngine(RecordedAssertions checks) throws Exception {
        var calls = new AtomicInteger();
        try (var client = new Client(work, "fixture-key", 4, (input, scratch) -> {
            calls.incrementAndGet();
            throw new SpeechFailure(SpeechFailure.Kind.AUDIO, "internal path " + input);
        })) {
            checks.equals("A foreign origin cannot invoke the motor", 403,
                    client.upload("1", "wav", "https://example.invalid", "fixture-key", "application/octet-stream", "a").statusCode());
            checks.equals("A missing key is an explicit HTTP error", 401,
                    client.upload("1", "wav", client.origin, "", "application/octet-stream", "a").statusCode());
            checks.equals("Unsupported formats cannot invoke the motor", 415,
                    client.upload("1", "flac", client.origin, "fixture-key", "application/octet-stream", "a").statusCode());
            checks.equals("An empty upload cannot invoke the motor", 400,
                    client.upload("1", "wav", client.origin, "fixture-key", "application/octet-stream", "").statusCode());
            checks.equals("The streamed upload bound is enforced", 413,
                    client.upload("1", "wav", client.origin, "fixture-key", "application/octet-stream", "12345").statusCode());
            checks.equals("All rejected uploads skip inference", 0, calls.get());
            var refused = client.upload("1", "wav", client.origin, "fixture-key", "application/octet-stream", "bad");
            checks.equals("Invalid audio is a stable HTTP error", 422, refused.statusCode());
            checks.equals("Only a stable error code reaches the client", "AUDIO", client.json.readTree(refused.body()).path("error").asText());
            checks.isTrue("Private diagnostic paths stay on the server", !refused.body().contains("internal path"));
            checks.equals("Rejected data and failed scratch are removed", 0L, entries());
        }
    }

    @Test void rejectsOverlapAndReleasesTheEngineAfterCompletion(RecordedAssertions checks) throws Exception {
        var entered = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var calls = new AtomicInteger();
        try (var client = new Client(work, "", 64, (input, scratch) -> {
            if (calls.incrementAndGet() == 1) {
                entered.countDown();
                try {
                    if (!release.await(5, TimeUnit.SECONDS)) throw new IOException("Fixture deadline");
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IOException(interrupted);
                }
            }
            return new SpeechWebServer.Result("Text.", PcmWaveFile.sha256(input), 100);
        }); ExecutorService callers = Executors.newSingleThreadExecutor()) {
            var first = callers.submit(() -> client.upload("1", "wav", client.origin, "", "application/octet-stream", "one"));
            try {
                checks.isTrue("The first request reached the motor", entered.await(5, TimeUnit.SECONDS));
                checks.equals("A second request receives a busy response", 409,
                        client.upload("1", "wav", client.origin, "", "application/octet-stream", "two").statusCode());
                checks.equals("The overlapping request was not run", 1, calls.get());
            } finally {
                release.countDown();
            }
            checks.equals("The running request completes successfully", 200, first.get(5, TimeUnit.SECONDS).statusCode());
            checks.equals("The next request can use the released motor", 200,
                    client.upload("1", "wav", client.origin, "", "application/octet-stream", "three").statusCode());
        }
    }


    @Test void acknowledgesPcmAndPublishesOnlyAnExplicitFinal(RecordedAssertions checks) throws Exception {
        var cancelled = new AtomicInteger();
        var accepted = new java.util.concurrent.CopyOnWriteArrayList<PcmFrame>();
        var mic = new WebMicrophone(() -> microphoneEngine(accepted, cancelled), 2, 100, 20, Duration.ofSeconds(10));
        try (var client = new Client(work, "fixture", 64, null, mic)) {
            checks.equals("Browser microphone is advertised", true,
                    client.json.readTree(client.get("/api/v1/capabilities").body()).path("microphone").asBoolean());
            String route = "/api/v1/microphone";
            checks.equals("Foreign origin cannot open capture", 403, client.mic(route, "POST", "https://invalid.example", "fixture", null, null).statusCode());
            checks.equals("A missing key cannot start capture", 401, client.mic(route, "POST", client.origin, "", null, null).statusCode());
            var opened = client.json.readTree(client.mic(route, "POST", client.origin, "fixture", null, null).body());
            checks.equals("Canonical sample rate is announced", 16_000, opened.path("sampleRate").asInt());
            checks.equals("Concurrent capture is refused", 409, client.mic(route, "POST", client.origin, "fixture", null, null).statusCode());

            String session = route + "/" + opened.path("id").asText();
            byte[] pcm = {1, 0, -1, 127};
            checks.equals("Oversized PCM cannot reach the decoder", 400, client.mic(session + "/audio", "POST", client.origin, "fixture", 0L, new byte[5]).statusCode());
            var first = client.json.readTree(client.mic(session + "/audio", "POST", client.origin, "fixture", 0L, pcm).body());
            checks.equals("The exact little endian PCM reaches the decoder", new PcmFrame(0, pcm), accepted.getFirst());
            checks.equals("Audio acknowledgement follows the sample timeline", 2L, first.path("processedSamples").asLong());
            checks.equals("The first update is intermediate", "PARTIAL", first.path("kind").asText());
            checks.equals("Duplicate audio is rejected", 409, client.mic(session + "/audio", "POST", client.origin, "fixture", 0L, pcm).statusCode());
            checks.equals("A wrong stop offset cannot publish final text", 409, client.mic(session + "/finish", "POST", client.origin, "fixture", 1L, null).statusCode());
            var second = client.json.readTree(client.mic(session + "/audio", "POST", client.origin, "fixture", 2L, new byte[]{2, 0}).body());
            checks.equals("The revision replaces the old tail at a Unicode boundary", "🧪.", revised(first, second));
            checks.equals("The short flush tail is accounted for", 3L, second.path("processedSamples").asLong());
            var last = client.json.readTree(client.mic(session + "/finish", "POST", client.origin, "fixture", 3L, null).body());
            checks.equals("Explicit STOP publishes final", "FINAL", last.path("kind").asText());
            checks.equals("Rendering can reconstruct final text", "🧪. Final", revised(second, last));
            checks.equals("No extra PCM was delivered", 2, accepted.size());
            checks.equals("A completed session cannot be replayed", 404, client.mic(session + "/finish", "POST", client.origin, "fixture", 3L, null).statusCode());

            var next = client.json.readTree(client.mic(route, "POST", client.origin, "fixture", null, null).body());
            String cancel = route + "/" + next.path("id").asText();
            checks.equals("Closing a client abandons the session", 200, client.mic(cancel, "DELETE", client.origin, "fixture", null, null).statusCode());
            checks.equals("Cancellation reached the decoder once", 1, cancelled.get());
            checks.equals("Cancelled capture cannot publish final", 404, client.mic(cancel + "/finish", "POST", client.origin, "fixture", 0L, null).statusCode());
        }
    }


    @Test void refusesAnEmptyStopAndReleasesTheMicrophone(RecordedAssertions checks) throws Exception {
        var cancelled = new AtomicInteger();
        var accepted = new java.util.concurrent.CopyOnWriteArrayList<PcmFrame>();
        var mic = new WebMicrophone(() -> microphoneEngine(accepted, cancelled), 4, 100, 20, Duration.ofSeconds(10));
        try (var client = new Client(work, "fixture", 64, null, mic)) {
            var session = micSession(client);
            var reply = micAction(client, session + "/finish", 0, null);
            checks.equals("STOP without any recorded audio fails", 422, reply.statusCode());
            checks.equals("An empty STOP reports its exact cause", "MIC_NO_AUDIO", client.json.readTree(reply.body()).path("error").asText());
            checks.equals("No PCM reached the decoder", 0, accepted.size());
            checks.equals("The empty session was cancelled once", 1, cancelled.get());
            checks.equals("The empty session cannot be finalized later", 404, micAction(client, session + "/finish", 0, null).statusCode());
            checks.isTrue("A new start obtains its own session", !session.equals(micSession(client)));
        }
    }

    @Test void endsCaptureAtItsBudgetBeforeDeliveringExcessPcm(RecordedAssertions checks) throws Exception {
        var cancelled = new AtomicInteger();
        var accepted = new java.util.concurrent.CopyOnWriteArrayList<PcmFrame>();
        var mic = new WebMicrophone(() -> microphoneEngine(accepted, cancelled), 4, 2, 20, Duration.ofSeconds(10));
        try (var client = new Client(work, "fixture", 64, null, mic)) {
            var session = micSession(client);
            checks.equals("PCM exactly at the sample budget is accepted", 200, micAction(client, session + "/audio", 0, new byte[4]).statusCode());
            var rejected = micAction(client, session + "/audio", 2, new byte[2]);
            checks.equals("The microphone budget rejects excess PCM", 413, rejected.statusCode());
            checks.equals("The budget error is actionable", "OUTPUT_LIMIT", client.json.readTree(rejected.body()).path("error").asText());
            checks.equals("The excess frame never reaches inference", 1, accepted.size());
            checks.equals("The over-budget stream terminates once", 1, cancelled.get());
            checks.equals("An over-budget stream cannot export final text", 404, micAction(client, session + "/finish", 2, null).statusCode());
            checks.isTrue("The next capture can use the decoder", !session.equals(micSession(client)));
        }
    }

    @Test void restartsTheDecoderAfterAFalseSampleAcknowledgement(RecordedAssertions checks) throws Exception {
        var factories = new AtomicInteger();
        var cancelled = new AtomicInteger();
        var accepted = new java.util.concurrent.CopyOnWriteArrayList<PcmFrame>();
        var mic = new WebMicrophone(() -> microphoneEngine(accepted, cancelled, factories.incrementAndGet() == 1),
                4, 100, 20, Duration.ofSeconds(10));
        try (var client = new Client(work, "fixture", 64, null, mic)) {
            var first = micSession(client);
            checks.equals("An incorrect decoder sample count is refused", 500, micAction(client, first + "/audio", 0, new byte[2]).statusCode());
            checks.equals("An invalid decoder session is cancelled", 1, cancelled.get());
            checks.equals("The invalid session cannot produce a final result", 404, micAction(client, first + "/finish", 1, null).statusCode());
            var next = micSession(client);
            checks.equals("A fresh engine is created for the next capture", 2, factories.get());
            var reply = micAction(client, next + "/audio", 0, new byte[2]);
            checks.equals("The replacement engine accepts the frame", 200, reply.statusCode());
            checks.equals("The replacement engine confirms one sample", 1L, client.json.readTree(reply.body()).path("processedSamples").asLong());
        }
    }

    private String micSession(Client client) throws Exception {
        String root = "/api/v1/microphone";
        var reply = client.mic(root, "POST", client.origin, "fixture", null, null);
        return root + "/" + client.json.readTree(reply.body()).required("id").asText();
    }

    private HttpResponse<String> micAction(Client client, String route, long offset, byte[] pcm) throws Exception {
        return client.mic(route, "POST", client.origin, "fixture", offset, pcm);
    }

    private static String revised(com.fasterxml.jackson.databind.JsonNode old, com.fasterxml.jackson.databind.JsonNode update) {
        var patch = update.path("patch");
        return old.path("patch").path("tail").asText().substring(0, patch.path("keep").asInt()) + patch.path("tail").asText();
    }

    private SpeechStreamEngine microphoneEngine(java.util.List<PcmFrame> accepted, AtomicInteger cancelled) {
        return microphoneEngine(accepted, cancelled, false);
    }

    private SpeechStreamEngine microphoneEngine(java.util.List<PcmFrame> accepted, AtomicInteger cancelled, boolean falseAck) {
        return new SpeechStreamEngine() {
            @Override public SpeechStreamSession open() {
                return new SpeechStreamSession() {
                    private long samples;
                    private int revision;
                    @Override public StreamUpdate accept(PcmFrame frame) {
                        accepted.add(frame);
                        samples = frame.endSample();
                        return new StreamUpdate("test", ++revision, StreamUpdate.Kind.PARTIAL, falseAck ? samples + 1 : samples,
                                revision == 1 ? "🦉" : "🧪.", Duration.ZERO);
                    }
                    @Override public StreamingTranscript finish() {
                        String text = "🧪. Final";
                        var finalUpdate = new StreamUpdate("test", ++revision, StreamUpdate.Kind.FINAL, samples, text, Duration.ZERO);
                        var evidence = new StreamEvidence("fixture", "test", "", samples, "", 0, 0, revision - 1,
                                Duration.ZERO, Duration.ZERO, Duration.ZERO, Duration.ZERO, Optional.empty(), Map.of(), work);
                        return new StreamingTranscript(new Transcript(text,
                                new EngineIdentity("fixture", "1", "fixture", EngineIdentity.Origin.TEST_FIXTURE)),
                                text, finalUpdate, evidence);
                    }
                    @Override public void cancel() { cancelled.incrementAndGet(); }
                };
            }
            @Override public void close() { }
        };
    }

    private long entries() throws IOException {
        try (var files = Files.list(work)) { return files.count(); }
    }

    private static final class Client implements AutoCloseable {
        final ObjectMapper json = new ObjectMapper();
        final HttpClient http = HttpClient.newHttpClient();
        final SpeechWebServer server;
        final String origin;

        Client(Path work, String key, long limit, SpeechWebServer.Transcriber transcriber) throws IOException {
            this(work, key, limit, transcriber, null);
        }

        Client(Path work, String key, long limit, SpeechWebServer.Transcriber transcriber, WebMicrophone microphone) throws IOException {
            var local = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 8);
            origin = "http://127.0.0.1:" + local.getAddress().getPort();
            server = new SpeechWebServer(local, URI.create(origin), key, work, limit, List.of("wav"), transcriber, microphone);
            server.start();
        }

        HttpResponse<String> get(String route) throws Exception {
            return http.send(HttpRequest.newBuilder(URI.create(origin + route)).timeout(Duration.ofSeconds(10)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> upload(String version, String format, String source, String key, String type, String body) throws Exception {
            return http.send(HttpRequest.newBuilder(URI.create(origin + "/api/v1/transcriptions")).timeout(Duration.ofSeconds(10))
                    .header("X-Speech-Lab", version).header("X-Audio-Format", format).header("Origin", source)
                    .header("Authorization", "Bearer " + key).header("Content-Type", type)
                    .POST(HttpRequest.BodyPublishers.fromPublisher(HttpRequest.BodyPublishers.ofString(body))).build(), HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> mic(String route, String method, String source, String key, Long offset, byte[] pcm) throws Exception {
            var builder = HttpRequest.newBuilder(URI.create(origin + route)).timeout(Duration.ofSeconds(10))
                    .header("Origin", source).header("X-Speech-Lab", "1").header("Authorization", "Bearer " + key);
            if (offset != null) builder.header("X-Audio-Offset", offset.toString());
            if (pcm != null) builder.header("Content-Type", "application/octet-stream");
            var body = pcm == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(pcm);
            return http.send(builder.method(method, body).build(), HttpResponse.BodyHandlers.ofString());
        }

        @Override public void close() {
            server.close();
            http.close();
        }
    }
}
