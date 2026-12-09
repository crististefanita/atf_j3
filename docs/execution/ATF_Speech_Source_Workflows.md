<a id="atf-speech--utilizare-din-fișiere-youtube-și-teams"></a>
# ATF Speech — use from files, YouTube and Teams

<a id="pe-scurt"></a>
## In short

J3 locally converts EN files to EN text. The operational order uses Whisper; Sherpa has Java API incremental and replay support. The Windows prototype offers microphone and loopback explicitly via the LiveSpeechCommand; physical samples still have discontinuities/rejected startup, so do not constitute acceptance for continued use. The guide distinguishes the implementation from readiness and the URL resolver from the actual sound played.

| Necesitate | Variant available | What the J3 proves |
|---|---|---|
| WAV / MP3 / MP4 local → TXT | Transcribe-Speech.ps1, Whisper local | command, media, metadata and INFO report |
| PCM / incremental local media | Sherpa API and opt-in tests | partial/final, replay and frames; the quality has a separate gate |
| YouTube finished → file → TXT | explicit purchase with yt-dlp, then command J3 | local stage only; purchase YouTube was not executed in acceptance |
| Teams during the meeting | native Teams transcript | Microsoft service separate from J3 |
| Audio now playing → subtitles | Windows 11 Live captions | separate Windows facility; no export TXT J3 |
| Browser / Teams played on a Windows → J3 output | LiveSpeechCommand, SYSTEM_LOOPBACK explicit | WASAPI prototype; continuity and physical quality remain unsupported |
| Microphone → J3 | LiveSpeechCommand, explicit MICROPHONE | Separate input. Mixing, echo cancellation and acoustic quality have separate scopes. |
| YouTube watch URL → previzualizare live | YouTubeLiveCommand, extractor and FFmpeg pin-uite | PCM incremental and EOF denial unconfirmed; acceptance on a real YouTube stream remains open |

<a id="fișier-local"></a>
## Local file

Uses existing Java 21, Maven and PowerShell 7. Prepares runtime/model/FFmpeg outside checkout, only explicitly, according to [tools](../../tools/speech/README.md). No models are downloaded when default tests are launched.

```powershell
.\tools\speech\Transcribe-Speech.ps1 -Input C:\Audio\clip.mp4 `
  -Configuration C:\ATF-runtime\runtime.yaml `
  -MediaConfiguration C:\ATF-runtime\media.yaml -Metadata -Report
```

The results are `clip.txt`, `clip.speech.json` and `clip.extent.html` near the source. Choose `-Output` for another existing destination. Existing output is not overwritten. Build has its own TMP and Maven cache. The operational report is INFO: without human reference no acoustic WER or PASS is invented. See [order contract](ATF_Speech_Usage.md).

Current file/session budgets are explicit protections, not a truncation policy. If a long file exceeds the configured resources, the command refuses; the adaptive rotation that keeps all audio is still [LONGFILE-01](../feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar). We do not promise unlimited support by blindly increasing timeout.

## YouTube direct — preview incremental

Separately prepare `yt-dlp` with included EJS solver, Deno, FFmpeg and Sherpa EN profile. Use a canonical
public URL `https://www.youtube.com/watch?v=<id>`. Scheme 2 calls for Deno's path and SHA-256; to migrate
a schema profile 1 adds the `deno` field and changes the version. The command does not look for a
JavaScript runtime in the PATH and does not download binaries or remote components. See [extractor
requirements for EJS](https://github.com/yt-dlp/yt-dlp/wiki/EJS).

In an external directory, create `youtube.yaml` with these fields (JSON is supported in J3 profiles).
Complete the actual URL and SHA-256:

```json
{
  "schemaVersion": 2,
  "watchUrl": "https://www.youtube.com/watch?v=VIDEO_ID",
  "extractor": { "path": "C:/ATF-runtime/yt-dlp.exe", "sha256": "<SHA-256>" },
  "deno": { "path": "C:/ATF-runtime/deno.exe", "sha256": "<SHA-256>" },
  "idleSeconds": 15,
  "maximumDiagnosticBytes": 1048576
}
```

```powershell
java -cp $SpeechRuntimeClasspath atf.speech.media.live.YouTubeLiveCommand `
  C:/ATF-runtime/youtube.yaml C:/ATF-runtime/media.yaml C:/ATF-runtime/sherpa.yaml
```

For IntelliJ, select the same main class and the three arguments. Use the resolved classpath of the Speech
module from the stage, as in the capture command. Sets `workDirectory` from profile Sherpa outside
checkout.

- `PARTIAL replace` replaces the previous revision; do not concatenate lines. The command displays only
  non-empty text that differs from the last displayed version.
- Enter or EOF at operator console cancels preview. The external directory keeps `latest-partial.txt` if
  there is text and receipt `youtube-live-receipt.json`. Interrupting the source produces `FAILED`; nor
  does terminating the extractor with exit 0 prove a complete transcript.
- The idle budget limits a PCM read, not the URL duration. ASR session budgets remain applied; reconnect,
  rotate and measure live-edge open.

Receipt separates worker initialization, acquisition to first PCM, acquisition to first text, and
difference between first PCM and first text. All intervals are local, monotonic.
`decodedMinusProcessedSamples` only compares PCM read by J3 with engine acknowledges; does not count lost
audio before decoding. `null` marks an unavailable measurement. A WER verdict requires an independent
reference to the exact captured window; automatic captioning does not take the place of that reference.

The extractor asks for active broadcast metadata and chooses only an HLS representation. FFmpeg pin-uit
reads HLS and directly outputs PCM16 mono to 16 kHz on stdout, without intermediate media file. Extractor
metadata does not demonstrate live point proximity or continuity. [The yt-dlp
contract](https://github.com/yt-dlp/yt-dlp#usage-and-options) describes extraction dependencies and live
behavior from the current position.

```mermaid
flowchart LR
    URL["YouTube watch URL"] --> Select["yt-dlp + pinned Deno: active HLS"]
    Select --> Decode["Pinned FFmpeg: HLS to PCM"]
    Decode --> Frames["Bounded PCM reads"]
    Frames --> Sherpa["Sherpa session"]
    Sherpa --> Partial["Partially replaceable"]
    Frames -->|EOF or timeout| Stop["Cancel; preserve last partial"]
    Operator["Enter or console EOF"] --> Stop
```

## YouTube finit

For content you own or can edit, install a chosen version of `yt-dlp` and the dependencies documented by [the official project](https://github.com/yt-dlp/yt-dlp#installation) separately. J3 does not install it or send cookies. Example for an explicitly chosen finite URL with FFmpeg available in PATH:

```powershell
yt-dlp --no-playlist --no-overwrites -f bestaudio `
  -x --audio-format wav -o 'C:\Audio\youtube.%(ext)s' 'URL_VIDEO_FINIT'

.\tools\speech\Transcribe-Speech.ps1 -Input C:\Audio\youtube.wav `
  -Configuration C:\ATF-runtime\runtime.yaml -Metadata -Report
```

This is a file stream after download, without realtime J3 display. Upstream options for live do not implement reconnect, live edge, EOF, or loss auditing in J3. We don't hide them in a script presented as live. Mutable URL and automatic subtitling are not independent oracle for quality tests. The acquisition in this example has not been tested on actual video in the current increment.

<a id="teams-și-subtitrări-live-disponibile-acum"></a>
## Teams and live captions available now

In Teams desktop, start the transcription from the meeting controls: More actions → Record and transcribe → Start transcription. Choose the spoken language English; availability and download depends on role and organization policy. After the meeting, the transcript is accessible from recap/chat; the downloadable recording can be passed as MP4 via the local command above. This is [Teams functionality](https://support.microsoft.com/en-us/teams/meetings/start-stop-and-download-live-transcripts-in-microsoft-teams-meetings), separate from J3 local processing. No session capture has been started for these samples.

To immediately read the sound played in Windows 11, `Win+Ctrl+L` opens Live captions. The first use requires the language files; after training, Microsoft documents on-device processing and lack of subtitle storage. Choose English and check the separate microphone option. It is a display facility, no pipeline of export/audit J3. [Microsoft steps](https://support.microsoft.com/en-us/accessibility/windows/use-live-captions-to-better-understand-audio).

<a id="prototipul-j3-live--lansare-explicită"></a>
## J3 live prototype — explicit release

Do not start capture from default tests. Separately prepare profile Sherpa pin-uit and an external capture profile after [the device atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md#explicit-profile-and-operation). In IntelliJ select main class `atf.speech.capture.live.LiveSpeechCommand`, classpath of the Speech module with its dependencies and arguments `C:/ATF-runtime/capture.yaml C:/ATF-runtime/sherpa.yaml`. Build agent remains in TMP. The equivalent on an already resolved classpath is:

```powershell
java -cp $SpeechRuntimeClasspath atf.speech.capture.live.LiveSpeechCommand `
  C:/ATF-runtime/capture.yaml C:/ATF-runtime/sherpa.yaml
```

`$SpeechRuntimeClasspath` must contain the staged compiled classes and resolved dependencies; is not the name of a shipped JAR. A prebuilt launcher remains UX-02. For browser/Teams choose `SYSTEM_LOOPBACK` on endpoint where playback is heard; for own voice choose `MICROPHONE` separately. Not all or both sides of a call are automatically captured. device change does not produce a hidden fallback.

Enter asks for STOP and drain; EOF/Ctrl+C/deadline cancel. Before `FINAL`, J3 compares positions, number
and SHA-256 of accepted PCM with STOP evidence. capture/ASR profiles must have compatible budgets. Receipt
and ASR input remain in the external directory with operator retention. [Trials, limits and
opt-ins](../audio/ATF_Speech_Device_Capture.md).

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Device["Explicit microphone or render mix"] -->|isolated WASAPI| PCM["PCM and source offset"]
    PCM -->|bounded buffer| Session["Sherpa session"]
    Session -->|revise partial text| Display["Operator preview"]
    PCM -->|STOP + count + SHA| Proof["Complete source verified"]
    Proof -->|authorize finish| Output["FINAL and external receipt"]
    Session --> Output
    Output -->|acceptance adapter| Reporting["Extent or fallback in tests"]
```

<details>
<summary><strong>Caption — Implemented and yet to be demonstrated</strong></summary>

- The source has start/stop/cancel explicitly. Valid EOF, lost connection and cancel remain distinct results.
- Capture rejects discontinuities and cancels ASR. Reconnect network and continuous rotation are still open; we do not repeat the inference after uncertain acceptance.
- The bounded buffer refuses to overflow; rotation per hour of audio remains to be implemented, without loss of frame or revisions.
- Recognition remains in Speech; display and reporting do not own device and generate no references.
- Tests start with controlled source, then real replay, then device/network explicitly chosen.

</details>

Integration priority is YouTube directly, then the microphone; the loopback browser remains a separate
route. [Feedback-ul live](../feedback/ATF_Speech_Live_Audio_Feedback.md) retains the acceptance criteria.
Conversational quality is measured separately by [holdout](../audio/ATF_Speech_Holdout.md).
