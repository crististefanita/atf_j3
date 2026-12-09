<a id="speech-lab--web-și-android"></a>
# Speech Lab — Web and Android

Speech Lab transcribes speech from English to English. In the browser you turn on the microphone, watch
the transcript in real time and save TXT after turning off. [Hosted Web
Application](https://crististefanita.github.io/atf_j3/) loads Sherpa WebAssembly and the EN model in the
browser. It does not require starting a server on the VM. The page is also available when VM is turned
off; microphone only turns on on command. The HTTP Java adapter remains available separately for native
profiles and file transcription.

<a id="ce-preluăm-din-chess-lab"></a>
## Shared practices from Chess Lab

We checked the local J7 source to Git base `09ad5fb`, including the Web adapter and build file Android
existing in the workspace at the time of analysis.

| Landmark from J7 | Application in Speech Lab |
|---|---|
| The Java core receives intents from the Web and Android adapters. | The file command and HTTP call the same PCM preparation, inference, and identity check. |
| The compact menu groups commands into panels and highlights the main action. | The microphone and transcription panels use the palette, grouping, and 48px controls of the Chess menu. |
| J7 publishes state via versioned contracts and samples transport and screen separately. | HTTP has schematic 1. The component sample injects an engine. Qualification separates the client-controlled result from the native inference, checked against a reference WAV. |
| Android client and browser have equivalent contracts. | The future APK can call the same HTTP contract and add the document selector and system permissions. |
| TeaVM allows Chess rules to run in the browser. | The Sherpa WebAssembly adapter enables inference in the browser worker. Native Java profiles keep the HTTP adapter separate. |

```mermaid
flowchart LR
    Pages["GitHub Pages · HTTPS"] --> Page["Romanian interface"]
    Page --> Capture["Microphone and AudioWorklet"]
    Capture --> Wasm["Worker Sherpa WebAssembly"]
    Wasm --> LiveText["Text revisions and final TXT"]
    Browser["Optional local client"] --> Http
    Apk["Future Android client"] -. contract HTTP .-> Http
    Http["HTTP v1"] --> Sherpa["Native Sherpa session"]
    Sherpa --> LiveText
    Cli["Order PowerShell"] --> File["Java file transcription"]
    Http --> File
    File --> Motor["Whisper and PCM preparation"]
    Motor --> Text["Text complet"]
```

<details>
<summary><strong>Legend — responsibilities</strong></summary>

- Java owns file validation, binary checking, and native inference.
- The Web Worker uses the official Sherpa decoder; audio microphone not loaded on server.
- Web owns display of status, text and export to browser.
- The future client Android will mediate access to documents and microphone.
- The contract tests publish the assertions in Extent. Exported text preserves every character.

</details>

## Usage Web

1. Open the web link in the README. About 204 MB of runtime and model are downloaded on first access. The
   page shows the progress; then it shows **Ready**.
2. Press **Turn on microphone**, allow access and speak in English after **Listening**. The text updates
   in the scroll field.
3. Press **Stop** then **Save TXT** after confirming the final result.

Inference runs locally in the worker. Closing the page closes the engine and capture. Permanent hosting
means that the link does not depend on the VM; it does not mean permanent capture. The browser keeps
downloaded files according to its cache policy. First upload requires connection to hosting.

Web profile is Sherpa 1.13.5 SIMD with `zipformer-en-2023-06-21`, from [the official
package](https://github.com/k2-fsa/sherpa-onnx/releases/tag/v1.13.5). It is a distinct profile from JVM's
Kroko. The qualification uses the same references and thresholds from the corpus. WebAssembly gets the
native rate of AudioContext and the official Sherpa resampler converts it to 16 kHz. We don't
simultaneously force browser conversion to 16 kHz and audio output conversion back to device rate. The
500ms prefix and 800ms flush have the same rate as the input and do not add to the confirmed duration.
Budgets remain 160 ms per fragment, 30 minutes per session, 20,000 fragments, 65,536 characters, and 5 s
per decode request. Queue remains limited to 5s. Local HTTP adapter keeps PCM16 to 16 kHz. There is no
cloud fallback.

The pattern's uniform uppercase text is shown in uppercase and lowercase; text that already contains names
with majuscule/minuscule is retained. EN `I` pronouns, diacritics, words and numerical values ​​are
protected. An endpoint asserted by Sherpa ends the segment and preserves the text before the decoder
resets. STOP ends the last segment. Adding the period does not semantically infer questions, commas, or
proper names from uniform output. The inference reception also retains the raw text. This presentation is
specific to the WebAssembly adapter; does not change the native policy of the HTTP adapter.

[The collection with subtitles](../audio/ATF_Speech_Caption_Corpus.md) adds independently referenced local
proofs and Extent assertions. RO recognition and language selector are currently suspended at user
request. The public interface remains EN-only; preserved diacritics do not turn the EN pattern into an RO
recognizer.

<a id="cerințe-viitoare-sesiuni-cumulative-și-schimbarea-vocii"></a>
### Future Requirements: Cumulative Sessions and Voice Change

These behaviors are open requirements, not already shipped controls:

- **Start** does not clear the field. Each new session adds the final text after the existing one,
  separately visible. Partial only rewrites the preview of the active segment; on **Off**, that segment is
  added only once.
- **Pause** pauses the audio retrieval without deleting the text or ending it. **Continue** resume
  capture; if the engine requests a new ASR session, the interface marks the delimiter without losing the
  previous text.
- **Clear Text** clears the field and content to be exported later. Already saved TXT files are not
  deleted. If there are delayed callbacks, they cannot restore deleted text; new speech can produce new
  text.
- When changing the voice, the system can start a new speaker segment. This boundary does not prove an
  identity and does not automatically mean a period or the end of a sentence; punctuation remains a
  separate decision.

```mermaid
flowchart LR
    Start[Start · păstrează textul] --> Active[Segment activ · actualizează partial]
    Active -->|Stop it| Final[Finalizează o singură dată]
    Final --> Append[Adaugă după textul existent]
    Append --> Start
    Active --> Pause[Pauză · păstrează textul]
    Pause --> Resume[Continuă captura]
    Resume --> Active
    Clear[Curăță textul] --> Empty[Câmp și export curent goale]
    Voice[Schimbare de voce] --> Turn[Segment de vorbitor nou]
    Turn --> Boundary[Nu implică punctuație]
```

Acceptance and owners are tracked separately for [web
sessions](../feedback/ATF_Speech_Interface_Feedback.md#speech-web-01--sesiuni-cumulative-și-controale-explicite)
and [voice
segmentation](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-speaker-01--schimbarea-vocii-și-segment-nou).

<a id="pornire-web"></a>

<a id="stop-și-clear-text"></a>
### Stop and Clear text

**Stop** closes the capture and keeps the text in text for reading and **Save TXT**. If the engine exits
with empty text after displaying live text, the last displayed version is kept. The following **Start
microphone** adds the text from a new capture. **Clear text**, under texting, clears the editor and
removes the current export. TXT files already saved remain on disk.

```mermaid
stateDiagram-v2
    [*] --> Gol
    Gol --> Captura : Start microphone
    Captura --> Pastrat : Stop
    Pastrat --> Captura : Start microphone continuă textul
    Pastrat --> Pastrat : Save TXT
    Pastrat --> Gol : Clear text
```

<details>
<summary><strong>Caption — editor and export</strong></summary>

- In the capture, the text is updated from the engine revisions, and Clear text is disabled.
- With text displayed between sessions, Clear text becomes available. After deletion, focus returns to Start microphone.
- Save TXT exports the text kept after Stop. A capture error may leave text partially visible with no final export.

</details>

<a id="pornire-http-locală-opțională"></a>
## Optional local HTTP boot

You need JDK 21, Maven and a Sherpa profile. You can use a previously prepared profile or create a new one
in an external directory.

```powershell
$profil = Join-Path $env:TEMP "speech-lab-sherpa-$([guid]::NewGuid().ToString('N'))"
./tools/speech/Prepare-SherpaRuntime.ps1 -Destination $profil
./tools/speech/Start-SpeechWeb.ps1 -SherpaConfiguration "$profil/sherpa.yaml"
```

1. Open the address in `SPEECH_WEB_URL`. Default is `http://127.0.0.1:8765/`.
2. Press **Turn on microphone** and allow access in the browser.
3. Speak English when **Listening** appears. The level indicator tracks the captured signal. The
   intermediate text is updated in the same field. If you scroll up, the page keeps the position. The **At
   the end of the text** button resumes tracking.
4. Press **Stop**. After confirming the final text, use **Save TXT**. If the next capture fails to start,
   the previous end text remains available.

For access from another device use HTTPS. The browser asks for permission on first capture. Audio reaches
the selected service and the engine keeps PCM and the session log in the `runs` directory declared in the
profile. A break may leave intermediate text in the field with the related status.

<a id="opțiunea-de-fișier"></a>
### File option

Install JDK 21 and Maven. If you already have the profiles, use them directly. Otherwise it creates a new
directory outside of checkout and explicitly prepares the pinned models and executables.

```powershell
$runtime = Join-Path $env:TEMP 'speech-lab-runtime'
./tools/speech/Prepare-SpeechRuntime.ps1 -Destination $runtime -WithMedia
./tools/speech/Start-SpeechWeb.ps1 -Configuration "$runtime/runtime.yaml" -MediaConfiguration "$runtime/media.yaml"
```

Open the address shown in `SPEECH_WEB_URL`. Default is `http://127.0.0.1:8765/`. WAV, MP3 and MP4 are
supported with the media profile. With profile Whisper alone choose WAV PCM16 mono to 16 kHz. The
interface displays the profile limit. A larger file or a request while the engine is busy gets an explicit
error. First boot may need Maven dependencies. Use `-Offline` when the local Maven repository is full.
Stop the service with Ctrl+C in its terminal.

<a id="apk-todo"></a>

<a id="aplicația-android"></a>
## Application Android

[Download the APK](https://github.com/crististefanita/atf_j3/releases/download/android-v0.1.0/SpeechLab-0.1.0.apk) · [SHA-256](https://github.com/crististefanita/atf_j3/releases/download/android-v0.1.0/SpeechLab-0.1.0.apk.sha256)

The signed APK was downloaded and installed on the API 35 emulator. The Activity started and the WebView
page displayed the EN interface. In the audit capture the engine was loading. Microphone, STOP, TXT and
WER remain in qualification. [Emulator
reception](https://github.com/crististefanita/atf_j3/actions/runs/47887140151)

```mermaid
flowchart TD
    APK[APK Android] --> W[WebView HTTPS]
    W --> M[Permisiune microfon]
    M --> D[Sherpa WASM]
    D --> T[Text după STOP]
    T --> S[Android TXT picker]
```

<details>
<summary><strong>Caption — adapter and motor</strong></summary>

- Android handles permission, WebView origin, and saving through the document selector.
- The HTTPS page and the EN model are the same as in the browser. The model is downloaded before the first session.
- The sample with an emulator demonstrates the installation and UI observed. WER and physical microphone require a separate reference.

</details>


Android 8.0 or later opens Speech Lab into WebView. For the first session, use an updated WebView and let
the EN model download. Press Start microphone, grant Audio permission, then use Stop and Save TXT. Android
chooses the destination through the document selector.

Change address changes the service for the HTTP Java stream, including the file selector. The
preconfigured address is site HTTPS of the project. Acceptance sample Android tracks APK installation,
Activity, permission, dynamic text and export. The status of each sample is in feedback. [Qualification
criteria](../feedback/ATF_Speech_Interface_Feedback.md)

<a id="contractul-operațional"></a>
## The operational contract

| Cerere | Answer |
|---|---|
| `GET /api/v1/capabilities` | Version, formats, `en` language, upload limit and key requirement. |
| `POST /api/v1/transcriptions` | Binary body, same origin, `X-Speech-Lab: 1`, `X-Audio-Format` and, on HTTPS, Bearer key. The response includes the full text, audio duration in milliseconds, and SHA-256 of the uploaded file. |
| `POST /api/v1/microphone` | Opens a session and communicates PCM16 mono format to 16 kHz. |
| `POST /api/v1/microphone/{id}/audio` | Wait for `X-Audio-Offset` in samples, confirm position and return partial revision. |
| `POST /api/v1/microphone/{id}/finish` | Check the confirmed position and get the final result. |
| `DELETE /api/v1/microphone/{id}` | Abandon the session. A session without transfer is also released after 45 s. |
| Failure | Code HTTP and stable error code translated to page. The internal diagnosis is written at work. |

The files of an application sit in a temporary folder and are deleted after processing. The displayed text
remains on the page until deleted or reloaded. Save TXT before closing the page. The access key remains in
the form. Closing the page may interrupt the client's response; the started process can continue until
completion or until the profile expires.

<a id="verificare-și-limite"></a>
## Verification and limits

`Build-SpeechBrowser.mjs` builds the static package in a new external directory. Check official archive
SHA-256 before extracting. The interface is the same as in the Java adapter. The runtime files have
addresses `runtime/<SHA-256>/`, and `manifest.json` links each content file. Workflow `Speech Lab Web`
verifies components, builds in TMP and publishes artifact via GitHub Pages. Models and WebAssembly do not
go into Git.

~~~powershell
node --test atf-test-speech/src/test/js/*.test.mjs
node tools/speech/Build-SpeechBrowser.mjs --output C:/cale/externa/speech-site-nou
~~~

`browser-wasm-sanity.cjs` explicitly checks the package served under `/atf_j3/`, actual Sherpa inference,
visible updates, STOP, TXT, and narrow screens. Test audio device ships WAV fixed; this is inference
support in the browser and does not certify the path of the physical microphone in the VM. The independent
reference and threshold come from the corpus manifest. WER preserves the Java NFC policy, lowercase
letters and spaces, including punctuation.

`SpeechWebComponentTest` and `SpeechWebComponentSuite` check HTTP, full text retention, limits, and
rejection of concurrent commands. With a controlled engine we check the model-independent contract. For
usability qualification, repeat the same file on the Web and Android, compare the exported text with the
reference, and check the displayed SHA-256.

For browser components, run with Node.js

~~~powershell
node --test atf-test-speech/src/test/js/pcm-worklet.test.mjs
~~~


For frontend sanity, use an existing Playwright installation and a compatible Chromium in an external
directory. Open the web service with the profile Sherpa. The sample checks permission denied on second
launch, previous text, export, focus, and 320, 390, and 1180px widths.

~~~powershell
$env:ATF_PW = 'C:/cale/catre/playwright/index.js'
node atf-test-speech/src/test/js/browser-microphone-sanity.cjs http://127.0.0.1:8765 C:/cale/catre/chromium.exe atf-test-speech/src/test/resources/audio/jfk-en.wav C:/cale/externa/probe-web
~~~
On the test VM, Whisper 1.9.5 responded to the version probe but did not complete WAV inference. The s-a
lock also reproduced in the separate native command, one-wire and four-wire. Do not treat starting the
server or installing APK as proof of a real transcript.

The microphone web stream uses Sherpa independent of the file profile. [Feedback for
interfaces](../feedback/ATF_Speech_Interface_Feedback.md) keeps samples open for physical microphone and
APK.
