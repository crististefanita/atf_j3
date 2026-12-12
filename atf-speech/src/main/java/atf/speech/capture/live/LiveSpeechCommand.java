package atf.speech.capture.live;

import atf.speech.capture.live.windows.WindowsPcmSource;
import atf.speech.sherpa.*;
import java.io.*;
import java.nio.file.Path;

/** Explicit local device command. Enter requests STOP; stdin EOF and shutdown cancel, never finalize a prefix. */
public final class LiveSpeechCommand {
    private LiveSpeechCommand() { }
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Usage: LiveSpeechCommand <capture.yaml> <sherpa.yaml>");
        var capture = CaptureSettings.load(Path.of(args[0])); var asr = SherpaSettings.load(Path.of(args[1]));
        if (capture.frameSamples() > asr.maxFrameSamples() || (long)capture.maximumWallMillis() * 16 > asr.maxSessionSamples())
            throw new IllegalArgumentException("Capture budgets exceed the explicit ASR session profile");
        try (var engine = new SherpaStreamEngine(asr); var source = WindowsPcmSource.start(capture)) {
            System.out.println("Capturing " + source.device().endpoint().source() + " / " + source.device().endpoint().name() + ". Enter stops; Ctrl+C cancels.");
            var shutdown = new Thread(() -> {
                try { source.close(); } catch (IOException failure) { System.err.println(failure); }
                finally { try { engine.close(); } catch (IOException failure) { System.err.println(failure); } }
            }, "capture-shutdown");
            Runtime.getRuntime().addShutdownHook(shutdown);
            Thread.ofPlatform().daemon().name("capture-console-stop").start(() -> {
                try { if (new BufferedReader(new InputStreamReader(System.in)).readLine() == null) source.close(); else source.stop(); }
                catch (IOException failure) { System.err.println(failure); try { source.close(); } catch (IOException cleanup) { failure.addSuppressed(cleanup); } }
            });
            try {
                var result = new LiveSpeechTranscriber(engine).transcribe(source, update -> System.out.println("PARTIAL replace / " + update.revision() + " / " + update.text()));
                System.out.println("FINAL / " + result.stream().transcript().text());
                System.out.println("Local evidence / " + result.capture().directory());
            } finally { Runtime.getRuntime().removeShutdownHook(shutdown); }
        }
    }
}
