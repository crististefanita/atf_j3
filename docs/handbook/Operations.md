# Operate Speech Lab

Pick the entry point that matches your source, then verify the terminal status and the output it promises.

<a id="file"></a>

## Transcribe a local file

For Windows x64, use PowerShell, JDK 21 and Maven. Prepare the native runtime and media profile explicitly in a new directory outside the checkout, or reuse previously prepared profiles. [Runtime and CLI contract](../execution/ATF_Speech_Usage.md)

<details>
<summary><strong>Commands — prepare profiles and transcribe a file</strong></summary>

```powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination 'C:\ATF-runtime\speech' -WithMedia
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\Audio\sample.mp4' -Configuration 'C:\ATF-runtime\speech\runtime.yaml' -MediaConfiguration 'C:\ATF-runtime\speech\media.yaml' -Metadata -Report
```

</details>

| Choice | What to inspect |
| --- | --- |
| `-Input` | WAV, MP3 or MP4. The media profile selects conversion where needed. |
| Default output or `-Output` | Default UTF-8 TXT beside the source. An explicit output needs an existing parent and a fresh destination. |
| `-Metadata` | Operational JSON schema 2 with source and PCM identity, engine, timing and segments. |
| `-Report` | Optional Extent report. `ATF_REPORT_PATH` appears after successful close. |

The command checks destinations before the build and prints each output path after publication. If the optional report fails, use the printed TXT and JSON paths to recover any completed outputs. Keep the diagnostics directory and choose fresh destinations before retrying. [Output ownership](Architecture.md#file-contract)

<a id="browser"></a>

## Dictate with the Web microphone

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Listen["Listening"] -->|Pause| Paused["Paused"]
    Paused -->|Resume| Listen
    Listen -->|Stop| Final["FINAL"]
    Paused -->|Stop| Final
    Final --> Save["Save TXT"]
```

<details>
<summary><strong>Legend — capture controls and export</strong></summary>

- Start preserves existing text. Pause drains accepted audio and Resume restarts capture in the same recognition session.
- After FINAL, Save TXT exports the completed sessions. Clear text empties the current transcript and export after capture has stopped.
- An interruption can leave visible intermediate text. Check the terminal state before treating it as a completed session.

</details>

<details>
<summary><strong>References — implementation and contracts</strong></summary>

- [Web interface contract](../architecture/ATF_Speech_Interfaces.md)
- [Microphone controller](../../atf-speech/src/main/resources/speech-web/microphone.mjs)
- [Browser build](../../tools/speech/Build-SpeechBrowser.mjs)

</details>

The hosted Web route uses an AudioWorklet and local Sherpa WASM inference. It loads the EN model in the browser. The hosted profile allows 160 ms per audio chunk and 30 min per session. [Hosted Speech Lab](https://crististefanita.github.io/atf_j3/)

<a id="android"></a>

## Android client

The signed preview targets Android 8.0 or later. The Activity opens the HTTPS Speech Lab in a WebView, mediates microphone permission and uses the Android document picker for TXT. Allow the English model to load before capture.

The documented API 35 emulator receipt covers installation, Activity startup and the English page. Physical microphone, STOP, saved TXT and acoustic accuracy have their own acceptance. [APK and qualification](../architecture/ATF_Speech_Interfaces.md#aplicația-android) · [Interface feedback](../feedback/ATF_Speech_Interface_Feedback.md)

<a id="http"></a>

## Java HTTP service

The optional local launcher prints `SPEECH_WEB_URL`. The default is `http://127.0.0.1:8765/`. Use Sherpa for live PCM and a Whisper/media profile for finite files. Remote access uses the HTTPS contract.

| Endpoint | Contract |
| --- | --- |
| `GET /api/v1/capabilities` | Format, language, upload limit and key requirement. |
| `POST /api/v1/transcriptions` | Binary upload with the required headers. Returns complete text, duration and input SHA-256. |
| `POST /api/v1/microphone` | Opens a mono PCM16 session at 16 kHz. |
| `POST /api/v1/microphone/{id}/audio` | Checks the sample offset and returns an acknowledgement and partial revision. |
| `POST /api/v1/microphone/{id}/finish` | Checks the acknowledged position before returning the final result. |
| `DELETE /api/v1/microphone/{id}` | Abandons the session. Idle sessions are also released. |

[Service launcher](../../tools/speech/Start-SpeechWeb.ps1) · [Server implementation](../../atf-speech/src/main/java/atf/speech/web/SpeechWebServer.java) · [HTTP headers and setup](../architecture/ATF_Speech_Interfaces.md)

<a id="live"></a>

## Explicit live sources

| Source | Route | Terminal evidence |
| --- | --- | --- |
| Windows microphone | `MICROPHONE` | Wait for capture readiness, then request STOP and inspect console FINAL and the capture receipt. |
| Windows playback | `SYSTEM_LOOPBACK` | Select the endpoint that carries playback. Verify positions, count and SHA-256 at STOP. |
| Direct YouTube live | Opt-in incremental preview. | Read final text and its source-specific receipt under that prototype's limits. |
| Teams captions or Windows Live Captions | External captions for immediate reading. | Acceptance of a J3 route requires evidence from that route. |

The Windows adapter prints final text and an evidence directory after verified STOP and drain. EOF, shutdown or overflow cancels or fails the session. Acoustic acceptance requires an independent reference. [Source workflows](../execution/ATF_Speech_Source_Workflows.md) · [Capture atlas](../audio/ATF_Speech_Device_Capture.md)

[Handbook](../README.md) · [Project overview](../../README.md)
