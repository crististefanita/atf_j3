package atf.speech.sherpa;

import com.k2fsa.sherpa.onnx.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;

/** Owned child JVM: one loaded recognizer/formatter, serial independent streams, no renderer or JUnit. */
public final class SherpaWorkerMain {
    private SherpaWorkerMain() { }
    public static void main(String[] args) throws Exception {
        var protocol = new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true);
        System.setOut(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        var settings = SherpaSettings.load(Path.of(args[0]));
        settings.verify();
        if (!VersionInfo.getVersion().equals(settings.engineVersion())) throw new IOException("Native sherpa version does not match the profile");
        var model = OnlineTransducerModelConfig.builder().setEncoder(settings.file(SherpaSettings.Artifact.ENCODER))
                .setDecoder(settings.file(SherpaSettings.Artifact.DECODER)).setJoiner(settings.file(SherpaSettings.Artifact.JOINER)).build();
        var config = OnlineRecognizerConfig.builder().setOnlineModelConfig(OnlineModelConfig.builder().setTransducer(model)
                .setTokens(settings.file(SherpaSettings.Artifact.TOKENS)).setNumThreads(settings.threads()).setProvider("cpu").build())
                .setEnableEndpoint(false).setDecodingMethod(settings.decodingMethod()).setMaxActivePaths(settings.activePaths()).build();
        var recognizer = new OnlineRecognizer(config);
        SherpaTextFormatter formatter = null;
        OnlineStream stream = null;
        try {
            formatter = SherpaTextFormatter.create(settings);
            send(protocol, new WorkerProtocol.Reply(1, "READY", 0, "", 0, "", "", 0, 0));
            String id = ""; long nextSample = 0, sequence = 0;
            for (;;) {
                var request = WorkerProtocol.mapper().readValue(WorkerProtocol.line(System.in, settings.maxMessageBytes()), WorkerProtocol.Request.class);
                if (request.version() != 1 || request.sequence() != ++sequence || request.type() == null || request.sessionId() == null || request.pcm() == null)
                    throw new IOException("Invalid worker request envelope");
                long began = System.nanoTime(), formatNanos = 0; String raw = "", formatted = "";
                switch (request.type()) {
                    case "OPEN" -> {
                        if (stream != null || request.sessionId().isBlank() || request.firstSample() != 0 || !request.pcm().isEmpty())
                            throw new IOException("Overlapping, unnamed or invalid session");
                        stream = recognizer.createStream(); id = request.sessionId(); nextSample = 0;
                        if (settings.prefixSamples() > 0) stream.acceptWaveform(new float[settings.prefixSamples()], 16000);
                        decode(recognizer, stream);
                    }
                    case "AUDIO" -> {
                        requireSession(stream, id, request);
                        byte[] pcm = Base64.getDecoder().decode(request.pcm());
                        if (pcm.length == 0 || pcm.length % 2 != 0 || pcm.length / 2 > settings.maxFrameSamples()
                                || request.firstSample() != nextSample || nextSample > settings.maxSessionSamples() - pcm.length / 2)
                            throw new IOException("Invalid, discontinuous or over-budget PCM");
                        float[] samples = new float[pcm.length / 2];
                        for (int index = 0; index < samples.length; index++) samples[index] = (short)((pcm[index * 2] & 255) | pcm[index * 2 + 1] << 8) / 32768.0f;
                        stream.acceptWaveform(samples, 16000); nextSample += samples.length; decode(recognizer, stream);
                        raw = recognizer.getResult(stream).getText();
                    }
                    case "FINISH" -> {
                        requireSession(stream, id, request);
                        requireControl(request, nextSample);
                        if (settings.flushSamples() > 0) stream.acceptWaveform(new float[settings.flushSamples()], 16000);
                        stream.inputFinished(); decode(recognizer, stream);
                        raw = recognizer.getResult(stream).getText();
                        if (raw.length() > settings.maxTextCharacters()) throw new IOException("Transcript exceeds text budget before formatting");
                        long formatStart = System.nanoTime();
                        formatted = formatter.finish(raw);
                        formatNanos = System.nanoTime() - formatStart;
                        stream.release(); stream = null;
                    }
                    case "CANCEL" -> { requireSession(stream, id, request); requireControl(request, nextSample); stream.release(); stream = null; }
                    case "CLOSE" -> {
                        if (stream != null) { stream.release(); stream = null; }
                        send(protocol, new WorkerProtocol.Reply(1, "CLOSE", sequence, request.sessionId(), nextSample, "", "", 0, 0));
                        return;
                    }
                    default -> throw new IOException("Unknown worker command");
                }
                if (raw.length() > settings.maxTextCharacters() || formatted.length() > settings.maxTextCharacters()) throw new IOException("Transcript exceeds text budget");
                send(protocol, new WorkerProtocol.Reply(1, request.type(), sequence, request.sessionId(), nextSample, raw, formatted,
                        System.nanoTime() - began - formatNanos, formatNanos));
            }
        } finally {
            if (stream != null) stream.release();
            try { if (formatter != null) formatter.close(); } finally { recognizer.release(); }
        }
    }
    private static void decode(OnlineRecognizer recognizer, OnlineStream stream) { while (recognizer.isReady(stream)) recognizer.decode(stream); }
    private static void requireSession(OnlineStream stream, String id, WorkerProtocol.Request request) throws IOException {
        if (stream == null || !id.equals(request.sessionId())) throw new IOException("Stale or missing worker session");
    }
    private static void requireControl(WorkerProtocol.Request request, long nextSample) throws IOException {
        if (request.firstSample() != nextSample || !request.pcm().isEmpty()) throw new IOException("Invalid terminal control command");
    }
    private static void send(PrintWriter output, WorkerProtocol.Reply reply) throws IOException {
        output.println(WorkerProtocol.mapper().writeValueAsString(reply));
        if (output.checkError()) throw new IOException("Worker protocol output closed");
    }
}
