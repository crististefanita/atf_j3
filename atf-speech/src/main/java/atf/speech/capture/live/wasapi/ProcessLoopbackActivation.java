package atf.speech.capture.live.wasapi;

import atf.speech.capture.live.CaptureFailure;
import com.sun.jna.*;
import com.sun.jna.platform.win32.Guid;
import com.sun.jna.ptr.*;
import com.sun.jna.win32.StdCallLibrary;
import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** One activation per isolated WASAPI worker. The COM callback can arrive on a native MTA thread. */
final class ProcessLoopbackActivation {
    private static final int E_NOINTERFACE = 0x80004002;
    private static final byte[] IUNKNOWN = iid("{00000000-0000-0000-C000-000000000046}");
    private static final byte[] AGILE = iid("{94EA2B94-E9CC-49E0-C0FF-EE64CA8F5B90}");
    private static final byte[] COMPLETION = iid("{41D949AB-9862-444A-80F6-C261334DA5EB}");
    private static volatile ProcessLoopbackActivation workerActivation;
    private final CountDownLatch done = new CountDownLatch(1);
    private final AtomicInteger references = new AtomicInteger(1);
    private final Memory parameters = new Memory(12);
    private final Memory variant = new Memory(8L + 2L * Native.POINTER_SIZE);
    private final Memory handler = new Memory(Native.POINTER_SIZE);
    private final Memory table = new Memory(4L * Native.POINTER_SIZE);
    private final Query query = this::query;
    private final Ref add = self -> references.incrementAndGet();
    private final Ref release = self -> references.decrementAndGet();
    private final Complete complete = this::complete;
    private volatile Pointer client;
    private volatile int result = 0x80004005;

    private ProcessLoopbackActivation() {
        Callback[] callbacks = {query, add, release, complete};
        for (int i = 0; i < callbacks.length; i++)
            table.setPointer((long)i * Native.POINTER_SIZE, CallbackReference.getFunctionPointer(callbacks[i]));
        handler.setPointer(0, table);
    }

    static Pointer open(int pid, Guid.GUID clientId, int timeoutMillis) throws IOException {
        var activation = new ProcessLoopbackActivation();
        // The worker owns one activation for its lifetime, including a callback arriving after timeout.
        workerActivation = activation;
        return activation.activate(pid, clientId, timeoutMillis);
    }

    private Pointer activate(int pid, Guid.GUID clientId, int timeoutMillis) throws IOException {
        parameters.setInt(0, 1);
        parameters.setInt(4, pid);
        parameters.setInt(8, 0);
        variant.clear();
        variant.setShort(0, (short)65);
        variant.setInt(8, 12);
        variant.setPointer(8 + Native.POINTER_SIZE, parameters);
        var operation = new PointerByReference();
        WasapiDevice.check(Audio.INSTANCE.ActivateAudioInterfaceAsync(
                new WString("VAD\\Process_Loopback"), clientId, variant, handler, operation), "Activate process loopback");
        try {
            if (!done.await(timeoutMillis, TimeUnit.MILLISECONDS))
                throw new CaptureFailure(CaptureFailure.Kind.TIMEOUT, "Process loopback activation timed out");
            WasapiDevice.check(result, "Get process loopback activation result");
            return client;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new CaptureFailure(CaptureFailure.Kind.INTERRUPTED, "Process loopback activation interrupted", interrupted);
        } finally {
            if (operation.getValue() != null) call(operation.getValue(), 2);
        }
    }

    private int query(Pointer self, Pointer id, PointerByReference out) {
        var bytes = id.getByteArray(0, 16);
        if (Arrays.equals(bytes, IUNKNOWN) || Arrays.equals(bytes, AGILE) || Arrays.equals(bytes, COMPLETION)) {
            out.setValue(self);
            references.incrementAndGet();
            return 0;
        }
        out.setValue(null);
        return E_NOINTERFACE;
    }

    private int complete(Pointer self, Pointer operation) {
        try {
            var activationResult = new IntByReference();
            var out = new PointerByReference();
            int hr = call(operation, 3, activationResult, out);
            result = hr < 0 ? hr : activationResult.getValue();
            client = out.getValue();
            return 0;
        } finally {
            done.countDown();
        }
    }

    private static int call(Pointer object, int slot, Object... parameters) {
        Object[] arguments = new Object[parameters.length + 1];
        arguments[0] = object;
        System.arraycopy(parameters, 0, arguments, 1, parameters.length);
        return Function.getFunction(object.getPointer(0).getPointer((long) slot * Native.POINTER_SIZE),
                Function.ALT_CONVENTION).invokeInt(arguments);
    }

    private static byte[] iid(String text) {
        var guid = new Guid.GUID(text);
        guid.write();
        return guid.getPointer().getByteArray(0, 16);
    }

    private interface Audio extends StdCallLibrary {
        Audio INSTANCE = Native.load("Mmdevapi", Audio.class);
        int ActivateAudioInterfaceAsync(WString device, Guid.GUID iid, Pointer activation,
                                        Pointer handler, PointerByReference operation);
    }

    public interface Query extends StdCallLibrary.StdCallCallback {
        int invoke(Pointer self, Pointer iid, PointerByReference result);
    }
    public interface Ref extends StdCallLibrary.StdCallCallback {
        int invoke(Pointer self);
    }
    public interface Complete extends StdCallLibrary.StdCallCallback {
        int invoke(Pointer self, Pointer operation);
    }
}