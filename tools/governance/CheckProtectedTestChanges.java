import atf.governance.changes.TestChangeCli;

/** J3's protected-path register uses the J0 gate and its original receipt format. */
class CheckProtectedTestChanges {
    public static void main(String[] args) {
        if (args.length < 2 || args.length > 3) {
            System.err.println("Usage: CheckProtectedTestChanges.java <checkout> <review-base-sha> [receipt-directory]");
            System.exit(2);
        }
        String archive = args.length == 3 ? args[2] : "-";
        String[] selection = {
            "check", args[0], args[1], "docs/feedback", "docs/governance/ATF_Workspace_Test_Controls.md",
            "config/test-change-paths.txt", archive
        };
        System.exit(TestChangeCli.run(selection, System.out, System.err));
    }
}
