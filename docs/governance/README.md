# Governance and evidence ownership

| Guide | What it explains |
|---|---|
| [Change controls](ATF_Test_Changes_Baseline.md) | Account for protected test changes and their evidence. |
| [J3 workspace governance](../../atf-tests/README.md) | Executable ownership, documentation, corpus and audit rules. |
| [Corpus and fixture governance](../../atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java) | Verify source inventory, pinned bytes and native opt-in. |
| [Documented build facts](../../atf-tests/src/test/java/atf/speech/governance/SpeechBuildFactsTest.java) | Check the module catalog and dependency scope against Maven. |
| [Shared documentation checks](../../atf-tests/src/test/java/atf/speech/governance/ProjectReferenceGovernanceTest.java) | Verify producer references and the test-level matrix using J0's toolkit. |

[Documentation index](../README.md)

## Documentation editions

Use English on `main` and Romanian on `main_RO` for prose, headings, tables, diagram labels and disclosure summaries. Keep the same claims, test selections and references in both editions. Preserve code examples, technical identifiers and published anchors.

Before publishing a documentation change, compare the Markdown inventory and run the [Markdown governance selection](../execution/ATF_Speech_Testing.md#components-and-individual-selections) in each edition. Read the rendered links, diagrams, tables and disclosures in the affected sections.

<a id="shared-documentation-governance"></a>
## Reuse of J0 documentation governance

J0 maintains the editorial rules in `docs/practices/README_Atf_DocumentationBestPractices.md`. Start each guide with its scope, owner and verification route. Use one idea per diagram and put its legend and source links nearby. Keep stable contracts with their owners, dated evidence in the implementation journal and open criteria in active feedback.

J3 uses the [pinned J0 tools distribution](../../config/atf-documentation-tools.json) with its own [Maven witness profile](../../config/atf-native-test-matrix.json). The toolkit checks producer references against local provenance and checks the matrix against Maven and JDK declarations. J3 owns local links, anchors, build facts and the choice of witnesses.

From an isolated checkout with JDK 21 and the Node version required by the descriptor, run:

```powershell
$descriptor = Get-Content -Raw config/atf-documentation-tools.json | ConvertFrom-Json
node $descriptor.loader project-documents . atf_j3 crististefanita
node $descriptor.loader test-matrix .
```

These commands inspect source and documentation. Record runtime acceptance with its own native receipt.
