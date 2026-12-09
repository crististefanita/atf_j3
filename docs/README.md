# ATF J3 handbook

Choose a chapter by the decision you need to make. Each diagram has its own legend and links to the contracts or implementation behind its relationships.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Question["Reader question"] -->|operate| Run["Architecture and operations"]
    Question -->|verify| Evidence["Quality and testing"]
    Question -->|maintain| Review["Review and promotion"]
```

<details>
<summary><strong>Legend — reading routes</strong></summary>

- Operations starts with the audio source and the expected output.
- Verification starts from the claim the check needs to establish.
- Review ties a change to its contract. Promotion checks the live state separately.

</details>

<details>
<summary><strong>References — project and ownership</strong></summary>

- [Project overview](../README.md)
- [Maven reactor](../pom.xml)
- [J3 governance](../atf-tests/README.md)

</details>

| Question | Chapter | What it explains |
|---|---|---|
| Where does each module's responsibility end? | [Architecture](handbook/Architecture.md) | Modules, formats, process boundaries and terminal states. |
| How do I run it and read the output? | [Operations](handbook/Operations.md) | File, Web microphone, Android, HTTP and explicit live sources. |
| How do I compare a result with its ground truth? | [Quality](handbook/Quality.md) | WER, corpus, negative controls, holdout and performance. |
| Which check should I run for a change? | [Testing](handbook/Testing.md) | Selections, evidence admission, Extent and verdict scope. |
| How do I verify citations and impact? | [RAG review](handbook/Review.md) | The LangGraph workflow, retrieval, verification and terminal responses. |
| How do I keep sources and editions in sync? | [Maintenance](handbook/Maintenance.md) | Provenance, isolated builds, promotion and EN/RO parity. |

Chapters link to reference guides where readers need them. The journal records historical runs, and feedback tracks open criteria. [Journal](execution/ATF_Speech_Implementation_Journal.md) · [Feedback](feedback/README.md)

## README directory

| Scope | Entry points |
|---|---|
| Project | [Project README](../README.md) |
| Module contracts | [Speech production](../atf-speech/README.md) · [Acceptance](../atf-test-speech/README.md) · [Validation](../atf-validation/README.md) · [Governance](../atf-tests/README.md) |
| Audio pipelines | [Windows capture](../atf-speech/src/main/java/atf/speech/capture/live/README.md) · [Media streaming](../atf-speech/src/main/java/atf/speech/media/streaming/README.md) · [Sherpa worker](../atf-speech/src/main/java/atf/speech/sherpa/README.md) · [Session API](../atf-speech/src/main/java/atf/speech/streaming/README.md) |
| Reporting and test resources | [Reporting adapter](../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/README.md) · [Audio fixtures](../atf-test-speech/src/test/resources/audio/README.md) · [Caption references](../atf-test-speech/src/test/resources/captions/README.md) |
| Library consumer guides | [Console](../lib/README.Console.md) · [Core](../lib/README.Core.md) · [Mock](../lib/README.Mock.md) · [Reporting](../lib/README.Reporting.md) · [TestKit](../lib/README.TestKit.md) · [Library index](../lib/README.md) |
| Tooling and feedback | [Active feedback](feedback/README.md) · [Speech tools](../tools/speech/README.md) · [Host and guest diagnostics](../tools/speech/diagnostics/README.md) |

## Reference sections

- [Architecture and interface contracts](architecture/README.md)
- [Recognition and quality assessment](assessment/README.md)
- [Audio, capture and corpora](audio/README.md)
- [Execution and testing](execution/README.md)
- [Governance and evidence ownership](governance/README.md)
- [Shared libraries and binary evidence](governance/libraries/README.md)
