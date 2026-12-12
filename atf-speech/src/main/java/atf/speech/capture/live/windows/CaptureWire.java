package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureEndpoint;
import atf.speech.capture.live.CaptureEvidence;
import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.CaptureSettings;
import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;

/** Bounded JDK-only worker transport. JSON/YAML parsing and report projection stay in the parent. */
final class CaptureWire {
    private static final int MAGIC = 0x41544643, VERSION = 1, REQUEST = 1, READY = 2, RECEIPT = 3;
    private static final int MAXIMUM = 65536, MAXIMUM_TEXT = 16384;
    private CaptureWire() { }
    @FunctionalInterface private interface Body { void write(DataOutputStream output) throws IOException; }
    private static byte[] encode(int kind, int maximum, Body body) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(bytes)) { out.writeInt(MAGIC); out.writeByte(VERSION); out.writeByte(kind); body.write(out); }
        if (bytes.size() > maximum) throw invalid("Capture wire byte budget exceeded", null);
        return bytes.toByteArray();
    }
    private static void text(DataOutputStream out, String text) throws IOException {
        byte[] bytes;
        try {
            var encoded = StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).encode(java.nio.CharBuffer.wrap(text));
            bytes = new byte[encoded.remaining()]; encoded.get(bytes);
        } catch (CharacterCodingException failure) { throw invalid("Invalid Unicode capture wire text", failure); }
        if (bytes.length > MAXIMUM_TEXT) throw invalid("Capture wire text budget exceeded", null);
        out.writeInt(bytes.length); out.write(bytes);
    }
    private static void atomic(Path file, byte[] bytes) throws IOException {
        Path pending = file.resolveSibling(file.getFileName() + ".part"); Files.write(pending, bytes); Files.move(pending, file, StandardCopyOption.ATOMIC_MOVE);
    }
    static void writeRequest(Path file, CaptureSettings settings) throws IOException {
        atomic(file, encode(REQUEST, MAXIMUM, out -> {
            text(out, settings.source().name()); text(out, settings.endpointId()); text(out, settings.role().name()); text(out, settings.workDirectory().toString());
            out.writeInt(settings.frameSamples()); out.writeInt(settings.queueSamples()); out.writeInt(settings.nativeBufferMillis());
            out.writeInt(settings.maximumWallMillis()); out.writeInt(settings.startupTimeoutMillis()); out.writeInt(settings.stopTimeoutMillis());
        }));
    }
    static CaptureSettings readRequest(Path file) throws IOException {
        var in = file(file, REQUEST);
        try {
            var result = new CaptureSettings(CaptureSettings.Source.valueOf(in.text()), in.text(), CaptureSettings.Role.valueOf(in.text()), Path.of(in.text()),
                    in.integer(), in.integer(), in.integer(), in.integer(), in.integer(), in.integer()); in.end(); return result;
        } catch (IllegalArgumentException failure) { throw invalid("Invalid capture request fields", failure); }
    }
    static byte[] ready(CaptureWorkerMessages.Ready ready) throws IOException {
        return encode(READY, 32768, out -> { out.writeInt(ready.version()); device(out, ready.device()); });
    }
    static CaptureWorkerMessages.Ready readReady(InputStream input) throws IOException {
        var in = new Reader(input, READY, 32768);
        try { return new CaptureWorkerMessages.Ready(in.integer(), device(in)); }
        catch (IllegalArgumentException failure) { throw invalid("Invalid capture readiness fields", failure); }
    }
    static void writeReceipt(Path file, CaptureWorkerMessages.Receipt receipt) throws IOException {
        atomic(file, encode(RECEIPT, MAXIMUM, out -> {
            out.writeInt(receipt.version()); text(out, receipt.status()); text(out, receipt.failureKind() == null ? "" : receipt.failureKind().name()); text(out, receipt.diagnostic());
            out.writeBoolean(receipt.device() != null); if (receipt.device() != null) device(out, receipt.device());
            out.writeBoolean(receipt.statistics() != null); if (receipt.statistics() != null) statistics(out, receipt.statistics());
            out.writeLong(receipt.publishedSamples()); text(out, receipt.pcmSha256()); out.writeLong(receipt.captureNanos()); out.writeLong(receipt.stopDrainNanos()); out.writeLong(receipt.workerCpuNanos());
        }));
    }
    static CaptureWorkerMessages.Receipt readReceipt(Path file) throws IOException {
        var in = file(file, RECEIPT);
        try {
            int version = in.integer(); String status = in.text(), kind = in.text(), diagnostic = in.text();
            var device = in.bool() ? device(in) : null; var statistics = in.bool() ? statistics(in) : null;
            var result = new CaptureWorkerMessages.Receipt(version, status, kind.isEmpty() ? null : CaptureFailure.Kind.valueOf(kind), diagnostic, device, statistics,
                    in.number(), in.text(), in.number(), in.number(), in.number()); in.end(); return result;
        } catch (IllegalArgumentException failure) { throw invalid("Invalid capture receipt fields", failure); }
    }
    private static Reader file(Path file, int kind) throws IOException {
        try (var input = Files.newInputStream(file)) {
            byte[] bytes = input.readNBytes(MAXIMUM + 1);
            if (bytes.length > MAXIMUM) throw invalid("Oversized capture wire file", null);
            return new Reader(new ByteArrayInputStream(bytes), kind, MAXIMUM);
        }
    }
    private static void device(DataOutputStream out, CaptureEvidence.Device device) throws IOException {
        text(out, device.endpoint().id()); text(out, device.endpoint().name()); text(out, device.endpoint().source().name());
        text(out, device.mixFormat()); text(out, device.requestedFormat()); text(out, device.conversion()); out.writeInt(device.nativeBufferFrames());
        text(out, device.timelinePolicy()); text(out, device.nativeScheduling());
    }
    private static CaptureEvidence.Device device(Reader in) throws IOException {
        var endpoint = new CaptureEndpoint(in.text(), in.text(), CaptureSettings.Source.valueOf(in.text()));
        return new CaptureEvidence.Device(endpoint, in.text(), in.text(), in.text(), in.integer(), in.text(), in.text());
    }
    private static void statistics(DataOutputStream out, CaptureEvidence.Statistics s) throws IOException {
        out.writeLong(s.packets()); out.writeLong(s.capturedSamples()); out.writeLong(s.silentSamples()); out.writeBoolean(s.initialBoundaryMarker());
        out.writeLong(s.firstDevicePosition()); out.writeLong(s.lastDevicePosition()); out.writeLong(s.firstQpc100ns()); out.writeLong(s.lastQpc100ns());
        out.writeInt(s.peakQueueSamples()); out.writeLong(s.droppedSamples()); out.writeLong(s.repeatedDevicePositions()); out.writeLong(s.qpcRegressions()); out.writeLong(s.maximumIngressGapNanos());
    }
    private static CaptureEvidence.Statistics statistics(Reader in) throws IOException {
        return new CaptureEvidence.Statistics(in.number(), in.number(), in.number(), in.bool(), in.number(), in.number(), in.number(), in.number(), in.integer(), in.number(), in.number(), in.number(), in.number());
    }
    private static CaptureFailure invalid(String message, Throwable cause) { return new CaptureFailure(CaptureFailure.Kind.PROTOCOL, message, cause); }
    private static final class Reader {
        private final DataInputStream input; private int remaining;
        Reader(InputStream input, int kind, int maximum) throws IOException {
            this.input = new DataInputStream(input); remaining = maximum;
            if (integer() != MAGIC || octet() != VERSION || octet() != kind) throw invalid("Foreign capture wire header/version/type", null);
        }
        private void reserve(int count) throws IOException { if (count < 0 || count > remaining) throw invalid("Capture wire byte budget exceeded", null); remaining -= count; }
        int octet() throws IOException { reserve(1); try { return input.readUnsignedByte(); } catch (EOFException failure) { throw invalid("Truncated capture wire", failure); } }
        boolean bool() throws IOException { int value = octet(); if (value > 1) throw invalid("Invalid capture wire boolean", null); return value == 1; }
        int integer() throws IOException { reserve(4); try { return input.readInt(); } catch (EOFException failure) { throw invalid("Truncated capture wire", failure); } }
        long number() throws IOException { reserve(8); try { return input.readLong(); } catch (EOFException failure) { throw invalid("Truncated capture wire", failure); } }
        String text() throws IOException {
            int count = integer(); if (count < 0 || count > MAXIMUM_TEXT) throw invalid("Invalid capture wire text length", null); reserve(count);
            byte[] bytes = input.readNBytes(count); if (bytes.length != count) throw invalid("Truncated capture wire text", null);
            try { return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(java.nio.ByteBuffer.wrap(bytes)).toString(); }
            catch (CharacterCodingException failure) { throw invalid("Invalid UTF-8 capture wire", failure); }
        }
        void end() throws IOException { if (input.read() != -1) throw invalid("Trailing capture wire data", null); }
    }
    static String line(InputStream input, int maximum) throws IOException {
        var bytes = new ByteArrayOutputStream();
        for (int value; (value = input.read()) != -1;) {
            if (value == '\n') {
                try { return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).decode(java.nio.ByteBuffer.wrap(bytes.toByteArray())).toString(); }
                catch (CharacterCodingException failure) { throw invalid("Invalid UTF-8 capture control message", failure); }
            }
            if (bytes.size() >= maximum) throw invalid("Capture control line budget exceeded", null); bytes.write(value);
        }
        throw new EOFException("Capture control ended without a complete line");
    }
    static byte[] endpointListing(java.util.List<CaptureEndpoint> endpoints) {
        var json = new StringBuilder("[");
        for (var endpoint : endpoints) {
            if (json.length() > 1) json.append(',');
            json.append("{\"id\":").append(quoted(endpoint.id())).append(",\"name\":").append(quoted(endpoint.name()))
                    .append(",\"source\":").append(quoted(endpoint.source().name())).append('}');
        }
        return json.append(']').toString().getBytes(StandardCharsets.UTF_8);
    }
    private static String quoted(String value) {
        var json = new StringBuilder("\""); String hex = "0123456789abcdef";
        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') json.append('\\').append(c);
            else if (c < 32 || Character.isSurrogate(c)) json.append("\\u").append(hex.charAt(c >>> 12)).append(hex.charAt((c >>> 8) & 15)).append(hex.charAt((c >>> 4) & 15)).append(hex.charAt(c & 15));
            else json.append(c);
        }
        return json.append('"').toString();
    }
}
