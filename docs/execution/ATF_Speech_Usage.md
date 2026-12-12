<a id="atf-speech--un-fișier-către-text"></a>
# ATF Speech — a file to text

<a id="pe-scurt"></a>
## In short

The PowerShell command receives WAV, MP3 or MP4 and starts the Java application from Speech, without the
JUnit runner. TXT UTF-8 is saved by default near the source; JSON and Extent are optional. Operational
inputs remain outside ATF.

<a id="pregătire-explicită"></a>
## Explicit preparation

Windows x64, PowerShell, JDK 21 and Maven are required. Templates and executables are not installed via
build or default tests.

```powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination "$env:LOCALAPPDATA\ATF\speech" -WithMedia
```

Destination must be new and external checkout. The profile fixes whisper.cpp 1.9.5, `base.en`, Silero VAD
6.2.0 and, with `-WithMedia`, FFmpeg 8.1.2. Archives, executables and models are checked by SHA-256.

## Transcriere

With the default profile, release the command with the file path:

~~~powershell
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\audio\sample.mp4'
~~~

<details>
<summary><strong>External profile, JSON and Extent ratio</strong></summary>

~~~powershell
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\audio\sample.mp4' `
  -Configuration 'C:\ATF-runtime\runtime.yaml' `
  -MediaConfiguration 'C:\ATF-runtime\media.yaml' -Metadata -Report
~~~

</details>

| Alegere | Efect |
|---|---|
| Without `-Output` | `sample.txt` near input |
| `-Output` | A new path with existing parent director |
| `-Metadata` / `-Report` | `sample.speech.json` / `sample.extent.html`, near TXT |
| `ATF_SPEECH_CONFIG` / `ATF_SPEECH_MEDIA_CONFIG` | Select already prepared profiles |
| `-PrepareRuntime -RuntimeDestination <director-nou>` | explicitly prepare profile and media before transcription |

The command checks all required destinations prior to the build and indifference. The first release compiles
the application and solves the Maven dependencies in -un own TMP. The application is JSON UTF-8 versioned, and
Java console emits UTF-8.

<a id="traseu-și-audit"></a>
## Trail and audit

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Source["WAV, MP3 sau MP4"] -->|check| Prepare["Profiles and PCM"]
    Prepare -->|transcribe| Engine["Whisper and VAD"]
    Engine -->|public| Txt["TXT UTF-8"]
    Engine -->|optional| Json["JSON schema 2"]
    Engine -->|optional| Info["Extent INFO"]
```

<details>
<summary><strong>Legend - Operational result</strong></summary>

- Speech holds the preparation, inference and TXT/JSON. For Extent, the command requires the optional
  reporting adapter.
- The original and PCM have distinct hashes. The segments are relative to WAV, with the video coordinates
  treated separately.
- The operational report describes the observedions. The quality verdict belongs to the independent
  acceptance.

</details>

<details>
<summary><strong>Reference - input, port and adapter</strong></summary>

- [Lansator PowerShell](../../tools/speech/Transcribe-Speech.ps1)
- [Operational port](../../atf-speech/src/main/java/atf/speech/operation/SpeechReportPublisher.java)
- [Adaptorul Extent](../../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/operation/ExtentSpeechReportPublisher.java)

</details>

| Proof | What contains |
|---|---|
| Console | `RESULT_TEXT`, `OBSERVED_PROBLEMS`, `UX_TECHNICAL`, `PRIORITY` and absolute results pathways |
| `ATF_REPORT_PATH` | It appears after the report's successful closure. Long rows have scroll and navigation controls. |
| JSON Operational 2 | Original, preparation, conversion, engine, VAD, segments and times |
| `conversion.json` 2 | Numerical frames and bytes, with the time of preparation labelled before receipt |
| Receipt JUnit 3 | Proof of acceptance with separate contract |

The process time includes the loading of the model. The preparation and inference are measured separately from
the publication and flush. TXT/JSON is published per file without overwriting. A subsequent failure of the
report retains the TXT tabs and diagnosis.

<a id="ce-urmează"></a>
## What's next

Profile budgets limit duration and size; long files are not trimmed to produce a seemingly complete
result. The language remains EN. Persistent session Sherpa, partial/final and replay are implemented
separately in [atlas](../assessment/ATF_Speech_Sherpa_Prototype.md). Explicit Windows sources are
implemented separately; their physical acceptance, continuous rotation and network sources remain open.
[Source guide](ATF_Speech_Source_Workflows.md) distinguishes J3 functions from externally available
Teams/Windows subtitles.

[Requirements](../architecture/ATF_Speech_Requirements.md) · [Testing](ATF_Speech_Testing.md) · [feedback
UX](../feedback/ATF_Speech_Usability_Feedback.md) ·
[microfon](../feedback/ATF_Speech_Live_Audio_Feedback.md).

## Explicit live Windows sources

Use `LiveSpeechCommand <capture.yaml> <sherpa.yaml>` with the resolved Java
runtime classpath and external work directories. The [device atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
contains the full profile and controls. Choose `MICROPHONE` to transcribe
directly, then wait for `Capturing` before speaking. Enter requests STOP and
drain. EOF and shutdown cancel. A verified stop prints the local TXT path
and labels the result `ASR_UNVERIFIED`. Loopback uses its own explicit profile.
