package atf.speech.sherpa;

import atf.speech.audio.PcmWaveFile;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.*;
import java.util.*;

public final class SherpaTestProfiles {
    public static SherpaSettings settings(Path root) throws Exception {
        Path runtime = Files.createDirectories(root.resolve("pinned"));
        var files = new EnumMap<SherpaSettings.Artifact, PinnedSpeechFile>(SherpaSettings.Artifact.class);
        for (var role : SherpaSettings.Artifact.values()) {
            Path file = runtime.resolve(role.name() + ".fixture"); Files.writeString(file, role.name());
            files.put(role, new PinnedSpeechFile(file.toAbsolutePath(), PcmWaveFile.sha256(file)));
        }
        return new SherpaSettings(1, "1.13.5", "unit-fixture", files, root.resolve("work").toAbsolutePath(), 2, "greedy_search", 1,
                8000, 12800, 2560, 160000, 1000, 8_000_000, 65536, 131072, 4096, 10000, 2000);
    }
    static SherpaSettings change(SherpaSettings source, String name, long value) throws Exception {
        var mapper = new ObjectMapper(); var document = mapper.valueToTree(source);
        ((com.fasterxml.jackson.databind.node.ObjectNode)document).put(name, value); return mapper.treeToValue(document, SherpaSettings.class);
    }
}
