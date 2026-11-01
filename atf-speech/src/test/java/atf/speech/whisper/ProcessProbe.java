package atf.speech.whisper;

import java.nio.file.Files;
import java.nio.file.Path;

/** Test subprocess only; never impersonates recognition. */
public final class ProcessProbe {
    public static void main(String[] args) throws Exception {
        switch (args[0]) {
            case "exit" -> { System.out.print("stdout"); System.err.print("stderr"); System.exit(7); }
            case "flood" -> { for (int i=0;i<10000;i++) { System.out.print("stdout data "); System.err.print("stderr data "); } }
            case "child" -> {
                Process child = new ProcessBuilder(java(), "-Xmx32m", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1", "-cp", System.getProperty("java.class.path"), ProcessProbe.class.getName(), "sleep").start();
                Path marker = Path.of(args[1]), pending = marker.resolveSibling(marker.getFileName() + ".part");
                Files.writeString(pending, Long.toString(child.pid()));
                Files.move(pending, marker, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
                Thread.sleep(30000);
            }
            case "sleep" -> Thread.sleep(30000);
            case "jsonflood" -> { Files.writeString(Path.of(args[1]), "x".repeat(70000)); Thread.sleep(30000); }
            default -> throw new IllegalArgumentException(args[0]);
        }
    }
    static String java() { return Path.of(System.getProperty("java.home"),"bin",System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString(); }
}

