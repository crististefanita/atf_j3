# Sherpa · persistent native worker

SherpaStreamEngine owns an external JVM with pinned EN recognizer and formatting resources. It keeps models loaded and creates a fresh native stream for each serial session. The native-text profile passed the original smoke gate. Representative holdout remains open.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Open["OPEN"] -->|PCM / revision| Open
    Open -->|validated finish| Final["FINAL"]
    Open -->|cancel or close| Cancel["Cancelled"]
    Open -.->|exchange failure| Failed["Failed"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- Finish validates terminal text and its receipt. Cancellation releases the native stream without publishing a prefix.
- An uncertain exchange invalidates the owner. Cleanup preserves the original failure and bounded diagnostics.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Engine](SherpaStreamEngine.java)
- [Session](SherpaStreamSession.java)
- [Protocol](WorkerProtocol.java)

</details>

| Class | Responsibility |
| --- | --- |
| `SherpaSettings` · `PinnedSpeechFile` | Typed profiles, compatibility, paths, hashes and budgets. |
| `SherpaStreamEngine` · `SherpaStreamSession` | Loaded owner, session exclusion, contiguous PCM, revisions, artifact budget and receipt. |
| `SherpaWorkerConnection` · `WorkerProtocol` | Process, bounded pipes, deadlines and strict UTF-8 JSONL request/reply. |
| `SherpaWorkerMain` | SDK/JNI startup and release of native resources. |
| `SherpaTextFormatter` · `FinalTextIntegrity` | Native/restoration mode and casing/punctuation with word boundaries preserved. |

## Model selection and startup

| Profile | Native selection |
| --- | --- |
| 1 / 2 | Legacy AUTO. Missing modelType migrates to AUTO prior to strict binding. |
| 3 | Exact modelType required. Reject AUTO, null, ordinal numbers, unknown or whitespace-altered names. |

- Kroko declares ZIPFORMER2. Both JVMs verify each pin. Metadata records the declaration. Legacy Java constructors use AUTO or explicitly unspecified evidence.
- The child receives bounded canonical JSON up to 65536 bytes. Duplicate and unknown fields, scalar coercion, missing or null fields, truncation and trailing tokens are refused. YAML migration stays in the parent.
- READY confirms startup under one monotonic budget. Exchanges share one deadline for encoding, pipe write and reply parsing. Dedicated Java 21 platform threads isolate blocking Windows pipes.
- WorkerStartupTrace records bounded phases and worker-relative nanoseconds. A last phase supplies diagnostics. CLOSE retains late overflow or uncertain cleanup.
- Schema 2 uses native text. Schema 1 retains the eight-pin restoration policy. Formatting preserves raw text and word boundaries. Beam search was rejected after insertions in non-speech.

[Session port](../streaming/README.md) · [Profile, tests and guest timing](../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md#guest-startup-investigation)
