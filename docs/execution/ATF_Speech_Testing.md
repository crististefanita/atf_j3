<a id="ghid-de-testare-speech-lab"></a>
# Speech Lab testing guide

<a id="pe-scurt"></a>
## Overview

Use the [strategy](ATF_Speech_Testing_Strategy.md) to choose the test level,
the [matrix](#detailed-module--test-level-matrix) to identify the module,
and the [selections](#selections-by-evidence-source) to run the check.
The [implementation journal](ATF_Speech_Implementation_Journal.md) records execution evidence.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Fixture["Fixture / reference"] --> Case["Class, suite or script"]
    Case --> Native["JUnit / TAP / script verdict"]
    Case -->|JUnit component and E2E| Audit["Test Kit assertions"]
    Audit --> Report["Extent HTML"]
    Case -->|when the check produces it| Receipt["Raw receipt"]
    Native --> Review["Reconcile evidence from the same run"]
    Report --> Review
    Receipt --> Review
```

<details>
<summary><strong>Legend — from selection to evidence</strong></summary>

- The native runner determines the execution verdict.
- For audited Speech component and E2E tests, Extent presents the comparisons from `TEST BODY`.
- The raw receipt retains available fields such as the PCM identity, full text and reference. Link it to the verdict of the same run.

</details>

<details>
<summary><strong>References — selection and audit</strong></summary>

- [Reporting contract](../../atf-test-speech/README.md#extent-and-receipt-contract)
- [J3 governance rules](../../atf-tests/README.md)
- [Physical capture checks](../audio/ATF_Speech_Device_Capture.md)

</details>

<a id="diagnostic-script-evidence"></a>
## Running the Windows diagnostic fixtures

Run this selection from an isolated Windows stage. The explicit PowerShell
property enables the controlled host and guest fixtures, which use synthetic
inputs. The Windows PowerShell 5.1 parser check validates syntax separately.

```powershell
$diagnosticShell = (Get-Process -Id $PID).Path
mvn -B -ntp -pl atf-tests -am `
    '-Dtest=DiagnosticScriptInvocationTest,SpeechDiagnosticScriptsTest' `
    "-Datf.speech.diagnostics.powershell=$diagnosticShell" `
    '-Dsurefire.failIfNoSpecifiedTests=false' test
```

On failure, the assertion points to `failure.json`. Set
`atf.speech.diagnostics.evidenceDirectory` to an external output directory or
use the default `atf-tests/target/speech-diagnostic-evidence`. The receipt
records budgets, elapsed time, the process outcome, observed descendants and
hashes for retained logs. Log copies are limited to 64 KiB each with explicit
truncation. [Diagnostic feedback](../feedback/ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence)

<a id="explicit-windows-qualification"></a>
### Qualifying the installed Windows tools

Use an already permitted 64-bit PowerShell. The selector check queries the installed WPR and retains the two native outcomes and their stream hashes. For the load sample, use the PID of a launcher running the selected Maven reactor, start sampling once Maven is building, and allow all samples to overlap. Record the reactor command and log alongside the receipts. Use fresh external output directories.

```powershell
$evidenceRoot = Join-Path $env:TEMP ("j3-qualification-" + [guid]::NewGuid().ToString("N"))
./atf-tests/src/test/powershell/Test-SpeechWprProfile.ps1 -Destination (Join-Path $evidenceRoot 'wpr')
./atf-tests/src/test/powershell/Measure-SpeechDiagnosticStartup.ps1 -Destination (Join-Path $evidenceRoot 'baseline') -Samples 8
$reactorProcessId = Read-Host 'PID of the active Maven launcher'
./atf-tests/src/test/powershell/Measure-SpeechDiagnosticStartup.ps1 -Destination (Join-Path $evidenceRoot 'loaded') -Samples 8 -ReactorProcessId $reactorProcessId
```

Startup runs use fresh child processes and the native runner from the controlled fixture. The measurements retain same-host monotonic ticks for runner entry, child entry, write completion and runner return. Filesystem caches are shared. The fixture stays at unit level and publishes no component HTML. [Qualification record](ATF_Speech_Implementation_Journal.md#diagnostic-startup-and-wpr)

<a id="detailed-module--test-level-matrix"></a>
<a id="matrice-detaliată-modul--nivel-de-testare"></a>
## Detailed module and test-level matrix

A check mark identifies a level declared in executable sources. A dash indicates a level without a declaration. The [reactor POM](../../pom.xml) defines the modules, and native reports show which checks ran.

| Maven module | Unit | Component | Integration | E2E | Main verification boundary |
|---|:---:|:---:|:---:|:---:|---|
| [`atf-validation`](../../atf-validation/pom.xml) | ✅ | ✅ | — | — | Validation rules and independent expectations. |
| [`atf-speech`](../../atf-speech/pom.xml) | ✅ | — | — | — | Audio contracts, evaluation and isolated ASR adapters. |
| [`atf-test-speech`](../../atf-test-speech/pom.xml) | ✅ | ✅ | ✅ | ✅ | Acceptance for audio files, corpora, adapters and native processes. |
| [`atf-tests`](../../atf-tests/pom.xml) | ✅ | ✅ | — | — | Source, configuration and library provenance governance. |

For classes without a declared level, use the test inventory's classification. Record the explicit selection and its declared level separately.
The [native witness profile](../../config/atf-native-test-matrix.json) names an executable case for each checked cell. For the integration suite, the witness is a selected member of [SpeechFileComponentSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileComponentSuite.java).

The [native witness profile](../../config/atf-native-test-matrix.json) names an executable case for each checked cell. For the integration suite, the witness is a selected member of [SpeechFileComponentSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileComponentSuite.java).

<a id="selecții-după-sursa-dovezii"></a>
## Selections by evidence source

| Objective | Selection | Input and evidence |
|---|---|---|
| PCM preparation and rejection | [SpeechFileComponentSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileComponentSuite.java) | WAV and local controls with no model. JUnit and Extent audit. |
| Web HTTP | [SpeechWebComponentSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechWebComponentSuite.java) | Local server, injected engine, HTTP responses and session state. |
| Web text and controller | [Node tests](../../atf-test-speech/src/test/js) | Controlled punctuation, PARTIAL, interruption and Stop/Clear events. TAP verdict. |
| Browser interface | [Headless checks](#paced-live-dialogue-and-web-interruptions) | Mock UI regression. Pinned WAV and Sherpa WASM for paced audio. |
| Reference corpora | [Film corpora](#film-dialogue-and-wasm-receipts) · [LibriSpeech](#public-librispeech-references) | Source, cues, windows and local PCM. Inference uses explicit selections. |
| File through a real engine | [SpeechFileE2eSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileE2eSuite.java) | Prepared Whisper profile, full transcript and WER against an independent reference. |
| Windows capture | [LiveCaptureSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/capture/LiveCaptureSuite.java) | Explicit device opt-in. PCM transport and acoustic quality have separate verdicts. |
| Android | [APK check](../architecture/ATF_Speech_Interfaces.md#aplicația-android) | Artifact identity, permissions, capture and saving locally. |
| Project rules and review | [Governance](../../atf-tests/README.md), [RAG](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare) | Structure, provenance and citations. Each selected check owns its execution verdict. |

<a id="componente-și-lansare-individuală"></a>
## Components and individual selections

Prepare an [isolated staging directory](ATF_Build_And_Execution_Safety.md) with JDK 21 and Maven. Run from the checkout root and give each execution a fresh report directory.

<details>
<summary><strong>Commands — component, suite and Markdown governance</strong></summary>

```powershell
$run = Join-Path $env:TEMP ("j3-speech-" + [guid]::NewGuid().ToString("N"))
$mavenCache = Join-Path $run 'maven'
$report = Join-Path $run 'extent'
mvn -B -ntp -pl atf-test-speech -am "-Dmaven.repo.local=$mavenCache" `
    '-Dtest=SpeechFileComponentSuite' '-Dsurefire.failIfNoSpecifiedTests=false' `
    "-Datf.speech.report.directory=$report" test
```

```powershell
mvn -B -ntp -pl atf-tests -am "-Dmaven.repo.local=$mavenCache" `
    '-Dtest=SpeechWorkspaceGovernanceTest#localDocumentationLinksResolve,MarkdownAnchorRulesTest,MarkdownStructureRulesTest,SpeechBuildFactsTest,ProjectReferenceGovernanceTest' `
    '-Dsurefire.failIfNoSpecifiedTests=false' test
```

For an individual class, select `PcmFileComponentTest`, `SpeechBootstrapComponentTest` or `CanonicalPreparationComponentTest`. Append `#methodName` for a single case. Suites use `atf.test.run.scope=suite` and execute serially. Classes share the report owner and each parameterized invocation owns its observedion.

</details>

<a id="selecție-și-raport-pentru-rag"></a>
## RAG selection and reporting

For a change to an interface, test or contract, start with the [RAG matrix](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare). The CLI selects the section and its check. The JUnit component recomputes the citation hash and line range, and Extent displays the comparisons. The Web or Android check produces its own platform verdict.

<a id="dialoguri-de-film-și-recepții-wasm"></a>
<a id="impact-caption-corpus"></a>
## Film dialogue and WASM receipts

`FilmDialogueCorpusComponentTest` checks the SRT reference, five Tears of Steel
WAV files, cues and annotations without a model, network or device.
See [FilmDialogueComponentSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/FilmDialogueComponentSuite.java)
for the selected film corpora. The [journal](ATF_Speech_Implementation_Journal.md#2026-11-19--sprite-fright-cinci-probe-de-dialog-en)
records the 16- and 25-case selections. The opt-in
`FilmDialogueInferenceEvidenceComponentTest` reads fresh receipts from the
production WebAssembly worker with a pre-provisioned site and model.
Use an isolated stage and a fresh external report directory.

```powershell
node --test atf-test-speech/src/test/js/speech-text.test.mjs atf-test-speech/src/test/js/browser-session.test.mjs
mvn -B -pl atf-test-speech -am "-Dtest=FilmDialogueComponentSuite,CaptionReferenceComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.report.directory=C:/TEMP/j3-film-component" test
mvn -B -pl atf-test-speech -am "-Dtest=FilmDialogueComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.report.directory=C:/TEMP/j3-film-suite" test
mvn -B -pl atf-test-speech -am "-Dtest=FilmDialogueInferenceEvidenceComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.film.receipts=C:/ATF-runtime/tears-of-steel/receipts" "-Datf.speech.film.site=C:/ATF-runtime/speech-site" "-Datf.speech.report.directory=C:/TEMP/j3-film-inference" test
mvn -B -pl atf-test-speech -am "-Dtest=WhisperCppDialogueInferenceEvidenceComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.whisper.receipts=C:/ATF-runtime/elephants-dream/whisper-cpp-receipts" "-Datf.speech.report.directory=C:/TEMP/j3-whisper-dialogue" test
```

The Node checks inject expected text into the session to verify joins at
`;`, `...` and `-` and preserve boundaries after `?`. The opt-in inference
check reconciles WAV hash, site manifest, acknowledged samples, revisions,
STOP, TXT and strict WER. Score complete windows against the 0.20 threshold.
Keep an open-ended line without a complete reference unscored. Maven reports
a nonzero exit on a failed assertion, and Extent retains the verdict and
full text. Provisional speaker annotations need separate diarization evidence.

`WhisperCppDialogueInferenceEvidenceComponentTest` is diagnostic. Its receipts
pin the engine, model and executable hashes. The journal preserves the four
observed FAIL verdicts at 0.20 and the separate WASM evidence.

<a id="dialog-live-ritmat-și-întreruperi-web"></a>
<a id="impact-web-interruptions"></a>
## Paced live dialogue and Web interruptions

<a id="verificarea-pentru-stop-și-clear-text"></a>
<a id="impact-stop-and-clear"></a>
### Stop and Clear text checks

| Level | Check | Evidence |
|---|---|---|
| Node component | `microphone-clear.test.mjs` | Protected PARTIAL text, STOP with final text, TXT URL revocation and a subsequent session clear of deleted text. |
| HTTP component | `SpeechWebComponentTest#placesClearTextBelowTheLiveTranscript` | Textarea and toolbar order, native button and distinct Stop/Clear identities. |
| Headless UI | `browser-clear-sanity.cjs` | Layout at 320/390/1180 px, keyboard access, identical TXT and retention of the saved file. |
| RAG | `speech-review.mjs --changed` for the Web controller | Section citation and browser check selection, including SHA-256 and line range. |

The general `browser-microphone-sanity.cjs` check uses a mock backend.
`browser-clear-sanity.cjs` feeds Chromium a controlled WAV. Physical microphone
and WER checks have separate selections. [RAG selection and audit](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare)

The opt-in `browser-wasm-sanity.cjs` feeds a pinned WAV at capture speed through
Chromium's test device, AudioWorklet and the real Sherpa WASM worker. Keep the
reference manifest, PCM frames, revisions, STOP and TXT. Verify the export
before asserting WER so that a quality failure preserves the technical evidence.

| Check | Evidence |
|---|---|
| `wasm-evidence.test.mjs` | Gaps, overlaps, replay, final frame length and PCM acknowledgment. WER uses the Java whitespace rule and preserves punctuation. |
| `microphone-interruption.test.mjs` | Ended track or saturated queue, then a valid session. Partial words remain visible after rejection and stay out of subsequent TXT. |
| Paced browser | Same WAV at control level and PCM gain 0.02, with browser playback muted. |
| VM microphone | Windows playback at 2% and real input have separate measurements from PCM gain. Check playback completion and acoustic routing before WER. |

The browser check produces JSON, PCM, screenshots and TXT when FINAL is
available. To capture video, set `ATF_WASM_VIDEO=true` and provision Playwright's
FFmpeg binary. [Web feedback](../feedback/ATF_Speech_Interface_Feedback.md)

<a id="referințe-publice-librispeech"></a>
## Public LibriSpeech references

`LibriSpeechComponentSuite` checks six pinned WAV files and public references
without a network or model. The opt-in `LibriSpeechInferenceEvidenceComponentTest`
reads complete transcripts and receipts produced by the WASM worker and applies
the strict WER threshold of 0.15.
```powershell
mvn -B -pl atf-test-speech -am "-Dtest=LibriSpeechComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.report.directory=C:/TEMP/j3-librispeech-component" test
mvn -B -pl atf-test-speech -am "-Dtest=LibriSpeechInferenceEvidenceComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.librispeech.receipts=C:/ATF-runtime/librispeech/receipts" "-Datf.speech.librispeech.site=C:/ATF-runtime/speech-site" "-Datf.speech.report.directory=C:/TEMP/j3-librispeech-inference" test
```
The development selection fixes three independent speakers from each validation
split before inference. The [reference study](../assessment/ATF_Speech_Reference_Study.md)
records the source revision, individual scores, substitutions and overall WER.
Receipt STOP timing is diagnostic. Microphone, dialogue and spontaneous speech
quality require their own evidence.

<a id="inferență-reală-explicită"></a>
<a id="impact-real-inference"></a>
## Opt in to real inference

[Prepare the external profile](ATF_Speech_Usage.md), then select the engine.

```powershell
mvn -B "-Dtest=SpeechFileE2eSuite,SpeechSilenceGuardComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.native=true" "-Datf.speech.config=C:/ATF-runtime/runtime.yaml" "-Datf.speech.report.directory=C:/TEMP/j3-native" test
```

For media, add `atf.speech.media=true`, `atf.speech.media.config` and `atf.speech.media.inputs`. The input directory is an external corpus containing MP4, MP3 and stereo derived from the synthetic prompt, video without audio and a corrupt MP4. Use independent reference material and keep private files out of expected data and automatic reference generation.

IntelliJ can select the same classes. Use the same properties in VM options and retain JDK 21, the Maven classpath and the module working directory. Default tests run without provisioning models or a microphone.

<a id="matricea-observată"></a>
## Observed matrix

The FAIL control requires native execution. From the isolated stage, prepare the external profile and opt in to native execution.

```powershell
mvn -B "-Dtest=SpeechWrongReferenceProbe,SpeechAbortProbe" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.native=true" "-Datf.speech.config=C:/ATF-runtime/runtime.yaml" "-Datf.speech.report.directory=C:/TEMP/j3-controls" test
```

Expect **1 FAIL, 1 SKIP, zero ERROR and a nonzero Maven exit code**. Without `atf.speech.native=true`, the reference check records SKIP and the build can pass before checking failure preservation. Add `-Datf.speech.report.renderer=FALLBACK` to repeat on the fallback renderer. An opt-in skip provides a native selection diagnostic.

The J7 validation, profile, media and WER matrix checked Extent and fallback separately.

| Selection | Cases per renderer | Result |
|---|---:|---|
| Deterministic component suite with three classes | 11 | PASS, one aggregated HTML report |
| Individual native component | 2 | PASS |
| Individual media component | 6 | PASS |
| Audio E2E suite | 6 | PASS |
| Individual media E2E | 1 | PASS |
| Deliberately wrong reference | 1 | FAIL with the cause and transcript visible |
| Controlled abort | 1 | SKIP with no ASR result |

The nominal cases produced **26 PASS per renderer** across five HTML reports. The two negative controls retain their original verdicts separately. Each report owner uses a fresh name and prints `ATF_REPORT_PATH=` after a successful close.

The operational check uses an MP4 generated from the corpus, filenames with spaces, diacritics and CJK characters, implicit TXT beside the source and an explicit output path. The JSON request and UTF-8 console are verified independently. An existing output is rejected.

<a id="operational-corpus-proof"></a>
### Corpus publication check

Use an external copy of the pinned WAV and a fresh output directory. Run the file launcher with `-Metadata -Report` and a prepared runtime. Compare the input and canonical PCM hashes, the UTF-8 TXT bytes and the JSON schema 2 transcript. In Extent, check the complete text, the INFO status and the hashes of the linked native logs. For an MP4 derived from a corpus WAV, compare the original media and canonical PCM identities independently.

Evaluate WER against the existing reference with the project normalizer. For an empty reference, inspect insertions because WER has no denominator. Keep output publication and word accuracy in the run record. [Observed corpus results](ATF_Speech_Implementation_Journal.md#native-file-corpus-evidence) · [File command](ATF_Speech_Usage.md)

<a id="dialogue-replay"></a>
### Dialogue checks and native replay

Run the component checks with the Maven cache and report directory from the
isolated stage. The settings and parser checks exercise the native arguments
and a reply after a gap. The Elephants Dream component binds each fixed WAV to
its published captions. Its controlled late-reply case checks full text and
source-relative offsets in JSON while preserving the strict WER failure.
These checks require no Whisper model or audio device. [Stage setup](#componente-și-lansare-individuală)

```powershell
mvn -B -ntp -pl atf-test-speech -am "-Dmaven.repo.local=$mavenCache" `
    '-Dtest=WhisperSettingsTest,WhisperJsonTest,ElephantsDreamDialogueCorpusComponentTest' `
    '-Dsurefire.failIfNoSpecifiedTests=false' "-Datf.speech.report.directory=$report" test
```

For native replay, pass `-Configuration` explicitly and run the file publication
check on the four pinned Elephants Dream WAVs, the two non-overlapping AMI
handoffs, silence and noise.
Retain the source and profile hashes, TXT, operational JSON, Extent report,
native JSON and logs for each case. Use the VAD ranges in stderr and the native
offsets to trace missing replies. Record the publication outcome and score
substitutions, deletions and insertions against the fixed references at their
declared 20% WER limit. Check insertions on the empty-reference controls.
[Profile setup](ATF_Speech_Usage.md#pregătire-explicită) ·
[File publication check](#operational-corpus-proof) ·
[Elephants Dream manifest](../../atf-test-speech/src/test/resources/captions/elephants-dream-dialogue.json) ·
[AMI manifest](../../atf-test-speech/src/test/resources/captions/ami/es2002a-development.json)

<a id="randare-și-limite"></a>
## Rendering and scope

J0's permanent regression checks two distinct invocations, escaping, redaction, the 240-character preview, neutral states and preservation of FAIL. The browser check covers nested disclosure, Enter/Space, End to the last row, and separation of alpha and beta. The glyph fix applies to the summary of its own disclosure. Bulk expand opens the semantic tree while preserving local evidence state.

J3 verifies fresh Extent and fallback artifacts, composition, original metadata and links to raw evidence. J3 report bodies have a 12,000-character budget. Fields and assertions retain their 240-character limit. Evaluation uses the full reference and raw result.

The smoke check covers its selected inputs. General accuracy, repeated stability, music, weak independent voices, long files and microphone input require separate evidence. Cold timings include startup. WAV output does not preserve a reverse mapping to video PTS.

<a id="comparații-pentru-timp-real"></a>
## Real-time comparisons

The [streaming protocol](../assessment/ATF_Speech_Streaming_Decision.md#protocol-de-comparație-reutilizabil) separates accelerated and paced replay. Pin the corpus and references before inference. A final result after the entire file has been submitted covers that process boundary. Live latency measures emission, backlog and flush with paced input and a running clock.

Keep external comparison harnesses in the isolated stage until the engine and port are selected. Integrated JUnit and Extent evidence is required for STREAM-02. The [journal](ATF_Speech_Implementation_Journal.md) records clip counts, repetitions, negative results and evidence paths.

[Corpus](../../atf-test-speech/src/test/resources/audio/README.md) ·
[Journal](ATF_Speech_Implementation_Journal.md) · [Feedback](../feedback/README.md).

<a id="reacceptanță-focalizată-pe-j8"></a>
## Focused Reporting J8 requalification

The historical Reporting J8 checkpoint used the JAR/POM pair delivered by J0. One canonical component and one MP4 E2E ran for each renderer, with four PASS outcomes in four HTML reports, WER 0.10 and a threshold of 0.15.

- Browser. All four Speech reports, including comparisons through the last row and nested evidence.
- Synthetic API. Forty HTML reports with column, value, verdict and 240-character preview checks and mutation controls.
- Fallback API. Initially collapsed disclosure, Enter/Space, four comparisons and a WARNING on the MIME row, independent of the three PASS outcomes.
- Governance. Twenty-two checks, including fifteen inventory regressions. Anchor admission and method behavior have separate checks.

The J7 matrix remains the historical record for its selection. The J8 subset covers the cases above. The [journal](ATF_Speech_Implementation_Journal.md) retains logs, hashes and raw evidence retention details.

<a id="prototip-sherpa-explicit"></a>
## Opt in to the Sherpa prototype

The [profile and Maven/IntelliJ commands](../assessment/ATF_Speech_Sherpa_Prototype.md#run-quality-and-latency-separately) specify `atf.speech.sherpa=true` and `atf.speech.sherpa.config` separately from the Whisper opt-in. `SherpaSessionComponentTest` has four native lifecycle and latency cases. `SherpaFileE2eSuite` uses the same six references and thresholds. Default tests cover the protocol and configuration without JNI or models.

The three synthetic variants retain their quality FAIL verdicts. For the full selection, Maven must exit nonzero and both Extent and fallback must show those failures. Paced replay measures the queue from the availability of the last sample. The 1,000 ms smoke budget is fixed before the run and applies to that smoke check.

<a id="streaming-media-locală"></a>
## Local media streaming

`StreamingMediaSuite` has eleven technical cases and two quality gates covering eight formats, a real partial before decoder exit, two rejections and MP3/MP4 with the original references and thresholds. Use `atf.speech.media.streaming=true` with the Sherpa and FFmpeg profiles and an external manifest. The [prototype guide](../assessment/ATF_Speech_Sherpa_Prototype.md#incremental-conversion-of-local-media) lists the Maven and IntelliJ commands. Classes can also be selected individually.

ASR quality FAIL stays FAIL in both renderers even when PCM integrity and decoding pass. Unit checks with a fake Java process exercise the protocol and cleanup. Real inference and audio conversion have separate checks.

<a id="control-negativ-pentru-auditul-corpului"></a>
## Negative control for the audited test body

Run from the isolated stage with the same pinned Whisper profile used for acceptance.

```powershell
mvn -B -ntp "-Dtest=SpeechMissingAssertionProbe" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.native=true" "-Datf.speech.config=C:/ATF-runtime/runtime.yaml" "-Datf.speech.report.directory=C:/TEMP/j3-missing" test
```

Expect **one FAIL, zero ERROR/SKIP and a nonzero exit code**. The report shows the transcript and actual evaluation beside the structural comparison. The expected minimum is one evaluated comparison, and the actual count is zero. Repeat with `-Datf.speech.report.renderer=FALLBACK`. The probe is opt-in. The model-free `SpeechAssertionRequirementTest` also checks handlers, templates and the 240-character preview in both HTML renderers.

<a id="regresia-de-calitate-sherpa"></a>
## Sherpa quality regression

Run `SherpaSessionComponentTest,SherpaFileE2eSuite,StreamingMediaSuite` using the profile explicitly produced by `Prepare-SherpaRuntime.ps1`. Repeat with Extent and fallback for 23 native PASS cases per renderer. A SKIP records an omitted check. The historical schema 1 profile remains readable and reproduces five FAIL outcomes out of eight quality cases, with zero ERROR at the original threshold. Show raw evidence and formatting separately from WER and `TEST BODY` assertions.

## Holdout EdAcc V1

The [holdout guide](../audio/ATF_Speech_Holdout.md) defines the preregistered selection, license, references, conditions and results. `SpeechHoldoutSuite` has 102 scenarios comprising five component and cadence checks, 96 audio cases and a derived summary. See the [consumer guide](../../atf-test-speech/README.md#holdout-en-explicit) for opt-ins and ownership.

Run `Invoke-SpeechHoldout.ps1` explained with the reactor debuted in the POM, the libraries in `lib` and
private staging and Maven cache. It attenps both renderers and preserves the nonzero exit code on quality
FAIL. The execution plays keeps the first native run and any time on later runs.

The long transcript check covers the 240-character preview and access to the last character in the published body. WER uses the independent reference and full transcript. The [EdAcc V1 witness](ATF_Speech_Implementation_Journal.md#2026-11-01--edacc-v1-micro-wer-și-surse-reale) retains the native transcript and quality verdict.

## Explicit device matrix

Select `LiveCaptureSuite` using the [WASAPI capture guide](../audio/ATF_Speech_Device_Capture.md).
It owns microphone and loopback profiles, controlled playback opt-in and separate
verdicts for capture and Sherpa.

Read the executed case count and FAIL, ERROR and SKIP totals. The Maven option
`surefire.failIfNoSpecifiedTests=false` lets upstream modules continue when they
lack the selected class. Confirm the target selection explicitly and retain its
log. Unit checks inject a worker or use a controlled process. Capture is opt-in.

<a id="audit-sursă-și-control-independent"></a>
## Source audit and independent control

The [reference study](../assessment/ATF_Speech_Reference_Study.md) defines the opt-ins and limits. `SpeechStudyAuditSuite` groups three V1 audits and two partition contracts without inference. `SpeechReferenceControlComponentTest` separately runs three EOF variants of JFK at threshold 0.15. The 94 V1 failures retain their original verdicts.

`SpeechStudyE2eTest` uses the original references and thresholds. V2 requires the candidate release and references before running the engine. Binding a fixture DTO verifies the fixture contract. An engine startup failure or incomplete corpus prevents acceptance. The summary records expected, evaluated and missing counts.
