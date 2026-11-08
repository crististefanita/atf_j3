package atf.speech.media.live;

import java.nio.file.Files;
import java.nio.file.Path;

/** Real child fixture. No URL, device, model or network connection is opened. */
public final class LivePipeChild {
    private LivePipeChild() { }
    public static void main(String[] args) throws Exception {
        switch (args[0]) {
            case "produce" -> {
                System.out.write(new byte[]{1, 0, 2, 0, 3, 0, 4, 0});
                System.out.flush();
                Path gate = Path.of(args[1]);
                long until = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(20);
                while (!Files.exists(gate) && System.nanoTime() < until) Thread.sleep(10);
                if (!Files.exists(gate)) System.exit(7);
            }
            case "odd" -> System.out.write(new byte[]{1, 0, 2});
            case "overflow" -> System.err.write(new byte[2048]);
            case "silent" -> Thread.sleep(20_000);
            default -> throw new IllegalArgumentException("Unknown fixture");
        }
        System.out.flush(); System.err.flush();
    }
}
