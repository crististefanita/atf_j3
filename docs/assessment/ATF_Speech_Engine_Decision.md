<a id="speech-to-text--decizia-java-și-java--python"></a>
# Speech-to-text — Java and Java + Python decision

<a id="pe-scurt"></a>
## In short

**Initial choice: ATF Java 21 + whisper.cpp, native, no Python at runtime.** It is an integration and
distribution recommendation for EN, not a certification of best accuracy. whisper.cpp adapter now plays
real files; profile smoke base.en + Silero VAD passes six files, including silence/noise and two
derivatives.

- First candidate: `small.en` on CPU; `base.en` is the alternative if latency is too high.
- Quality/comparison model: `distil-large-v3`, after measuring RAM and latency.
- Python comes in only if the measured advantage of faster-whisper justifies the extra runtime.

This is the initial choice **on files**. For new real-time text request, [streaming
decision](ATF_Speech_Streaming_Decision.md) evaluates Nemotron/NeMo-Speech.cpp, sherpa-onnx and
alternatives separately. The model loaded per call is not a continuous session, and public benchmarks are
not J3 SLAs.

<a id="ce-înseamnă-java"></a>
## What does "Java" mean?

| Variant | Effective runtime | Evaluation |
|---|---|---|
| JVM only, no native | algorithm and models executed entirely in the JVM | we have not identified a justified modern candidate as the primary choice |
| Java + whisper.cpp | JVM + C/C++ executable/library | recommended as a first non-Python increment |
| Java + sherpa-onnx | JVM + JNI/ONNX Runtime + compatible model | relevant competitor, especially for a future streaming profile |
| Java + Python | JVM + Python worker + CTranslate2 for faster-whisper | alternative controlled for throughput or demonstrated requirements |

Java bindings do not mean pure Java inference. Model, engine, quantization, runtime and adapter are
separate decisions; changing the host language does not improve WER by itself.

<a id="motoare-și-surse-primare"></a>
## Engines and primary sources

### whisper.cpp

The project provides C/C++ inference on CPU and Java bindings; license is MIT. One can first integrate
through the process, then evaluate JNA/JNI if a measured benefit justifies the risk of ABI and native
crash propagation in the JVM. [The source](https://github.com/ggml-org/whisper.cpp) and [bindings
Java](https://github.com/ggml-org/whisper.cpp/blob/master/bindings/java/README.md).

The observed upstream candidate is [v1.9.5](https://github.com/ggml-org/whisper.cpp/releases/tag/v1.9.5).
J3 now checks the Windows x64 CPU b5454 package, version 1.9.5, with hashes for executable, DLLs and
model. [Explicit preparation](../../tools/speech/README.md) does not certify all cases of ASR; [the
journal](../execution/ATF_Speech_Implementation_Journal.md) retains the smoke limit and remaining VAD
robustness tests.

### faster-whisper

The Python library uses CTranslate2, supports int8 CPUs and GPUs, and PyAV includes the FFmpeg components
needed for decoding. Benchmark published are model, hardware, beam and batch dependent; does not transfer
as SLA in J3. [README and methodology](https://github.com/SYSTRAN/faster-whisper).

Actual execution begins when the segment generator is consumed. A benchmark that only times the generator
callback is invalid. The candidate version is
[1.2.1](https://github.com/SYSTRAN/faster-whisper/releases/tag/v1.2.1); CTranslate2, PyAV and any CUDA
libraries must be fixed separately.

<a id="distil-whisper-pentru-engleză"></a>
### Distil-Whisper for English

`distil-large-v3` is an English model, not a Python runtime. The authors document integration with both
whisper.cpp and faster-whisper; its choice does not impose Python. [Card template and
integrations](https://huggingface.co/distil-whisper/distil-large-v3).

<a id="sherpa-onnx-și-parakeet"></a>
### sherpa-onnx and Parakeet

API Java non-Android has documented support for Windows x64/arm64, with distinct JVM and native packages.
The example dependencies are distributed via JitPack; pinning and availability for offline build should be
evaluated. [API and distribution](https://k2-fsa.github.io/sherpa/onnx/java-api/non-android-java.html).

Catalog includes Parakeet models converted to ONNX. The `parakeet-unified-en-0.6b-int8-non-streaming`
export only supports the non-streaming module; native streaming is not inferred from the model name or
dintr-un demo. [Owner's
catalog](https://k2-fsa.github.io/sherpa/onnx/pretrained_models/offline-transducer/nemo-transducer-models.html).

Parakeet TDT v2 is another EN candidate with punctuation and timestamps. Throughput results from the model
card use specific batch conditions and do not determine the latency of a microphone session on the CPU.
[NVIDIA card model](https://huggingface.co/nvidia/parakeet-tdt-0.6b-v2).

### Vosk

Vosk provides offline API and Java bindings, with small and large EN models. It is a candidate for limited
resources and streaming; accuracy on our vocabulary should be measured, not assumed from size.
[API](https://github.com/alphacep/vosk-api) and [model/license
catalog](https://alphacephei.com/vosk/models).

<a id="cum-decidem-corect"></a>
## How do we decide correctly?

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Corpus["Pinned EN corpus"] -->|runs comparably| Candidate["Candidates"]
    Candidate -->|measure| Gate["Quality + resources"]
    Gate -->|select| Choice["Engine and model"]
    Choice -->|fix| Delivery["Versions and hashes"]
```

<details>
<summary><strong>Caption—choice conditional on evidence</strong></summary>

- The same corpus, the same references and the same normalization precede the comparison.
- WER, errors in numbers and names and hallucinations take precedence over a speed average.
- Engine comparison uses the same checkpoint; model comparison is reported separately.
- Pinning includes quantized variants and conversion provenance, not just trade name.

</details>

| Axis | Proof required |
|---|---|
| accuracy | micro-WER, S/D/I, critical cases, distribution on zgomot/accent/lungime |
| latency | cold-start separate from warm, full time to last segment |
| RTF | processing time / audio duration; the reverse convention RTFx is distinctly labeled |
| resources | peak RSS of the entire process tree, CPU threads, native memory and VRAM if any |
| stabilitate | repetitions, timeout, cancellation, bounded parallelism, release of resources |
| Operations | offline after prefetch, hashes, distribution Windows, code, model and data licenses |

For speed, the same number of threads and comparable decoding policies are used. CLI loading the model at
each process does not directly compare to an already warmed-up Python worker without cost bounding.

<a id="când-acceptăm-python"></a>
## When we support Python

- The advantage appears repeatedly on the fixed EN corpus, with the same supported accuracy and respected RAM limits.
- The protocol and lifecycle worker have crash, timeout, truncated output, missing model and cancel samples.
- JVM maintains scenarios, evaluation, auditing and reporting; the worker only does the inference.
- The Python environment is isolated and locked on versions and hashes; default tests remain without download or network.

Document [of testing](../execution/ATF_Speech_Testing.md) defines oracle and the limits of evidence.
[Feedback engine](../feedback/ATF_Speech_Engine_Feedback.md) holds the remaining implementation and
review condition of this decision.

## Implemented Sherpa support

[The persistent prototype](ATF_Speech_Sherpa_Prototype.md) uses the JVM typed API and an isolated child
JNI without Python. partial/final port and EN formatter are supplied; the file base remains Whisper. The
Kroko EN profile with native text passes the original gate, without lexical interventions or relaxed
thresholds. The measured speed does not change default and does not close the comparison on the holdout.
