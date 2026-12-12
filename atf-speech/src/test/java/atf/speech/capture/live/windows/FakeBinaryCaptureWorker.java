package atf.speech.capture.live.windows;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** Independent JDK-only byte adversary. Does not call the production codec or receipt constructors. */
public final class FakeBinaryCaptureWorker {
    public static void main(String[] args) throws Exception {
        String mode = args[0]; Path directory = Path.of(args[1]); byte[] pcm = new byte[322];
        for (int index = 0; index < pcm.length; index++) pcm[index] = (byte)index;
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(pcm));
        var ready = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(ready)) { header(out, 2, 1); device(out); }
        var receipt = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(receipt)) {
            boolean rejected = mode.startsWith("binary-late-") && !mode.equals("binary-late-stopped");
            header(out, 3, mode.equals("binary-late-foreign") ? 2 : 1);
            text(out, rejected ? "FAILED" : "STOPPED"); text(out, rejected ? "DISCONTINUITY" : ""); text(out, rejected ? "native diagnostic / flags=1" : "");
            out.writeBoolean(true); device(out); out.writeBoolean(true);
            out.writeLong(1); out.writeLong(161); out.writeLong(0); out.writeBoolean(false);
            out.writeLong(0); out.writeLong(0); out.writeLong(1); out.writeLong(1);
            out.writeInt(161); out.writeLong(0); out.writeLong(0); out.writeLong(0); out.writeLong(0);
            out.writeLong(161); text(out, mode.equals("binary-wrong-hash") ? "0".repeat(64) : hash);
            out.writeLong(1000000); out.writeLong(10000); out.writeLong(1000);
        }
        byte[] terminal = receipt.toByteArray();
        if (mode.equals("binary-truncated") || mode.equals("binary-late-truncated")) terminal = Arrays.copyOf(terminal, terminal.length - 1);
        if (mode.equals("binary-trailing")) terminal = Arrays.copyOf(terminal, terminal.length + 1);
        Path pending = directory.resolve("capture-worker-receipt.wire.part"); Files.write(pending, terminal);
        if (mode.startsWith("binary-late-")) Files.move(pending, directory.resolve("capture-worker-receipt.wire"), StandardCopyOption.ATOMIC_MOVE);
        System.out.write(ready.toByteArray()); System.out.flush();
        System.err.println("independent-binary-fixture / no device or ASR");
        if (mode.startsWith("binary-late-")) {
            String control = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)).readLine();
            Files.writeString(directory.resolve("observed-control.txt"), control);
            Thread.sleep(60000); return;
        }
        System.out.write(pcm); System.out.flush();
        for (int count = 0, value; (value = System.in.read()) >= 0 && value != '\n'; count++)
            if (count >= 32) throw new IOException("Fixture control budget exceeded");
        Files.move(pending, directory.resolve("capture-worker-receipt.wire"), StandardCopyOption.ATOMIC_MOVE);
    }
    private static void header(DataOutputStream out, int kind, int version) throws IOException {
        out.writeInt(0x41544643); out.writeByte(1); out.writeByte(kind); out.writeInt(version);
    }
    private static void text(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8); out.writeInt(bytes.length); out.write(bytes);
    }
    private static void device(DataOutputStream out) throws IOException {
        text(out, "fixture"); text(out, "Independent binary fixture"); text(out, "MICROPHONE");
        text(out, "fixture"); text(out, "PCM_S16LE / 16000 Hz / mono"); text(out, "fixture"); out.writeInt(160);
        text(out, "fixture clock"); text(out, "fixture scheduling");
    }
}
