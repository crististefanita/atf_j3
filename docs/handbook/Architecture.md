# Architecture and lifecycle

J3 has separate paths for finite media and live PCM. Both yield English text. Input integrity, stream completion and acoustic accuracy are evaluated at different boundaries.

<a id="ownership"></a>

## Ownership and dependency direction

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Client["CLI and clients"] -->|call| Speech["atf-speech"]
    Speech -->|owns| Adapters["Audio and ASR adapters"]
    Acceptance["atf-test-speech"] -.->|composes| Speech
    Acceptance -->|projects| Reporting["J0 Reporting"]
    Governance["atf-tests"] -.->|checks| Acceptance
```

<details>
<summary><strong>Legend — ownership and verification</strong></summary>

- Solid arrows show calls or production ownership. Dashed arrows show acceptance composition and governance checks.
- The optional operational report crosses a port in Speech and is implemented by the acceptance module.
- J0 owns the Reporting renderer and its generic regressions. J3 owns the Speech observations and acceptance scenario.

</details>

<details>
<summary><strong>References — implementation and contracts</strong></summary>

- [Reactor](../../pom.xml)
- [Neutral report port](../../atf-speech/src/main/java/atf/speech/operation/SpeechReportPublisher.java)
- [Extent report adapter](../../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/operation/ExtentSpeechReportPublisher.java)
- [Consumer architecture](../architecture/ATF_Speech_Architecture.md)

</details>

| Owner | Contract | Boundary |
| --- | --- | --- |
| `atf-validation` | Shared validation shipped as source. | Part of the Maven reactor. |
| `atf-speech` | PCM preparation, inference, adapters, transcripts and pure quality evaluation. | The operational report port is renderer-neutral. |
| `atf-test-speech` | Main contains report composition. Tests contain JUnit, fixtures and reference oracles. | The JUnit comparison owns the acceptance verdict. |
| `atf-tests` | Workspace rules, binary identity, fixtures and documentation checks. | Structural checks establish conformance to workspace rules. |
| J0 | Core, Reporting, Console, Mock and Test Kit. | Five binary pairs pinned in the consumer POM and provenance. |

<a id="file-contract"></a>

<a id="finite-media-contract"></a>
## Finished media contract

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    File["WAV / MP3 / MP4"] -->|prepares| Pcm["PCM"]
    Pcm -->|feeds| Native["whisper.cpp + VAD"]
    Profile["Pinned profile"] -->|checks| Native
    Native -->|verified JSON| Output["TXT / JSON / Extent"]
```

<details>
<summary><strong>Legend — file preparation and publication</strong></summary>

- The bounded input snapshot and canonical PCM carry preparation evidence. FFmpeg is used on the media conversion route.
- The native runtime, model and applicable profile artifacts are checked before inference. Native output is validated before publication.
- TXT is the normal deliverable. JSON and Extent are optional outputs with different readers and purposes.

</details>

<details>
<summary><strong>References — implementation and contracts</strong></summary>

- [Media preparation](../../atf-speech/src/main/java/atf/speech/media/LocalMediaPreparation.java)
- [Whisper adapter](../../atf-speech/src/main/java/atf/speech/whisper/WhisperCppTranscriber.java)
- [Operational output plan](../../atf-speech/src/main/java/atf/speech/operation/SpeechOutputPlan.java)

</details>

- Audio duration comes from the PCM frame count. Time spent preparing media, starting the engine and decoding measures different work.
- Each Whisper call starts a process in an external working directory. Process time and JSON size are bounded by the adapter contract.
- The operational command and Java HTTP file route share local media preparation and inference.

<a id="stream-contract"></a>

## Streaming session contract

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Source["PCM source"] -->|feeds| Session["Persistent session"]
    Session -->|emits revisions| Partial["PARTIAL"]
    Session -->|verified stop or EOF| Final["FINAL"]
    Session -.->|failure or cancellation| Abort["Abort and cleanup"]
```

<details>
<summary><strong>Legend — session states and terminal ownership</strong></summary>

- PARTIAL can revise the uncommitted tail. FINAL is emitted after the applicable input and engine completion checks.
- The Windows prototype admits STOP only after the capture boundary supplies its required completion evidence.
- A capture failure or cancellation takes the cleanup route. The Windows path does not finalize a prefix as a successful capture.

</details>

<details>
<summary><strong>References — implementation and contracts</strong></summary>

- [Session interface](../../atf-speech/src/main/java/atf/speech/streaming/SpeechStreamSession.java)
- [Native Sherpa session](../../atf-speech/src/main/java/atf/speech/sherpa/SherpaStreamSession.java)
- [Windows capture atlas](../audio/ATF_Speech_Device_Capture.md)
- [Streaming profile decision](../assessment/ATF_Speech_Streaming_Decision.md)

</details>

The browser runs the EN model in a WASM worker. Java HTTP streams PCM into native Sherpa. The Windows prototype adds an isolated WASAPI capture worker ahead of the recognizer. [Surface contracts](Operations.md)

<a id="limits"></a>

## Open technical boundaries

| Boundary | Evidence still required |
| --- | --- |
| Long files | Resource-bounded segmentation and evidence for the full input duration. |
| Physical capture | Joint continuity, final transcript quality and latency on an identified device and configuration. |
| Alternative recognizer | A controlled comparison that justifies the deployment cost before introducing a Python worker. |

[Requirements](../architecture/ATF_Speech_Requirements.md) · [Streaming prototype](../assessment/ATF_Speech_Sherpa_Prototype.md) · [Engine decision](../assessment/ATF_Speech_Engine_Decision.md)

[Handbook](../README.md) · [Project overview](../../README.md)
