<a id="atf-speech--alegerea-transcrierii-în-timp-real"></a>
# ATF Speech — choosing real-time transcription

<a id="pe-scurt"></a>
## In short

Requested target is **audio EN → text EN incremental, local**, on Windows. The flow on files remains the
verified basis. There is replay PCM and buffer bounded; [prototipul
sherpa](ATF_Speech_Sherpa_Prototype.md) now has persistent session, partial/final, EOF/cancel and EN
formatting. Physical capture remains open. This document preserves the original comparison and reusable
protocol; the supplied adapter contract is in the prototype atlas.

**Deployed CPU prototype: sherpa-onnx/Zipformer EN, via session port and separate JVM worker.**
Nemotron/NeMo-Speech.cpp had fewer lexical errors but higher local latency. Moonshine Streaming EN remains
unmeasured alternative. No candidate is yet an accepted replacement for profile on files: formatting smoke
contracts do not pass fully. [Decision on files](ATF_Speech_Engine_Decision.md) remains separate.

<a id="boundary-uri-și-adaptorul-incremental"></a>
## Boundaries and the incremental adapter

| Boundary live | Proof implemented | Distance to streaming |
|---|---|---|
| `SpeechTranscriber` | blocking call on `AudioFile`, a full `Transcript` | has no session, support of frames, partial/final or flush |
| `WhisperCppTranscriber` | hash, snapshot, version probe, fresh process and loaded model per call | repeating it per window repeats I/O/load and does not automatically wrap the texts |
| `PcmFrame` / `ReplayPcmSource` | immutability, sample index, last fragment kept | replay in memory is not capture or paced replay in wall-clock |
| `BoundedPcmBuffer` | non-blocking offer, explicitly refuse gap/duplicate/overflow | a terminal session and the relationship between EOF, empty buffer and final result are missing |
| `TranscriptionEvidence` | audio, pattern, VAD, segments and times per file | it does not measure the time of text emission or backlog continuous audio |
| `SpeechStreamEngine` / sherpa | persistent worker, serial sessions, revisions, finish/cancel and formatting | full quality, endpointing and physical capture remain open |
| acceptance / J7 | assertions and observations typed in Extent/fallback, native sherpa samples | a lifecycle PASS does not close the quality thresholds |

These are healthy contracts for their scope. `Transcript`, defined as full result, should not be expanded
to publish a prefix as final result. The session port can be separated, with adapter to full result only
after successful completion.

<a id="candidații-verificați-în-surse-primare"></a>
## Candidates verified in primary sources

Sources consulted on **2026-10-31**. Versions and hash are fixed before any run; `main`, `latest` and the
trade name are not runtime profiles.

| Candidat | Fit for J3 | The choice condition |
|---|---|---|
| [Nemotron EN](https://huggingface.co/nvidia/nemotron-speech-streaming-en-0.6b) + [NeMo-Speech.cpp v0.2.0](https://github.com/NVIDIA/NeMo-Speech.cpp/releases/tag/v0.2.0) | model cache-aware, native C++, distribution Windows, documented incremental protocol; no Python required | WER, non-speech, context retention, latency and resources measured on the target host; API is still early days |
| [sherpa-onnx Java](https://k2-fsa.github.io/sherpa/onnx/java-api/non-android-java.html) + [Zipformer EN online](https://k2-fsa.github.io/sherpa/onnx/pretrained_models/online-transducer/zipformer-transducer-models.html) | Java/Windows integration and explicit online models | JVM/JNI/ONNX/model pinning, accuracy and endpointing; supporting an offline model does not make it streaming |
| [Moonshine Streaming EN](https://moonshine-voice.readthedocs.io/en/latest/models/available-models/) | streaming models with distinct sizes; [exemplu Windows](https://moonshine-voice.readthedocs.io/en/latest/quickstart/) | runtime/model and artifact license; API Java Android does not certify JVM Windows; comparator if the first candidate exceeds the budget |
| whisper.cpp existing + windows | reuses the J3 base and can produce a buffered comparator | persistent session, reconciliation and flush demonstrated; the upstream example `whisper-stream` is not a ready-to-use J3 protocol |
| [faster-whisper](https://github.com/SYSTRAN/faster-whisper) / [SimulStreaming](https://github.com/ufal/SimulStreaming) | throughput options / streaming policy Whisper | demonstrated local advantage justifying Python; SimulStreaming recommends GPU for its powerful profile |
| [Qwen3-ASR](https://huggingface.co/Qwen/Qwen3-ASR-0.6B) | later candidate for multilingual scope or different hardware | runtime/deployment and new requirements demonstrated; we are not now introducing a second platform just for a public score |

The options catalog is not a fully executed competition. Parakeet TDT offline, Parakeet Realtime EOU and
Nemotoron are different models. We do not transfer support or score between them and do not change scope
EN simply by having a multilingual model.

NVIDIA publishes a [benchmark
separat](https://github.com/NVIDIA/NeMo-Speech.cpp/blob/v0.2.0/BENCHMARK.md): i7-11700K CPU, eight threads
and subset of 100 statements; per chunk calculation and throughput does not represent latency to stable
text on this Windows. Their normalization is different from the conservative J3 policy. Values ​​do not
become SLA to the project.

[Exemplul whisper-stream](https://github.com/ggml-org/whisper.cpp/blob/v1.9.5/examples/stream/README.md)
uses SDL2, windows and a mode-dependent output; the rolling output with ANSI is not strictly JSON of the
current adapter. Silero in the profile file is not automatically the detector used by that example. We
don't parse the console as a stable protocol, and we don't send the microphone in default tests.

<a id="sesiunea-propusă-și-ownership-ul"></a>
## Proposed session and ownership

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Source["Replay or explicitly selected device"] -->|indexed PCM| Buffer["Bounded buffer"]
    Buffer -->|ordered frames| Session["Local ASR session"]
    Session -->|revisions| Partial["Partial text"]
    Session -->|final and audio coordinates| Final["Full transcript"]
    Session -->|events + times| Receipt["External receipt"]
    Final -->|independent reference| Oracle["Single evaluation"]
    Receipt -->|projection| Report["Extent / fallback"]
    Oracle -->|assertions| Report
```

<details>
<summary><strong>Caption—Protocols and Completion</strong></summary>

- Speech owns capture, session, process, temporal mapping, and evaluation; main consumer projects the
  results in J7. JUnit and corpus remain in test.
- Session has identity, sequence/revision, sample index and unique terminal. Audio missing, foreign or old
  response does not become contrived continuity.
- `finish` completes residual audio; `cancel`, overflow and crash keep explicit incomplete result. The
  confirmed prefix does not certify the rest of the catch.
- Capture does not wait for inference. Empty buffer, EOF, and cancellation must be distinguished;
  `Optional.empty()` without a lifecycle contract is not enough for the device.
- VAD/endpointing are versioned policies. Uninterrupted speech also has bounded limits; no endless pause
  is expected and no words are deleted.
- Reporting does not receive every frame as a node. Receipt integrally preserves events; the report shows
  the policy, summary, denials and collapsible assertions.

</details>

Experiments used WebSocket for NeMo and Java/JNI API for sherpa, in external processes owned by the
harness. The delivered adapter now chooses a persistent child JVM with protocol, readiness, deadline, and
shutdown checked. The JNI benefit from the experiment does not automatically certify worker latency;
native prototype samples measure this pathway separately. No new module or ATF decoder is created.

The [NeMo v0.2.0](https://github.com/NVIDIA/NeMo-Speech.cpp/blob/v0.2.0/docs/api.md) protocol has a
dedicated transcript endpoint, audio preconfiguration, PCM fragments, and a commit event. It is not API
OpenAI Realtime. The J3 adapter must validate the actual events, including errors, end missing, duplicate,
cancel, and reset; similarity of names does not replace a tested contract.

<a id="comparația-externă-inițială-și-condiția-de-adoptare"></a>
## Initial external comparison and adoption condition

12 LibriSpeech clips, four speakers, 85.125 s and 210 reference words were measured, plus the existing six
fixtures. Observed host: Windows/VirtualBox, four visible logical processors and about 8 GiB RAM; both
candidates used CPU/patru threads. It's a small development kit, not a generalization holdout,
significance test, or isolated performance host.

| Configuration | Lexical errors / 210 | Micro-WER lexical | Proof of time |
|---|---:|---:|---|
| J3 whisper.cpp 1.9.5 / base.en + VAD | 13 | 6,19% | full file, new process per call; no incremental emission |
| NeMo-Speech.cpp 0.2.0 / Nemotron EN Q8_0 | 8 | 3,81% | stable text in three accelerated repetitions; tail at EOS of 1.12–6.50 s in seven paced replays |
| sherpa-onnx 1.13.5 / Zipformer EN 2023-06-26 INT8, left-64 | 10 | 4,76% | three serial repetitions through Java/JNI; Aggregate RTF 0.102–0.118; tail at EOS 0.082–0.150 s in seven paced replays |

The diagnostic lexical score removes punctuation, preserves the ASCII apostrophe, and does not rewrite
numbers. Under the unmodified J3 policy, the baseline has 38/210 errors (18.10%); the difference from
13/210 is mainly punctuation. We have not replaced the policy in the product with this normalization.
JiWER confirmed the integral distance of the 12 J3 results.

The queue at EOS is `emitere finală − momentul disponibilității ultimului sample`, not just the time after
the commit call: a stuck `send` can already delay ingress. On NeMo, the queue after commit was 0.719–4.578
s; these values ​​should not be confused with the total delay to the audio. The first partial includes the
eventual silence from the beginning; there is no lexical latency to a validated onset.

The sherpa model explicitly received 0.5 s zero context at start and 0.8 s padding at flush, separate from
the original samples. There is no product time mapping yet for this profile. Running CLI multi-file
decodes in batch; its times per file overlap and are not benchmark of a single session. Latency comparison
uses only harness serial Java/JNI.

**Historical result of initial comparison:** under the original politica/thresholds, the Nemotron profile
with disabled scoring has WER 0.20 on the three synthetic variants (maximum 0.15). sherpa has 0.30 on
these and 0.227 on JFK (max 0.20) including `today → to day`. A better lexical score on LibriSpeech does
not close these failures. Any final punctuation/capitalization must be an explicit stage, fixed and
evaluated, with raw preserved and without correcting lexical errors by expected. We don't automatically
add a second recognizer to hide them.

NeMo control with batching disabled did not issue final and ended with keepalive timeout. It is a refusal
of that experimental setup; the exact cause in runtime/protocol is not isolated. We do not declare J3
defective and remove timeout to achieve success.
[Jurnalul](../execution/ATF_Speech_Implementation_Journal.md) preserves pinned profiles, samples and
external artifacts.

<a id="protocol-de-comparație-reutilizabil"></a>
## Reusable comparison protocol

1. Fix manifest, references, hash, cohorts, punctuation, number rules and critical fields before ASR.
   Separate development from holdout; a public dataset may be present in model training.
2. Compare the quality on the same audio. Change of model, quantization, VAD and engine is declared
   separately; it is not an isolated runtime comparison when checkpoint are different.
3. Measure integritatea/download/build separately from startup, readiness, processing and publishing. New
   trial and heated session are distinct categories.
4. The accelerated Replay measures throughput and continuity. The paced Replay sends a chunk only when its
   last sample would have become available; time continues during inference. Without this rule, live
   latency is false.
5. Log first partial non-empty, each revision, end after EOF, queue after last sample, maximum backlog,
   overflow/drop, undos and RSS for the entire tree. Recognized Timestamp of a word is neither time of
   emission nor independent reference for lexical latency.
6. Repeat sessions and modele/hosturi separately. Report all results, number of clipuri/voci and
   repetitions; repetitions of the same voice do not expand diversity. With few cases, keep valori/range,
   no representative p95.
7. A winner must jointly satisfy the quality, critical words, non-speech, continuity, resource, and
   latency budgets configured by the operator. An RTF below 1 with a drop or a wrong ending does not pass
   acceptance.

For J3, S/D/I fully under `EN_CASE_WHITESPACE_NFC_V1` remains the audit channel. A benchmark lexical score
can be published **separately**, with fixed policy and both assessment times; does not change expected,
smoke thresholds or raw text. [JiWER](https://jitsi.github.io/jiwer/) provides an independent oracle; for
empty-reference we compare the inserts, we do not force its numerical convention over the J3 absent rate.
Ties can have different S/D/I alignments at the same distance.

<a id="corpus-public-și-youtube"></a>
## Public corpus and YouTube

[LibriSpeech](https://www.openslr.org/12/) provides EN audio and aligned references, with CC BY 4.0;
clean/other are useful for a first comparison. For diversity, the [FLEURS
en_us](https://huggingface.co/datasets/google/fleurs) has distinct normalized and raw references. None
replaces our actual vocabulary and conditions or a separate tuning holdout.

A YouTube link is a selection source, not expected checked. For an approved clip: set video ID, owner,
usage rights, bytes/hash, exact range, track and revised reference before ASR. Automatic subtitling of the
same recognizer is not oracle independent. The mutable network/link does not enter the default test;
operational clips remain external. We prefer the owner's archive when it provides verifiable audio and
transcript.

<a id="livrare-în-ordine"></a>
## Delivery in order

First reproduce the external comparison and agree on the session and replay protocol, then implement the persistent adapter with
lifecycle negatives, then explicit device. The same replay samples both engines and the last bit before
the mic. A real smoke on the device only shuts down capture integration, not overall accuracy or latency
on other computers.

[Backlog streaming](../feedback/ATF_Speech_Live_Audio_Feedback.md) ·
[calitate](../feedback/ATF_Speech_Quality_Feedback.md) · [performance](ATF_Speech_Performance.md) ·
[evidence log](../execution/ATF_Speech_Implementation_Journal.md).

<a id="profilul-sherpa-remediat-ulterior"></a>
## Sherpa profile fixed later

The Kroko EN profile and `RECOGNIZER_NATIVE` policy now pass the original eight quality cases, including
the previous five failures. The above comparison remains related to its models/configurations without
rewriting the values. [The current atlas](ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy)
retains the model, separate license, strict migration and limitations of smoke.
