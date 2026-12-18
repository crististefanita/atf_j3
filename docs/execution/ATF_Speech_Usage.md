<a id="atf-speech--un-fișier-către-text"></a>
# Transcribe a local file with ATF Speech

<a id="pe-scurt"></a>
## In short

On Windows x64, run the PowerShell launcher with JDK 21, Maven and an external Whisper profile. It accepts English WAV, MP3 and MP4, writes a UTF-8 transcript, and can also write operational JSON and an Extent report. MP3 and MP4 require a media profile.

<a id="pregătire-explicită"></a>
## Prepare the runtime

Prepare a fresh directory outside the checkout, or reuse existing profiles. The preparation command verifies whisper.cpp 1.9.5, the base.en model and Silero VAD 6.2.0. With `-WithMedia`, it also prepares FFmpeg 8.1.2.

~~~powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination "$env:LOCALAPPDATA\ATF\speech" -WithMedia
~~~

If native processing stalls with the default package on Windows, prepare the verified Windows x64 compatibility release in a fresh directory. It uses the same base.en and Silero VAD model files. Pass the new `runtime.yaml` explicitly to the launcher.

~~~powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination 'C:\ATF-runtime\speech-compat' -WhisperVersion 1.8.6 -WithMedia
~~~

Use the optional `Dialogue` profile to compare wider VAD windows on clips with
short replies separated by pauses. Both profiles use the same pinned `base.en`
model. The dialogue settings for Silero 6.2.0 use a detection
threshold of 0.30, a minimum speech duration of 80 ms, a minimum silence
duration of 4,000 ms and 1,000 ms of speech padding. Select the generated
`runtime.yaml` through `-Configuration`.

~~~powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination 'C:\ATF-runtime\speech-dialogue' -WhisperVersion 1.8.6 -Profile Dialogue
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\Audio\dialogue.wav' -Configuration 'C:\ATF-runtime\speech-dialogue\runtime.yaml' -Metadata -Report
~~~

The generated configuration records the model hash and VAD settings. Compare
both profiles on the same fixtures. [Dialogue replay checks](ATF_Speech_Testing.md#dialogue-replay)

<a id="transcriere"></a>
## Transcribe a file

~~~powershell
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\Audio\sample.mp4'
~~~

<details>
<summary><strong>Use explicit profiles and request metadata and a report</strong></summary>

~~~powershell
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\Audio\sample.mp4' -Configuration 'C:\ATF-runtime\speech\runtime.yaml' -MediaConfiguration 'C:\ATF-runtime\speech\media.yaml' -Metadata -Report
~~~

</details>

| Choice | Result |
| --- | --- |
| Default or `-Output` | `sample.txt` beside the input by default. An explicit path requires an existing parent directory and a fresh destination. |
| `-Metadata` / `-Report` | `sample.speech.json` and `sample.extent.html` beside the selected TXT, with the same base name. |
| `ATF_SPEECH_CONFIG` / `ATF_SPEECH_MEDIA_CONFIG` | Select existing profiles. Explicit parameters take precedence. |
| `-PrepareRuntime -RuntimeDestination` | Prepare runtime and media profiles in the specified fresh external directory before transcription. |

The launcher checks destinations before building or starting inference. It copies the reactor declared by the root POM and its build inputs into a fresh temporary directory. Maven builds the application and its runtime dependencies there. The launcher passes the Java command a versioned UTF-8 JSON request so Unicode paths survive the Windows console code page. [Launcher](../../tools/speech/Transcribe-Speech.ps1) · [Build staging](../../tools/speech/SpeechBuildWorkspace.ps1)

<a id="traseu-și-audit"></a>
<a id="trail-and-audit"></a>
## Read the results

| Console field or artifact | What it confirms |
| --- | --- |
| `TRANSCRIPT_PATH` | The UTF-8 TXT is ready at this absolute path. |
| `METADATA_PATH` | The requested operational JSON is ready. Schema 2 retains the original input, canonical PCM, engine, VAD, segments and timing. |
| `ATF_REPORT_PATH` | The optional Extent report closed successfully. It describes the run as INFO. |
| `RESULT_TEXT` and `OBSERVED_PROBLEMS` | The complete text and its interpretation after all requested outputs succeed. |
| **TRANSCRIPTION_FAILED** | A requested stage failed. Paths already printed still identify completed outputs. Keep the diagnostics directory and choose fresh destinations if you retry. |

Extent includes the original runtime probe and inference stdout and stderr with their file hashes. If a native process fails or reaches its deadline, inspect the bounded stream logs in the diagnostic directory from the error. A successful no-speech result writes a zero-byte TXT, an empty transcript in JSON and an operational INFO report. [Corpus publication check](ATF_Speech_Testing.md#operational-corpus-proof)

The source and canonical WAV have separate hashes. With FFmpeg, conversion selects the first audio track without trimming it to fit the budget. Segment timestamps refer to the canonical WAV. Preparation and recognition timing includes model loading and excludes output writing. The independent acceptance receipt has schema 3 and evaluates the full transcript against a reference. [Media evidence](../../atf-speech/src/main/java/atf/speech/media/LocalMediaPreparation.java) · [Timing and WER](../handbook/Quality.md)

<a id="ce-urmează"></a>
<a id="whats-next"></a>
## Limits and related routes

The profile bounds input size, audio duration and execution time. For partial text and verified STOP, use the separate live route. [Live sources](ATF_Speech_Source_Workflows.md) · [Testing](ATF_Speech_Testing.md) · [Operational feedback](../feedback/ATF_Speech_Usability_Feedback.md)

## Explicit live Windows sources

Use `LiveSpeechCommand <capture.yaml> <sherpa.yaml>` with the resolved Java runtime classpath and external work directories. Choose **MICROPHONE** or a separate **SYSTEM_LOOPBACK** profile. Wait for **Capturing** before speaking. Enter requests STOP and drain. EOF and shutdown cancel the session. A verified stop prints the TXT path and marks the result **ASR_UNVERIFIED**. [Device profiles and controls](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
