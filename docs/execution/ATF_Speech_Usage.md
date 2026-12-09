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

After preparing the default profile, the user instance becomes:

```powershell
.\tools\speech\Transcribe-Speech.ps1 -Input "C:\Users\Cristi\Videos\tes1.mp4" -Output "C:\Users\Cristi\Videos\tes1.txt"
```

This is an example release. Checking this increment uses MP4 generated from the project corpus; it does
not pretend to replay that private file.

For an existing external configuration and all sidecar:

```powershell
.\tools\speech\Transcribe-Speech.ps1 -Input "C:\audio\sample.mp4" -Configuration "C:\ATF-runtime\runtime.yaml" -MediaConfiguration "C:\ATF-runtime\media.yaml" -Metadata -Report
```

- Without `-Output`, the result is `sample.txt`, next to `sample.mp4`.
- `-Metadata` produces `sample.speech.json`; `-Report` produces `sample.extent.html`.
- `ATF_SPEECH_CONFIG` and `ATF_SPEECH_MEDIA_CONFIG` can select existing profiles.
- `-PrepareRuntime -RuntimeDestination <director-nou>` explicitly prepares the profile before transcription.
- An existing result is rejected before build/inference; there is no default overwrite.
- Build and classpath are in a new TMP. The first release downloads the Maven dependencies and compiles the application; it is not a prebuilt launcher yet.
- The launcher application is JSON UTF-8 versioned; stdin/argumentele with code page Windows are not used for path values. The application console issues UTF-8.

<a id="traseu-și-audit"></a>
## Trail and audit

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Source["EN file"] -->|copie + hash| Media["Canonical PCM"]
    Media -->|Silero VAD| Engine["whisper.cpp"]
    Engine -->|full text| Txt["TXT beside source"]
    Engine -->|optional| Audit["JSON + Extent INFO"]
```

<details>
<summary><strong>Caption — operational result and limits</strong></summary>

- Speech owns training, inference and TXT/JSON. The optional port `SpeechReportPublisher` does not depend on Reporting.
- The Extent to main consumer adapter provides the presentation; the absence of a provider when `-Report` is requested produces an explicit refusal.
- The original and normalized WAV have distinct identities. The first audio track is selected, without `-t` or hidden clipping.
- Segments are relative to WAV received by ASR. PTS, edit lists and delay track in video are not mapped back to timeline original video.
- An operational report is INFO: without independent reference there is no quality verdict WER or PASS.
- Tables and bodies have scroll bounded; `End`, `Home`, PageUp/PageDown and arrows allow access to the end. Disclosure remain independent and collapsed by default.

</details>

Console separates `RESULT_TEXT`, `OBSERVED_PROBLEMS`, `UX_TECHNICAL` and `PRIORITY`. `TRANSCRIPT_PATH`,
`METADATA_PATH`, and `ATF_REPORT_PATH` are absolute paths; the latter appears only after the report is
successfully closed.

JSON operational scheme 2 preserves the original, typed preparation, conversion, engine, VAD, segments and
times. `conversion.json` scheme 2 preserves frames and numeric bytes; preparation time is tagged before
receipt. JUnit acceptance has separate receipt scheme 3. ASR process includes cold loading of the model.
Preparation/inference time excludes publication of report TXT/JSON and flush; do not represent
confidences. TXT/JSON are published without replace, per file. A subsequent report failure does not cancel
the already saved TXT; keeping the diagnosis is explicit.

<a id="ce-urmează"></a>
## What's next

Profile budgets limit duration and size; long files are not trimmed to produce a seemingly complete
result. The language remains EN. Persistent session Sherpa, partial/final and replay are implemented
separately in [atlas](../assessment/ATF_Speech_Sherpa_Prototype.md). Explicit Windows sources are
implemented separately; their physical acceptance, continuous rotation and network sources remain open.
[Source guide](ATF_Speech_Source_Workflows.md) distinguishes J3 functions from externally available
Teams/Windows subtitles.

[Requirements](../architecture/ATF_Speech_Requirements.md) · [testing](ATF_Speech_Testing.md) · [feedback
UX](../feedback/ATF_Speech_Usability_Feedback.md) ·
[microphone](../feedback/ATF_Speech_Live_Audio_Feedback.md).

## Explicit live Windows sources

Use `LiveSpeechCommand <capture.yaml> <sherpa.yaml>` with the resolved Java
runtime classpath and external work directories. The [device atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
contains the full profile and controls. Enter stops; EOF/shutdown cancels.
The existing file PowerShell command keeps its own behavior. Sources are
separate: no implicit mixing, all-output claim, URL resolver, background
recording or model preparation is enabled.
