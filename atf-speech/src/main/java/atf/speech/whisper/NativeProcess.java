package atf.speech.whisper;

import atf.speech.process.BoundedProcess;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/** Engine-local facade; bounded process ownership is shared with media conversion. */
final class NativeProcess {
    private final BoundedProcess delegate = new BoundedProcess(name -> name.startsWith("WHISPER_ARG_"));
    record Result(int exit, String stdout, String stderr, Duration elapsed) { }
    Result run(List<String> command, Path directory, Duration timeout, int limit) throws IOException {
        return run(command,directory,timeout,limit,null);
    }
    Result run(List<String> command, Path directory, Duration timeout, int limit, Path output) throws IOException {
        var value=delegate.run(command,directory,timeout,limit,output);
        return new Result(value.exit(),value.stdout(),value.stderr(),value.elapsed());
    }
}
