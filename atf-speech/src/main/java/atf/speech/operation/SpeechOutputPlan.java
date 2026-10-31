package atf.speech.operation;

import java.nio.file.*;
import java.io.IOException;
import java.util.*;

/** Preflight never truncates the input or an existing result; each publication uses a fresh target. */
public record SpeechOutputPlan(Path transcript, Optional<Path> metadata, Optional<Path> report) {
    public SpeechOutputPlan {
        transcript=transcript.toAbsolutePath().normalize();
        metadata=metadata.map(path->path.toAbsolutePath().normalize());
        report=report.map(path->path.toAbsolutePath().normalize());
    }
    public static Path defaultTranscript(Path input) {
        Path source=input.toAbsolutePath().normalize();String name=source.getFileName().toString();int dot=name.lastIndexOf('.');
        return source.resolveSibling((dot>0?name.substring(0,dot):name)+".txt");
    }
    public void verify(Path input) throws IOException {
        var paths=new ArrayList<Path>();paths.add(transcript);metadata.ifPresent(paths::add);report.ifPresent(paths::add);
        if(new HashSet<>(paths).size()!=paths.size())throw new IOException("Output paths must be distinct");
        for(Path file:paths) {
            if(file.equals(input.toAbsolutePath().normalize()) || Files.exists(file,LinkOption.NOFOLLOW_LINKS)) throw new IOException("Output already exists or aliases the input: "+file);
            if(!Files.isDirectory(file.getParent()))throw new IOException("Output parent directory must already exist: "+file.getParent());
        }
    }
    static void publish(Path destination,String text) throws IOException {
        Path temporary=Files.createTempFile(destination.getParent(),".atf-speech-",".pending");
        try {Files.writeString(temporary,text);Files.move(temporary,destination);}
        finally {Files.deleteIfExists(temporary);}
    }
}
