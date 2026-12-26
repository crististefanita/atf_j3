# ATF J3 · active Speech feedback

Each entry belongs to a contract owner and names the evidence still required. Priorities order the work and do not replace acceptance thresholds.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Observation["Observed result"] -->|triage| Owner["Contract owner"]
    Owner -->|defines| Check["Closing evidence"]
    Check -->|record| Journal["Journal"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- A reproduction or failure remains attached to the original evidence. Closing a criterion requires the declared check.
- Shared library defects go to J0. Speech-specific integration stays with J3.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Requirements](../architecture/ATF_Speech_Requirements.md)
- [Library owners](../../lib/README.md)
- [Implementation journal](../execution/ATF_Speech_Implementation_Journal.md)

</details>

| Order | Criterion | Priority /100 | Outstanding evidence |
| --- | --- | --- | --- |
| 1 | [YouTube live](ATF_Speech_Live_Audio_Feedback.md#speech-source-live-03--acceptanță-youtube-live) | 99 | Pipe preview exists. Verify a real broadcast, continuity and live-edge behavior. |
| 2 | [Microphone and continuity](ATF_Speech_Live_Audio_Feedback.md#speech-microphone-01--captură-și-transcript-final-fără-pierderi-ascunse) | 98 | PCM is verified before FINAL. Physical acceptance needs continuity, quality and latency together. |
| 3 | [Model benchmark](ATF_Speech_Engine_Feedback.md#speech-engine-choice-02--default-pe-holdout) | 98 | Qualify a candidate on development data and protect blind V2 from tuning. |
| 4 | [Corpus and oracle](ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) | 97 | Structural audit covers 32/96. [Dialogue replay](ATF_Speech_Quality_Feedback.md#whisper-dialogue-review) met the threshold in one of six windows. Semantic review, candidate selection and blind V2 acceptance remain open. |
| 5 | [Long files and resources](ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar) | 95 | Prove adaptive planning and lossless stitching across the complete duration. |
| 6 | [Real-time session](ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil) | 94 | Kroko smoke passed and 5 former failures were repaired. Verify endpointing, holdout and continuous quality/latency. |
| 7 | [Distribution and publication](ATF_Speech_Usability_Feedback.md#speech-ux-02--distribuție-publicare-și-operare-reproductibilă) | 92 | Qualify a packaged launcher, partial failure handling, PTS and retention. |
| 8 | [Speech presence](ATF_Speech_Engine_Feedback.md#speech-silence-02--robustețe-dincolo-de-smoke) | 91 | Test music, noise and false negatives across distinct speakers. |
| 9 | [Repeatable performance](ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile) | 90 | Measure session, worker and process costs with comparable clocks. |
| 10 | [Engine hardening](ATF_Speech_Engine_Feedback.md#speech-engine-01--integrarea-rămasă-după-pcm-canonic) | 88 | Keep startup phase diagnostics, process isolation, containment and concurrency evidence. |
| 11 | [Evidence diagnosis](ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence) | 87 | Failure receipts survive JUnit cleanup. Measure startup under reactor load and verify the installed WPR selector in read-only mode. |
| 12 | [Speaker turns](ATF_Speech_Live_Audio_Feedback.md#speech-speaker-01--schimbarea-vocii-și-segment-nou) | 86 | Qualify a local English detector, an independent multi-speaker reference, thresholds and measured cost. |
| 13 | [Failure and timing audit](ATF_Speech_Reporting_Feedback.md#speech-audit-01--robustețe-și-măsurare-dincolo-de-smoke) | 85 | Exercise publication, flush and simultaneous errors. |
| 14 | [Implementation ownership](ATF_Speech_Engineering_Feedback.md#speech-oop-02--separați-noile-motive-de-schimbare-înainte-de-chunking) | 82 | Make orchestration injectable before chunking. Receipt and projection already have separate owners. |
| 15 | [Governance](ATF_Speech_Engineering_Feedback.md#speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis) | 78 | Validate factual fidelity, ONNX and publication branches. Anchor, table and minimum audit controls exist. |
| 16 | [iOS — deferred](ATF_Speech_Interface_Feedback.md#ios-deferred) | 1 | Review the scope when iOS returns to the active roadmap. |

## Reconciliation and ownership

- [Cumulative Web sessions](ATF_Speech_Interface_Feedback.md#speech-web-01--sesiuni-cumulative-și-controale-explicite) are delivered for the UI lifecycle. Hardware and acoustic acceptance remain open.
- [Terminal output and canonical report checks](../execution/ATF_Speech_Implementation_Journal.md#process-and-report-checks) are delivered with regressions.
- Strict Validation and CONFIG-02, MEDIA-AUDIT-03 and WER-02 have distinct owner contracts and acceptance. SILENCE-01, EVIDENCE-02 and the file command in UX-01 have delivered contracts.
- SPEAKER-01 tracks speaker-change detection. Inspect speaker and punctuation independently and preserve the declared transcript thresholds.
- Consider Python after a controlled comparison demonstrates a deployment advantage. Physical capture needs native continuity, transcript quality and latency together.
- Retain feedback files with open criteria. Use the evaluation for historical scores and the journal for original probe scope, failures and follow-up evidence.

[Validation contract](../../atf-validation/README.md#contract-json-și-subset-de-schemă) · [Interface feedback](ATF_Speech_Interface_Feedback.md) · [Assessment](../assessment/ATF_Speech_Assessment.md) · [Testing](../execution/ATF_Speech_Testing.md)
