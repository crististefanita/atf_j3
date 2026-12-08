# Speech streaming · public contract

This package defines the renderer-neutral incremental API. Adapters supply PCM. Callers own the engine, references and quality acceptance.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Pcm["Contiguous PCM"] -->|accept| Session["Session"]
    Session --> PARTIAL
    Session -->|finish| FINAL
    Session -.->|cancel| Cancelled["Cancelled"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- Each PARTIAL replaces the prior snapshot. Only explicit finish returns a final transcript.
- Closing an unfinished session cancels its prefix. The caller retains the loaded engine.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Session port](SpeechStreamSession.java)
- [Native adapter](../sherpa/README.md)

</details>

| Contract | Meaning |
| --- | --- |
| `SpeechStreamEngine` | Loaded engine with serial independent sessions. |
| `SpeechStreamSession.accept` | Original PCM with exact position and a complete revisable PARTIAL. |
| `SpeechStreamSession.finish` | Explicit EOF and one complete StreamingTranscript. |
| `StreamUpdate` | Session ID, monotonic revision, acknowledged original samples, text and emission offset. |
| `StreamEvidence` | Input, policy and artifact hashes, padding and startup/session/finish/formatting clocks. |
| `StreamingFileTranscriber` | Verified bounded WAV snapshot via the same port. |
| `StreamingReplayResult` | Replay mode, WAV identity, first nonblank partial and final receipt on the post-OPEN clock. |

## Timing and ownership

- Paced replay waits until each frame's last sample is due. It records the frame's media offset and delay. The last short frame remains byte-exact. Native context padding is separate from original samples.
- Accelerated replay measures throughput and continuity. Live due-time and EOF-tail metrics are absent. An empty partial timeline leaves first text absent.
- The post-OPEN clock includes the finish receipt. Session measurements start earlier. Reporting, publication and source close are outside replay.
- StreamEvidence carries the declared model selection and final-text policy, including legacy AUTO or explicitly unspecified constructor values. Acoustic acceptance requires an independent reference.

[Operating profile and limits](../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md)
