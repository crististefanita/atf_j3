import atf.governance.changes.TestChangeCli;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Supplies the J3 register and protected-path profile to the shared J0 receipt commands. */
class CheckProtectedTestChanges {
    public static void main(String[] args) {
        if (args.length < 4) {
            System.err.println("Usage: CheckProtectedTestChanges.java <command> <checkout> <review-base-sha> <archive-or-> [receipt arguments]");
            System.exit(2);
        }
        var selection = new ArrayList<>(List.of(
                args[0], args[1], args[2], "docs/feedback", "docs/governance/ATF_Workspace_Test_Controls.md",
                "config/test-change-paths.txt", args[3]));
        selection.addAll(Arrays.asList(args).subList(4, args.length));
        System.exit(TestChangeCli.run(selection.toArray(String[]::new), System.out, System.err));
    }
}