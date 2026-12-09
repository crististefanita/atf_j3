<a id="atf-speech--arhitectură-și-ownership"></a>
# ATF Speech — architecture and ownership

<a id="pe-scurt"></a>
## In short

`atf-speech` holds PCM, media conversion, bounded process, VAD/whisper.cpp, pure valuation and capture
contracts. `atf-test-speech` composes the product with Kit and JAR Reporting. JUnit and fixture remain in
test source-set. Common libraries are described in [lib](../../lib/README.md).

Source modules: 4.

Test Speech Kit scope: `test`.

Speech Lab provides a [web interface and an HTTP adapter](ATF_Speech_Interfaces.md). HTTP and CLI use the
common use case from atf-speech. The HTTP contract can also be used by a future Android client.

The hosted variant reuses the screen and AudioWorklet from `atf-speech`, with an adapter to the official
Sherpa WebAssembly decoder in a worker. This flow does not require a JVM or server on the VM. Java HTTP remains the adapter for native profiles and files. Browser checks and receipt audits remain in
`atf-test-speech/src/test`; the four modules do not change.

<a id="traseul-contractelor"></a>
## Contract flow

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Report["Reporting JAR"]
    File["WAV / MP3 / MP4"] -->|explicitly normalizes| Media["Canonical PCM"]
    Media -->|audits without ASR| Preparation["Typed preparation"]
    Preparation -->|publishes the observation| Report
    Media -->|capture| Snapshot["Input + SHA"]
    Pin["Runtime + model"] -->|verify the hash| Engine["Local process"]
    Snapshot -->|separate arguments| Engine
    Engine -->|validate JSON| Result["Transcript and evidence"]
    Result -->|evaluate| Oracle["Reference + WER"]
    Oracle -->|publish verdict| Report
```

<details>
<summary><strong>Legend — responsibilities and rejection paths</strong></summary>

- The original file remains intact. The bounded snapshot prevents accidental input changes between validation and processing.
- The process receives separate arguments without a shell. Stdout, stderr and JSON have explicit budgets.
- The parser rejects incomplete output, foreign language/task/model, and impossible ranges.
- The reference is independent of the recognizer. The renderer receives evaluated verdicts.
- `TranscriptAssessment` calculates WER and acceptance once; JUnit and assertion-step reuse the result.
- Test Kit owns the renderer-neutral `TEST_BODY`; the JUnit Speech adapter activates it per component/E2E invocation. Observation does not replace comparison.
- Fixture provenance and local inference remain distinct.
- The independent training branch publishes INFO and receipt; component assertions remain separate comparisons.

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
`MediaPreparationReceipt` belong to Speech; Reporting projection and observation persistence belong main
to the consumer. Preparation does not depend on a ASR result.
[Performance](../assessment/ATF_Speech_Performance.md) separates the existing costs from the proposed
adaptive planning.

<a id="lifecycle-și-timp"></a>
## Lifecycle and time

Each Whisper call has an external directory and a fresh process. Runtime and model are checked before
release; operating system libraries remain platform dependencies, with hashes supplied by the platform.

Cleanup terminates the process and observed descendants. The tests test a real child, timeout and
interrupt; does not demonstrate containment Windows Job Object for very fast detached children. JSON
budget is checked periodically and before parsing; it is not a disk quota imposed by the operating system.

The process includes cold charging. Audio duration comes from frames, and validation, version probe,
process and parsing have separate sources. JUnit phase is not confidence or pure inference time.

Reporting preserves the separation of assertion-step from the typed neutral observation: fields, bodies,
and external references, visible in Extent/fallback. `Phase.detail` remains internal context. Snapshot
semantically keeps the name, without copying values or bodies. The operational command publishes INFO
and does not claim WER without reference.

<a id="starea-acceptanței"></a>
## Acceptance status

Six smoke files run on the pin-uit CPU profile, including silence/noise. VAD may change punctuation; JFK
are S/D/I 2/0/0, nu WER zero. Pragurile originale nu au fost relaxate. The parser keeps the intervals in
timeline inputs and the native quantization of 10ms, without clamp or regex.

[The requirements](ATF_Speech_Requirements.md) separates operational and acceptance flows.
[Feedback-ul](../feedback/README.md) keeps the representative corpus, containment, long files and physical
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

SpeechCorpusCoverage and completeness projection belong to main Test Speech; The J0 renderer remains independent. UNKNOWN preserves the lack of an expected in legacy callers. Comparisons and verdicts remain independent of descriptive observations.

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
