# Speech tools · prepare and operate

Scripts prepare external dependencies only when invoked. The finite-file command uses an isolated build and writes TXT beside the input with optional JSON and Extent. Windows x64 CPU is the documented native profile.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Script["Explicit script"] -->|pins| Runtime["External runtime"]
    Runtime -->|selects| Command["Speech command"]
    Command -->|writes| Result["TXT / receipts"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- Runtime preparation verifies identity. Native execution and acoustic acceptance have separate evidence.
- Use a fresh external directory. Maven and default tests do not prepare models.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Production command](Transcribe-Speech.ps1)
- [Usage and outputs](../../docs/execution/ATF_Speech_Usage.md)

</details>

## Native profile preparation

<details>
<summary><strong>Commands — Whisper or Sherpa</strong></summary>

```powershell
./tools/speech/Prepare-SpeechRuntime.ps1 -Destination "$env:TEMP/atf-speech-runtime-nou"
```

```powershell
./tools/speech/Prepare-SherpaRuntime.ps1 -Destination "$env:TEMP/atf-sherpa-new"
```

</details>

| Preparation | Pinned contract |
| --- | --- |
| `Prepare-SpeechRuntime.ps1` | Whisper.cpp 1.9.5 / b5454, base.en and Silero VAD 6.2.0. runtime.yaml uses schema 2 with required VAD and strict field/duplicate checks. |
| `-WithMedia` | Separate FFmpeg 8.1.2 and media.yaml profile. |
| `Prepare-SherpaRuntime.ps1` | Sherpa SDK/JNI 1.13.5, Kroko EN 2025-08-06, schema 3 ZIPFORMER2 and RECOGNIZER_NATIVE. Six pins, separate model-license provenance and no extra punctuation model or tar in this branch. |

A supplied cache is read-only. Missing or invalid pins fail without network fallback. Legacy schemas 1/2 retain AUTO. Kroko passed its smoke while EdAcc remains below the unchanged gate.

`-WhisperVersion 1.8.6` selects the optional Windows x64 compatibility archive. The executable and all adjacent native DLL hashes identify this release. The launcher checks its CLI help for the required VAD and JSON options. [Compatibility archive release](https://github.com/ggml-org/whisper.cpp/releases/tag/v1.8.6)

[Whisper release](https://github.com/ggml-org/whisper.cpp/releases/tag/b5454) · [Pinned model](https://huggingface.co/ggerganov/whisper.cpp/tree/5359861c739e955e79d9a303bcbc70fb988958b1) · [Sherpa runtime manifest](sherpa-runtime-manifest.json)

## Select a route

| Route | Behavior and evidence |
| --- | --- |
| `New-SyntheticTestAudio.ps1` | Windows PowerShell 5.1 and an installed local en-US voice. Deterministic prompt precedes inference. OS/voice changes can change WAV bytes, so review hashes before replacing a pinned fixture. |
| `Build-SpeechBrowser.mjs` | Checks the pinned archive and prepares a fresh external static bundle with local Sherpa WASM. The dedicated workflow publishes Pages. |
| `Invoke-SpeechHoldout.ps1` | Opt-in EdAcc with an isolated TMP reactor and Maven cache. Original WAV cache is read-only. Keep declared references and thresholds. |
| `Prepare-SpeechStudy.ps1` | Prepares 84 fixed variants with pinned FFmpeg and immutable source cache. The review bundle contains full sources and original authority bytes. ASR, capture and reference approval have separate owners. |
| `LiveSpeechCommand` | Explicit microphone or render profile with a prepared Sherpa model. Capture keeps existing volume and privacy settings. The packaged launcher remains UX-02. |

[Hosted Web app](https://crististefanita.github.io/atf_j3/) · [YouTube and device routes](../../docs/execution/ATF_Speech_Source_Workflows.md) · [Holdout](../../docs/audio/ATF_Speech_Holdout.md) · [Reference study](../../docs/assessment/ATF_Speech_Reference_Study.md) · [Host/guest diagnostics](diagnostics/README.md)
