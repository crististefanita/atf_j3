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

| Practice from J7 | Application in Speech Lab |
|---|---|
| The Java core receives intents from the Web and Android adapters. | The file command and HTTP use the same PCM preparation, inference and identity check. |
| The compact menu groups controls in panels and highlights the primary action. | The microphone and transcription panels use the Chess menu's palette, grouping and 48 px controls. |
| J7 publishes state through versioned contracts and checks transport and the screen separately. | HTTP uses schema 1. The component check injects an engine. Qualification separates the client-controlled result from native inference, checked against a reference WAV. |
| The Android client and browser use equivalent contracts. | The Android adapter in the workspace opens the HTTP interface and handles the document picker and export. |
| TeaVM lets Chess rules run in the browser. | The Sherpa WebAssembly adapter runs inference in the browser worker. Native Java profiles keep the HTTP adapter separate. |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Pages["GitHub Pages"] -->|serves| Browser["Speech Lab"]
    Browser -->|runs locally| Wasm["Sherpa WASM"]
    Browser -->|profil local| Http["Java HTTP"]
    Android["Adap. Android"] -->|deschide| Http
    Http -->|microfon| Sherpa["Sherpa nativ"]
    Http -->|file| Whisper["Whisper + VAD"]
```

<details>
<summary><strong>Legend — interface routes</strong></summary>

- GitHub Pages serves the page and Web runtime. The AudioWorklet and worker process microphone input in the browser.
- Java HTTP uses native microphone and file profiles. The CLI shares the file pipeline.
- The Android adapter has its own distribution and qualification process. The APK section describes its status.

</details>

<details>
<summary><strong>References — adapters and delivery</strong></summary>

- [WebAssembly build](../../tools/speech/Build-SpeechBrowser.mjs)
- [GitHub Pages workflow](../../.github/workflows/speech-web.yml)
- [Speech Web server](../../atf-speech/src/main/java/atf/speech/web/SpeechWebServer.java)

</details>

<a id="folosire-web"></a>
## Usage Web

1. Open the Web link in the README. The first visit downloads about 204 MB
   of runtime and model data. The page shows progress and then displays **Ready**.
2. Select **Start microphone**, grant access and speak English after **Listening**
   appears. The text updates in the scrollable field.
3. Select **Stop** and wait for confirmation of the final result before selecting **Save TXT**.

Inference runs locally in the worker. Closing the page closes the engine and capture. Permanent hosting
means that the link does not depend on the VM; it does not mean permanent capture. The browser keeps
downloaded files according to its cache policy. First upload requires connection to hosting.

<details>
<summary><strong>Web profile and session limits</strong></summary>

| Parameter | Value or behavior |
|---|---|
| Web engine | Sherpa 1.13.5 SIMD, English model `zipformer-en-2023-06-21` from the [official package](https://github.com/k2-fsa/sherpa-onnx/releases/tag/v1.13.5) |
| Audio rate | AudioContext supplies the native rate and Sherpa converts it to 16 kHz. Java HTTP receives PCM16 at 16 kHz. |
| Decoding margins | A 500 ms prefix and 800 ms flush at the input rate fall outside the acknowledged duration. |
| Budgets | 160 ms per chunk, 30 min per session, 20,000 chunks and 65,536 characters. Decoding and queueing each have a 5 s budget. |
| Execution | Runs locally in the browser. Web qualification uses a separate profile from Kroko JVM with the same references and thresholds. |

</details>

<details>
<summary><strong>Case, punctuation and endpointing</strong></summary>

- Uniform uppercase output is converted to sentence case. Mixed case, the pronoun `I`, diacritics and numeric values are preserved.
- A confirmed endpoint closes the segment and preserves its text before the decoder resets. STOP finishes the last segment.
- A period follows the confirmed boundary. Questions and proper names need additional signals. The inference evidence also retains raw text.
- The WebAssembly profile owns its presentation rules. Java HTTP retains the native profile's policy.

</details>

[The collection with subtitles](../audio/ATF_Speech_Caption_Corpus.md) adds independently referenced local
proofs and Extent assertions. RO recognition and language selector are currently suspended at user
request. The public interface remains EN-only; preserved diacritics do not turn the EN pattern into an RO
recognizer.

<a id="lifecycle-web-livrat-și-schimbarea-vocii-rămasă-deschisă"></a>
### Web session lifecycle and open speaker-change work

The controls are in English. Finalized text remains in the editor between sessions.

```mermaid
stateDiagram-v2
    direction TB
    state "Ready" as Idle
    state "Listening" as Listening
    state "Paused" as Paused
    state "Finalizing" as Finishing
    [*] --> Idle
    Idle --> Listening : Start microphone
    Listening --> Paused : Pause
    Paused --> Listening : Resume
    Listening --> Finishing : Stop
    Paused --> Finishing : Stop
    Finishing --> Idle : FINAL and export
    Idle --> Idle : Clear text
```

<details>
<summary><strong>Legend — capture and text</strong></summary>

- During capture, revisions update the active segment. After FINAL, that segment is appended once to the accumulated text.
- Pause processes the accepted buffer and releases the audio input. Resume reopens the microphone within the same ASR session.
- Clear text works between sessions and clears the editor and current export.
- A future speaker-change detector could mark a new turn. Punctuation and speaker identity have separate criteria.

</details>

<details>
<summary><strong>References — behavior and evidence</strong></summary>

- [Microphone controller](../../atf-speech/src/main/resources/speech-web/microphone.mjs)
- [Session tests with simulated input](../../atf-test-speech/src/test/js/browser-session.test.mjs)
- [Browser check and its scope](#verificare-și-limite)

</details>

Follow acceptance and ownership separately for [Web sessions](../feedback/ATF_Speech_Interface_Feedback.md#speech-web-01--sesiuni-cumulative-și-controale-explicite)
and [speaker segmentation](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-speaker-01--schimbarea-vocii-și-segment-nou).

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
    Pastrat --> Captura : Start microphone · append text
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

1. Open `SPEECH_WEB_URL` address. Default is `http://127.0.0.1:8765/`.
2. Select **Start microphone** and grant browser access. Existing text remains visible
   each time capture starts.
3. Speak English when **Listening** appears. The level indicator follows the captured
   signal, and partial text updates in the same field. Scrolling up keeps your position.
   **Jump to latest** resumes following the transcript.
4. **Pause** drains accepted audio and stops receiving PCM. **Resume** reopens the
   microphone in the same ASR session.
5. Select **Stop**. After FINAL appears, **Save TXT** exports the completed sessions
   separated by newlines.
6. After stopping, **Clear text** clears the field and the current export. An earlier
   TXT download remains intact. A failed new capture leaves the previous text and export available.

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
<a id="impact-android-install"></a>
## Application Android

[Download the APK](https://github.com/crististefanita/atf_j3/releases/download/android-v0.1.0/SpeechLab-0.1.0.apk) · [SHA-256](https://github.com/crististefanita/atf_j3/releases/download/android-v0.1.0/SpeechLab-0.1.0.apk.sha256)

The signed APK was downloaded and installed on the API 35 emulator. The Activity started and the WebView
page displayed the EN interface. In the audit capture the engine was loading. Microphone, STOP, TXT and
WER remain in qualification. [Emulator
reception](https://github.com/crististefanita/atf_j3/actions/runs/47887140151)

```mermaid
flowchart TD
    APK[APK Android] --> W[WebView HTTPS]
    W --> M[Microphone permission]
    M --> D[Sherpa WASM]
    D --> T[Text after STOP]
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

Request files live in a temporary directory and are deleted after processing.
The displayed text stays on the page until it is cleared or the page reloads.
Select **Save TXT** before closing the page. The access key remains in the form.
Closing the page can interrupt the client response. The process may continue
until it finishes or reaches the profile deadline.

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
On the test VM, Whisper 1.9.5 responded to the version probe but did not complete WAV inference. The test
hang also occurred in the separate native command with one and four threads. Do not treat starting the
server or installing APK as proof of a real transcript.

The microphone web stream uses Sherpa independent of the file profile. [Feedback for
interfaces](../feedback/ATF_Speech_Interface_Feedback.md) keeps samples open for physical microphone and
APK.
