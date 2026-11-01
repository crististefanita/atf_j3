package atf.speech.sherpa;

import java.io.PrintWriter;

/** Controlled child for protocol/lifecycle negatives. No native inference or device is involved. */
public final class FakeSherpaWorker {
    public static void main(String[] args) throws Exception {
        String mode = args[0]; var output = new PrintWriter(System.out, true);
        if (mode.equals("startup-stall")) { Thread.sleep(10000); return; }
        // Like the real worker's serialized READY, readiness includes protocol mapper initialization.
        WorkerProtocol.mapper();
        output.println("{\"version\":1,\"type\":\"READY\",\"sequence\":0,\"sessionId\":\"\",\"processedSamples\":0,\"raw\":\"\",\"formatted\":\"\",\"inferenceNanos\":0,\"formattingNanos\":0}");
        for (;;) {
            var request = WorkerProtocol.mapper().readValue(WorkerProtocol.line(System.in, 131072), WorkerProtocol.Request.class);
            System.err.println("diagnostic-before-" + request.type());
            if (mode.equals("stall")) { Thread.sleep(10000); continue; }
            if (mode.equals("truncated")) { System.out.print("{\"version\":1"); System.out.flush(); return; }
            if (mode.equals("duplicate")) { output.println("{\"version\":1,\"version\":1}"); return; }
            if (mode.equals("invalid-utf8")) { System.out.write(new byte[]{(byte)0xc3, 0x28, '\n'}); System.out.flush(); return; }
            if (mode.equals("overflow")) { output.println("x".repeat(140000)); return; }
            if (mode.equals("stderr-overflow")) { System.err.println("d".repeat(10000)); Thread.sleep(10000); return; }
            long sequence = request.sequence() + (mode.equals("wrong-sequence") ? 1 : 0);
            String id = mode.equals("foreign-session") ? "other" : request.sessionId();
            output.println(WorkerProtocol.mapper().writeValueAsString(new WorkerProtocol.Reply(1, request.type(), sequence, id, 0, "", "", 0, 0)));
            if (request.type().equals("CLOSE")) return;
        }
    }
}
