<a id="atf-speech--utilizare-din-fișiere-youtube-și-teams"></a>
# ATF Speech — use from files, YouTube and Teams

<a id="pe-scurt"></a>
## In short

Choose the source after you have at your disposal: file, microphone, sound played on Windows or a broadcast
URL.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Choose["Sursa audio"] -->|file| Batch["Whisper CLI"]
    Choose -->|microfon| Web["Speech Lab"]
    Choose -->|sunet Windows| Device["WASAPI"]
    Choose -->|URL live| YouTube["YouTube preview"]
    Batch -->|export| TXT["TXT"]
    Web -->|after STOP| TXT
    Device -->|STOP validat| TXT
    YouTube -->|review| Partial["PARTIAL"]
```

<details>
<summary><strong>Legend - input and output</strong></summary>

- CLI is the default route for WAV, MP3 and MP4. The Web interface has its own microphone capture.
- WASAPI is an explicit route with the physical acceptance tracked separately. The operation uses the selected
  endpoint-ul.
- Preview-ul direct YouTube has its own URL Resolver and a separate criterion for broadcast continuity. Teams
  offers native transcription separately.

</details>

<details>
<summary><strong>References - actual inputs</strong></summary>

- [File command](../../tools/speech/Transcribe-Speech.ps1)
- [Controlerul Web](../../atf-speech/src/main/resources/speech-web/microphone.mjs)
- [YouTube command](../../atf-speech/src/main/java/atf/speech/media/live/YouTubeLiveCommand.java)
- [Windows Capture](../../atf-speech/src/main/java/atf/speech/capture/live/LiveSpeechCommand.java)

</details>

| Necesitate | Variant available | What the J3 proves |
|---|---|---|
| WAV / MP3 / MP4 local → TXT | Transcribe-Speech.ps1, Whisper local | command, media, metadata and INFO report |
| PCM / incremental local media | Sherpa API and opt-in tests | partial/final, replay and frames; the quality has a separate gate |
| YouTube finished → file → TXT | explicit purchase with yt-dlp, then command J3 | local stage only; purchase YouTube was not executed in acceptance |
| Teams during the meeting | native Teams transcript | Microsoft service separate from J3 |
| Audio now playing → subtitles | Windows 11 Live captions | separate Windows facility; no export TXT J3 |
| Browser / Teams played on a Windows → J3 output | LiveSpeechCommand, SYSTEM_LOOPBACK explicit | WASAPI prototype; continuity and physical quality remain unsupported |
| Microfon → J3 | LiveSpeechCommand, explicit MICROPHONE | separate source; without mix/echo cancellation or certified quality |
| YouTube watch URL → previzualizare live | YouTubeLiveCommand, extractor and FFmpeg pinned | PCM incremental and EOF denial unconfirmed; acceptance on a real YouTube stream remains open |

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

In an external directory, created `youtube.yaml` with these fields (JSON is supported in J3 profiles).
Complete the current URL and SHA-256:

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

The extractor asks for active broadcast metadata and chooses only an HLS representation. FFmpeg pinned
reads HLS and directly outputs PCM16 mono to 16 kHz on stdout, without intermediate media file. Extractor
metadata does not demonstrate live point proximity or continuity. [The yt-dlp
contract](https://github.com/yt-dlp/yt-dlp#usage-and-options) describes extraction dependencies and live
behavior from the current position.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    URL["URL YouTube"] -->|select HLS| Extract["yt-dlp and Deno"]
    Extract -->|read HLS| Decode["FFmpeg"]
    Decode -->|emite PCM| Sherpa["Sherpa Session"]
    Sherpa -->|review| Part["PARTIAL"]
    Decode -->|EOF / timeout| Cancel["Cancellation"]
    Operator["Operator"] -->|Enter / EOF| Cancel
```

<details>
<summary><strong>Legend - YouTube preview</strong></summary>

- The extractor requires an active broadcast and an HLS representation. FFmpeg delivers PCM16 mono to 16 kHz.
- EOF, timeout or operator shutdown only retains the last partial revision. Continuity upstream and distance
  from live edge have separate samples.

</details>

<details>
<summary><strong>Reference - source and session</strong></summary>

- [YouTubeLiveCommand](../../atf-speech/src/main/java/atf/speech/media/live/YouTubeLiveCommand.java)
- [Sesiunea Sherpa](../../atf-speech/src/main/java/atf/speech/sherpa/SherpaStreamSession.java)

</details>

## YouTube finit

For content you own or can edit, install a chosen version of `yt-dlp` and the dependencies documented by [the official project](https://github.com/yt-dlp/yt-dlp#installation) separately. J3 does not install it or send cookies. Example for an explicitly chosen finite URL with FFmpeg available in PATH:

```powershell
yt-dlp --no-playlist --no-overwrites -f bestaudio `
  -x --audio-format wav -o 'C:\Audio\youtube.%(ext)s' 'URL_VIDEO_FINIT'

.\tools\speech\Transcribe-Speech.ps1 -Input C:\Audio\youtube.wav `
  -Configuration C:\ATF-runtime\runtime.yaml -Metadata -Report
```

This is a file stream after download, without real J3 display. Upstream options for live do not implement
reconnect, live edge, EOF, or loss auditing in J3. We don't hide them in a script presented as live. Mutable
URL and automatic subtitle are not independent oracle for quality tests. The acquisition in this example has
not been tested on current video in the current increase.

<a id="teams-și-subtitrări-live-disponibile-acum"></a>
## Teams and live captions available now

In Teams desktop, start the transcription from the meeting controls: More actions → Record and transcribe → Start transcription. Choose the spoken language English; availability and download depends on role and organization policy. After the meeting, the transcript is accessible from recap/chat; the downloadable recording can be passed as MP4 via the local command above. This is [Teams functionality](https://support.microsoft.com/en-us/teams/meetings/start-stop-and-download-live-transcripts-in-microsoft-teams-meetings), separate from J3 local processing. No session capture has been started for these samples.

To immediately read the sound played in Windows 11, `Win+Ctrl+L` opens Live captions. The first use requires the language files; after training, Microsoft documents on-device processing and lack of subtitle storage. Choose English and check the separate microphone option. It is a display facility, no pipeline of export/audit J3. [Microsoft steps](https://support.microsoft.com/en-us/accessibility/windows/use-live-captions-to-better-understand-audio).

<a id="prototipul-j3-live--lansare-explicită"></a>
## J3 live prototype — explicit release

Do not start capture from default tests. Separately prepare profiles Sherpa pinned and an external capture
profile after [the device
atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md#explicit-profile-and-operation). In
IntelliJ select main classes `atf.speech.capture.live.LiveSpeechCommand`, classath of the Speech modules with
its dependencies and arguments `C:/ATF-runtime/capture.yaml C:/ATF-runtime/sherpa.yaml`. Build agent remains
in TMP. The equal on an already resisted classath is:

```powershell
java -cp $SpeechRuntimeClasspath atf.speech.capture.live.LiveSpeechCommand `
  C:/ATF-runtime/capture.yaml C:/ATF-runtime/sherpa.yaml
```

`$SpeechRuntimeClasspath` must contain the staged compiled classes and resolved dependencies; is not the name of a shipped JAR. A prebuilt launcher remains UX-02. For browser/Teams choose `SYSTEM_LOOPBACK` on endpoint where playback is heard; for own voice choose `MICROPHONE` separately. Not all or both sides of a call are automatically captured. device change does not produce a hidden fallback.

For the microphone, wait for the line `Capturing MICROPHONE` Enter asks STOP and Drain. EOF, Ctrl + C and
budget overruns cancel. `FINAL`, J3 check positions PCM, number of samples, and SHA-256 in respect of proof
STOP. La succes, `Transcript TXT /` indicate the local file, and `ASR_UNVERIFIED` indicates lack of an
acoustic verdict. `live-speech-failure.txt` receipts input ASR stay in the external directories.
[Prohibitions, limits and eighty-ins](../audio/ATF_Speech_Device_Capture.md).

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Open["Sherpa OPEN"] -->|start| Device["WASAPI izolat"]
    Device -->|read| PCM["PCM and positions"]
    PCM -->|fuel| Session["Sherpa Session"]
    Session -->|review| Display["PARTIAL"]
    PCM -->|STOP validat| Proof["Count and SHA"]
    Proof -->|permite finish| Output["FINAL and TXT"]
    Session -->|transcript| Output
```

<details>
<summary><strong>Legend - STOP confirmed</strong></summary>

- ASR source and session have distinct states. Discontinuity or overflow-ul cancels session.
- The verified STOP shall reconcile the position, number of samples and SHA-256. The end result and receipt
  shall remain external.
- Acceptance first challenges a controlled source, then real replicay and finally device or explicit network.

</details>

<details>
<summary><strong>References - continuity and completion</strong></summary>

- [Atlas WASAPI](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
- [Transcriere live](../../atf-speech/src/main/java/atf/speech/capture/live/LiveSpeechTranscriber.java)
- [Acceptance of catch](../audio/ATF_Speech_Device_Capture.md)

</details>

Integration priority is YouTube directly, then the microphone; the loopback browser remains a separate
route. [Feedback live](../feedback/ATF_Speech_Live_Audio_Feedback.md) retains the acceptance criteria.
Conversational quality is measured separately by [holdout](../audio/ATF_Speech_Holdout.md).

<a id="probă-live-controlată-în-vm"></a>
### Live sample controlled in VM

Play the microphone separately and play from VM. For the first microphone sample, read the Please open the
blue folder. The weather is clear today. Once after the catch confirmation line and press Enter after the
phrase. For playback, explicitly select endpoint-ul output and use the low volume EN sample checked by SHA-256
with the same reference. Record the route and keep the reference before indifference. [Manifestul
mostrei](../../atf-test-speech/src/test/resources/audio/manifest.json)

Keep separately the proof of delivery and the quality verdict. The delivery requires the confirmed STOP, same
number of samples and SHA to catch and ASR, FINAL and TXT. The delivery requires the WER only on the verified
TXT, with the reference set before running. The existing fixture threshold is 0,15. The reading by an operator
is a distinct sample with the attestation of the spoken words.

Measure the time from RADY to the first line PARTIAL and FINAL or error output. For sound latency, record
separately on the same QPC the playback or source marking. A discontinuity or a timeout keeps receipts
and concludes the sample without acoustic verdict.
