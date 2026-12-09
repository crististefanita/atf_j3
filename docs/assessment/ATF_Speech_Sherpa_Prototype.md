# ATF Speech — persistent sherpa-onnx prototype

## At a glance

The opt-in Windows x64 CPU prototype accepts local EN PCM and exposes
replaceable partial snapshots plus one explicitly finished transcript.
One owned child JVM keeps the recognizer and any required formatter loaded across
serial independent sessions. The default file command still uses whisper.cpp.

The current prepared profile is **Kroko EN 2025-08-06**, using native casing
and punctuation. The original six WAV and two codec quality cases pass under
the unchanged references, WER policy and thresholds. The previous five failures
remain reproducible with the legacy profile; their proof is historical.
This is smoke acceptance, not representative acoustic certification or a change
to the default Whisper file command.

## Contract atlas

| Responsibility | Entry point | Authority / boundary |
|---|---|---|
| PCM and public lifecycle | [streaming package](../../atf-speech/src/main/java/atf/speech/streaming/README.md) | sample coordinates, revisions, explicit finish/cancel |
| Persistent worker and final-text policy | [sherpa package](../../atf-speech/src/main/java/atf/speech/sherpa/README.md) | pinned SDK/JNI/models; native text or a separate punctuation model; no reference |
| Strict profile | `StrictProfileReader` / `SherpaSettings` | one bounded typed document; every runtime/model file pinned |
| File replay | `StreamingFileTranscriber` | verified bounded snapshot, exact final fragment; accelerated or paced |
| Complete-text assessment | `TranscriptAssessment` | existing WER policy and independent corpus thresholds |
| Audit composition | [consumer reporting package](../../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/README.md) | observations and existing verdicts projected through J10 |
| Native tests | `SherpaSessionComponentTest`, `SherpaFileE2eSuite` | lifecycle/latency and acoustic quality are separate claims |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
    PCM["Owned PCM snapshot"] -->|ordered frames| Session["Speech session"]
    Session -->|bounded JSONL| Worker["Persistent child JVM"]
    Worker -->|revisions| Partial["Raw partial snapshot"]
    Worker -->|explicitly EOF| Mode["Declared final-text policy"]
    Mode -->|native casing / punctuation| Format["Preserve native text"]
    Mode -->|unpunctuated ASR| Restore["Pinned punctuation model"]
    Restore -->|word integrity| Final["Complete transcript"]
    Format -->|word integrity| Final["Complete transcript"]
    Final -->|unchanged oracle| Quality["Quality verdict"]
    Session -->|PCM + events| Receipt["Terminal receipt"]
    Receipt --> Audit["Extent / fallback"]
    Quality --> Audit
```

<details>
<summary><strong>Legend — lifecycle and evidence</strong></summary>

- Partial text replaces the previous snapshot; concatenation duplicates words.
- `finish` flushes once; close/cancel never promotes a prefix to a transcript.
- Startup, per-request exchange, text, diagnostics, PCM/event bytes, frames
  and total input samples have explicit independent budgets.
- A stale, malformed, missing, over-budget or interrupted reply invalidates
  the entire owner. Recovery requires an explicit new owner; no audio replay.
- Native code loads only inside the child. Java pipe I/O uses dedicated
  daemon platform threads because blocking pipes can pin Java 21 carriers.
- `stream-receipt.json` is terminal authority. An observed FINAL event is
  not a returned result or a quality verdict if later persistence fails.

</details>

## Prepare explicitly

From an owned TMP source stage with JDK 21, Maven and Windows `tar`:

```powershell
./tools/speech/Prepare-SherpaRuntime.ps1 -Destination C:/ATF-runtime/sherpa-new
```

The destination must be new and external. The script verifies the pinned
manifest and writes `sherpa.yaml` plus `preparation.json`. `-ArtifactCache`
can reuse a read-only directory containing the six direct runtime/model files;
every copy is checked against the same digest. Native-text preparation needs
no punctuation archive or tar executable.
An invalid cache entry fails without a network fallback or overwrite.

The profile pins sherpa-onnx 1.13.5 and
[Kroko EN 2025-08-06](https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-en-kroko-2025-08-06/tree/572aaf4e2e0c603c3fc2a574d096e755a178faa1).
Encoder, decoder, joiner and vocabulary use immutable revision URLs and SHA-256.
The [model owner](https://huggingface.co/Banafo/Kroko-ASR) declares community
weights CC-BY-SA, separately from the Apache-2.0 runtime. Attribution/license
provenance remains in the preparation manifest; no model bytes enter source.
This profile does not download/load the older punctuation model.

The pure JVM SDK is a versioned compile dependency from JitPack; its bytes
were compared with the official release. JNI and model files are never
downloaded or executed by the default Maven lifecycle. Preparation is not
quality certification, and the model identity is not an independent oracle.

## Run quality and latency separately

From the stage root; use an owned private Maven cache as required by the build
process. The paths below are examples, not machine-specific defaults.

```powershell
mvn -B "-Dtest=SherpaFileE2eSuite,SherpaSessionComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.sherpa=true" "-Datf.speech.sherpa.config=C:/ATF-runtime/sherpa-new/sherpa.yaml" "-Datf.speech.report.directory=C:/TEMP/sherpa-extent" test
```

Add `-Datf.speech.report.renderer=FALLBACK` for the second renderer. In IntelliJ,
select the same class, suite or individual method, use JDK 21 and the imported
Maven classpath, and set the same VM properties and module working directory.
`ATF_REPORT_PATH=` appears after report close. Without the opt-in property,
native tests are SKIP and provide no acoustic evidence.

`SherpaSessionComponentTest` has four native cases: three paced replays and
cancel followed by two independent sessions on the same loaded owner.
The default measured EOF-tail budget is **1000 ms**, configured before the run
by `atf.speech.sherpa.final.max.ms`; this is a smoke budget, not a production
SLA. The native quality gate always uses the existing six fixture thresholds.

Paced frames are offered only after their final sample becomes available.
The measured tail is replay wall time minus original audio duration. This
clock starts after OPEN and ends after finish returns, including ingress
backlog, EOF decode, formatting and the terminal receipt write. Engine/session
timing remains a separate diagnostic interval and is not used as the replay
tail. Startup/readiness is outside paced audio timing. First non-empty partial
includes initial silence and is not a word-level latency measurement.

## Formatting and refusal policy

The raw recognizer text is retained in `transcript.raw.txt`.
`SherpaTextFormatter` selects one explicit capability policy:

| Profiles / fashions | Finalization and required artifacts |
|---|---|
| schema 2 or 3 / RECOGNIZER_NATIVE | preserve native casing and punctuation; add a terminal mark only if absent; exactly six runtime/acoustic pins |
| schema 2 or 3 / RESTORE_PUNCTUATION | use a separate pinned EN model; exactly eight pins including punctuation/vocabulary |
| legacy schema 1 | preserve its original restoration policy and eight pins; missing mode migrates explicitly before strict binding |

Schemas 2/3 require the exact final-text enum name. Schema 3 additionally
requires an explicit native model family; schemas 1/2 keep AUTO compatibility. Null, ordinal numbers, whitespace-altered
values, unknown properties and mixed/missing artifact sets are rejected before
starting a worker. Root null/array/scalar cannot become an absent profile.
Existing Java constructors and schema-1 profiles remain compatible.

Applying a punctuation model to the Kroko text produced `folder..` and
`today,.` in the diagnostic probe. Native mode prevents that second pass;
it does not strip punctuation, rewrite words, merge `to day` or consult an oracle.
`FinalTextIntegrity` still rejects lexical/boundary/quantity changes.
Silence remains empty and does not call a formatting model.

The old 2023 profile still reports WER 0.30 on the five correlated variants.
The new profile reports WER **0.00** on those same cases; JFK is **1/22**
(0.04545) and silence/noise remain empty. Thresholds stay 0.15 / 0.20 / 0.00.
The earlier native-text checkpoint passes 23 component/E2E cases per renderer, including
the original codec tolerance and paced/cancel controls. No tuning of the WER
policy or expected-dependent rewriting was introduced.

## Evidence and limits

Each engine owns profile/command/diagnostic files. Each session retains
original PCM, revisions, raw/formatted text and schema-1 terminal receipt.
Receipts and Extent/fallback expose the actual final-text mode and declared
native model selection, without inferring a family for legacy AUTO evidence.
Original sample counts exclude the explicit 8000-sample prefix and
12800-sample EOF padding in the prepared profile. PCM, profile and artifact
hashes identify actual inputs and policy. Cancellation/failure receipts
retain offered versus acknowledged samples and never return `Transcript`.

The caller owns the engine and serializes session use. One active session is
allowed; concurrent audio callers, multiplexing, VAD endpointing, word-time
alignment and bounded long-running rotation remain outside the ASR prototype. The separate [device adapter](../audio/ATF_Speech_Device_Capture.md) owns explicit microphone/loopback acquisition and backpressure, with its own acceptance. The file adapter's immutable
snapshot is external; it does not modify or delete the input.

Full transcripts/events stay external. Report bodies have their existing
display budget, assertions keep the effective 240-character default, and WER
uses complete text before projection. The renderer never runs ASR or changes
a verdict. The fallback contrast issue remains owned by J0.

[Testing](../execution/ATF_Speech_Testing.md) · [streaming decision](ATF_Speech_Streaming_Decision.md) ·
[remaining criteria](../feedback/ATF_Speech_Live_Audio_Feedback.md) ·
[implementation journal](../execution/ATF_Speech_Implementation_Journal.md).

## Incremental conversion of local media

The [media decoder atlas](../../atf-speech/src/main/java/atf/speech/media/streaming/README.md)
documents `StreamingMediaTranscriber`: WAV, MP3, MP4, M4A, FLAC, OGG, AAC and
WebM to canonical PCM through a pipe, with partial callbacks before completion.
The source snapshot is bounded/verified; no full canonical WAV is generated.
Decoder failure cancels ASR without finalizing or replaying the prefix.

Prepare an explicit pinned `FfmpegSettings` profile using the existing media
preparation workflow. The current prototype Java API is in the atlas; it does
not add a second operational CLI or alter `Transcribe-Speech.ps1`.

For codec tests, generate the external fixtures from the pinned synthetic WAV,
record source/tool/output hashes and commands in `streaming-manifest.json`,
and set `atf.speech.media.inputs` to that directory. Tests verify the manifest
against the original independent corpus. Generated names are `synthetic` with
extensions mp3/mp4/flac/ogg/m4a/aac/webm, `stereo.wav`, `silent-video.mp4` and
`corrupt.mp4`. Codecs are not independent voices or a representative holdout.

```powershell
mvn -B "-Dtest=StreamingMediaSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.sherpa=true" "-Datf.speech.media.streaming=true" "-Datf.speech.sherpa.config=C:/ATF-runtime/sherpa-new/sherpa.yaml" "-Datf.speech.media.config=C:/ATF-runtime/media.yaml" "-Datf.speech.media.inputs=C:/TEMP/stream-media-fixtures" "-Datf.speech.report.directory=C:/TEMP/stream-media-extent" test
```

Use the same VM options with individual classes/methods in IntelliJ; add the
fallback property for the other renderer. Media EOF-to-final is measured from
verified decoder EOF and cannot be substituted for the paced WAV adapter's
original-sample-availability tail. Startup, source hashing and original-media
PTS/live-edge delay remain separate concerns.

## Network live sources and YouTube

The confirmed first source is local files. HTTPS/HLS acquisition and YouTube
Live are not implemented or certified by these codec tests. A watch page needs
a source resolver; it is not a demuxer input. The current
[yt-dlp EJS documentation](https://github.com/yt-dlp/yt-dlp/wiki/EJS) also requires
a supported external JavaScript runtime for YouTube extraction. That deployment
cost belongs to a separate pinned acquisition adapter, not the ASR worker.

A later authorized live-source increment must establish URL expiry/reconnect,
segment identity, discontinuities, partial cancellation, bounded backlog and
source-to-caption timing. It must not replay uncertain media after reconnect
or call a controlled HLS fixture YouTube Live acceptance.
The [FFmpeg protocol contract](https://ffmpeg.org/ffmpeg-protocols.html) and
[format contract](https://ffmpeg.org/ffmpeg-formats.html) describe the decoder
capabilities; they do not certify source acquisition or ASR quality.

## Guest startup investigation

The requested target is the current VirtualBox Windows guest. The preparation
manifest now emits schema 3 with modelType ZIPFORMER2 and the already exercised
two-thread guest policy. This aligns the generated profile with the effective
two-thread verification profile; it is not a measured claim that two threads
outperform every other setting. All six artifact pins, references, decoding,
prefix/flush, frame/resource limits, startup/request deadlines and the 1000 ms
final-tail smoke gate remain unchanged.

[Sherpa 1.13.5 initialization](https://raw.githubusercontent.com/k2-fsa/sherpa-onnx/v1.13.5/sherpa-onnx/csrc/online-transducer-model.cc)
constructs an extra ONNX session to discover an omitted model family. Its
[Java configuration](https://raw.githubusercontent.com/k2-fsa/sherpa-onnx/v1.13.5/sherpa-onnx/java-api/src/main/java/com/k2fsa/sherpa/onnx/OnlineModelConfig.java)
supports explicit selection. A diagnostic ABBA comparison used the same six
artifacts, CPU threads and 30000 ms deadline: AUTO 13066.6 / 18526.1 ms;
ZIPFORMER2 8629.0 / 7852.2 ms. These four fresh model-construction probes are
not a p95, quality or continuous-capture benchmark. They accept no audio and
cannot replay a prefix.

The first explicit-family matrix still records one real cold startup TIMEOUT:
operator-profile YAML parsing reached about 11 s and native loading another
7 s before recognizer construction. That failure remains recorded. The final
worker consumes parent-written canonical JSON, keeps strict bounded binding,
verifies every pin again and omits YAML dependencies. No validation, model
hash or native construction work is relabeled READY or moved after readiness.
Per-request reader preparation belongs before READY, not first OPEN.

A startup marker records process entry, profile read, each artifact verification,
native load, recognizer/formatter creation and READY publication. The parent
retains the last complete observed marker together with the original typed
failure and external stderr. READY_PUBLISHED alone is not acceptance if parent
observation misses the deadline. Native capture retains its own independent
loss/deadline gates. Current result scopes belong to the implementation journal;
model initialization progress cannot close the guest audio-continuity criterion.
