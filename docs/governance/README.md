# Governance and evidence ownership

| Guide | What it explains |
|---|---|
| [Change controls](ATF_Test_Changes_Baseline.md) | Account for protected test changes and their evidence. |
| [J3 workspace governance](../../atf-tests/README.md) | Executable ownership, documentation, corpus and audit rules. |
| [Corpus and fixture governance](../../atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java) | Verify source inventory, pinned bytes and native opt-in. |
| [Documented build facts](../../atf-tests/src/test/java/atf/speech/governance/SpeechBuildFactsTest.java) | Check the module catalog and dependency scope against Maven. |
| [Shared documentation checks](../../atf-tests/src/test/java/atf/speech/governance/ProjectReferenceGovernanceTest.java) | Verify producer references and the test-level matrix using J0's toolkit. |
| [Peer comparison](ATF_J3_Peer_Review.md) | Scores, findings, and closure criteria from J1, J8, J4 and ATF AI. |

[Documentation index](../README.md)

## Documentation editions

Use English on `main` and Romanian on `main_RO` for prose, headings, tables, diagram labels and disclosure summaries. Keep the same claims, test selections and references in both editions. Preserve code examples, technical identifiers and published anchors.

Before publishing a documentation change, compare the Markdown inventory and run the [Markdown governance selection](../execution/ATF_Speech_Testing.md#components-and-individual-selections) in each edition. Read the rendered links, diagrams, tables and disclosures in the affected sections.

### Automatic language and link checks

The [documentation workflow](../../.github/workflows/documentation.yml) checks Markdown tracked by Git on pushes and pull requests. The target branch selects English on `main` or Romanian on `main_RO`. It reports the file and line for findings in prose, headings, link labels, tables, disclosure summaries and supported Mermaid labels. It checks checkout-relative paths and fragments, including reference links and images. External URLs are treated as references without fetching them. Language detection flags likely regressions and complements editorial review.

Executable examples remain literal. In the [RAG guide](../assessment/ATF_Speech_Rag_Review.md), the pinned `--query` inputs `microfon browser captură PCM` and `neutrino astrophysics quasar` may appear in either edition. The surrounding prose and links are checked normally.

The gate uses the [J0 Governance Kit g19 artifact](../../config/atf-governance-tools/atf-governance-kit-1.0.0-g19.jar) from `atf_j0` commit `98b18ad0baa03785e233be0db5d03f09b71d9ddd` with its [pinned SHA-256](../../config/atf-governance-tools/atf-governance-kit-1.0.0-g19.jar.sha256). For an offline run with Java 21, pass the target branch as the final argument.

<details>
<summary><strong>Verify documentation language and links</strong></summary>

```powershell
java '-Dfile.encoding=UTF-8' -cp config/atf-governance-tools/atf-governance-kit-1.0.0-g19.jar tools/governance/CheckDocumentationEdition.java . main
```

</details>

The Actions run records the checked commit and retains the JUnit Surefire reports, the Node TAP report, the RAG impact citations in JSON and their SHA-256 checksums. On publication, it records both branch commits and compares their tracked Markdown paths and executable test witnesses. J0 checks the native suite, verdict and source commit in each Surefire report. These reports support documentation and route verification. Acoustic evidence has its own receipts.

<a id="shared-documentation-governance"></a>
## Reuse of J0 documentation governance

J0 maintains the editorial rules in `docs/practices/README_Atf_DocumentationBestPractices.md`. Start each guide with its scope, owner and verification route. Use one idea per diagram and put its legend and source links nearby. Keep stable contracts with their owners, dated evidence in the implementation journal and open criteria in active feedback.

J3 uses the [pinned J0 tools distribution](../../config/atf-documentation-tools.json) with its own [Maven witness profile](../../config/atf-native-test-matrix.json). The toolkit checks producer references against local provenance and checks the matrix against Maven and JDK declarations. J3 owns the edition policy, build facts and choice of witnesses.

From an isolated checkout with JDK 21 and the Node version required by the descriptor, run:

<details>
<summary><strong>Run the documentation and test-matrix checks</strong></summary>

```powershell
$descriptor = Get-Content -Raw config/atf-documentation-tools.json | ConvertFrom-Json
node $descriptor.loader project-documents . atf_j3 crististefanita
node $descriptor.loader test-matrix .
```

</details>

These commands inspect source and documentation. Record runtime acceptance with its own native receipt.

The existing Maven workspace-governance selection checks the eight-entry documentation budget and Java packages under `src/main/java` and `src/test/java` in the four Maven modules.

[Executable test-change controls](ATF_Workspace_Test_Controls.md) govern exact paths against the reviewed Git base.
