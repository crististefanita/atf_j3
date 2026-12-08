# ATF Speech · audited acceptance

Main composes Reporting, typed observations and the optional operational adapter. Test owns JUnit, fixtures and independent references. Production transcription and TXT/JSON publication belong to atf-speech. Native inference and device activation are explicit.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Input["Audio + reference"] --> Test["JUnit invocation"]
    Test -->|compares| Body["Kit TEST BODY"]
    Test -->|records| Facts["External receipt"]
    Body --> Report["Extent / fallback"]
    Facts --> Report
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- Test owns expectations. Main projects each invocation's observations and evaluated comparisons.
- The preview is limited to 240 characters. Evaluation and evidence use the complete transcript.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Reporting composition](src/main/java/atf/speech/acceptance/reporting/README.md)
- [Run owner](src/main/java/atf/speech/acceptance/reporting/SpeechReportRun.java)

</details>

## Select the evidence boundary

| Selection | Evidence and scope |
| --- | --- |
| `SpeechBootstrapComponentTest` · `PcmFileComponentTest` | Independent text and WAV fixture contracts, including mismatches after the preview and missing/corrupt PCM. |
| `CaptionReferenceComponentTest` · `CaptionInferenceEvidenceComponentTest` | Verify Sintel cue selection and pinned manifest. The optional WASM receipt supplies the full hypothesis for the fixed independent WER gate. |
| `SpeechWebComponentTest` · `browser-session.test.mjs` | UI/HTTP, cumulative sessions, permission, Pause, Resume, STOP, TXT and Clear text with controlled inputs. |
| `SpeechFileE2eSuite` · `SpeechSilenceGuardComponentTest` | Real Whisper on 6 inputs covering speech, silence, noise, quiet and pauses. The silence control requires no invented text. |
| `SherpaSessionComponentTest` · `SherpaFileE2eSuite` | Paced native lifecycle, reset and terminal evidence. File E2E uses the original references and gates. |
| `StreamingMediaComponentTest` · `StreamingMediaE2eTest` | 8 formats, paced output before decoder exit and invalid/no-audio cases. MP3/MP4 quality compares original synthetic reference at WER 0.15. |
| `SpeechWrongReferenceProbe` · `SpeechAbortProbe` · `SpeechMissingAssertionProbe` | Preserve native FAIL, SKIP with reason and structural FAIL for a missing TEST BODY comparison. |
| `DeviceCaptureComponentTest` · `LiveCaptureE2eTest` · `LoopbackSpeechE2eTest` | Physical delivery, source-to-ASR composition and explicit playback/reference gate. A typed fixture proves projection only. |

[Test selection and Maven/IntelliJ](../docs/execution/ATF_Speech_Testing.md) · [Audio fixtures](src/test/resources/audio/README.md) · [Caption references](src/test/resources/captions/README.md)

<a id="contractul-raportului"></a>

## Extent and receipt contract

- Component and E2E require an evaluated Kit comparison in TEST BODY. Setup and observations supply context. A missing comparison on an otherwise passing body becomes structural FAIL. Original failures and SKIP retain priority.
- SpeechReportRun publishes one scenario per invocation. SpeechObservation separates reference, transcript and timing from assertions. ATF_REPORT_PATH= appears after successful close.
- acceptance-observation.json schema 3 retains typed preparation, numeric durations and SHA/URI links. Preparation-only is explicit. Secondary persistence failure preserves the primary cause.
- Raw transcript, segments and packet trace remain external. Keep durable artifact links outside deleted test folders. J0 owns generic renderer regressions.

<a id="holdout-en-explicit"></a>

## Holdout and explicit device verification

SpeechHoldoutSuite combines 3 corpus components, 2 pacing checks, 96 Sherpa evaluations and a derived summary, for 102 scenarios. The first run recorded 94/96 clip failures. Summary groups ALL, CLEAN, SNR20 and SNR10 retain 55 groups under the 12000 character body display limit with full JSON linked by SHA.

Keep atf.speech.holdout, atf.speech.sherpa and their configured directories explicit. Capture projection retains source, endpoint, format, budgets, clocks and rejected continuity. Guest timing and physical acceptance remain separate from fixture projection. [Holdout design](../docs/audio/ATF_Speech_Holdout.md) · [Capture acceptance](../docs/audio/ATF_Speech_Device_Capture.md)
