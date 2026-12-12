package atf.speech.governance.layout;

import atf.governance.packages.PackageCohesionRules;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class WorkspaceDirectoryBudget {
    private WorkspaceDirectoryBudget() { }

    public static List<PackageCohesionRules.Finding> check(Path workspace) throws IOException {
        var groups = new TreeMap<String, Set<String>>();
        collect(workspace, workspace.resolve("docs"), ".md", groups);
        for (String module : List.of("atf-validation", "atf-speech", "atf-test-speech", "atf-tests")) {
            for (String sourceSet : List.of("main", "test")) {
                collect(workspace, workspace.resolve(module).resolve("src/" + sourceSet + "/java"), ".java", groups);
            }
        }
        return PackageCohesionRules.check(groups, 8, Map.of());
    }

    private static void collect(Path workspace, Path root, String extension, Map<String, Set<String>> groups)
            throws IOException {
        if (!Files.isDirectory(root)) return;
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(extension)).toList()) {
                Path relative = root.relativize(file);
                if (ignored(relative)) continue;
                Path directory = file.getParent();
                add(workspace, groups, directory, file.getFileName().toString());
                if (extension.equals(".md")) {
                    for (Path child = directory; !child.equals(root); child = child.getParent()) {
                        add(workspace, groups, child.getParent(), child.getFileName() + "/");
                    }
                }
            }
        }
    }

    private static boolean ignored(Path relative) {
        for (Path segment : relative) {
            if (Set.of("target", "artifacts", "node_modules").contains(segment.toString())) return true;
        }
        return false;
    }

    private static void add(Path workspace, Map<String, Set<String>> groups, Path directory, String member) {
        String key = workspace.relativize(directory).toString().replace(java.io.File.separatorChar, '/');
        groups.computeIfAbsent(key, ignored -> new TreeSet<>()).add(member);
    }
}
