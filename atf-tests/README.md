# ATF J3 · workspace governance

The policy validates the four-module catalog, source and binary boundaries, corpus identity, local documentation and audited assertions. Main owns inspectable policy. Test owns JUnit and counterexamples.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Inventory["Relative inventory"] -->|parses| AST["CommonMark + GFM"]
    AST -->|checks| Docs["Links and structure"]
    Test["Component / E2E"] -->|evaluates| Audit["Kit TEST BODY"]
    Audit --> Report["JUnit + Extent"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- Source locations identify malformed Markdown with file and line.
- Source analysis and runtime checks protect separate assertion boundaries. Reporting publishes the already evaluated result.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Inventory](src/main/java/atf/speech/governance/SpeechWorkspaceInventory.java)
- [Markdown inspection](src/main/java/atf/speech/governance/documentation/SpeechMarkdownGovernance.java)

</details>

## Executable contracts

| Owner | Checked scope |
| --- | --- |
| `SpeechWorkspaceGovernanceTest` | Four Maven source modules, dependency boundaries, physical JAR/POM hashes and local Markdown. |
| `SpeechCorpusGovernanceTest` | Pinned WAV provenance, native opt-in and direct assertion rules. |
| `SpeechWorkspaceInventory` | Core AtfFileTree with project-relative selection. Skip declared module/root output, retain nested source target and output-like names. |
| `SpeechMarkdownGovernance` | CommonMark Java 0.29.0, GFM nodes and Jsoup 1.23.2. Exact-case paths, UTF-8 fragments, source cardinality and balanced details/summary. |
| `SpeechAssertionSourceRules` | Direct JUnit import, fully qualified calls, method references and Java assert in selected test lanes. Comments and literals are ignored. |
| `SpeechBuildFactsTest` | Declared Maven catalog and Kit scope versus documented facts. Reject missing, duplicate and wrong statements. |
| `ProjectReferenceGovernanceTest` | Check producer references and the test-level matrix using the pinned J0 toolkit. See [documentation governance](../docs/governance/README.md#shared-documentation-governance) for runtime requirements and commands. |

<a id="ancore-tabele-și-disclosures"></a>

## Reading a failure

- Governed local anchors include ATX/Setext, Unicode, duplicate suffixes and HTML id/name. Check UTF-8, exact case and fragment existence. Local paths must stay inside the workspace.
- Keep table header, separator and rows contiguous with the same cell count. Escape literal pipes. Keep a direct visible summary in balanced details and close all fences.
- Code examples and comments are opaque. The parser reads strict UTF-8 up to 1 MiB per document. External URL availability and Mermaid rendering require separate checks.
- At runtime, a passing component or E2E invocation needs a comparison in TEST BODY. This checks minimum audit presence. Evaluate business coverage against the selected contract.

## Diagnostic scripts

SpeechDiagnosticScriptsTest checks the syntax of four scripts in Windows PowerShell 5.1. Functional checks need a permitted executable supplied with `-Datf.speech.diagnostics.powershell=<absolute executable path>`. Without it, the functional invocation records SKIP.

The controlled runner mocks the private host boundary and exercises files, leases, receipts and bounded helper processes. ETW, physical devices and host VM logs have separate acceptance. [Tool atlas](../tools/speech/diagnostics/README.md) · [Review baseline](../docs/governance/ATF_Test_Changes_Baseline.md)
