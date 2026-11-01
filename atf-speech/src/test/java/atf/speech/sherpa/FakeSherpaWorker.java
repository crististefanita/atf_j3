package atf.speech.sherpa;

import java.io.*;
import java.util.regex.Pattern;

/** JDK-only wire adversary, independent of the production JSON codec. No native inference or device. */
public final class FakeSherpaWorker {
    private static final Pattern TYPE = Pattern.compile("\"type\"\\s*:\\s*\"([A-Za-z0-9-]*)\"");
    private static final Pattern SESSION = Pattern.compile("\"sessionId\"\\s*:\\s*\"([A-Za-z0-9-]*)\"");
    private static final Pattern SEQUENCE = Pattern.compile("\"sequence\"\\s*:\\s*(\\d+)");
    public static void main(String[] args) throws Exception {
        String mode = args[0]; var output = new PrintWriter(System.out, true);
        if (mode.equals("startup-stall")) { Thread.sleep(10000); return; }
        if (mode.equals("startup-phase-exit")) { System.err.println("SHERPA_STARTUP phase=VERIFYING_ENCODER elapsedNanos=123"); System.exit(2); }
        output.println("{\"version\":1,\"type\":\"READY\",\"sequence\":0,\"sessionId\":\"\",\"processedSamples\":0,\"raw\":\"\",\"formatted\":\"\",\"inferenceNanos\":0,\"formattingNanos\":0}");
        for (;;) {
            String request = line();
            String type = field(request, "type"), session = field(request, "sessionId");
            System.err.println("diagnostic-before-" + type);
            if (mode.equals("stall")) { Thread.sleep(10000); continue; }
            if (mode.equals("truncated")) { System.out.print("{\"version\":1"); System.out.flush(); return; }
            if (mode.equals("duplicate")) { output.println("{\"version\":1,\"version\":1}"); return; }
            if (mode.equals("invalid-utf8")) { System.out.write(new byte[]{(byte)0xc3, 0x28, '\n'}); System.out.flush(); return; }
            if (mode.equals("overflow")) { output.println("x".repeat(140000)); return; }
            if (mode.equals("stderr-overflow")) { System.err.println("d".repeat(10000)); Thread.sleep(10000); return; }
            var number = SEQUENCE.matcher(request);
            if (!number.find()) throw new IOException("Fixture expected a sequence");
            long sequence = Long.parseLong(number.group(1)) + (mode.equals("wrong-sequence") ? 1 : 0);
            String id = mode.equals("foreign-session") ? "other" : session;
            output.println("{\"version\":1,\"type\":\"" + type + "\",\"sequence\":" + sequence + ",\"sessionId\":\"" + id
                    + "\",\"processedSamples\":0,\"raw\":\"\",\"formatted\":\"\",\"inferenceNanos\":0,\"formattingNanos\":0}");
            if (type.equals("CLOSE")) { if (mode.equals("close-stderr-overflow")) System.err.println("d".repeat(10000)); return; }
        }
    }
    private static String field(String json, String name) throws IOException {
        // Only the fixture's plain ASCII control IDs are supported; this is not a replacement JSON parser.
        var match = (name.equals("type") ? TYPE : SESSION).matcher(json);
        if (!match.find()) throw new IOException("Fixture expected plain control field: " + name);
        return match.group(1);
    }
    private static String line() throws IOException {
        var text = new StringBuilder();
        for (int value; (value = System.in.read()) >= 0;) {
            if (value == '\n') return text.toString();
            if (text.length() >= 131072) throw new IOException("Fixture control exceeded its bound");
            text.append((char)value);
        }
        throw new EOFException("Fixture control ended");
    }
}
