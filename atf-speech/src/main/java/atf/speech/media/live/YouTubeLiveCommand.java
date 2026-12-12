package atf.speech.media.live;

import atf.speech.SpeechFailure;
import atf.speech.json.SpeechJsonWriter;
import atf.speech.media.FfmpegSettings;
import atf.speech.sherpa.SherpaSettings;
import atf.speech.sherpa.SherpaStreamEngine;
import atf.speech.streaming.partial.LivePartialTranscriber;
import atf.speech.streaming.StreamUpdate;
import java.io.*;
import java.nio.file.*;
import java.util.LinkedHashMap;
import java.util.concurrent.TimeUnit;

/** Explicit YouTube URL operation; output is a replaceable partial, including at operator stop. */
public final class YouTubeLiveCommand {
    private YouTubeLiveCommand() { }
    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("Usage: YouTubeLiveCommand <youtube.yaml> <media.yaml> <sherpa.yaml>");
        var input = YouTubeLiveSettings.load(Path.of(args[0]));
        var media = FfmpegSettings.load(Path.of(args[1]));
        var asr = SherpaSettings.load(Path.of(args[2]));
        Files.createDirectories(asr.workDirectory());
        Path run = Files.createTempDirectory(asr.workDirectory(), "youtube-live-");
        var progress = new PreviewProgress();
        long workerStart = System.nanoTime();
        try (var engine = new SherpaStreamEngine(asr)) {
            progress.acquisitionStarted = System.nanoTime();
            progress.workerStartupMillis = millisBetween(workerStart, progress.acquisitionStarted);
            try (var pipe = YouTubePipeline.open(input, media, run, Math.min(2560, asr.maxFrameSamples()))) {
                try { consume(engine, pipe, progress); }
                finally {
                    progress.decodedSamples = pipe.samples();
                    progress.firstPcm = pipe.firstPcmReadNanos();
                }
            }
        } catch (LivePcmPipe.Stopped stop) {
            if (stop.getSuppressed().length > 0) {
                retainFailure(run, input, media, progress, stop);
                throw stop;
            }
            receipt(run, input, media, progress, "CANCELLED", "Operator ended the preview");
            String output = progress.text.isBlank() ? "no text observed" : "partial only";
            System.out.println("CANCELLED / " + output + " / " + run);
            return;
        } catch (IOException | RuntimeException failure) {
            retainFailure(run, input, media, progress, failure);
            throw failure;
        }
    }

    private static void consume(SherpaStreamEngine engine, LivePcmPipe pipe, PreviewProgress progress) throws IOException {
        var shutdown = new Thread(pipe::requestStop, "youtube-shutdown");
        Runtime.getRuntime().addShutdownHook(shutdown);
        try {
            System.out.println("YouTube live preview. Enter cancels the preview.");
            Thread.ofPlatform().daemon().name("youtube-console-stop").start(() -> {
                try { new BufferedReader(new InputStreamReader(System.in)).readLine(); }
                catch (IOException ignored) { /* Console input loss also cancels. */ }
                pipe.requestStop();
            });
            new LivePartialTranscriber(engine).publish(pipe, progress::publish);
        } finally {
            try { Runtime.getRuntime().removeShutdownHook(shutdown); }
            catch (IllegalStateException ignored) { /* JVM shutdown has already begun. */ }
        }
    }

    private static void retainFailure(Path run, YouTubeLiveSettings input, FfmpegSettings media, PreviewProgress progress, Throwable failure) {
        String reason = failure instanceof SpeechFailure typed ? typed.kind() + " / " + typed.getMessage() : failure.getClass().getSimpleName();
        try { receipt(run, input, media, progress, "FAILED", reason); }
        catch (IOException detail) { failure.addSuppressed(detail); }
    }

    private static void receipt(Path run, YouTubeLiveSettings input, FfmpegSettings media, PreviewProgress progress,
                                String status, String reason) throws IOException {
        if (!progress.text.isBlank()) Files.writeString(run.resolve("latest-partial.txt"), progress.text, StandardOpenOption.CREATE_NEW);
        var fields = new LinkedHashMap<String, Object>();
        fields.put("schemaVersion", 2); fields.put("source", "YOUTUBE_WATCH"); fields.put("videoId", input.videoId());
        fields.put("extractorSha256", input.extractor().sha256()); fields.put("denoSha256", input.deno().sha256()); fields.put("decoderSha256", media.sha256());
        fields.put("status", status); fields.put("reason", reason); fields.put("completeTranscript", false);
        fields.put("decodedSamples", progress.decodedSamples); fields.put("processedSamples", progress.processedSamples);
        fields.put("decodedMinusProcessedSamples", progress.decodedSamples - progress.processedSamples);
        fields.put("workerStartupMillis", progress.workerStartupMillis);
        fields.put("acquisitionToFirstPcmMillis", millisBetween(progress.acquisitionStarted, progress.firstPcm));
        fields.put("acquisitionToFirstTextMillis", millisBetween(progress.acquisitionStarted, progress.firstText));
        fields.put("firstPcmToFirstTextMillis", millisBetween(progress.firstPcm, progress.firstText));
        fields.put("sourceToFirstTextMillis", null); fields.put("upstreamMissingSamples", null);
        Files.writeString(run.resolve("youtube-live-receipt.json"), SpeechJsonWriter.write(fields), StandardOpenOption.CREATE_NEW);
    }

    private static Long millisBetween(Long start, Long end) {
        return start == null || end == null ? null : TimeUnit.NANOSECONDS.toMillis(end - start);
    }

    private static final class PreviewProgress {
        private String text = "";
        private Long acquisitionStarted, firstPcm, firstText, workerStartupMillis;
        private long decodedSamples, processedSamples;

        private void publish(StreamUpdate update) {
            processedSamples = update.processedSamples();
            if (update.text().isBlank() || update.text().equals(text)) return;
            text = update.text();
            System.out.println("PARTIAL replace / " + update.revision() + " / " + text);
            if (firstText == null) firstText = System.nanoTime();
        }
    }
}
