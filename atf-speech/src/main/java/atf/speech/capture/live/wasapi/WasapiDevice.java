package atf.speech.capture.live.wasapi;

import atf.speech.capture.live.CaptureEndpoint;
import atf.speech.capture.live.CaptureEvidence;
import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.CaptureSettings;
import com.sun.jna.*;
import com.sun.jna.platform.win32.*;
import com.sun.jna.ptr.*;
import java.io.IOException;
import java.util.*;

/** Worker-only WASAPI binding. Packet access and client release occur on the owning worker thread. */
public final class WasapiDevice implements CaptureDevice {
    private static final Guid.GUID ENUMERATOR = guid("A95664D2-9614-4F35-A746-DE8DB63617E6");
    private static final Guid.GUID CLIENT = guid("1CB9AD4C-DBFA-4C32-B178-C2F568A703B2");
    private static final Guid.GUID CAPTURE = guid("C8ADBD64-E71E-48A0-A4DE-185C395CD317");
    private WasapiDevice() { }

    private final Thread owner = Thread.currentThread();
    private Com enumerator, device, client, capture;
    private WinNT.HANDLE event;
    private boolean initialized, started;
    private CaptureEvidence.Device metadata;
    private WasapiPacketReader packetReader;
    private final WasapiPacketReader.Release releasePacket = count -> capture.checked(4, "ReleaseBuffer", count);
    private SilentRenderClock renderClock;
    private Pointer multimediaTask;
    private long eventWaitNanos = -1, clockServiceNanos = -1;
    private final PointerByReference data = new PointerByReference();
    private final IntByReference available = new IntByReference(), frames = new IntByReference(), flags = new IntByReference();
    private final LongByReference position = new LongByReference(), qpc = new LongByReference();


    public static List<CaptureEndpoint> enumerate() throws IOException {
        try (var scope = new WasapiDevice()) {
            scope.initializeCom(); var result = new ArrayList<CaptureEndpoint>();
            for (var source : CaptureSettings.Source.values()) {
                var output = new PointerByReference();
                scope.enumerator.checked(3, "EnumAudioEndpoints", source == CaptureSettings.Source.MICROPHONE ? 1 : 0, 1, output);
                try (var collection = new Com(output.getValue())) {
                    var count = new IntByReference(); collection.checked(3, "GetCount", count);
                    if (count.getValue() < 0 || count.getValue() > 1024) throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "Invalid endpoint count");
                    for (int index = 0; index < count.getValue(); index++) {
                        var item = new PointerByReference(); collection.checked(4, "Item", index, item);
                        try (var selected = new Com(item.getValue())) { result.add(endpoint(selected, source)); }
                    }
                }
            }
            return List.copyOf(result);
        }
    }

    public static CaptureDevice open(CaptureSettings settings) throws IOException {
        var scope = new WasapiDevice();
        try {
            int pid = settings.renderProcessId();
            if (pid == 0) {
                scope.initializeCom();
                scope.openEndpoint(settings);
            } else {
                scope.openProcess(settings, pid);
            }
            return scope;
        }
        catch (IOException | RuntimeException failure) { try { scope.close(); } catch (IOException cleanup) { failure.addSuppressed(cleanup); } throw failure; }
    }
    private void initializeCom() throws IOException {
        if (!System.getProperty("os.name").startsWith("Windows")) throw new CaptureFailure(CaptureFailure.Kind.PLATFORM, "WASAPI requires Windows");
        check(Ole.INSTANCE.CoInitializeEx(null, 2), "CoInitializeEx"); initialized = true;
        var output = new PointerByReference();
        check(Ole.INSTANCE.CoCreateInstance(guid("BCDE0395-E52F-467C-8E3D-C4579291692E"), null, 23, ENUMERATOR, output), "CoCreateInstance");
        enumerator = new Com(output.getValue());
    }
    private void openEndpoint(CaptureSettings settings) throws IOException {
        var output = new PointerByReference();
        if (settings.endpointId().isEmpty()) enumerator.checked(4, "GetDefaultAudioEndpoint", settings.source() == CaptureSettings.Source.MICROPHONE ? 1 : 0, settings.role().ordinal(), output);
        else enumerator.checked(5, "GetDevice", new WString(settings.endpointId()), output);
        device = new Com(output.getValue());
        // Explicit IDs still have to match the requested endpoint direction.
        var endpointInterface = new PointerByReference(); device.checked(0, "QueryInterface IMMEndpoint", guid("1BE09788-6894-4089-8586-9A2A6C265AC5"), endpointInterface);
        try (var endpoint = new Com(endpointInterface.getValue())) {
            var flow = new IntByReference(); endpoint.checked(3, "GetDataFlow", flow);
            if (flow.getValue() != (settings.source() == CaptureSettings.Source.MICROPHONE ? 1 : 0)) throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "Endpoint direction differs from explicit source");
        }
        device.checked(3, "Activate IAudioClient", CLIENT, 23, null, output); client = new Com(output.getValue());
        var mix = new PointerByReference(); client.checked(8, "GetMixFormat", mix);
        String mixFormat;
        try { mixFormat = describe(mix.getValue()); } finally { Ole.INSTANCE.CoTaskMemFree(mix.getValue()); }
        try (var format = canonicalFormat()) {
            int flags = 0x80000000 | 0x08000000 | 0x00040000;
            if (settings.source() == CaptureSettings.Source.SYSTEM_LOOPBACK) flags |= 0x00020000;
            client.checked(3, "Initialize shared PCM16/16k/mono", 0, flags, settings.nativeBufferMillis() * 10000L, 0L, format, null);
        }
        int frames = openCapture(false);
        if (settings.source() == CaptureSettings.Source.SYSTEM_LOOPBACK) renderClock = new SilentRenderClock(device, settings.nativeBufferMillis());
        String scheduling = registerAudioThread();
        metadata = new CaptureEvidence.Device(endpoint(device, settings.source()), mixFormat, "PCM_S16LE / 16000 Hz / mono", "Windows shared audio engine / AUTOCONVERTPCM + SRC_DEFAULT_QUALITY", frames,
                renderClock == null ? "Microphone device clock" : "Selected render clock / owned native-mix zero render stream / buffer frames=" + renderClock.size + "; no app-generated capture silence", scheduling);
    }
    private void openProcess(CaptureSettings settings, int pid) throws IOException {
        if (ProcessHandle.of(pid).filter(ProcessHandle::isAlive).isEmpty())
            throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "Selected render process is unavailable: " + pid);
        check(Ole.INSTANCE.CoInitializeEx(null, 0), "CoInitializeEx process loopback");
        initialized = true;
        client = new Com(ProcessLoopbackActivation.open(pid, CLIENT, settings.startupTimeoutMillis()));
        try (var format = canonicalFormat()) {
            // Windows owns the buffer duration for the virtual process endpoint.
            client.checked(3, "Initialize process loopback PCM16/16k/mono", 0,
                    0x80000000 | 0x08000000 | 0x00040000 | 0x00020000, 0L, 0L, format, null);
        }
        int frames = openCapture(true);
        String scheduling = registerAudioThread();
        metadata = new CaptureEvidence.Device(
                new CaptureEndpoint(settings.endpointId(), "WASAPI render process " + pid, settings.source()),
                "Windows process audio mix", "PCM_S16LE / 16000 Hz / mono", "Windows process loopback / AUTOCONVERTPCM",
                frames, "Process render clock", scheduling);
    }
    private int openCapture(boolean verifyNativeStability) throws IOException {
        var count = new IntByReference();
        client.checked(4, "GetBufferSize", count);
        event = Kernel.INSTANCE.CreateEventW(null, false, false, null);
        if (event == null) throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "CreateEvent failed: " + Native.getLastError());
        client.checked(13, "SetEventHandle", event);
        var output = new PointerByReference();
        client.checked(14, "GetService IAudioCaptureClient", CAPTURE, output);
        capture = new Com(output.getValue());
        capture.function(3); capture.function(4); capture.function(5);
        packetReader = new WasapiPacketReader(verifyNativeStability);
        return count.getValue();
    }
    private String registerAudioThread() throws IOException {
        multimediaTask = Avrt.INSTANCE.AvSetMmThreadCharacteristicsW(new WString("Audio"), new IntByReference());
        if (multimediaTask == null) return "OS normal / MMCSS unavailable: " + Native.getLastError();
        if (!Avrt.INSTANCE.AvSetMmThreadPriority(multimediaTask, 1))
            throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "MMCSS priority failed: " + Native.getLastError());
        return "MMCSS Audio / HIGH";
    }
    @Override public CaptureEvidence.Device metadata() { return metadata; }
    @Override public void start() throws IOException { own(); client.checked(10, "Start"); started = true; if (renderClock != null) renderClock.start(); }
    @Override public void stop() throws IOException {
        own(); IOException failure = null;
        try { if (renderClock != null) renderClock.stop(); } catch (IOException detail) { failure = detail; }
        try { if (started) { started = false; client.checked(11, "Stop"); } } catch (IOException detail) { if (failure == null) failure = detail; else failure.addSuppressed(detail); }
        if (failure != null) throw failure;
    }
    @Override public void awaitPacket() throws IOException {
        own(); clockServiceNanos = -1; long began = System.nanoTime(); int result;
        try { result = Kernel.INSTANCE.WaitForSingleObject(event, 50); }
        finally { eventWaitNanos = System.nanoTime() - began; }
        if (result != 0 && result != 258) throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "Audio event wait failed: " + Integer.toHexString(result));
        clockServiceNanos = 0;
        if (renderClock != null) {
            began = System.nanoTime();
            try { renderClock.fill(); } finally { clockServiceNanos = System.nanoTime() - began; }
        }
    }
    @Override public long lastEventWaitNanos() { return eventWaitNanos; }
    @Override public long lastClockServiceNanos() { return clockServiceNanos; }
    @Override public Optional<Packet> packet() throws IOException {
        own(); capture.checked(5, "GetNextPacketSize", available);
        if (available.getValue() == 0) return Optional.empty();
        int status = capture.call(3, data, frames, flags, position, qpc); check(status, "GetBuffer");
        if (status == 0x08890001) return Optional.empty();
        int packetFlags = flags.getValue();
        Pointer payload = (packetFlags & 2) == 0 ? data.getValue() : null;
        byte[] bytes = packetReader.read(payload, frames.getValue(), packetFlags, releasePacket);
        return Optional.of(new Packet(position.getValue(), qpc.getValue(), packetFlags, bytes));
    }
    private static CaptureEndpoint endpoint(Com device, CaptureSettings.Source source) throws IOException {
        var output = new PointerByReference(); device.checked(5, "GetId", output);
        String id;
        try { id = output.getValue().getWideString(0); } finally { Ole.INSTANCE.CoTaskMemFree(output.getValue()); }
        device.checked(4, "OpenPropertyStore", 0, output);
        try (var store = new Com(output.getValue()); var key = new Memory(20); var variant = new Memory(24)) {
            key.clear(); variant.clear(); var guid = guid("A45C254E-DF1C-4EFD-8020-67D146A850E0"); guid.write(); key.write(0, guid.getPointer().getByteArray(0, 16), 0, 16); key.setInt(16, 14);
            store.checked(5, "GetValue FriendlyName", key, variant);
            try {
                if (variant.getShort(0) != 31) throw new CaptureFailure(CaptureFailure.Kind.DEVICE, "Friendly name has unexpected property type");
                return new CaptureEndpoint(id, variant.getPointer(8).getWideString(0), source);
            } finally { check(Ole.INSTANCE.PropVariantClear(variant), "PropVariantClear"); }
        }
    }
    private static String describe(Pointer format) {
        String common = "tag=" + Short.toUnsignedInt(format.getShort(0)) + ", channels=" + Short.toUnsignedInt(format.getShort(2))
                + ", rate=" + format.getInt(4) + ", bits=" + Short.toUnsignedInt(format.getShort(14)) + ", blockAlign=" + Short.toUnsignedInt(format.getShort(12));
        return format.getShort(0) == (short)0xfffe && Short.toUnsignedInt(format.getShort(16)) >= 22
                ? common + ", validBits=" + Short.toUnsignedInt(format.getShort(18)) + ", channelMask=" + Integer.toHexString(format.getInt(20)) + ", subFormat=" + new Guid.GUID(format.share(24)).toGuidString() : common;
    }
    private static Memory canonicalFormat() {
        var format = new Memory(18); format.clear(); format.setShort(0, (short)1); format.setShort(2, (short)1); format.setInt(4, 16000); format.setInt(8, 32000);
        format.setShort(12, (short)2); format.setShort(14, (short)16); return format;
    }
    private static Guid.GUID guid(String id) { return new Guid.GUID("{" + id + "}"); }
    private void own() { if (Thread.currentThread() != owner) throw new IllegalStateException("WASAPI thread ownership violated"); }
    static void check(int status, String operation) throws CaptureFailure {
        if (status < 0) {
            var kind = status == 0x80070005 ? CaptureFailure.Kind.PERMISSION : (status == 0x88890008 || status == 0x8889000F) ? CaptureFailure.Kind.FORMAT : CaptureFailure.Kind.DEVICE;
            throw new CaptureFailure(kind, operation + " failed / HRESULT=0x" + String.format(Locale.ROOT, "%08X", status));
        }
    }
    @Override public void close() throws IOException {
        own(); IOException failure = null;
        try { stop(); } catch (IOException detail) { failure = detail; }
        if (renderClock != null) { renderClock.close(); renderClock = null; }
        if (capture != null) { capture.close(); capture = null; } if (client != null) { client.close(); client = null; }
        if (event != null) { if (!Kernel.INSTANCE.CloseHandle(event) && failure == null) failure = new IOException("Audio event cleanup failed"); event = null; }
        if (device != null) { device.close(); device = null; } if (enumerator != null) { enumerator.close(); enumerator = null; }
        if (multimediaTask != null) { if (!Avrt.INSTANCE.AvRevertMmThreadCharacteristics(multimediaTask) && failure == null) failure = new IOException("MMCSS cleanup failed: " + Native.getLastError()); multimediaTask = null; }
        if (initialized) { Ole.INSTANCE.CoUninitialize(); initialized = false; }
        if (failure != null) throw failure;
    }
    // Bind only the native calls used by this owner; avoid constructing the broad JNA Platform proxies.
    private interface Kernel extends com.sun.jna.win32.StdCallLibrary {
        Kernel INSTANCE = Native.load("kernel32", Kernel.class);
        WinNT.HANDLE CreateEventW(Pointer attributes, boolean manualReset, boolean initialState, WString name);
        int WaitForSingleObject(WinNT.HANDLE handle, int milliseconds);
        boolean CloseHandle(WinNT.HANDLE handle);
    }
    private interface Ole extends com.sun.jna.win32.StdCallLibrary {
        Ole INSTANCE = Native.load("ole32", Ole.class);
        int CoInitializeEx(Pointer reserved, int apartment);
        int CoCreateInstance(Guid.GUID clsid, Pointer outer, int context, Guid.GUID iid, PointerByReference result);
        void CoTaskMemFree(Pointer memory);
        int PropVariantClear(Pointer variant);
        void CoUninitialize();
    }
    private interface Avrt extends com.sun.jna.win32.StdCallLibrary {
        Avrt INSTANCE = Native.load("avrt", Avrt.class);
        Pointer AvSetMmThreadCharacteristicsW(WString name, IntByReference index);
        boolean AvSetMmThreadPriority(Pointer handle, int priority);
        boolean AvRevertMmThreadCharacteristics(Pointer handle);
    }
    private static final class SilentRenderClock implements AutoCloseable {
        private Com client, render; private int size, blockAlign; private boolean running;
        SilentRenderClock(Com device, int bufferMillis) throws IOException {
            try {
                var output = new PointerByReference(); device.checked(3, "Activate silent render clock", CLIENT, 23, null, output); client = new Com(output.getValue());
                var format = new PointerByReference(); client.checked(8, "GetMixFormat silent clock", format);
                try {
                    Pointer mix = format.getValue(); int tag = Short.toUnsignedInt(mix.getShort(0));
                    blockAlign = Short.toUnsignedInt(mix.getShort(12));
                    String subFormat = tag == 0xfffe && Short.toUnsignedInt(mix.getShort(16)) >= 22 ? new Guid.GUID(mix.share(24)).toGuidString() : "";
                    RenderSilenceFormat.validate(tag, Short.toUnsignedInt(mix.getShort(14)), Short.toUnsignedInt(mix.getShort(2)), blockAlign, subFormat);
                    client.checked(3, "Initialize native silent render clock", 0, 0, Math.max(100, bufferMillis) * 10000L, 0L, format.getValue(), null);
                } finally { Ole.INSTANCE.CoTaskMemFree(format.getValue()); }
                var count = new IntByReference(); client.checked(4, "GetBufferSize silent clock", count); size = count.getValue();
                client.checked(14, "GetService IAudioRenderClient", guid("F294ACFC-3146-4483-A7BF-ADDCA7C260E2"), output); render = new Com(output.getValue());
                if (size < 1 || size > 384000) throw new IOException("Invalid silent render clock buffer");
            } catch (IOException | RuntimeException failure) { close(); throw failure; }
        }
        void start() throws IOException { fill(); client.checked(10, "Start silent clock"); running = true; }
        void fill() throws IOException {
            var padding = new IntByReference(); client.checked(6, "GetCurrentPadding silent clock", padding); int free = size - padding.getValue();
            if (free < 0 || free > size) throw new IOException("Invalid silent render clock padding");
            if (free > 0) {
                var output = new PointerByReference(); render.checked(3, "GetBuffer silent clock", free, output);
                // A real zero render buffer keeps the engine active; do not guess silence on the capture side.
                // Native mix avoids adding a second resampler solely to render zeros.
                if (output.getValue() == null) { render.checked(4, "ReleaseBuffer empty render lease", 0, 0); throw new IOException("Missing silent render buffer"); }
                output.getValue().clear((long)free * blockAlign); render.checked(4, "ReleaseBuffer zero render clock", free, 0);
            }
        }
        void stop() throws IOException { if (running) { running = false; client.checked(11, "Stop silent clock"); } }
        @Override public void close() { if (render != null) { render.close(); render = null; } if (client != null) { client.close(); client = null; } }
    }
    private static final class Com implements AutoCloseable {
        private final Pointer pointer;
        private final Map<Integer, Function> functions = new HashMap<>();
        Com(Pointer pointer) throws IOException { if (pointer == null) throw new IOException("Missing COM interface"); this.pointer = pointer; }
        int call(int slot, Object... arguments) {
            Object[] actual = new Object[arguments.length + 1]; actual[0] = pointer; System.arraycopy(arguments, 0, actual, 1, arguments.length);
            return function(slot).invokeInt(actual);
        }
        Function function(int slot) { return functions.computeIfAbsent(slot, index -> Function.getFunction(pointer.getPointer(0).getPointer((long)index * Native.POINTER_SIZE), Function.ALT_CONVENTION)); }
        void checked(int slot, String operation, Object... arguments) throws IOException { check(call(slot, arguments), operation); }
        @Override public void close() { call(2); }
    }
}
