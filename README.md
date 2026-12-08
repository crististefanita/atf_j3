# ATF J3 · English speech transcription

ATF J3 turns **English audio → English text** locally. The command transcribes files. Speech Lab shows text as you speak and lets you save it as TXT.

[Open Speech Lab Web](https://crististefanita.github.io/atf_j3/) · [Speech Lab 0.1.0 APK](https://github.com/crististefanita/atf_j3/releases/download/android-v0.1.0/SpeechLab-0.1.0.apk) · [Handbook](docs/README.md)

[English edition](https://github.com/crististefanita/atf_j3/tree/main) · [Romanian edition](https://github.com/crististefanita/atf_j3/tree/main_RO)

## Choose a route by audio source

| Need | Route | Result |
|---|---|---|
| Transcribe a WAV, MP3 or MP4 | [PowerShell command](docs/handbook/Operations.md#file) | TXT beside the input. Optional JSON and Extent report. |
| Dictate from a microphone | [Speech Lab Web](docs/handbook/Operations.md#browser) | Revisable session text and TXT export after stopping. |
| Use the Android app | [Android client](docs/handbook/Operations.md#android) | Preview APK and platform verification route. |
| Windows system audio or a live source | [Explicit capture](docs/handbook/Operations.md#live) | Prototypes with a stop contract and their own acceptance criteria. |

## Transcription flow

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    File["EN file"] --> Batch["Whisper + VAD"]
    Mic["Web mic"] --> Web["Sherpa WASM"]
    Batch -->|final| Text["EN text"]
    Web -->|revises| Text
    Text -->|saves| Txt["TXT"]
```

<details>
<summary><strong>Legend — transcription routes</strong></summary>

- The file route prepares PCM and verifies engine identity before inference.
- The browser runs Sherpa WebAssembly in a worker and updates text throughout the session.
- Accuracy evaluation requires the complete transcript and an independent reference.

</details>

<details>
<summary><strong>References — entry points and contracts</strong></summary>

- [PowerShell launcher](tools/speech/Transcribe-Speech.ps1)
- [Sherpa browser build](tools/speech/Build-SpeechBrowser.mjs)
- [Architecture and ownership](docs/handbook/Architecture.md)

</details>

## Ownership

| Owner | Responsibility |
|---|---|
| [atf-validation](atf-validation/README.md) | Shared validation shipped as source. |
| [atf-speech](atf-speech/README.md) | Audio, inference, evaluation and adapters. |
| [atf-test-speech](atf-test-speech/README.md) | Speech acceptance, reporting and test corpus. |
| [atf-tests](atf-tests/README.md) | J3 governance. |
| [J0 / lib](lib/README.md) | Core, Reporting, Console, Mock and Test Kit, delivered as JAR/POM pairs. |

The Maven reactor declares four source modules. Provenance records the identity of the five binary libraries. [POM](pom.xml) · [Provenance](library-provenance.json)

## Verification and maintenance

- Choose among component checks, real inference and physical capture. [Testing and reporting](docs/handbook/Testing.md)
- Trace WER, reference sources and open acceptance criteria. [Transcript quality](docs/handbook/Quality.md)
- Trace cited retrieval and test selection in the LangGraph workflow. [RAG review](docs/handbook/Review.md)
- Verify provenance and promote a change from an isolated staging directory. [Maintenance](docs/handbook/Maintenance.md)
