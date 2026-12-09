# Governance and evidence ownership

| Guide | What it explains |
|---|---|
| [Change controls](ATF_Test_Changes_Baseline.md) | Account for protected test changes and their evidence. |
| [J3 workspace governance](../../atf-tests/README.md) | Executable ownership, documentation, corpus and audit rules. |
| [Corpus and fixture governance](../../atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java) | Verify source inventory, pinned bytes and native opt-in. |
| [Documented build facts](../../atf-tests/src/test/java/atf/speech/governance/SpeechBuildFactsTest.java) | Check the module catalog and dependency scope against Maven. |

[Documentation index](../README.md)

## Documentation editions

Use English on `main` and Romanian on `main_RO` for prose, headings, tables, diagram labels and disclosure summaries. Keep the same claims, test selections and references in both editions. Preserve code examples, technical identifiers and published anchors.

Before publishing a documentation change, compare the Markdown inventory and run the [Markdown governance selection](../execution/ATF_Speech_Testing.md#components-and-individual-selections) in each edition. Read the rendered links, diagrams, tables and disclosures in the affected sections.
