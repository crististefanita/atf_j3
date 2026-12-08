# ATF Speech · audio, inference and evaluation

Production Speech implements English audio to English text in Java. The default file command runs whisper.cpp in an external native process. Streaming and Windows capture use explicit adapters.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    File["Local media"] -->|prepares| Pcm["Canonical PCM"]
    Pcm -->|feeds| Engine["Recognizer"]
    Profile["Pinned profile"] -->|checks| Engine
    Engine -->|validates| Transcript["Complete text"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- Preparation and inference measure separate work. Verify tool and model identity before execution.
- A consumer evaluates quality using the complete transcript and an independent reference.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Strict profiles](src/main/java/atf/speech/configuration/StrictProfileReader.java)
- [Media preparation](src/main/java/atf/speech/media/LocalMediaPreparation.java)
- [Word error rate](src/main/java/atf/speech/quality/WordErrorRate.java)

</details>

## File adapter and ownership

| Contract | Behavior |
| --- | --- |
| `SpeechTranscriber` · `Transcript` | Complete text, origin and optional evidence. Fixture construction remains available. |
| `PcmWaveFile` | Checks RIFF, PCM16 mono 16 kHz, byte count, duration, frames and SHA-256. |
| `WhisperSettings` · `RuntimeIntegrity` | Schema 2 with required Silero VAD, absolute paths and transcribe/en. Verify executable, adjacent DLLs and both model types before launch. |
| `NativeProcess` · `WhisperJson` | Shell-free command, bounded concurrent stdout/stderr, deadline and cleanup. Validate language, task, model and segment coordinates. |
| `TranscriptAssessment` | One evaluation of full text against a declared threshold. Consumer publishes the evaluated result. |

<details>
<summary><strong>Example — transcribe canonical WAV</strong></summary>

```java
var settings = WhisperSettings.load(externalConfiguration);
SpeechTranscriber engine = new WhisperCppTranscriber(settings);
Transcript transcript = engine.transcribe(new AudioFile(inputWave));
```

</details>

- StrictProfileReader accepts a single document within 65536 bytes. Duplicate and unknown fields, missing or null required fields and scalar coercion fail before launch with CONFIGURATION.
- LocalMediaPreparation converts noncanonical WAV, MP3 and MP4 with pinned FFmpeg, explicit first track, downmix and resampling. Canonical WAV keeps its identity with conversion time exactly zero.
- conversion.json schema 2 records typed preparation, numeric frames/bytes and process arguments. preparationBeforeReceiptWall includes conversion and excludes receipt writing. Keep input snapshots, raw JSON and logs external.
- Segment validation retains native 10 ms quantization. The maximum endpoint rounds duration up to the next tick. Invalid output retains its cause and artifact location in SpeechFailure.
- Process timing includes cold model load. Reporting and flush have separate clocks. Cleanup budgets up to 2 seconds for process termination and 1 second for drains.

<a id="refuzuri-și-evidence"></a>

<a id="micro-wer-pe-corpus"></a>

## Evaluation and live adapters

- WER V1 preserves punctuation, uses NFC and Locale.ROOT case normalization, splits on ASCII whitespace and prefers diagonal, deletion, then insertion on ties. NBSP is distinct from ASCII space.
- Defaults cap each side at 10000 words and nontrivial alignment at 4000000 cells. Equal or empty sides use exact fast paths first. AlignmentBudget controls resources without clipping or changing the gate.
- CorpusWordErrorRate sums S/D/I and reference words using checked long counters. Empty references have undefined WER and separate silence insertions. Each clip retains its own gate.
- Sherpa owns isolated JNI, persistent sessions and explicit finish. Kroko EN native-text smoke passed its original gate. EdAcc conversational results keep general acceptance open.
- Incremental FFmpeg sends bounded frames before decoder EOF. Windows capture requires source continuity and matching count/hash before finish. Composite FINAL is published after cleanup.

[Streaming API](src/main/java/atf/speech/streaming/README.md) · [Sherpa worker](src/main/java/atf/speech/sherpa/README.md) · [Media pipeline](src/main/java/atf/speech/media/streaming/README.md) · [Windows capture](src/main/java/atf/speech/capture/live/README.md)

[WER oracle](src/test/java/atf/speech/quality/WordErrorRateOracleTest.java) · [Testing](../docs/execution/ATF_Speech_Testing.md) · [Tooling](../tools/speech/README.md)
