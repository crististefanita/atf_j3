<a id="atf-speech--arhitectură-și-ownership"></a>
# ATF Speech — architecture and ownership

<a id="pe-scurt"></a>
## In short

`atf-speech` owns PCM preparation, ASR execution, pure evaluation and adapters.
`atf-test-speech` assembles acceptance in main and keeps JUnit and fixtures in test.

Source modules: 4.

Test Speech Kit scope: `test`.

| Input | Execution | Contract |
|---|---|---|
| File through CLI or HTTP | Java and a local Whisper profile | [Command](../execution/ATF_Speech_Usage.md) |
| Microphone through Java HTTP | Native Sherpa session | [Web and Android](ATF_Speech_Interfaces.md) |
| Microphone through GitHub Pages | AudioWorklet and Sherpa WASM in the browser | [Hosted app](ATF_Speech_Interfaces.md#folosire-web) |
| Explicit live source | PCM adapter and persistent Sherpa session | [Sources and capture](../execution/ATF_Speech_Source_Workflows.md) |

<a id="traseul-contractelor"></a>
## Contract flow

How does a file lead to an auditable verdict?

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    File["English audio file"] -->|normalize| Media["Canonical PCM"]
    Media -->|prepare| Prep["Media evidence"]
    Media -->|pin SHA| Input["Snapshot"]
    Input -->|transcribe| Engine["Whisper + VAD"]
    Engine -->|validate JSON| Text["Transcript"]
    Text -->|compare| WER["Reference + WER"]
    WER -->|publish| Report["Extent / fallback"]
    Prep -->|publish INFO| Report
```

<details>
<summary><strong>Legend — output and verdict</strong></summary>

- PCM preparation produces a receipt independently of inference. The operator keeps the original media.
- Whisper checks the binary and the model, then receives distinct arguments. The parser rejects incomplete or incompatible JSON.
- The evaluator uses the full transcript and the independent reference. Reporting presents the computed result.
- In component and E2E tests, Kit evaluates the comparison in TEST BODY. The INFO observation has a separate contract.

</details>

<details>
<summary><strong>References — contract sources</strong></summary>

- [Whisper transcription](../../atf-speech/src/main/java/atf/speech/whisper/WhisperCppTranscriber.java)
- [Transcript evaluation](../../atf-speech/src/main/java/atf/speech/quality/TranscriptAssessment.java)
- [Reporting adapter](../../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/README.md)

</details>

| Owner | Implemented contract | Remaining limit |
|---|---|---|
| `atf-speech` | PCM, pinned profile, process, JSON, evidence and WER | full streaming quality, endpointing and long files |
| `atf-test-speech/src/main` | composition report, speech notes and optional operational adapter | publication, flushing and concurrent cleanup scenarios |
| `atf-test-speech/src/test` | JUnit, corpus smoke, components, E2E and negative samples | oracle audit, blind V2 and physical acceptance microphone/loopback |
| `atf-test-kit` | classification, assertion audit, scope, timing and notification | neutral primitives only when reuse is demonstrated |
| `atf-tests` | catalog, boundaries, JAR integrity, corpus, AST Markdown and source assertions rules | factual prose, Mermaid, external URLs and renamed models |
| J0 Reporting | renderer and generic regressions | any shared rendering defect |

The YouTube watch URL enters through the pinned extractor and Deno. The
extractor delegates HLS audio to pinned FFmpeg, which emits PCM to the existing
Sherpa session. The receipt separates worker startup, acquisition and first
text, and distinguishes local PCM acknowledgement from upstream continuity.
An unconfirmed end or operator cancellation retains only a partial preview.
The separate device path requires verified capture bytes before ASR finalization.

`StrictProfileReader` holds bounded reading and binding strictly both profiles. `PreparationEvidence` and
`MediaPreparationReceipt` belong to Speech; Reporting projection and observedion persistence belong main
to the consumer. Preparation does not depend on a ASR result.
[Performance](../assessment/ATF_Speech_Performance.md) separates the existing costs from the proposed
adaptive planning.

<a id="lifecycle-și-timp"></a>
## Lifecycle and time

| Phase | What to check in the evidence |
|---|---|
| Input | Frames determine audio duration. The runtime and model are checked before launch. |
| Process | Each call uses an external directory and a fresh process, including model loading. |
| Output | The runner checks the JSON size during polling and after process exit and stream drain. The parser applies its own size limit. |
| Cleanup | Cleanup stops the process and its observed descendants. Quickly detached children remain outside the demonstrated check. |
| Report | The JUnit phase, typed observedion and assertion step have distinct meanings. An accuracy verdict requires a reference. |

Validation, the version probe, process execution and parsing have distinct timings.
`Phase.detail` is internal context. The semantic snapshot preserves field names.
[Costs and measurements](../assessment/ATF_Speech_Performance.md)

<a id="starea-acceptanței"></a>
## Acceptance status

The smoke run uses six files on the pinned CPU profile, including silence and noise. VAD can change
punctuation. JFK has S/D/I 2/0/0, and the original WER thresholds still apply. The parser preserves
input intervals and native 10ms quantization without clamping or regex.

[The requirements](ATF_Speech_Requirements.md) separates operational and acceptance flows.
[Feedback](../feedback/README.md) keeps the representative corpus, containment, long files and physical
capture as open limits.

For real-time demand, [session
map](../assessment/ATF_Speech_Streaming_Decision.md#sesiunea-propusă-și-ownership-ul) separates source
PCM, lifecycle ASR and projection Reporting. The sherpa prototype now delivers isolated incremental
session; the physical capture remains separate and `Transcript` is only the full output. No session state
is added to the renderer.

## Incremental implementation

The [prototype atlas](../assessment/ATF_Speech_Sherpa_Prototype.md) owns the persistent child,
partial/final lifecycle, strict formatter and local media-to-PCM pipe.
FFmpeg decoding and ASR completion have distinct evidence. Renderer/JUnit
remain outside production Speech; see [library provenance](../../library-provenance.json)
for the current Reporting pair. The [YouTube preview](../execution/ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental)
uses the same incremental session through a network-specific PCM source.
Quality adoption, long-stream rotation and real broadcast acceptance remain open.

<a id="politica-finalului-sherpa"></a>
## Sherpa end policy

Speech has `SherpaTextFormatter` and explicit profile capability: native punctuated text or separate model
restoration. `StreamEvidence` and receipt carry the effective mode; main of the consumer projects it in
the report. The renderer uses the reported mode. Scheme 1 profiles and existing builders retain original
restoration; schema 2 requires the exact mode and pins. No hidden recognizer or fixture-dependent lexical rule is
added.

## Device boundary

The [capture atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
adds a source family beside finite media. Worker-internal `CaptureDevice`
separates COM ownership from queue/control/receipt lifecycle; its factory is
not a runtime fake-device selector. Parent and child independently hash/count
delivery, then correlate it with ASR. Rendering projects facts and existing
verdicts only. Native source loss cancels ASR without final or replay.

## Device startup and publication ownership

The [capture atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
separates native STA reads, bounded ingress and the blocking READY/PCM writer.
Successful native Start releases the writer gate; it does not move packet
reads onto the pipe or ASR thread. The isolated child uses a strict JDK-only
wire; parent JSON is an audit projection, never a second completion oracle.
Native failure, blocked publication or a deadline remains terminal without
replay. The requested live target is the current VirtualBox guest; its
continuity and acoustic acceptance require their own evidence.

<a id="coverage-și-oracolele-study"></a>
## Coverage and study oracles

SpeechCorpusCoverage and completeness projection belong to main Test Speech; The J0 renderer remains independent. UNKNOWN preserves the lack of an expected in legacy callers. Comparisons and verdicts remain independent of descriptive observedions.

OriginalReferenceAuthority, PcmPayloadAudit, FrozenStudy and BlindStudyGate are test oracles and fixtures. Preparation and review are not new components Maven or a recognizer. [The Atlas](../assessment/ATF_Speech_Reference_Study.md) separates structural correspondence from semantic sound validation.

## Native model selection and startup diagnostics

The [Sherpa atlas](../../atf-speech/src/main/java/atf/speech/sherpa/README.md) owns
schema-3 explicit model selection, canonical child JSON and all runtime pins.
Schemas 1/2 and old Java constructors retain AUTO; no type is inferred from a
model name. StreamEvidence carries the selected policy to consumer metadata.
WorkerStartupTrace belongs to Speech process support and is shared with the
capture boundary. It observes phases; it never authorizes readiness, replay
or a complete transcript. CLOSE preserves late diagnostic/termination errors.

## Capture packet diagnostic ownership

Speech owns CapturePacketTrace and the worker-internal timing getters on
CaptureDevice. WasapiDevice measures its event wait and optional render-clock
service; a controlled adapter defaults to unknown rather than inheriting
invented native timings. The fixed ring is written only at termination.
The [capture atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md#bounded-packet-timing-diagnostics)
defines row scope and the unchanged completion protocol. Consumer projection
retains bounded complete text and references without adding renderer state.

## Host diagnostic tooling boundary

The [diagnostic bundle](../../tools/speech/diagnostics/README.md) belongs to tools,
beside runtime preparation. It does not enter Speech, Kit, the Reporting JAR
or the Maven module catalog. Host and guest entry points share read-only
snapshot/clock/hash helpers; WPR lifecycle and recovery own their exact trace
instance and controller lease. Test fixtures and process oracles remain in
atf-tests/src/test. Default tests never enable ETW or open audio devices.
