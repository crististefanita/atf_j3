<a id="atf-speech--jurnal-de-implementare-și-reconciliere"></a>
# ATF Speech — implementation and reconciliation log

<a id="pe-scurt"></a>
## In short

The log keeps decisions and evidence of increments. Stable contracts belong to README owners; active gaps
belong to [feedbackui](../feedback/README.md). No fixture PASS closes real ASR.

<a id="diagnostic-startup-and-wpr"></a>
## 2026-12-26 — Windows diagnostic qualification

On Windows 10.0.26300 (four logical processors, PowerShell 7.7.0), each sample
launched a fresh process with the controlled literal argument. The loaded run
overlapped the selected `mvn -pl atf-tests -am` reactor for every sample.
Times below summarize completed samples, using a shared monotonic clock.

| Condition | Completed / attempted | Startup median and range (s) | Write median and range (ms) |
| --- | ---: | --- | --- |
| Baseline | 7 / 8 | 2.533 (1.179–4.895) | 28.847 (17.373–61.132) |
| Maven reactor | 8 / 8 | 1.763 (0.969–4.837) | 10.218 (5.666–41.258) |

An earlier series overlapping Maven and an Android build completed four of
five samples before reaching the 10-second native wait. Startup reached
9.066 s among completed samples. The later baseline also hit that wait once,
without a child output file or timestamps. Startup dominated completed samples.
These runs establish phase costs and retain both timeout observations. The
condition order and variable background activity limit any load effect claim.

WPR 10.0.26100.9818 returned 0 for `ATFJ3Host.Light` and
`0xc5600611` for `ATFJ3Host.Light.Memory`. The accepted response identifies
the XML profile `ATFJ3Host.Light.Memory`. Both calls used
`-profiledetails`, and the plan rendered the profile without starting ETW.
The selected reactor passed 92 tests. Its Windows fixture passed 64 checks,
including the production start selector. Both explicit scripts also parsed
with Windows PowerShell 5.1. [Reproduction](ATF_Speech_Testing.md#explicit-windows-qualification)

Raw receipts and streams are outside Git under `qualification-retention-83090b0`
in staging. Receipt SHA-256 values follow.

| Receipt | SHA-256 |
| --- | --- |
| `controlled/baseline/startup.json` | `0b73630234e623ab22bc63400b192a8ed656385b3471c1bad370862abc7fc219` |
| `controlled/loaded/startup.json` | `3f500ca360a5422165f2ff3381c3e23f542b199dcf4c075431229253ac572961` |
| `controlled/reactor.log` | `23aeb2ac0d8e229564a246f65097942ad9a2bc74cf85666e14ff70fcb274b8a2` |
| `startup-reactor-live/startup.json` | `1549b0b82f7bc4710520e6072271163e8db60008084c067998b7f82886c54ad3` |
| `wpr-read-only/wpr-profile.json` | `716c425811bcd54234f618ff0fad3fcaf00f92bb5bc3f6bb9c1cb5c3bf91ecf1` |

<a id="qualification-and-retention"></a>
### Retention and Android preview

The current tree holds the reports policy and source fixtures. The historical
Reporting j34 receipt is linked from [library provenance](../../library-provenance.json).

`artifacts/` contains its 289-byte policy README. The two superseded
Reporting j34 files removed from the current tree totaled 1,891 bytes.
Published history retains the original receipt.

The RAG review selected the [Android route](../architecture/ATF_Speech_Interfaces.md#impact-android-install)
for the manifest and activity, with both paths covered. Gradle 9.6.1 and SDK 36
rebuilt `app-debug.apk` (883,664 bytes). `apksigner` verified both the locally
signed debug candidate and the published preview. Both declare
`ro.atf.speech.android`. The [Android preview](https://github.com/crististefanita/atf_j3/releases/tag/android-v0.1.0)
contains the signed APK and its SHA-256 sidecar. The downloaded 656,701-byte
APK matched both the sidecar and the CI pin
`dc66494f0a1790bc2ae26ed7c4042f8e6234656a3e0c9d46fcd9d1b0ecca7bad`.
This local check covers build, signature and package identity. The
[Android sanity job](../../.github/workflows/speech-android.yml) owns emulator
launch and hosted-shell acceptance. The RAG result, debug APK and signature
logs are under `qualification-retention-83090b0` in staging. The
`android-preview/qualification.json` SHA-256 is
`cff258295dac33a66aad6d5711ea307eb3b14e100dd187a099ce8958cb75bf94`.

<a id="diagnostic-failures-and-report-categories"></a>
## 2026-12-26 — Diagnostic failures and report categories

The Windows selection passed four JUnit tests, including the opt-in
PowerShell contract with 63 controlled checks. A deliberately failing child
left a receipt whose bounded stream copies and SHA-256 values were checked
after removing its work directory. A separate wrapper-timeout case verified
that the observed child terminated and that the receipt recorded its PID.

PowerShell records each child phase before calling it and retains the
completed result before the next assertion. Native exit 7 and native
timeout retain distinct outcomes. The
[follow-up qualification](#diagnostic-startup-and-wpr) covers startup
under reactor load and the installed WPR selector.
[Diagnostic feedback](../feedback/ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence)

A Windows PowerShell 5.1 rerun found a wrapper log still open during JUnit
cleanup. The wrapper now drains stdout and stderr into bounded buffers and
owns writing and closing the log files.

Five reporting tests passed. In the browser, Extent and fallback displayed
`Component assertions` and `E2E assertions` on their respective fixtures.
Expanding the E2E step exposed the same expected value, actual value and
failure verdict in both reports. The fixtures exercise report composition.

The isolated run under `diagnostics-33b4a3b7` retains the JUnit results
and HTML. The SHA-256 of `focused-tests.log` is `6dba6e5f52b9608a06decaf11da423ada9f1d79d0801d093391b431e2132fb38`.

<a id="process-and-report-checks"></a>
## 2026-12-20 — Process output and canonical report checks

The five structured-output tests cover creation and growth at exit, an
exact 64-byte result with exit codes 0 and 7, and a diagnostic write failure.
An overrun preserves `OUTPUT_LIMIT` and the diagnostic error is suppressed.
The byte checks sample the file during polling and after the child exits and
its streams are drained. [Engine feedback](../feedback/ATF_Speech_Engine_Feedback.md#speech-process-boundary-03--terminal-structured-output-budget)

The canonical report now displays the full-path equality verdict under a
stable label. The two HTML renderers show concise boolean values and flag a
copy with the same filename under a different directory. The positive case
keeps full context in the preparation disclosure. Four consumer checks passed,
including the existing 240-character preview regression.
[Report feedback](../feedback/ATF_Speech_Usability_Feedback.md#speech-report-tmp-context-17--stable-reader-context-in-component-comparisons)

The local run in `target/feedback-triage-a416b90d` retains Surefire results,
the Extent and fallback HTML, and `focused-tests.log` with SHA-256
`5c55b5b4866860926eaab8f5d3738baad05a970c7aa0519270d3541745f4de93`.

<a id="native-file-corpus-evidence"></a>
## Native file corpus and publication evidence

The Windows file route was exercised with the official Whisper 1.8.6 x64 compatibility package, base.en and Silero VAD 6.2.0. The b5454 runtime reached VAD on JFK and did not finish in the observation window. The same stall was reproduced directly in the native executable. The compatibility profile identifies the release by its pinned executable and DLLs and checks the CLI capabilities. [Runtime setup](ATF_Speech_Usage.md)

All six inputs produced TXT, JSON schema 2 and Extent HTML. The TXT matched the JSON transcript. The audit matched source and canonical PCM hashes, checked bounded segment timestamps and verified the report's INFO status and artifact links and hashes, including the original native probe and inference streams. The launcher produced the same artifact set for the JFK WAV with spaces, diacritics and CJK characters in its filename. [Publication checks](ATF_Speech_Testing.md#operational-corpus-proof)

| Corpus input | WER / declared limit | Result |
| --- | ---: | --- |
| JFK WAV | 9.09% / 20% | Within limit |
| LibriSpeech 2277-149896-0000 | 9.09% / 15% | Within limit |
| Elephants Dream **ed-eyes-command** | 44.44% / 20% | Outside limit |
| MP4 derived from **synthetic-en** | 10.00% / 15% | Within limit |
| Silence WAV | 0 insertions | Empty TXT and JSON transcript |
| Noise WAV | 0 insertions | Empty TXT and JSON transcript |

The film sample omits words in the native transcript. The independently scored WER records those omissions even though artifact publication succeeded. A bounded process regression also confirmed that cancellation preserves the captured stdout and stderr together with the original error.

<a id="native-dialogue-replay"></a>
### 2026-12-19 — Native dialogue replay

The optional `Dialogue` profile used Whisper 1.8.6 for Windows x64, the same
pinned `base.en` as the base profile, and Silero 6.2.0 with a detection
threshold of 0.30, minimum speech of 80 ms, minimum silence of 4,000 ms and
1,000 ms padding. The replay used two CPU threads and a 300 s deadline per
clip. The preparation script generates a four-thread profile. The published
references and the strict 20% WER limit were held fixed. [Dialogue replay checks](ATF_Speech_Testing.md#dialogue-replay)

| Fixed dialogue | TXT, JSON and Extent audit | Strict WER | S/D/I |
| --- | --- | ---: | ---: |
| `ed-clockwork-warning` | Pass | 50.00% | 17/2/3 |
| `ed-eyes-command` | Pass | 33.33% | 2/1/0 |
| `ed-left-right-dialogue` | Pass | 44.74% | 11/1/5 |
| `ed-safety-interruption` | Parser rejected native offsets | — | — |
| `ami-short-handoff` | Parser rejected native offsets | — | — |
| `ami-complete-handoff` | Pass | 16.67% | 0/2/0 |

The `ed-eyes-command` transcript recovered both closing replies. Its strict
WER moved from 44.44% in the earlier base-profile run to 33.33%. The parser
rejected a segment from 6,010 to 7,810 ms on the 7,789 ms
`ed-safety-interruption` WAV and a segment from 1,000 to 3,740 ms on the
3,720 ms `ami-short-handoff` WAV. Those clips have no published result or
WER. The native JSON and stderr preserve the original evidence. One of the
six dialogue windows met the threshold. The silence and noise controls each
published an empty transcript with zero insertions.

The local evidence under `target/feedback-6317a16b` includes the replay script,
original case records, and `dialogue-replay-index.json` with SHA-256
`cecfcefa29bc0b0d1972447807011c69fb596f097166b505e9a0b7e9bb202a96`.
The index binds the fixed WAVs and references to the effective profiles, the
published artifacts and the native logs. The second run completed the
remaining AMI case and the controls with matching settings and application
class hashes.

<a id="2026-10-31--fișier-real-proces-nativ-și-colecție-component"></a>
## 2026-10-31 — real file, native process and component collection

| Boundary | Change / proof | Condition |
|---|---|---|
| sources | own TMP staging, live baseline and sync hash for the 296 common files | verified before promotion |
| runtime | official package b5454 / 1.9.5 and base.en fixed via SHA-256; the script was executed in a path with spaces | verified preparation |
| file | Strict WAV, bounds, bounded snapshot and hash | unit/component |
| engine | arguments no shell, strict config, version probe, process, JSON parser, and evidence | implemented |
| lifecycle | stdout/stderr concurrent, output limit, timeout, and aborted with a real child process | unit |
| corpus | JFK 11s, SAPI 4.47s and silence 2s; expected and fixed thresholds before inference | smoke, no holdout |
| quality | the two speech files were transcribed exactly | WER 0 each |
| silence | engine produces [BLANK_AUDIO], 0–10000 ms for 2000 ms input; the parser refuses | E2E ERROR/FAIL; SPEECH-SILENCE-01 deschis |
| negative audit | deliberately wrong reference produces FAIL; invalid JSON denial has separate component | without converting acoustic bug to PASS |
| abort controlat | SKIP diagnostic uses EXECUTION_ABORTED; the control does not become FAIL or PASS | individual sample Extent/fallback |
| Reporting | component/E2E, individual/suite, Extent/fallback, one HTML per owner | explicit matrix in the test guide |
| TAB audit | visible transcript comparison, expand/collapse with keyboard, scroll to last row, two cells of exactly 240 and correlation Fails → diagnostic | checked on new artifacts Extent/fallback |

The 77 deterministic runs of the increment passed, including ten iterations of the cleanup regression.
Native cases are reported separately: full E2E has two PASS and one ERROR/FAIL; the wrong reference sample
must be FAIL. The model, executables, logs and reports remain in TMP.

<details>
<summary><strong>Decisions and boundaries that must not be lost</strong></summary>

- `base.en` was chosen as the pre-run CPU integration profile; does not replace benchmark `small.en` / Distil / other engines.
- Silence is not hidden by text filtering or adjusting timestamp.
- Guard green denial demonstrates the parser contract, not a correct transcript for silence.
- TAB audit revealed that `Phase.detail` is J6 internal context, not public evidence. The transcript comparison now uses assertion-step, with the `TranscriptAssessment` verdict calculated only once; full observedions are in external `acceptance-observation.json`.
- The requirement for a public channel non-transport has also been raised to owner, in `atf_j0/docs/feedback/ATF_Reporting_Feedback.md`, under REPORT-PUBLIC-API-43. Do not modify J6 and do not manufacture requests HTTP.
- Cleanup of observed children is sampled; containment very quickly detached children remains open.
- A replay caught a Windows run on cleanup after output overflow: the process was reported dead, but CWD remained stuck. drain also explicitly expects termination; regression iterates ten times and checks to free the directory before returning.
- Timed waitFor from JDK Windows can return to publishing exit-code; local JDK source check and regression required an untimed native wait, executed on virtual thread with bounded caller wait. The first timed wait attempt did not close the race.
- Sync periodically reconciled three Core files from J0: independent POM and two test classes with deterministic deadline. The 15 affected Core cases passed; the production source Core is unchanged.
- The number of modules remains eight, and the Reporting J6 and its historical provenance remain unchanged.
- A path error of staging created eight files in a new directory in demo2; were moved to TMP and directories
  only removed after checking they were empty.
- The test Audio is included in the source; captures and operational transcripts remain external.
- Government verifies the use of audited assessment API in component/E2E/probe; assessment JUnit singles
  remaining allowed in units tests. WAV rejects also use audited assertThrows.

</details>

<a id="increment-2026-10-31--vad-observations-j7-și-comandă-operațională"></a>
## Increment 2026-10-31 — VAD, observedions J7 and operational order

This increment replaces the red state described above; the previous section remains historical. Scope is
EN/local, exactly eight modules, preview 240 and build in TMP. The microphone or a SUT web/broker were not
turned on.

| Area | Change and sample |
|---|---|
| lack of speech | Silero VAD 6.2.0 pinned; silence/noise without words or segments; voice / 8 and rests retain the original thresholds |
| protocol | scheme Whisper 2, VAD mandatory; native quantization 10 ms, upper bound ceil; Invalid JSON remains denied, without clamp/regex |
| corpus | 6 WAV files fixed before inference; JFK S/D/I 2/0/0, synthetic prompt 1/0/0; without punctuation normalization to produce zero WER |
| Reporting | observedions INFO at J0; typed publishing of fields/body/artifact, redaction/escaping, own glyph and body scroll handler |
| consumer metadata | origin, hashes, VAD, segments, times, run IDs and full URIs; receipt v2; setup-only abort and original cause kept on receipt IO failure |
| media | FFmpeg 8.1.2 pinned, first audio track, downmix/resampling explicit; the original and PCM have distinct identities; no hidden clipping |
| operational | command in Speech, port neutral for port; the optional adapter in the consumer main; TXT near source, JSON/Extent optional INFO |
| Unicode Windows | real sample found loss in argv and then stdout; the request is JSON UTF-8, and stdout/stderr are explicit UTF-8; regression with charset legacy |
| future catch | frames immutable, port, replay bounded and buffer with explicit gap/duplicate/overflow; without device or ASR streaming implemented |

<a id="dovezi-executate"></a>
### Evidence executed

- 52 Reporting natives, 11 composition/browser regressions and Extent/fallback physical gate.
- Two identical clean JARs; symbols 4193 → 4267, zero eliminations.
- J1 and J2 have distinct acceptances on J7; Source/harness does not enter live consumers.
- J3: 25 nominal PASS in Extent and 25 in fallback; separate 1 deliberate FAIL and 1 SKIP per renderer, no
  unexpected ERROR.
- The actual command processes corpus-derived MP4 with spaces/diacritics/CJK; produces TXT implicitly and explicitly, JSON and Extent operationally. Console paths remain Unicode.
- Unit we check lossless replay, output collisions, config and UTF-8 console; the governance evidence preserves eight modules and the separation of owners.

`tes1.mp4` is the context provided by the user. We do not claim that that private file was replayed;
expected of samples is the text of the project, fixed before ASR. The times represent the local cold
profile, without an SLA or overall accuracy measurement. PTS/edit lists/delays from video are not mapped
back from timeline WAV.

<a id="ownership-și-sincronizare"></a>
### Ownership and synchronization

J0 holds API/renderer/regresii; Speech owns the conversion, process, VAD/ASR, quality and command; the
consumer keeps the Reporting and JUnit adapter separately. The module list is unchanged. J3 keeps source Core in
requested catalog; adopting Core C1 in J1/J2 does not automatically move this deploying.

Baseline and hash are revalidated before selective promotion through AtfPromotionGuard. Concurrent Setup
changes in J2 are off the charts. The old J6 pairs are kept as an external backup and their provenance
remains a matter of history. Reports, natives, models, cache and captures are not promoted.

Root evidence of this increment:
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-vad-evidence-6884be5629984187bd11bdd73d390213`. Final logs
`review-extent.log` / `review-fallback.log` and controls `review-negative-extent.log` /
`review-negative-fallback.log` are separated. `binary-gate-final-proof.log` and
`operation-delivery-proof.log` keep samples on hash final J7. Screenshot `final-extent-audit.png` and
`final-fallback-audit.png` are in the same TMP.

Manual audit found a Extent selector that was hiding the inner observedion on initialization; Expand all
made it visible again and masked the defect. The selector now classifies only navigation card. Regression
opens individually scenario → phase → node → evidence, check local glyph, keyboard and scroll all the way.
The 11 cases go to `manual-disclosure-proof.log`.

New requirement LONGFILE-01 / SPEECH-LONGFILE-01 has been added from feedback to the user: no arbitrary
duration cap, resource-adaptive plan, lossless segmentation and measured strategy comparison. The current
1800 s / 64 MB and timeout limits are documented as open loopholes, without claiming that streaming or
segmentation are already implemented.

<a id="închiderea-promovării-j7"></a>
### Closing of promotion J7

Selective promotion delivered 121 approved files in J0/J1/J2/J3 through guard Core with external backup
and hash verification. J1/J2 preserves Core C1; J3 keeps the catalog of eight modules and the source Core.
The three J6 pairs have been retired to backup without changing their historical provenance objects.

Guard stopped J2 when the live register changed after preflight. The J7 control was reapplied over the new
register, keeping VALIDATION-STRICT-93 and EVT-IDENTITY-94. Another 30 concurrent files were reread in
staging; the 3 components and 14 J2 checks passed on this snapshot in `j2-reconciled-final-adoption.log`. No
Reporting or harness sources were copied to the consumers and no live Git was modified.

`verified-controls-j0.log` / `verified-controls-j1.log` and sample J2 check VERIFIED controls and links.
`j3-final-documentation-governance.log` checks the catalog, J7 integrity, corpus and J3 links. The 376 J3
code, configuration, and distribution entries correspond to the executed copy; build artifacts and reports
remain in TMP.

LONGFILE-01 remains open: the generated profile still has 120 s audio / 8,000,000 bytes / timeout 120 s,
and the builder has maximum ceilings 1800 s / 64 MB. No adaptive segmentation or physical microphone
capture implemented.

<a id="revizie-2026-10-31--fidelitate-performanță-și-feedback"></a>
## Revision 2026-10-31 — fidelity, performance and feedback

The review inventoried 407 J3 files and compared the source of the five common modules with J0:
the code and tests match; README internal Security exists only at owner and is not copied with foreign atlas
links. The catalog remains eight.

The new default run has 559 cases reported: 553 PASS and 6 SKIP opt-in, no FAIL/ERROR. Separately, 6 media
components and 6 E2E audio pass through. External samples reproduced additional coercions/documents in
profiles, false PASS in Validation and WER refusal for identical texts of 2001 words. WER profiling measures
cumulative allocations, not peak RSS or a p95 benchmark.

The new media report was manually inspected: assertions expand, but the successful conversion observedion
does not publish receipt/frames. MEDIA-AUDIT-03 sticks to the J3 adapter, doesn't ask for another JAR.
VALIDATION-STRICT-93 has owner J0 and candidate J2 to reconcile; in this revision it is not declared
repaired.

Delivered contracts SILENCE-01, EVIDENCE-02, UX-01 and replay PCM are in README owners. Closed details
have been removed from active feedback, UX-02 retains only distribution/publishing, and future mic/Python
criteria are distinct from file-flow defects. No files with remaining gaps were removed and no test-gate
was relaxed.

Performance methodology is stable documentation; the benchmarks and measurements of this review remain
external artifacts. Evidence: `default-tests.log`, `native-media-review.log`, `reassessment-probes.json`,
`validation-probes.json`, `common-owner-comparison.json` and `media-observation-gap.png` in
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-reassessment-e7807149a301410383bd44f6fdb03a5c`.

<a id="revizie-2026-10-31--comparație-externă-pentru-audio-în-timp-real"></a>
## Revision 2026-10-31 — external benchmark for real-time audio

The new Snapshot is `cc70d07`; the findings from the first section on red silence have not been reopened.
The current VAD profile has been rerun. The changes delivered by this revision are documentation and
feedback only; Exploration harness, models, binaries, external corpus and output remain in TMP.

<a id="dovezi-și-numărătoare"></a>
### Evidence and counting

- Final deterministic selection: 59 units, 10 components and 7 governance checks, all PASS. The first
  isolated execution had found the link's dependency on an adjacent J0 file; index now keeps owner's
  the path and ID as context references, no physical dependency for J3 build.
- Current Native J3: 6 E2E audio and 2 non-speech components in each renderer, all PASS; 16 runs, without
  threshold relaxation.
- Explain native controls in each renderer: 1 deliberately wrong reference FAIL, 1 controlled SKIP, zero ERROR
  and exit Maven 1. Initial selection without native flag produced two SKIPs, exit 0; was not counted as a
  negative scale ASR. The full command is now in the test guide.
- LibriSpeech: 12 records, four speakers, 85.125 s, 210 words; three rows each from offset 0 and 500 from
  test clean/other. Manifest, references and hash were fixed before ASR. It is diagnostic development, not
  a training holdout or a representative corpus.
- J3 basis: 12 true inferences, 38 errors under the original policy and 13 under the separate diagnostic
  lexical policy. JiWER 4.0.0 confirmed J3 integral distance; no production policy has been changed.
- Nemotron: 54 accelerated sessions (18 entries × 3 reps) and 7 paced replays, via persistent local
  server. The 12 external clips have 8 lexical errors in each repetition; the wrong text `Concord → common
  cord` remains visible.
- sherpa: 54 batch CLI decodes, then 54 series Java/JNI and 7 paced replicas sessions. The 12 external clips
  have 10 lexical errors in each repetition; `today → to day` error remains in synthetic samples.

Quality results do not count towards PASS JUnit or general acceptance ASR. CLI sherpa times overlap due to
batch; were not summed as time series. NeMo `batching=false` control failed indefinitely due to keepalive
timeout; cause runtime/protocol is not isolated. Two harness trials had their own track faults, kept
separate, not counted as engine faults or completed runs.

<a id="compromisul-observat"></a>
### The observed compromise

The sherpa model loaded once had aggregated RTF of 0.102–0.118 for the external 85.125 s. In the seven
paced replay-uris, the end came 0.082–0.150 s after the time of last sample availability; the first
partial non-empty for the public clips appeared at 1.040–1.395 s from the start. These ranges include
declared padding policies; I am not a SLA/p95.

On the NeMo, the ending was 1.12–6.50 s behind the audio in the same seven replay types. Only the
post-commit time, 0.719–4.578 s, would have underestimated the already accumulated send delay. RSS server
tree had a sampled maximum of 994,648,064 bytes; the sampling interval was 20 ms, so it is not a
guaranteed peak or the JVM memory of the comparator.

Host: Windows VM, four visible logical processors, about 8 GiB RAM; CPU/patru thread, a serial session.
Host activity was not isolated. The references are the same, but the models, quantization, VAD, protocol,
padding, and cost load/integritate differ and are declared. It is not an isolated comparison between two
runtimes of the same checkpoint.

<a id="proveniență-și-continuitate"></a>
### Provenance and continuity

| Artifact candidat | Pin verified |
|---|---|
| NeMo-Speech.cpp Windows CPU | 0.2.0; archive SHA-256 `82c80451086e86194aba9af19f800da77cd66d1c28d993d0efceffd6cdb49bb8` |
| Nemotron EN Q8_0 | revision `ebe59e5a817142986528bbbee5dba8db7b38ed50`; SHA-256 `d9a01898d2a611c8764e23a1c2f45e70bbd5a425dc4de93692ac951dd603812d` |
| sherpa Windows Release | 1.13.5; archive SHA-256 `4687600d9c5fbedd400db31a61424e0c2821a949f424e4a3b1a0d847daae8e7c` |
| Zipformer EN INT8 left-64 | revision `672fbf1b30579d6585301139bb363f42a0ad4a24`; hashes distinct for encoder/decoder/joiner and tokens |
| LibriSpeech ASR mirror | revision `71cacbfb7e2354c4226d01e70d77d5fca3d04ba1`; CC BY 4.0; original FLAC and PCM have distinct hashes |

Java/JNI sherpa used the official JVM/native 1.13.5 pair, with both hashes checked before release. Python was
only used in external harnesses and for JiWER/WebSocket/measurement, with packages in its own TMP directory;
no Python runtime was added in J3.

Root of evidence is `C:/Users/Cristi/AppData/Local/Temp/j3-realtime-5645ac678046`. `corpus/manifest.json`,
`audit/*acquisition.json`, commands, versions and hash packages retain entries.
`whisper-development.json`, `nemotron-development.json`, `sherpa-jni-development.json`, summaries and raw
events keep each result; missing an artifact is not interpreted as a success.
`nemo-no-batch-control-v2.log` retains the refusal.

Browser manually opened scenario → TEST BODY → evidence → internal disclosure in Extent, without Expand all,
then comparison WER. In fallback, Enter expanded the table with expected/actual/verdict; preview 240 is
visible in Overview/System. The poor contrast of the PASS links was observed, recorded at the J0 owner through
STYLE-04, without the JAR J7 modification. PCM component has TEST BODY and assertions initially collapsed;
manual expansion also shows the last line of provenance. The native negative fallback control shows 0 PASS / 1
FAIL in Overview and both causes in Fails, with the current transcript.

Governance rejected a harmless `foreign.bin` under `diagnostic-audio`, but accepted it under
`diagnostic-target-audio`: same sample, exit 1 versus 0. Sample files were only removed from stage itself.
The substring filter defect remains explicit in GOVERNANCE-02; the green nominal test does not close it.
No microphone enabled and no video YouTube transcribed.

[The decision for real time](../assessment/ATF_Speech_Streaming_Decision.md) recommends sherpa as the next
CPU prototype, subject to session, formatting and acceptance. No default, expected or threshold has been
changed. STREAM-02, the representative corpus and the physical device remain open with distinct
responsibilities.

<a id="increment-2026-10-31--validation-profiluri-stricte-audit-media-și-wer"></a>
## Increment 2026-10-31 — Validation, strict profiles, media audit and WER

Patches were implemented in TMP and reconciled with live changes. The J3 catalog remains eight modules;
Core C1 and Reporting J7 of binary consumers keep exactly existing bytes. The microphone was not
activated.

| Owner | Delivered behavior and proof |
|---|---|
| Validation / J0 | document JSON complete, duplicates refused, missing/null/invalid distinct; schema preflight in all branches; unsupported const produces explicit refusal |
| Common scalar / J0 | concurrent fix J2 adopted with common helper for both rules; containers do not become empty string and their JSON remains visible diagnostic |
| Configuration / Speech | a single snapshot bounded 65,536 bytes, without additional document, coercions, duplicates, unknown or null/missing mandatory; both profiles tested without runtime |
| Media / Speech | PreparationEvidence and conversion.json scheme 2, including canonical WAV without tool/ASR; frames/bytes numeric, hashes and timing before receipt |
| Audit / consumer main | observedion independent of ASR, separate projection and blinds, receipt scheme 3, no dummy Transcript/quality PASS; references persist after the test is closed |
| Kit / J0 | double tolerance with message keeps expected ± delta and current numeric; JUnit runs once, with original verdictul/cauza and preview 240 |
| WER / Speech | exact fast paths, two primitive rows, AlignmentBudget explicit; 3969 pairs compared with matrice/backtracking independently without changing normalization or tie-break |

The final common subset has **134 instances per deployment** J0/J1/J2/J3: 18 presence, 73 schema, and 43
scalar equality. Public acceptance produces **28 HTML reports per deployment**, Extent/fallback, with line
check/verdicts and artifact mutations; total 112 HTML reports synthetic APIs.

The Speech matrix has **26 PASS per renderer**, in five HTML reports: deterministic component in three
classes, real media without ASR, two silence controls, six E2E audio and one E2E media. Separately, each
renderer keeps exactly **1 FAIL + 1 SKIP, zero ERROR**, with deliberate exit Maven non-zero.

The default run before the last scalar reconciliation has 666 cases, 660 PASS and six SKIP opt-in. After
reconciliation the Validation contracts were re-executed in all deployment and related governance; the
Speech array is not confused with these synthetic API samples.

The browser checked scenario → TEST BODY → evidence → internal disclosure, numeric assertions, Space/Enter
and End to the last line. Canonical WAV shows PT0S for conversion and preparation only, with the same
identity; MP4 shows 71680 frames vs. 71520 ± 2048; the 231 distinct raw references of the nominal array
exist after close, including persistent fixture.

The command MP4 with spaces/diacritics/CJK produced TXT near the input, JSON scheme 2 and Extent INFO,
with no coined WER. The UTF-8 application uses the actual launcher protocol; direct release with unicode
arguments via code page Windows has been denied and is kept as a separate diagnostic without changing the
input.

At 2000 × 2000 modified words, the three-repeat sample measured 333048–333104 bytes allocated per thread,
compared to about 112.4 MB in the previous sample. These are cumulative allocations, not peak RSS or
p95/SLA; we do not extrapolate the ASR latency from this evaluator optimization.

The sync preserved streaming documentation, fallback contrast, and the substring target based inventory
bug. J2 keeps historical controls at their core; current HEAD reconciliation has separate control without
automatic rebasing. Four current J2 source pin-uris are updated with previous SHAs retained in a new
reconciliation record.

The first general run observed a FAIL when canceling future in sample Core with a deadline of 10 ms; the
entire Core run then passed without change. CORE-DEADLINE-PROBE-01 remains at J0 with the requirement of
deterministic pre/post dispatch expiration separation. We do not attribute this result to the Speech code.

Strict validation, CONFIG-02, MEDIA-AUDIT-03 and WER-02 are no longer active backlog; verified contracts
and controls are in the owners' documentation. LONGFILE-01, STREAM-02, holdout/micro-WER, partial
containment and logs, publication and flush, contrast fallback and disclosure API fallback remain open.

Full governance also identified existing baseline Reporting defects. J7 ending inventory is reconciled in
J0/J1; four J0 failures of coeziune/lizibilitate remain, traced through REPORT-J7-GOVERNANCE-100. The 30
files checked, including subpackages, are byte-identice with initial baseline; we don't declare the whole
framework green just by accepting the four fixes.

A concurrent J2 increment also added the semantic MIME candidate. It is kept in that deployment and has
its own distinct sample; VALIDATION-MEDIA-92 remains at owner J0, with no default propagation to J0/J1/J3.
The synchronization assertion of this increment looks at the delivered JSON/scalar subset, not the
identity of all files of a consumer that has an additional candidate. The latest J2 support has 165
Validation cases (134 common + 31 MIME) and nine integration checks, zero FAIL/ERROR/SKIP.

Evidence and backup are in
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-contracts-a0345d2a7f9640438b6d0c988ff8bfa1`.
`verified-deliverables.json`, `live-reconciliation.json`, promotion manifests, logs *reconciled-final*,
native-extent/fallback, and validation-final delineate the exact executed scope. Rapoartele/build are not
delivered live.

<a id="increment-2026-10-31--mime-semantic-și-proba-core-la-owner"></a>
## Increment 2026-10-31 — Semantic MIME and sample Core to owner

J3 retains eight modules, preview 240 and existing binaries. Reporting remains with agent J0; this
increment does not change the implementation, generic regressions, or renderer distribution.

| Owner | Delivery and proof |
|---|---|
| Validation / J0 | MIME J2 candidate is reconciled to owner and J1/J3; the five contracts use tipul/subtipul Core, no duplicate parser |
| Native Validation | 31 semantic cases per deployment, valid JSON with false header, suffix JSON, missing/wildcard/list, strict/warning, distinct identity and 240 after evaluation |
| Native Core / J0 | Existing clock forces timeout before/after dispatch to 10ms; the diagnostic checks for calls/cancel/history/cauza in 20 repetitions |
| Probe negative | three external mutations denied by assertion; 50 direct positive runs per sample, separate from the number of JUnit tests |
| J3 Speech | one component without ASR and one E2E MP4 with real inference per renderer; existing fixtures and fresh output in TMP |
| Audit API | synthetic fixtures via public port and physical JAR; they are not speech inference or real HTTP transport |

The Core implementation stays unchanged and requires no new Core release. Failsafe JUnit of 5 s
protects a locked sample; the executor's budget remains 10 ms, without the relaxation of cancellation or
cause. Future unclaimed remains the caller's.

VALIDATION-MEDIA-92 and CORE-DEADLINE-PROBE-01 have stable contracts with owner. Reporting, disclosure API
fallback and contrast governance remain at J0, for the agent that will build the updated JAR. They are not
declared solved here.

Evidence, manifest, backup and logs:
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-mime-core-0c7dcea2be1c4d5e9c2b9d097ced8554`. Snapshot and sync
live include documentation; promotion is selective, with hash verification, no build output copied in
checkout.

<a id="revizie-2026-11-01--note-documentație-și-backlog-actual"></a>
## Revision 2026-11-01 — notes, documentation and current backlog

[Evaluarea](../assessment/ATF_Speech_Assessment.md) scores 86/100 for stream implemented on files: 85.85
weighted. Eight modules and Java without Python don't detract; streaming and microphone have separate
readiness, no default certification.

- Default run J3: 759 cases, 753 PASS and 6 SKIP opt-in; zero FAIL/ERROR.
- Owner J0: Core 239 and Validation 217; J1/J2: 165 Validation acceptances each, on physical C1/J7.
- 160 HTML reports Synthetic APIs: 40 per deployment, two renderers, artifact and mutation oracles; separate from the JUnit tests.
- Speech: 1 component without ASR + 1 E2E MP4 per renderer, 4 PASS in 4 HTML reports; WER MP4 0.10 with threshold 0.15 unchanged.
- Browser: nested records, Enter/Space, comparisons and last row; PT0S to canonical conversion and local origin only to real ASR.

Main README no longer reports configuration and readiness audit as gaps. The suite matrix is ​​reconciled
to 11 cases / 3 classes and operational scheme 2 is distinct from receipt of acceptance 3. Contracts
already delivered have been withdrawn from checklist OOP; the actual criteria remain open.

The external samples Core/Mock and the two governance bypasses are in [feedback
engineering](../feedback/ATF_Speech_Engineering_Feedback.md). The score does not declare the whole ATF
green: feedback competing J0 Core/Mock and Reporting are kept. There is no new renderer or JAR change.

Competing Commit-uris advanced HEADs after first runs with no additional file drift. The historical
foundations are preserved; MIME-LIVE controls and governance on reconciled HEAD have separate evidence in
git-reconciliation.json and live-reconciled logs. The live Git workspace history was preserved.

<a id="increment-2026-11-01--inventar-fără-bypass-și-reacceptanță-j8"></a>
## Increment 2026-11-01 — inventory without bypass and J8 reacceptance

The inventory J3 policy is in main of the Governance module and reuses Core AtfFileTree without changing
the primitive. Binaries and README are selected relatively; only output declared modules and
generate/metadata roots are excluded. The catalog remains at eight modules.

| Sample | Result and limit |
|---|---|
| default reactor | 774 cases: 768 PASS, 6 SKIP opt-in, zero FAIL/ERROR |
| governance | 7 existing gates + 15 inventory regressions; source with target in name, generated nominals, invalid POM and DTD |
| mutations | absolute substring and any target segment are each denied for binary and Markdown; four negative assertions |
| Speech J8 | 1 canonical component + 1 E2E MP4 per renderer: 4 PASS, 4 HTML reports; WER 0.10 / threshold 0.15 |
| API J8 | 40 HTML reports synthetics, oracles and mutations; no actual HTTP or ASR assigned to fixture |
| browser | all 4 Speech, Enter/Space, evidence and the last line; Initial collapsed API fallback and independent verdicts |
| raw | 29 distinct references exist after close |

The first focused run refused two J8 links requesting checkout J0. Consumer references are now local, with
owner J0 kept in text. The guard still rejects missing targets. J8 binaries are the same as live; the
Reporting and Speech implementations have not been changed.

[Evaluarea](../assessment/ATF_Speech_Assessment.md) retains the overall score of 86, with a weighted
86.30; Governance increases 77 → 83 by proof. Audit increases to 92 and documentation to 91.
anchors and tables, method audit, holdout, long files and publication and flush remain; we do not declare the 93
threshold reached by the number of tests.

Evidence and external builds:
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-governance-0cfcc97c0dd24ca19f9335218e474e6a`.
SPEECH-INVENTORY-J3 is VERIFIED in baseline; historical controls are not rebased. Sync and selective
promotion keep parallel work.

<a id="regula-de-actualizare"></a>
## Update rule

At each increment: reread the live code, capture baseline, fix expected/thresholds before inference, run
the minimum sample, inspect the new report, update the owner, and then remove only the demonstrated
feedback criteria. A partial green report does not close a criterion with families remaining red.

[Build and promote](ATF_Build_And_Execution_Safety.md) · [sincronizare](ATF_Workspace_Synchronization.md)
· [testing](ATF_Speech_Testing.md).

## 2026-10-31 — SHERPA-J3-PROTOTYPE-01

Implemented in an owned TMP stage, then reconciled with 57 concurrent live
file changes before validation. The shared strict profile reader, bounded WER,
typed media preparation, Kit numeric audit and schema-3 observedion store
were preserved. Four source overlaps were merged by responsibility; no
Reporting source, binary, module catalog or fixture/oracle was changed.

The new Speech session port and persistent child JVM own native ASR/EN
punctuation, replaceable partial snapshots, explicit finish/cancel, sample
continuity, bounded JSONL, deadlines, diagnostics and terminal evidence.
Java 21 Windows pipes use dedicated platform daemon threads; virtual-thread
pipe reads produced startup stalls in the test fixture before that correction.
The final unit run includes those negative exchanges without timeout growth
of the prepared native profile or acoustic thresholds.

Preparation is explicit, external and SHA-pinned. The cache-only preparation
passed; checkout destination, existing destination and a deliberately invalid
cached SDK were rejected without writing an invalid profile. Native models
are not Maven lifecycle downloads. The JVM API dependency is pinned to
1.13.5; the model manifest declares the ATF-observed punctuation archive digest.

Validation on the reconciled stage:

| Selection | Result | Meaning |
|---|---|---|
| default Maven reactor | 739 discovered / 730 PASS / 9 opt-in SKIP (intermediate snapshot) / zero FAIL or ERROR | deterministic contracts and default lifecycle; no acoustic claim from SKIP |
| native sherpa, Extent | 10 cases / 7 PASS / 3 quality FAIL / zero ERROR or SKIP | four lifecycle cases pass; strict acoustic gate remains red |
| native sherpa, fallback | same counts and verdicts | independent new reports preserve the same failures |
| paced sessions in the two native runs | six / EOF tail 145.9–523.6 ms | fixed 1000 ms smoke budget, not p95/SLA |

The three synthetic variants have WER 0.30 at maximum 0.15: `today → to day`
and comma versus sentence boundary remain visible. JFK has WER 4/22 under
maximum 0.20; silence/noise remain empty. Raw text and original complete
assessment precede display truncation. EN formatting is pinned and cannot
merge words, change numbers or insert speech on silence. No expected-driven
orthography, hidden second recognizer or replay was introduced.

External diagnostic comparisons also tried left-128, FP32/small and larger
Zipformer, LSTM and Conformer profiles. They did not close the original
synthetic gate; modified beam search added non-speech text. These probes are
not counted as JUnit acceptance or a reason to replace the greedy profile.

Browser QA on new Extent/fallback reports verified individual nested
disclosures, original verdicts, complete raw/formatted bodies, public hash
values, artifact references and keyboard collapse. Overview retains the
effective 240-character assertion preview. The known fallback navigation
contrast issue remains J0-owned; no consumer CSS override was added.

Evidence, staged builds, models and reports remain under
`C:/Users/Cristi/AppData/Local/Temp/j3-sherpa-impl-062f654bb0bb`.
`audit/default-final.log`, `audit/native-final-extent.log`,
`audit/native-final-fallback.log`, `audit/native-observations-summary.json`
and `audit/prepare-negative-controls.json` delimit the measured claims.
The [prototype atlas](../assessment/ATF_Speech_Sherpa_Prototype.md) owns implementation and
operating contracts; STREAM-02 retains quality, endpointing, long-stream
continuity and joint representative acceptance as active criteria.

## 2026-11-01 — local incremental media and current J8 reconciliation

The user selected local MP3/MP4/WAV as the first source. The decoder additionally
verified FLAC, OGG, M4A, AAC and WebM using external generated fixtures pinned
to the original synthetic WAV and FFmpeg. No full intermediate canonical WAV
is produced. PCM counts/hash match the ASR receipt exactly; codec padding is
reported with the original 2048-sample tolerance, never trimmed silently.

The final source snapshot also consumes the delivered J8 pair and the later
15 inventory regressions from live. Reporting implementation/binary was not
changed by this task. Historical J6/J7 proof remains historical. New source,
profile and decoder-request evidence persists before decoding, including
failed sources; stderr and terminal receipts are linked in both renderers.

| Final J8 selection | Result |
|---|---|
| default reactor | 820 discovered / 807 PASS / 13 explicit opt-in SKIP / zero FAIL or ERROR |
| persistent sherpa + media suites, each renderer | 23 / 18 PASS / five strict quality FAIL / zero ERROR or SKIP |
| average component subset | 11 PASS: eight formats, two rejections, one paced incremental check |
| Whisper baseline, each renderer | eight PASS / zero FAIL, ERROR or SKIP |
| final focused individual decoder methods | three PASS per renderer; failures retain input/runtime pins, stderr and receipt |

The paced WAV adapter now measures after OPEN through return of finish,
including the ASR receipt. Six final J8 sessions measured 75.8–187.1 ms from
original last-sample availability. The separate paced decoder EOF-to-ASR-final
interval was 58.1–63.8 ms in its two suite runs. Earlier session-minus-audio
ranges above were intermediate and are not the final replay metric. Neither
range is a p95, microphone latency, network live-edge latency or general SLA.

All five synthetic/codec quality gates retain WER 0.30 against maximum 0.15;
JFK/silence/noise pass. Context `to day` and comma/sentence boundary remain
visible, with raw retained and no expected-driven rewriting. Beam-profile
hallucinations from external diagnostics were not hidden by filtering.

The source is finite and local. HTTPS/HLS/YouTube Live is a separate conditional
acquisition increment, with no download, resolver or capture in default tests.
The [assessment](../assessment/ATF_Speech_Assessment.md#incremental-prototype--separate-readiness-scores)
separates code/documentation scores from the still-rejected model readiness.

Final evidence is in the owned TMP root already recorded above:
`audit/final-default-2.log`, `audit/j8-native-EXTENT.log`,
`audit/j8-native-FALLBACK.log`, `audit/j8-whisper-EXTENT.log`,
`audit/j8-whisper-FALLBACK.log`, `audit/final-audit-*.log` and
`audit/final-evidence.json`. Source manifests and Core promotion receipts
delimit selective delivery; runtime, captures, reports and build output stay external.

## 2026-11-01 — post-promotion verification

The Core guard promoted 74 approved source/documentation files and verified
their SHA-256. Twelve critical context files (J8 pair/provenance/root POM and
the audio corpus) remained byte-identical. The current declared binary
inventory is clean. A separate harmless ONNX-extension probe exposed an
uncovered model-artifact suffix; its `.bin` control was rejected. That finding
is now retained in Governance feedback without reopening the resolved
relative-target bypass or importing a runtime model into the project.

`audit/live-delivery-verification.json`, the two promotion manifests and
promotion result receipts delimit delivery and this documentation follow-up.

<a id="2026-11-01--ancore-markdown-tabele-și-audit-test-body"></a>
## 2026-11-01 — Markdown anchors, tables and TEST BODY auditing

The reconciled live inventory retains the Sherpa/media increment and its original controls. A fragment
left after renaming heading streaming comparison was detected by the new guard and fixed; I didn't loosen
the rule.

`atf-tests/src/main` holds AST CommonMark/GFM, local anchors index, source cardinality validation of
tables and details/summary. UTF-8 strict, exact cases, references/images, opaque examples and physical
line have negative evidence. Source governance uses the unchanged Core lexer for import/FQ/references
JUnit and Java assert, not treating comentariile/literalii as dependencies.

Kit/J0 has the neutral policy opt-in TEST_BODY, adopted byte-identic and tested separately in J1/J2/J3.
The ANY_PHASE default remains compatible. Speech adapter requires body audit for component/E2E, including
Sherpa. Structural row expected minimum one comparison, current zero, FAIL deny empty success; original
cause, consumate/prinse and SKIP errors remain correct. J8 is not changed.

| New sample | Result and limit |
|---|---|
| reactor J3 | 876 discovered: 863 PASS, 13 SKIP opt-in, zero FAIL/ERROR; eight modules |
| Kit owner J0 and separate consumption J1/J2/J3 | 133 PASS per deployment, including ten new cases; without Reporting in Kit |
| governance documente/control J0/J1/J2 | 14 PASS per workspace; the new controls have the original bases |
| Markdown/source/corpus/workspace selectat | 51 PASS; along with inventory, 66 governance regressions |
| canonical component + E2E MP4, both renders | four PASS and four new HTML reports; original thresholds, WER 0.10 / 0.15 |
| cancel/reset Sherpa, single selection, both renders | two native PASS, with TEST BODY assertions; does not close the five quality FAILs in the separate suite |
| missing assertion, Whisper real, both renders | two FAIL expected, zero ERROR/SKIP, exit non-zero; quality PASS separated from coverage FAIL |
| adapter JUnit + physical J8 | two permanent PASS tests; one HTML aggregate for the six matrix invocations and two handler fixtures per renderer |
| four external mutations | fragment: 8 refusals; table: 4; source: 4; body policy: 1; all compile and are detected by assertions |

Browser: The script is initially collapsed; bulk expand opens the semantic tree, and disclosure of
evidence remains local. Enter/Space open/close proof. In the visible canonical table, Home=0 and
End=72.8px from the maximum of 73, to `Preparation must not invent recognition`. Extent and fallback
retain expected/actual/FAIL, native provenance and Fails link to zero comparison. Preparation without ASR
remains explicit, with PT0S conversion and no invented quality.

Evidence does not certify factual prose, Mermaid, any external HTML, URLs anchors, non-Markdown all
assertions of dynamic helpers, or general ASR accuracy. ONNX, benchmark and the five quality FAIL Sherpa
in the concurrent increment remain open. No reference/threshold has been relaxed.

External evidence:
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-markdown-audit-e59ad4075dc3423aa6f5b0530599ad37`: `j3-final.log`,
`kit-*.log`, `governance-j*.log`, `speech-*.log`, `missing-*.xml`, `mutation-results.json`, HTML reports and
browser captures. Build and runtime remaining in TMP. The policies devoured are in README to the owners;
feedback retains only retaining criterion and grades do not confuse governance or code quality with readiness
of a new model.

<a id="2026-11-01--cele-cinci-eșecuri-de-calitate-sherpa-închise-în-smoke"></a>
## 2026-11-01 — the five Sherpa quality failures closed in smoke

The old profile was reproduced on the reconciled code: the six WAVs and the two codecs have five quality
FAILs, zero ERROR/SKIP, exit non-zero. The three synthetic WAV files and MP3/MP4 are correlated cases, not
five independent voices. A first launcher pointed to the wrong media directory and produced two ERRORs;
only `baseline-corrected.log` is the comparative proof used.

The new profile Kroko EN 2025-08-06 is pinned at the revision `572aaf4e2e0c603c3fc2a574d096e755a178faa1`;
SDK/JNI 1.13.5 remain the same. Encoder/decoder/joiner and vocabulary have immutable URLs and SHA-256. The
model has owner-declared Community license CC- BY-SA, separate from the runtime; origin remains in manifest
and all gains remaining in external TMP/runtime. Nothing is downloaded from default tests or lifecycle Maven.

The initial sample with the new model recognized `today`, but the old formatter added punctuation again:
`folder..` and `today,.`. The fix is ​​for owner Speech: `SherpaTextFormatter` explicitly chooses native
text or restoration. Scheme 2 requires exact mode and the corresponding set of six/eight pins; scheme 1
and existing builders retain the original policy. Read remains strict after explicit migration; null,
arrays, ordinals and coercions do not become valid profile. `FinalTextIntegrity` is unchanged. There is
no rule `to day → today`, hotwords related to expected, hidden second recognizer or relaxed threshold.

Receipt and `StreamEvidence` transport the actual mode designed in main to the consumer to
Extent/fallback. Evidence legacy without mode explicitly says UNSPECIFIED. Raw and the full transcript are
kept separately; evaluation precedes preview 240. J8 and renderer are not changed.

| Sample | Outcome and scope |
|---|---|
| default reconciled reactor | 883 cases: 870 PASS, 13 SKIP opt-in, zero FAIL/ERROR; eight modules |
| native Extent | 23 component/E2E PASS; plus four adapter regressions without ASR |
| native fallback | same 23 component/E2E PASS; zero ERROR/SKIP |
| the original five cases | WER 0.00, maximum 0.15 unchanged; expected/actual identical in both HTML reports |
| JFK and non-speech | JFK 1/22 = 0.04545 below maximum 0.20; silence/noise without inserts |
| HTML semantic | eight rows of quality in each renderer, zero FAIL; the old profile has eight rows and five FAILs |
| configurare/formatare | seven new PASS tests: legacy, explicit mod, root shape, pins, case/punctuation/quantity and lack of model on silence |
| preparation | six pins checked; corrupt cache, overwrite and output in checkout refused; no network fallback |
| external mutation | adding a second punctuation compiles but is rejected by the permanent test; the mutant is not delivered |

Browser: initially collapsed semantic tree, bulk expand, separate disclosures, Enter/Space,
expected/actual and TEST BODY assertions. The two codecs show 0/0/0 S/D/I and the original threshold. The
media component tables retain the last row `No full intermediate canonical WAV`; all eight tables are
406px with no hidden overflow. The new model and RECOGNIZER_NATIVE appear in the metadata.

A separate issue from the negative samples was isolated to the fixture: the fake worker was announcing
READY before initializing the mapper, so a request could time out before citire/marker stderr.
`FakeSherpaWorker` now initializes the protocol before READY, like the real worker. The regression refuses
TIMEOUT instead of a protocol error. Budgets remain unchanged; no evidence of stderr loss in production
runtime. The first focused log and the first failed default are kept, and `default-fixed.log` is the
reconciled output.

An auxiliary check combined the suite and method filter and found no instances of the suite; it was not
counted as acceptance. The final selection uses classes/suite without that global filter. In IntelliJ, a
method is selected separately.

External evidence:
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-sherpa-quality-d62730145bb24847a05d932118ca3966` —
`baseline-corrected.log`, `candidate-EXTENT.log`, `candidate-FALLBACK.log`, `default-fixed.log`,
`html-audit.log`, `native-quality-rows.json`, `preparation-controls.json`, `kroko-acquisition.json`,
mutation, captures and manifests of sync/promovare. Live is checked periodically; historical foundations
and parallel changes are preserved. Holdout, endpointing, long rotation and microphone remain open; Past
smoke does not certify general ASR.

The final check executed 12 more native component/quality PASS cases on the final code. The 11 protocol
negatives passed twice more after the default reactor with the same timeouts; these are smoke reps, not
a measurement of long-term stability. 45 Markdown/corpus/workspace final checks passed; the model,
original acceptance tests, and protected artifacts are compared to the manifest before promotion.

<a id="2026-11-01--edacc-v1-micro-wer-și-surse-reale"></a>
## 2026-11-01 — EdAcc V1, micro-WER and real sources

Initial snapshot 6436427, reconciled live to c44d755. Concurrent migration to Core C2 / Reporting J9 is
fully preserved; user explicitly accepted seven Maven modules plus Core binary, eight logic components.
The JAR/POM pairs, original Reporting implementation, fixtures and thresholds remained unchanged.

The EdAcc V1 selection was fixed at 08:52:24 UTC before inference: 32 utterances, 16 voices, 12
non-English L1 and four controls, 11 L1 non-English families. Pool 1,600, two utterances per speaker,
fixed hash ordering. Clean and white noise 20/10 dB produce 96 correlated variations, without crop.
Provenance/license, references and hashes are in [atlas](../audio/ATF_Speech_Holdout.md). Overlap drive is
unknown; we do not claim train-disjoint.

Speech has the new CorpusWordErrorRate: exact long counters, valid denominator, distinct silence
insertions, and denied overflow. Test Speech owns selection, deterministic noise, strict matrix, and
native samples. The consumer Main projects the corpus context and derived summary, without reevaluation in
the renderer or invented quality PASS. Preview remains 240.

The first native run, on physical C2/J9, executed all 96 entries: 2 PASS, 94 quality FAIL, zero
ERROR/SKIP; summary FAIL is additional. Micro-WER clean 48.41%, SNR20 49.68%, SNR10 53.38%; ALL correlated
50.49%. The rate is not a percentage average and does not hide a FAIL clip. Diagnostic without margin
scoring gives 38.60% clean; removing diagnostic-only tags gives 38.17%. Policy WER and gate officially not
were changed.

Two previously pinned sources have the same frames and raw/final texts in fast-paced replay. At
edacc-06607, 42 s and 32 reference words, there is additional text; audit temporal/pe speaker remains
open. We do not remove the case after the result and do not use another recognizer as a human reference.

Extent revalidation passed components/projections but had 21 ERROR after an exchange TIMEOUT; the fallback
one evaluated all inputs and kept 95 quality/summary FAIL, plus a separate close ERROR. Profiles and
budgets remained the same. The first full run remains proof WER; reruns are regressions of previously seen
entries, not new holdouts.

Launcher Invoke-SpeechHoldout.ps1 offline recreated from cache read-only 96 files and an identical
manifest SHA-256; corrupt cache denied before build, no fallback. Bootstrap/build/cache Maven have their
own TMP root. Transcribe-Speech.ps1 no longer lists retired source Core. Build command succeeded; the
first sample Whisper expired in the sample version, before ASR. No successful operational transcript is
declared from this sample.

The default first reactor exposed a TIMEOUT in fixture to the malformed/duplicate protocol. Mapper
initialization alone did not warm up bending Request/Reply. An extended warmup was tried in TMP only, but did
not remove time from startup. It is not promoted; Original fixture and timeout remain by-identice with live.
The three failed logs are kept; the default reactor is not declared green.

[Source guide](ATF_Speech_Source_Workflows.md) documents local command, YouTube finished, native Teams and
Windows captions. Real YouTube, Teams and microphone capture in J3 remained open at this checkpoint. The outstanding work
have been moved to contracts; CORPUS-01 keeps oracle audit, development disjoint and blind V2, no tuning
on holdout seen.

External evidence: C:/Users/Cristi/AppData/Local/Temp/atf-j3-holdout-cc11614463974cb09c03acf3d0000edf.
Preregistration, frozen-selection, acquisition, first-native-context, first-holdout-rows,
first-cohort-summary, diagnostic-word-error, logs, sync manifests and reports delineate the increment.
Nothing generated is promoted live. Historical controls remain at the original bases.

The focused check passed 79 cases: four pure micro-WER, eight fixture/projection and 67 governance, zero
FAIL/ERROR/SKIP. Cache Maven end is own TMP. This is technical scope, separate from default unstable
reactor and red gate ASR. The control is archived without rebasing.

The browser checked both J9 renderers: assertion-step separately, component table with 99 comparisons, End on
last row, Enter/Space on nested disclosures, and L1/speaker/condition/hash metadata. In the long case, the
comparison preview has exactly 240, and the Transcript / complete has all 527 characters, without losing the
tail. Derived Summary now has category DERIVED, permanently checked in both renders, with no inherited
LOCAL_INFERENCE. browser-extent-complete.png and browser-fallback-complete.png captures are in TMP, along with
the logs.

Final source revalidation keeps the same 79 PASSes, including the new limit referenceWords >=
speechUtterances. The runner's three checks deny existing corpus, ancestor junction, and corrupt cache,
without fallback. Native operation is not automatically resumed after timeout; no limit has been relaxed.
The final manifests retain the original C2/J9 and smoke corpus.

Pre-promotion sync detected J10 parallel delivery. The README conflict was resolved additively, keeping
the live document and the J10 acceptance link in full, then the holdout section. POM/provenance, the two
J10 files and the owner docs were taken without modification. Hash JAR J10:
CE527BA085FC216656B7E4DFBF11C71193FBACE2CEE17C2B40E2AEDECB0F0AC9. Native J9 proofs are not renamed as J10;
the new pair is revalidated separately. Core C2, seven modules and the original thresholds remain
unchanged.

On the physical J10, the technical selection is again 79 PASS, zero FAIL/ERROR/SKIP. Launcher JUnit
selected exactly three component iterations and one E2E JFK iteration without changing tests or data:
Extent 4 PASS; first run fallback 3 PASS and a startup TIMEOUT before audio. An automatic retry is not
added; the failed run remains in the log and HTML.

TAB J10: Enter opens neighbor SNR20 (aria-expanded=true and body 62.5px); Space closes it (false and body
0), and the CLEAN table remains visible at scroll 5774.4px, with the last row accessible. The sample is
distinct from the J0 generic acceptance and retains the component source without ASR.

On the replay sample, the original cwd was demo2 and loaded the default 100 character limit, not the J3
profile of 12,000. That execution does not validate the J3 configuration. native/Maven runs had correct
cwd J3. The new summary could also exceed the J3 limit when all 55 groups were in one body. The projection
is now separated into the four families, with JSON fully preserved; the sample checks each body against
the budget and the equality of all groups with the complete artifact. Does not change Reporting, preview
240 or J3 configuration.

The audit of the order recordReplay → recordCorpusContext also identified a typed link loss at WAV: save
was rebuilding the list, deleting the previously added link. The adapter now keeps checked links
separately and reattachs them on each persistence. Sample DTO without ASR asks for WAV, manifest and
receipt simultaneously; metadata and hashes remain original.

Final on J10: 81 technical PASS checks — four micro-WER, ten fixture/projection and 67 governance. Small
selection has 4 PASS in Extent and 4 PASS in explicit fallback rerun; the first startup error is retained.
Witness native final executed exactly edacc-00664-CLEAN: one FAIL WER expected, nil SKIP/container FAIL, exit
1. HTML simultaneously keeps WAV link verified and manifest. It's not a new blind holdout.

Final TAB on J3 profile correct: both renders show all 55 groups, in 329/5594/5703/5698 character panels,
with no truncation marker. End reaches the tail of the last panel (about 3947px). Replay DTO is marked
TEST_FIXTURE/ARTIFACT_REPLAY, with full text 527 and preview 240; it does not count as an inference. The
native evidence and the original verdict remain separate. The source is frozen for promotion.

## 2026-11-01 — device prototype before concurrent live reconciliation

Owned staging: `j3-devices-adc0676a2639` under TMP, with a private Maven cache,
external runtime/model references, run directories and fresh reports. The live
baseline contained 502 source/deployment files. This initial stage used eight modules/J8. Concurrent live migrated to seven modules with Core C2, Reporting J9 and Kroko/native text; the device increment was subsequently rebased without restoring old sources, binaries or resolved quality TODOs.

The [device atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
records explicit source/role/ID, isolated JNA 5.19.1 child, shared conversion,
STA/MMCSS ownership, native zero render keepalive, bounded producer/pipe,
STOP/cancel and independent count/hash delivery. Source proof precedes ASR
finish; empty PCM, later loss, invalid protocol, cleanup or correlation failure
cannot publish a complete composite result. Raw and formatted ASR text retain
the original independent quality contract and effective preview default 240.

The capture boundary has 45 unit/controlled-process regressions. The generic
observed-child timeout test moved to the process owner with an injectable
package-private monotonic clock and a separate real-clock check. The fixture
publishes its PID atomically and uses bounded JVM resources. Shared bounded
process drains/termination now use dedicated platform threads, avoiding Java
21 Windows virtual-carrier pipe pinning. Product deadlines did not increase.

The complete default reactor passed: **927 discovered, 911 PASS, 16 opt-in
SKIP, zero FAIL/ERROR**, eight modules. Native buffer experiments used
100/250/1000 ms; a capture-only interpreter experiment did not help and was
reverted. Two ASR threads completed one finite microphone/ASR smoke; this is
technical delivery, not microphone acoustic acceptance. Other physical probes
retained their actual discontinuity verdicts and cancelled prefixes.

An independent TMP-only NAudio 2.2.1 comparator recorded five later glitches at native 44.1 kHz/stereo float
and six at canonical PCM in two-second runs. It had no JNA/ASR and saved no audio. NuGet package/assembly
provenance stays in the owned diagnostic directory; no .NET product runtime was introduced. This rejects a
Java-only explanation, without proving a sole hardware cause.

Component fixture receipts were moved under the external report directory;
links survive invocation cleanup. Consumer projection keeps the complete typed
capture request/statistics and neutral INFO, with independent collapsed Kit
comparisons. Overview still shows the effective 240-character preview.
The old-profile synthetic failures in this historical stage do not reopen the concurrent Kroko/native-text fix.

Physical continuity and joint quality/latency remain open in
[active feedback](../feedback/ATF_Speech_Live_Audio_Feedback.md). No native loss
was hidden, no capture prefix replayed and no default/background recording
or volume/privacy-setting change introduced.

## 2026-11-01 — device delivery on the reconciled binary consumer

All builds, caches, models, process diagnostics and HTML remain in the owned
TMP increment. Two live changes were reconciled explicitly: first the
seven-module Core C2/J9 deployment and Kroko/native-text policy, then the
delivered J10 pair. Root POM, current binary bytes and historical provenance
are preserved; no Reporting/Core implementation or removed Core source returns.

### C2/J9 checkpoint before J10

| Run scope | Current result |
|---|---|
| complete default reactor | 773 cases: 756 PASS, 17 opt-in SKIP, zero FAIL/ERROR |
| capture/process focus | 53 PASS; includes all 45 capture-boundary cases |
| independent Sherpa wire/cleanup regression | 11 PASS |
| native Extent consumer | 14 cases: four PASS, ten ERROR; plus the separate 11 protocol-unit PASS |
| native fallback source suite | eight cases: two fixture PASS, six physical ERROR |

Earlier current-stage broad checkpoints failed: 662 cases had 11 FAIL/20
ERROR, then 729 cases had four ERROR. The final default PASS follows the
JDK-only capture/Sherpa wire adversaries and bounded child JVM resources,
without increased product deadlines. Sherpa termination now uses a dedicated
daemon platform thread, matching the other Windows process boundaries.
The real legacy-charset console probe passed focused/final runs but exceeded
its gate in prior broad runs; this remains performance context, not a charset
defect or a measured startup SLA. Earlier logs are retained.

All twelve J9 physical probes reject later native discontinuities. Four file
cases exceed cold startup; the completed padded speech case retains WER 0.00
at maximum 0.15 and noise stays empty. Those are context-specific results,
not a reopening of the concurrent Kroko lexical fix or continuous acceptance.

### Current C2/J10 reconciliation and acceptance

| Run scope | Current result |
|---|---|
| complete consumer test selection plus governance | 111 cases: 94 PASS, 17 explicit SKIP, zero FAIL/ERROR |
| capture component classes, Extent | two fixture PASS, two physical ERROR from later discontinuity |
| same capture classes, fallback | two fixture PASS, two startup-deadline ERROR before native completion receipt |

The J10 selection initially matched no cases; that empty green log is archived
as `j10-empty-selector.log` and is not acceptance. Exact class names produced
the 111-case gate. Upstream `failIfNoSpecifiedTests=false` never authorizes
an empty consumer selection. The 773-case full-reactor proof is J9; J10 has
the targeted gates above, not an attributed rerun of every unchanged module.

Sixteen rejected source directories publish neither `capture-delivery.json`
nor composite `live-speech-receipt.json`. Fourteen have native FAILED /
DISCONTINUITY receipts; the two J10 fallback startups retain parent failure,
request/command and bounded diagnostics without inventing a worker receipt.
Persistent external fixture references were checked after invocation cleanup,
including the displayed request SHA-256.

Both fresh J10 renderers were inspected in TAB. Five-row assertion tails and complete capture JSON remain
accessible. In Extent, mouse/Enter/Space on the microphone scenario preserve the system scenario's expanded
body and final assertion; AX state and rendered geometry were checked. Native fallback disclosures remain
independent and keyboard operable. Both show effective preview 240. The common System asymmetry remains six
fields versus one, raised historically as METADATA-05 at J0; the [display
contract](../governance/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) defines the subsequently adopted
behavior; the existing navigation-contrast gap remains separate.

The next acceptance priority is stable declared microphone/loopback operation
with independent speech, complete tail, startup and source-to-caption budgets
together. Neither a bigger buffer nor ignored flags closes this criterion.

<a id="2026-11-01--reconciliere-comună-holdoutdevice-pe-c2j10"></a>
## 2026-11-01 — joint reconciliation holdout/device on C2/J10

Final Sync detected 52 noi/modificate files and 11 actual conflicts in documentation and
SpeechObservation. Reconciliation is additive: corpus and capture have distinct fields/projections, same
persistence with six arguments, retained links, and denial of two sources PCM. Libraries and thresholds
are preserved. No parallel agent capture/process file is replaced with the old copy and source Core is not
restored.

The final default reactor has 791 cases: **770 PASS, 21 SKIP opt-in, zero FAIL/ERROR**; duration 5 min 50
s. The 11 samples wire/cleanup pass after taking over the opponent JDK-only and dedicated threads from
live. We have not increased budgets, started devices, and are not assigning this PASS a new ASR
acceptance. The first red logs are kept, not renamed or deleted.

The source guide now includes LiveSpeechCommand and Windows explicit profiles, with STOP versus cancel,
partial/final consoles, and external receipt. The catch is no URL resolver, default mix, export TXT/Extent
of file command, or continuous acceptance. Physical device agent samples remain separate from the holdout
increment; we do not declare that the implementation is lacking.

The browser independently confirmed J10 System: six facts in Extent versus one in fallback, on the same two
replicay scenarios. Preview is 240 in both. Feedback surgical REPORT-SYSTME-METADAME-117 belongs to J0;
implementarea/regresiile Reporting is not copied to Speech. PNG browser-j10-system-extent / fallback are kept
in the incremental directorate.

On the final combined source, the exact selection of three component iterations and one E2E JFK has **4/4 PASS
in each renderer**, zero FAIL/SKIP/container failures. Witness EdAcc is separated: one executed case, one
quality FAIL, zero SKIP or container failure, exit 1; verified and manifest WAV links are preserved. It's not
a new blind selection and it doesn't hide the original 94 failures. The new reports are
capture-final-EXTENT/FALLBACK and capture-final-witness; Presentation replay is separated in
capture-final-render.

In the browser, CLEAN has 99 comparisons and each noise condition 163. End reaches the final line of
CLEAN; Space on scenario SNR20 keeps scrollTop 5774.4 of CLEAN table. Fallback E2E starts collapsed, Enter
opens comparison WER 1/22 to original 0.20 threshold, and evidence keeps LOCAL_INFERENCE origin and
measured times distinct. Corpus tests keep the 0.15 threshold; the JFK gate difference is pre-existing and
not a relaxation.

Final government denounced a new local link outside to work J0. The handoff reference is now ID + text path,
keeping the J3 document limited without the guard relaxation. The original 66/67 log remains. TAB on the
combined source reports again confirms all 55 groups and End to tail in both renders; preview 240 retains
separated from full bodies.Final captures are in TMP, no new inference.

Selective delivery via Core guard promoted the 38 approved files. Live check of the 426 files in the
reconciled manifest has zero differences; the 16 protected inputs, C2/J10 pairs and seven modules are
retained. After passing, the eight tests corpus/workspace have 8 PASS on live, with classes and output only in
TMP. The final full governance from the internship has 67/67 PASS. Feedback J0 was promoted separately, single
document, with verified hash; no was changed Reporting implementation.

## 2026-11-01 - VirtualBox capture publication and startup diagnostics

The requested target is the current VirtualBox Windows guest, not a proposed
physical Windows replacement. The owned stage is
`%TEMP%/j3-capture-fix-58603d01f967/stage`; source, builds, device/inference
runs, reports, diagnostic CSVs and rejected variants are separated there.
Core C2/Reporting J10 and the seven-module catalog remain unchanged.

The corrected producer no longer writes READY synchronously after native
Start. A dedicated writer owns the start gate, header and PCM pipe; blocked
publication cannot prevent native draining. Queue exhaustion still invalidates
the stream. Failed native Start emits neither READY nor PCM. The child now
uses a bounded JDK-only request/readiness/terminal wire, while the parent
retains JSON audit and both binary references. Startup failure keeps the last
observed phase and typed cause. Artifact annotation is idempotent for the same
run, preserving the cause chain without duplicated directory suffixes.

The first focused checkpoint has 55 PASS, zero FAIL/ERROR. The final capture
selection in the clean reactor has 60 PASS, including 21 real child-process
protocol cases. An independent JDK-only byte fixture verifies the exact
161-sample tail and parent JSON projection, and rejects wrong hash, truncated
receipt and trailing bytes. It does not reuse the production codec/receipt
constructors. The legacy JSON adversary prepares its real deterministic reply
before READY; STOP measures transport/cleanup without disposable warmup calls.
Production and existing negative-test budgets are unchanged.

| Fresh renderer | Fixture projection | Actual source components | Device/persistent-ASR E2E |
|---|---|---|---|
| Extent | 2 PASS | 2 TIMEOUT before timely READY; last phases READING_REQUEST / OPENING_DEVICE | 2 ERROR at Sherpa startup before device open |
| Fallback | 2 PASS | microphone TIMEOUT at OPENING_DEVICE; loopback DISCONTINUITY after packet 17, flags 1 | 2 ERROR at Sherpa startup before device open |

Each selection executes six cases, zero SKIP/container failures: two fixture
PASS and four ERROR. The ASR startup errors retain exchange TIMEOUT and
external stderr; they are not new measured WER or caption latency. These
separate source attempts do not replay a previously uncertain prefix. Across
the eight task-owned capture directories (including earlier rejected startup
experiments), zero complete capture-delivery or composite FINAL receipts exist.

Diagnostic-only two-second native probes still observed later flags and long
waits. Polling at 2 ms, Pro Audio, fixed heap and timer-resolution variants
showed no demonstrated continuity fix and are not delivered. The timer probe
overlapped a build; no causal isolation is claimed for it. Dispatcher caching
also failed to demonstrate an advantage and is not delivered. The delivered
worker retains Audio/HIGH, 50 ms event waiting and the original source gates.
No volume/privacy/driver/VM settings or unrelated workloads were changed.
Guest scheduling, Windows audio engine/driver and the host audio backend need
joint evidence; the guest identity alone does not identify the sole cause.

Fresh browser QA covered both native failure reports and both fixture reports: collapsed assertions, all five
comparison rows, mouse/Enter/Space disclosure, independent neighboring scenario state, complete capture JSON
and End through `workerCpuNanos` plus closing brace. JSON scroll reaches 496.8/995 px in Extent and 476/976 px
in fallback. The native failed receipt reference retains its full URI and SHA-256. Effective preview is 240 in
both renderers. The existing System metadata asymmetry remains six fields versus one, already owned by J0; no
Reporting implementation or library bytes are changed here.

Continuous microphone/loopback transcription in this guest remains unaccepted.
The producer correction and honest diagnostic containment are delivered code
improvements, not a claim that the observed endpoint or recognizer met the
unchanged acoustic/continuity/latency gates.

The clean seven-module checkpoint executes 806 cases: 784 PASS, 21 explicit
opt-in SKIP and one documentation FAIL. All code-module checks pass. Governance
correctly detects an invalid UTF-8 byte in this new journal heading; that byte
is corrected, not accepted by weakening the guard. The complete final
67-case governance selection then passes, zero FAIL/ERROR/SKIP. This is a
scoped rerun after a documentation-only correction; the original failed log
is retained. Across the reconciled per-module results, 785 PASS and 21 opt-in
SKIP remain; no default device or model inference is claimed.

<a id="2026-11-01--audit-original-development-disjunct-și-v2-păstrat-orb"></a>
## 2026-11-01 — original audit, development disjoint and V2 kept blind

New atf-j3-reference-audit-3cbe9813ce2a4abeb901acd51ace703e stage, with its own Maven cache. Initial snapshot 426 files, c44d755; live advanced to 9f5cd2f with no content differences. The Git index of stage is reconciled, without changing the live source. Physical Core C2 and Reporting J10, seven modules + Core binary, remain preserved.

Range 0–8388607 from the original EdAcc archive provided about 5.5 GiB of test metadata without the full download. Hash STM/segments/utt2spk are under the authority of test-only. All 32 V1 references/speakers/intervals correspond; the original 96 receiptss are reproduced, with sample counts, WAV, PCM and WER. Components have reconciliation PASS, no new inference or aural attestation. 06607 retains the same upstream interval of 41.92 s and remains semantically unconfirmed.

Metadata-only encountered rate limiting after 52 pages; the log is kept. The new selection explicitly uses the available pool of 5,900 rows, with no ASR results. Development: 16 surse/8 voci/4 conversations; V2: 12 surse/12 voci/6 conversations; all conversations are disjoint from V1 and between partitions. 84 variants, refs, hashes and protocol were frozen before inference. The pre-inference amendment corrected the third EOF to the existing limit of 32,000 without changing the product. V2 received no inference.

Development EOF 0.8 s: 48 quality FAIL, micro-WER 45.64%. EOF 1.6 s: 48 quality FAILs, 45.80%. EOF 2 s: 22 quality FAIL and 26 errors after exchange deadline; summary is additional FAIL in each case. The third candidate's partial rate is not eligible. No new profile adopted, no timeout increase and no automatic retry. The T=141/chunk=128 hypothesis does not become a single fix.

Coverage typed is in the consumer's main: expected/evaluated/missing and COMPLETE/INCOMPLETE/UNKNOWN; summaries V1/study explicitly pass scope. The assessment and verdict remain independent. The first focused tests have 20 PASS: 15 units and five components; later extension adds payload WAV comparison via independent reader.

The first portable sample redid audio, but refused manifest hash: Map order per JVM changes serialization. I did not change the authority after ASR. The preparer now compares all values ​​with the original pins and copies exactly bytes of the frozen resource. The first compile error and incorrectly quoted command Maven are also preserved; later corrected runs have 12/12 and then 20/20 PASS.

At the user's request, the ambiguous case does not condition continuation. Added JFK pinned control with strict 0.15 threshold and end check. V1 remains intact and the control does not declare conversational acceptance. The review package remains a facility test-only without autoplay/ipoteze ASR/automatic approvals.

External evidence: C:/Users/Cristi/AppData/Local/Temp/atf-j3-reference-audit-3cbe9813ce2a4abeb901acd51ace703e. Initial/final plans, amendment, pre-inference pins, source sync, native logs, portable manifests and reports delineate each claim.

<a id="checkpoint-final-de-referințe--verificări-și-rezultate-roșii-păstrate"></a>
### Final Reference Checkpoint — Retained Red Checks and Results

The periodic synchronization took 18 files of the device increment and additively reconciled the three common documents without losing the parallel contribution. A new build targeting the pooled source has passed. After completing the audit attachments, final-artifact-targeted-gate.log has 93 PASS: 4 WER units + 22 consumer units + 67 governance; zero FAIL/ERROR/SKIP. This is the selection declared in REFERENCE-STUDY-J3, not ASR support or full default reactor.

The previous default try, final-default-reactor.log, runs 666 cases before shutting down the reactor in
Speech: 661 PASS, four FAIL and one ERROR, no SKIP. All five are in unchanged NativeProcessTest: stdout/stderr
timeout, three overflow retries with TIMEOUT instead of OUTPUT_LIMIT, and the lack of PID on the interrupt
sample. isolated-native-process.log subsequently has 14/14 PASS on the same class. We don't automatically
attribute the cause to the environment and increase the five seconds. ENGINE-01 retains the
cold/warm/readiness diagnostic and distinct phases. The complete output of the device agent is documented
separately in its entry and does not replace this log.

The first strict JFK selection has 3/3 PASS per renderer. Reconciled recheck Extent has two PASS and one
startup ERROR at BASELINE; the worker timed out in the handshake, with startupTimeoutMillis=30000, not in a
WER comparison. Stderr and startup-failure.txt are kept in sherpa-engine-3826610149123272533. There is no
hidden retry. The final fallback selection is 3/3 PASS, including separate assertion for the last token and
all 176,000 samples. We do not claim repeated stability or an EOF advantage from this difference.

artifact-proof-audit-EXTENT.log and artifact-proof-audit-FALLBACK.log each have 5/5 PASS, zero SKIP/container failure. They rechecked all 96 original proofs, including SHA payload WAV → native PCM, and the 84 study variants. ARTIFACT_REPLAY audit has no result ASR new: expected=false / actual=false comparison retains original FAIL verdict. In the browser I noticed the absence of the full inventory from the first version of this new report; the J3 adapter now attaches the exact read copy and V1 selection/pins via URI/SHA. There was no change to rendering policy J0. The three preparation refusals are existing output, checkout output, and corrupt cache; did not start build/ASR/network or created output refused.

The two artifact-proof-e2e each have a witness DEVELOPMENT/edacc-00711/CLEAN/Catalan, with WER strict 35%, S/D/I=4/3/0 and 20 reference words: quality FAIL, exit 1, zero ERROR/SKIP/container failure, all 105,760 samples delivered. The integral reference and assumption are the same in Extent/fallback. This witness does not consume V2. None of the three EOF development candidates is adopted; the 94 V1 failures remain intact.

Browser QA on final reports: mouse/Enter/Space, initially collapsed comparisons, independent neighbor and End
to last comparison in both renders. The CLEAN table has 354 comparisons and 355 header rows; viewport bounded
is 500px. Last line edacc-09037 keeps false/false. Extent reaches about 31,367 px, fallback to 23,703 px.
Archived attachments are local references with visible URIs and SHAs; we do not claim that their entire JSON
is inline. Case E2E has separate Reference / complete and Transcript / complete inline. Replay derivative of
the three summaries explicitly shows INCOMPLETE and 48 / 22 / 26 in both renderings; partial rate does not
receive full acceptance. Preview effectively remains 240.

Evidence includes final-extent-audit.png, extent-coverage-browser.png, preparation-negative-proof.json, portable-study-proof-corrected.log, and the aforementioned logs under the TMP root of this increment. The positive portable build redid all 84 variants and the exact 254e7e95ecc9e72bc4fb415f51acf1c5e8ef627624a868e5d9abb19ac19574ec manifest before the final audit metadata was populated. The technical score remains 87/100; development of the next candidate and independent review V2 have active criteria, no duplicate ToDo for mechanisms already delivered.

Selective promotion via AtfPromotionGuard delivered 42 files, preserving parallel contributions.
post-promotion-integrity.json checks all 431 baseline entries and 42 approved results: zero differences.
post-live-governance.log has 67/67 PASS, zero FAIL/SKIP/container failure, with classes compiled in TMP and
actual reading from live; compilation ran in staging. Core C2, Reporting J10, the seven modules and fixture
protected audio are unchanged. The approved manifest, backup and promotion.log remain in the TMP root of this
increment.

## 2026-11-01 - Explicit native family and canonical JSON startup

Owned source stage: %TEMP%/j3-runtime-2c47fd9403bd/stage. Live starts from
431 source/deployment files. Core C2, Reporting J10, root catalog and historical
provenance remain protected. No Recording/ASR/model preparation is enabled in
default tests. English README/atlas changes preserve the separate holdout work.

The pinned SDK autodetection constructs an additional ONNX session. Four
native no-audio ABBA probes use the same artifacts, two threads and 30000 ms
budget: AUTO 13066.6 / 18526.1 ms; explicit ZIPFORMER2 8629.0 / 7852.2 ms.
This motivates schema 3 with exact modelType and compatible schema-1/2 AUTO
migration, without inferring from modelName. The preparation manifest/script
now generate that explicit two-thread profile. All six hashes, corpus
references, text policy, padding and resource/time limits are unchanged.
Both independent pin-verification passes remain.

The first real explicit-family matrix still contains one 30000 ms startup
TIMEOUT; last phase CREATING_RECOGNIZER follows about 11 s of YAML profile
loading and another 7 s before native construction. Extent has 11 PASS / seven
ERROR; fallback 12 PASS / six ERROR, eighteen cases each. All six file quality
cases pass in each renderer. Those failures are retained, not relabeled.
The final child reads only canonical bounded JSON and no longer loads YAML
or SnakeYAML; strict binding, full pins and actual native construction still
precede READY. Codecs prepare their real readers/writers before readiness.

Startup and request operations use one monotonic budget including preparation,
write and reply parsing rather than restarting the wait after those costs.
Timeout context identifies startup or command/sequence. Speech-owned bounded
phase markers are shared with capture; incomplete markers cannot replace the
last complete record. CLOSE preserves diagnostic overflow and unconfirmed
cleanup. Native uncertainty poisons the owner without resend/replay.

The first targeted selection passes 95 Speech and four consumer tests; three
native opt-ins skip. After canonical JSON, the focused selection passes 61
Speech and four consumer tests; three native opt-ins skip. The 14 connection
regressions require malformed cases to execute rather than accept TIMEOUT,
prove one failed OPEN was not resent, preserve startup phase/cause, contain a
missing runtime and retain late CLOSE diagnostic overflow. Schema/type and
owned JSON negatives reject null/coerced/unknown/missing/oversized/truncated
input. No gate is increased.

Final real matrix uses the generated profile in prepared-guest-runtime, with every effective
thread/frame/resource/deadline setting compared with the original two-thread run profile before execution.
Both renderers execute 18 cases, zero SKIP or container failures. Twelve independently started native workers
publish READY; no startup TIMEOUT remains in that finite matrix. Six original WAV quality cases and all four
paced/cancel session cases PASS in each renderer, preserving the 1000 ms tail and original WER gates. Extent
has 13 PASS / five ERROR: the two projection fixtures and one finite microphone capture/ASR lifecycle pass;
five source attempts reject a later native discontinuity. Fallback has 12 PASS / six ERROR: all six source
attempts reject later discontinuity. No failed source becomes a complete transcript. One finite microphone
technical result is not stable continuity or independent acoustic acceptance.

The initial source matrix has twelve discontinuity receipts: eight maximum
observed Java ingress gaps below the 100 ms buffer, four above. This statistic
does not measure start-to-first-packet, host backend or driver service. A
separate two-source diagnostic keeps real zero output active after a one-second
initial preroll; both still reject a later flag. No guessed capture silence,
VM/timer/volume/privacy/driver change or duplex workaround is delivered.
The operator confirms Windows 11 Home 10.0.26300 host, WASAPI/HostAudioWas,
Realtek output, Intel Smart Sound input and HDA/STAC9221. Guest/host version
7.2.22 is observed separately. Host rates/buffers/ISR timing remain unmeasured;
no whole-host audio acquisition or upstream physical continuity is claimed.

A separate audit-chain gap is documented: a rejected source and cancelled ASR
session retain raw files separately, but have no OPEN identity/reference link
before first partial. This does not weaken the existing failure/no-final rule.
Continuous guest capture, correlated host timing, broader pressure and
independent source quality remain acceptance work, not claims of this fix.

The original affected-module clean reactor passes 468 cases: 447 PASS and
21 explicit opt-in SKIP, zero FAIL/ERROR; governance is 67/67. No task capture
directory was added by the default run. A final live drift audit then observes
42 concurrent changes (455 files), including the independent reference-study
increment. The four shared paths are reconciled in a fresh owned
reconciled-stage: the consumer adds only native model-selection metadata on
top of the new coverage/supporting-artifact code; three document EOF additions
retain both increments. Speech production Java initially matches the final
real matrix. A last invalid-input hardening then rejects a canonical JSON null
root explicitly rather than exposing a later NullPointerException; valid
profile parsing is unchanged. The original stage and logs are kept.

The reconciled affected-module reactor is BUILD SUCCESS: 491 cases, 465 PASS,
26 explicit opt-in SKIP and zero FAIL/ERROR; governance is 67/67. Default tests
add no capture directory. The final null-root/missing-modelType negatives and
connection/projection selection pass 24/24 without native opt-ins. The merged
consumer separately repeats six original native WAV quality cases and two
projection fixtures: 8/8 PASS per renderer, zero SKIP or container failures.
No V2 holdout inference is consumed by this increment.

Browser QA covers both final native matrices and the merged six-file quality
reports. Expected/actual model selection is ZIPFORMER2; the original WER limits
and final comparison row remain visible. Assertion groups start collapsed,
open through mouse/Enter, close through Space and preserve neighbor state.
Worker profile/settings/command/stderr references remain available. The finite
microphone receipt scrolls through its final workerCpuNanos field and closing
brace; source discontinuity retains ERROR and no complete-result claim. System
still displays effective preview 240. The existing Extent/fallback System-row
parity gap belongs to J0; Reporting implementation and binaries are untouched.

Delivery uses the reconciled 455-file live manifest, an explicit 33-path
approval list, recoverable backups and Core AtfPromotionGuard. Task-local
promotion/integrity logs and the separate live-reading governance result are
the delivery evidence; builds, models, captures and reports remain in TMP.
Continuous guest capture, pre-partial source/ASR identity correlation and
independent physical-source quality remain active feedback with no PASS claim.

## 2026-11-01 - Guest packet timing and timeout diagnostic retention

Owned stage: %TEMP%/j3-continuity-1bbeb962e79b/stage; baseline 459 files.
All builds, runtime, audio diagnostics and reports stay in this task's TMP.
Core C2, Reporting J10, seven modules, provenance and audio fixtures remain
unchanged. No startup/stop/wall/native-loss/ASR-tail/WER gate is increased.

CapturePacketTrace retains a fixed 32-row raw packet timing tail. Native
Start entry/return, first observed packet, event/clock-service calls,
read/ingress and the rejected original flags/position/QPC remain distinct.
Only terminal persistence touches disk; no waveform is added. Consumer main
projects a bounded complete text body and SHA reference in both renderers.
The [atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md#bounded-packet-timing-diagnostics)
defines UNKNOWN, omitted diagnostic rows, UTC bracket and per-packet ACCEPTED.
The source completion protocol and PCM queue policy are unchanged.

The first aggregate trace matrices execute fourteen cases per renderer:
eight PASS (six original WAV quality and two projection fixtures), six source
ERROR each. Seven of twelve observed maximum packet gaps are below 100 ms.
Two separate bounded GC/safepoint probes yield finite microphone delivery
and a loopback discontinuity after 230.02 ms, with no recorded loopback GC or
safepoint. The later split trace separates a 279.27 ms event-wait call from
clock service below 0.97 ms in that same source attempt. These are observed
call durations, not isolated OS/VM causation or a latency SLA.

The clock-start-order ABBA diagnostic yields A1 reject, B1/B2 reject and A2
finite delivery. The variant remains TMP-only. A finite technical microphone
or loopback result does not certify sustained continuity or acoustic quality.
All four attempted owned guest ETW session starts are denied (2147942405);
none is created. The operator supplies the host VBox.log locator and confirms
it is outside the sole X: mapping. No host log was read, no unrelated session
stopped and no OS/VM/driver/privilege/volume/privacy change made.

The split standalone matrices again pass all six WAV quality and both
projection fixtures per renderer. One source shows primary transport TIMEOUT
while its failed native receipt remains only as wire. The final parent now
retains that receipt after bounded termination as secondary diagnostic and
JSON. FAILED, STOPPED, truncated and foreign late-receipt negatives retain
TIMEOUT, deny evidence/final, retain primary cause and release artifacts.
No uncertain prefix/control is replayed. The original failed checkpoint is
preserved; its wire is not retrospectively rewritten as a successful case.

The full seven-module clean reactor before the final parent hardening passes
848 cases: 822 PASS, 26 explicit opt-in SKIP, zero FAIL/ERROR. Default capture
directory count remains twelve. The final affected-module reactor passes
503 cases: 477 PASS, 26 opt-in SKIP, zero FAIL/ERROR; governance is 67/67.
Logs: default.log, final-default.log, pre-split, native-*, order-probe.json
and gc-probe-* under the owned task root. No V2 holdout inference is consumed.

Fresh combined LiveCaptureSuite results on the final source, eight cases per
renderer, including two fixture cases and six actual source attempts:

| Renderer | PASS | FAIL | ERROR | SKIP |
|---|---:|---:|---:|---:|
| EXTENT | 2 | 0 | 6 | 0 |
| FALLBACK | 2 | 0 | 6 | 0 |

These physical failures remain failed acceptance. Browser QA, the selective
promotion manifest/backups, final live SHA inventory and live-reading
governance are retained as separate delivery evidence. Host/guest scheduling
correlation, continuous native continuity, pre-partial source/ASR identity
correlation and independent physical-source quality remain active feedback.

## 2026-11-01 - Portable host ETW and VBox collection preparation

Owned staging: %TEMP%/j3-hostdiag-9dc894059327/stage, baseline 462 files.
The increment changes operational tools, test-only script contracts and
documentation. Core C2, Reporting J10, seven modules, speech implementation,
audio fixtures, native profiles and all existing acceptance gates are intact.

The [diagnostic atlas](../../tools/speech/diagnostics/README.md) owns the portable
collector, WPR profile, interruption recovery and explicit guest metadata
export. Host commands always include their ID-derived named instance. A
controller lease refuses concurrent recovery; manifest/profile tampering,
existing/checkout/VM output, invalid ownership, zero-without-ETL, denied start
and failed cleanup remain explicit failures. No default/global WPR cancel,
VM command, elevation, execution-policy change or transfer service is added.

Snapshots retain exact initial-length prefixes from shared read-only handles,
hashes and clock brackets. Native stdout/stderr retain original bytes, unique
names and hashes. WPR observes audio and scheduling/DPC/ISR through bounded
memory buffers, without sampled-profile interval changes. Host markers carry
the shared ID; guest export keeps missing files explicit and excludes PCM,
transcripts and models. Export does not infer an ASR identity or source PASS.

governance.log and final-governance.log are BUILD SUCCESS: 133 Kit plus 69
governance cases, zero FAIL/ERROR/SKIP with the explicit allowed PowerShell.
The final source focus final-contracts.log passes 40 cases, including 60
controlled PowerShell contract checks. They exercise actual files, leases,
hashes, literal arguments, nonzero stderr and owned-helper timeout; ETW and
host boundaries are controlled fixtures. default-opt-in.log independently
has parser PASS and functional SKIP without the explicit executable property.
These tests never open audio or create an ETW session.

Windows PowerShell 5.1 parses all four scripts. Its local -File policy blocks
execution; no policy is changed. Functional checks execute the already
permitted PowerShell 7 runtime. Read-only WPR enumeration accepts the generated
profile on this guest. A ZIP containing the six portable source/docs files
and a bundle manifest is CRC/SHA verified, extracted outside the checkout and
successfully exercised in PLAN_ONLY; profile enumeration passes there too.
bundle-proof.json retains the archive SHA and per-file manifest verification.

Actual elevated host acquisition, ETL coverage/loss review, measured clock
offset/drift, causal attribution and continuous physical acceptance remain
open. The host VBox.log locator remains operator-provided and was not read
from this guest. Current X: mapping, VM/audio settings, privileges and source
quality/latency policies remain unchanged. Tracing overhead and independent
clock domains are explicit review limits. Script preparation is documented
as delivered rather than duplicated as an active implementation ToDo.

Selective Core promotion uses the explicit live manifest, backups and full
SHA inventory. Live-reading governance is run separately with the same
explicit permitted PowerShell. The portable ZIP and all test/build artifacts
remain in this task's TMP; only source and documentation are synchronized.

<a id="2026-11-01--host-trace-stop-timeout-și-handoff-către-vm"></a>
## 2026-11-01 — host trace stop timeout and handoff to VM

J3 `test-compile` switched to stage own TMP before capture; the tests were not executed. The first WPR
release refused the `HostAudio.wprp!ATFJ3Host.Light.Memory` selector; `wpr -profiledetails` validated
`HostAudio.wprp!ATFJ3Host.Light`. The spot fix is ​​in `tools/speech/diagnostics/SpeechDiagnostics.psm1`
and remains uncommitted.

The host capture with ID `ef31daa9-6ee1-4e3b-9fd8-f8d2df9d425a` started at 19:22:11 UTC and ended the
window at 19:25:12 UTC. WPR Status: 0 lost events. `wpr -stop` outperformed native deadline by 60s;
unscoped succeeded, WPR stops logging, and receipt remains `FAILED / CANCELLED`, not claiming a full ETL.

Saving offline from temporary WPR files produced
`%TEMP%/ATF-J3-host-028f00f3f43d41b482f74b9248363217/host-recovered-partial.etl` (80,740,352 bytes,
SHA-256 `947f43e7181bf627e53b9d27320404d184cb884501e3a39e7a1128ca1a3275c6`). `tracerpt` processed
1,810,819 events with 0 lost over 190 s. This ETL is recuperat/partial, does not change the WPR verdict
and does not certify coverage of markers or audio.

No guest sample was confirmed in that window; guest export and correlation on the same ID are missing. Handoff
remains open until the VM owner runs a pre-compiled device sample after `ATF_HOST_TRACE_READY`, exports
exactly the artifact on the same ID, and WPR completes `-stop` within the stood bound deadline. Receipt
original host and save files remain in the TMP directory above; the original receipt retains its failed status.

<a id="reconcilierea-probelor-de-diagnostic-și-raportare"></a>
## Reconciliation of diagnostic and reporting evidence

The 2026-11-01 revision kept three distinct results for diagnosis scripts. The selection in the reactor
exceeded the wrapper budget of 60 s. An isolated selection later failed in the controlled child at its 10 s
budget.

After patching the WPR selector to .Light, the isolated selection went 2/2 in 15.266s with 60 checks. read-only Profile check did not start a capture. The separately recorded host run remained FAILED/CANCELLED, with partial ETL and no associated guest sample.

WAV components published seven assertion invocations in each renderer. The check since then tracked disclosure and the last negative comparison. The domain was component reporting, without inference or device.

Proof retention on failure is tracked in [DIAGNOSTICS-03](../feedback/ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence). The physical correlation remains at [MICROPHONE-01](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-microphone-01--captură-și-transcript-final-fără-pierderi-ascunse).

## 2026-11-08 — YouTube direct preview, device PCM identity and J0 build facts

The [source workflow](ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental) adds an explicit YouTube watch URL with pinned extractor and FFmpeg. The extractor selects active HLS; FFmpeg publishes PCM directly to the existing streaming session. The initial MPEG-TS remux failed on duplicate DTS with strict error handling in the local probe; direct PCM passed without relaxing that handling. Input loss and unconfirmed EOF retain the latest partial and cannot authorize a complete transcript. The Windows path checks ordered PCM and its digest at the ASR boundary against the capture receipt before calling `finish()`.

The factual documentation check adapts the secure direct-child POM reader and independent negative cases from J0's `DocumentedBuildContracts` at commit `6c6cdc94e6a09951054d12afe403d932df9ecabb`. The donor file SHA-256 is `e56632ae711d103d6083383fa2b2631e7fee5c192084ae3764a27152e9b651ec`. J3 checks the declared source module count and Test Speech's direct Test Kit scope. No J0 code, JAR, or Maven structure changes were needed.

The isolated TMP reactor passed 13 transport/capture tests, four audited component invocations with Extent J24, and 80 governance/library checks. The same four component invocations passed with fallback. A real pinned FFmpeg process decoded a local 4,097-sample WAV and retained its last partial frame. With synthetic metadata on loopback, yt-dlp 2026.10.26 blocked non-live before the first HTTP request and returned 2,048 PCM samples before release of the HLS tail. The total was 193,536 samples. This exercises transport with real binaries and bypasses the YouTube resolver.

HTML structure retained the collapsed assertion groups and expected/actual values for no FINAL, cancellation and no replay. The checks used no broadcast, model inference or physical device. The real-source proof remains in [live audio feedback](../feedback/ATF_Speech_Live_Audio_Feedback.md).

## 2026-11-08 — public YouTube EN and microphone evidence

The older FRANCE 24 URL `Ap-UM1O9RBU` was unavailable. The resolver confirmed
that [FRANCE 24 English](https://www.youtube.com/watch?v=HvZt-nh9sGg) was
live and selected HLS format 234 with yt-dlp 2026.10.26, Deno 2.9.8 and
FFmpeg 8.1.2. The actual J3 command used the pinned Kroko ZIPFORMER2 profile.
Schema 2 requires the Deno pin and disables implicit JS runtime selection.
Operator stop kept both runs partial-only.

| Run | First PCM from acquisition | First text from acquisition | PCM to first text | PCM acknowledged / read |
|---|---|---|---|---|
| YouTube window 1 | 7.727 s | 7.991 s | 263 ms | 478,720 / 478,720 |
| YouTube window 2 | 6.340 s | unavailable | unavailable | 798,720 / 798,720 |

Window 1's external process-start-to-text was 24.056 s. Window 2's worker
startup was 2.881 s; its 49.92 s PCM prefix was nonzero (peak -15.7 dBFS)
and no nonblank text was emitted before the operator stop. Neither run
measured the broadcaster's clock, missing upstream samples or acoustic WER.
The available English captions were automatic. Both local counts were
reconciled against the Sherpa cancellation receipt and retained PCM length.

The guest exposed `Microphone (High Definition Audio Device)`. The explicit
speaker-to-microphone fixture could not complete native continuity. With a
100 ms buffer WASAPI rejected packet 6 after 5 accepted packets, with 780
samples captured and none published. With a 250 ms diagnostic buffer it
rejected packet 36 after 35 accepted packets, with 5,656 captured and
5,120 published and processed. The largest observed ingress gap was
167.635 ms in the second run. Both receipts record zero queue drops; native
loss size, physical host routing and microphone WER are unproven. No
discontinuity rule or default buffer changed. The worker diagnostic now
matches the trace's one-based packet sequence and distinguishes its cause.

The separate file control passed all six original gates with the same
runtime/model, including WER 0/10 (S/D/I 0/0/0, maximum 0.15) on the pinned
playback phrase. This does not certify microphone or YouTube quality.
Both microphone Extent reports retain the actual failures. The YouTube
reports carry local transport comparisons as observedions, without an
acoustic verdict. All audio, profiles and reports remain in owned TMP.

## 2026-11-08 — referenced YouTube window and guest trace

The operator-selected [QA Teams video](https://www.youtube.com/watch?v=efFkyPJzO8w)
provided automatic captions only. J3 replayed its first 35 s as a separate
timing observedion. The 16 s [NASA Video window](https://www.youtube.com/watch?v=xSdHina-fTk)
used the publisher's original English caption track `en-Jyun0WSqg2k`. The
first four cues and the audio window were hashed before inference. Only
speaker labels were removed from the reference. Both windows were VOD.

| Window | First text from replay start | Delay after the triggering frame was due | PCM read and acknowledged | WER |
|---|---|---|---|---|
| QA Teams, 0–35 s | 1,037.411 ms | 77.411 ms | 560,000, matching SHA-256 | unavailable |
| NASA, 0–16 s | 2,313.796 ms | 73.796 ms | 256,000, matching SHA-256 | 45.45%, 10/5/0 S/D/I, 33 words |

The first text and EOF tail are now measured on the same post-OPEN replay
clock. The local tails were 157.028 and 92.573 ms, respectively. Both retained
WebM files had a maximum observed packet timestamp gap of 1 ms and no
overlap. These observedions cover local files and replay. The upstream
loss and broadcaster-to-text delay are still unmeasured. A separate
punctuation-insensitive NASA diagnostic gave 40.63% over 32 words. The
existing WER normalization remains the authority for the 45.45% result.
Extent and fallback classify both WER observedions as informational.

The guest microphone E2E probe `b6107ccf-c2c6-4ea0-90c8-f1dd28920a02`
rejected packet 20 after 19 accepted packets. The worker captured 3,056
samples, published 2,560 and recorded zero queue drops. The largest
observed ingress gap was 49.864 ms. The packet carried the native
discontinuity flag. The probe produced a failure report and a
metadata-only export of that exact capture. The Windows host and its
VBox.log were inaccessible from this guest. The collector bundle and
prebuilt guest launch were prepared, with no matching host ETL available
for this invocation. Host attribution, native loss size, microphone WER
and microphone-to-text latency remain unresolved.

The worker lifecycle verification exposed a race in the STOP fixture. Its synthetic product could continue
after the intense fourth package until the controller consumed STOP and could overflow its quue. The fixture
now senses exactly four packages in that scenario. The explicit overflow and deadline fixtures still produce
continuously.

## 2026-11-08 — correlate microphone failures to the exact ASR session

The stream port now exposes a diagnostic reference after OPEN. The live
capture failure artifact links the ASR terminal receipt with the session ID,
acknowledged sample count and SHA-256 when available. The guest export and
report use the existing failure artifact. The primary capture error remains
the thrown error.

The VM microphone rejected packet 33 after 32 accepted packets. The largest
observed guest ingress gap was 26.090 ms. The worker captured 5,169 samples,
published 5,120 and recorded zero queue drops. The linked Sherpa receipt was
CANCELLED and confirmed 5,120 samples. The ID and hash reconciled with the
receipt on disk. The exported failure artifact matched the original bytes.
Native loss size, microphone WER and host attribution remain unresolved.

Controlled checks cover failure before the first frame and after an accepted
partial. Both cases verify the exact receipt reference and original error,
one cancellation and zero finalizations.

## 2026-11-09 — microphone A/B in the VirtualBox guest

One guest run used the same explicit microphone endpoint and shared
PCM16/16 kHz/mono configuration. Each trial requested STOP six seconds
after READY. The order was A/B/C/C/B/A/B/A/C/C/A/B. The native buffer was
1,600 frames (100 ms), with the existing queue, timeouts, continuity checks,
sample count and SHA-256 proof. The probe drained PCM in memory and performed
no playback or ASR. Only the owned capture worker received the experiment
setting. The build completed before the matrix.

| Variant | Verified STOP | Native discontinuity | Accepted packets before rejection | Max observed ingress gap across trials |
|---|---:|---:|---:|---:|
| A: shared mode, MMCSS Audio/HIGH | 0/4 | 4/4 | 5–71 | 25.219 ms |
| B: WASAPI RAW requested, Audio/HIGH | 0/4 | 4/4 | 3–30 | 40.276 ms |
| C: shared mode, MMCSS Audio/CRITICAL | 0/4 | 4/4 | 6–68 | 59.885 ms |

All trials reached capture, reported zero app queue drops and rejected a later native flag.
`SetClientProperties` accepted the RAW request in all B trials. All C receipts identified CRITICAL scheduling.
Both report formats retained the 12 discontinuity comparisons. The observed gaps and accepted packet counts
describe rejected prefixes. This finite matrix gives no continuity benefit to justify adopting B or C on this
VM. Experiment code, receipts and reports stay in TMP. The next causal step remains the paired host and guest
trace.

[WASAPI client properties](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudioclient2-setclientproperties)
and [MMCSS task priority](https://learn.microsoft.com/en-us/windows/win32/api/avrt/nf-avrt-avsetmmthreadpriority)
define the two settings under test.

## 2026-11-09 — direct microphone startup in the guest

The direct command now opens the Sherpa session before starting WASAPI.
After a verified STOP and drain it prints the absolute session TXT path and
ASR_UNVERIFIED. Four component cases exercise the direct path individually
and via LiveCaptureSuite. They cover verified finalization, ASR OPEN failure,
device startup failure and discontinuity after one acknowledged frame.

The explicit native CLI selected Microphone (High Definition Audio Device)
with default PCM frame, queue and native-buffer settings. It printed
Capturing, then rejected packet 16 before the scheduled Enter. Native
capture accepted 15 packets and 2,405 samples, with zero queue drops.
It published zero samples and Sherpa acknowledged zero. The linked Sherpa
receipt was CANCELLED and its SHA-256 matched the live failure artifact.
No composite FINAL, transcript TXT or WER was produced by this attempt.
The new startup order removes the early acquisition window. Native
continuity and acoustic quality in the guest remain open.

The staged runs passed 19 unit checks, 10 component executions across the individual run and suite, and 80
governance checks. Four native tests in the default suite were skipped by their opt-in gates. Six separate
Sherpa file E2E cases passed with the original WER thresholds. Edge headless verified collapsed assertions,
keyboard expansion, the last comparison and re-collapse in the individual, suite and E2E Extent reports. The
preview limit was 240 and the fixture receipts remained in the report workspace.

## 2026-11-09 — guest-only microphone STOP and TXT matrices

The direct CLI launched one fresh Sherpa session and one WASAPI worker per
trial on the same explicit High Definition Audio microphone. Each matrix
used the order A/B/C/C/A/B/B/C/A/A/C/B. The harness requested Enter 3.5 s
after the readiness line when the CLI was still running. PCM remained
16 kHz, mono, signed 16-bit. Frame size, queue, deadlines, continuity policy
and acceptance checks stayed fixed. The microphone was probed without a
controlled speech signal or playback. The build finished before capture.

| Matrix | Variant | Effective buffer (PCM frames) | Native result | Accepted packets before rejection | Verified STOP + TXT |
|---|---|---:|---|---:|---:|
| Buffer | A: shared event, 100 ms requested | 1,600 | 4 discontinuities | 14–99 | 0/4 |
| Buffer | B: shared event, 20 ms requested | 360 | 4 discontinuities | 12–83 | 0/4 |
| Buffer | C: shared event, 500 ms requested | 8,000 | 4 discontinuities | 6–92 | 0/4 |
| Read path | A: shared event, packet-size query then GetBuffer | 1,600 | 4 discontinuities | 12–348 | 0/4 |
| Read path | B: shared event, direct GetBuffer | 1,600 | 4 discontinuities | 29–229 | 0/4 |
| Read path | C: exclusive event, exact canonical PCM | — | 4 format refusals, HRESULT 0x88890008 | — | 0/4 |

All 20 attempts that reached capture had zero application-queue drops. Even
the 500 ms arm rejected native flags with a maximum observed Java ingress
gap of 284.766 ms. Direct GetBuffer reached 229 packets, while the paired
baseline reached 348. These are rejected prefixes and cannot establish
continuity or identify where the glitch originated. The exclusive arm failed
IsFormatSupported before opening the stream, so it provides no continuity
measurement. All 24 Sherpa sessions were CANCELLED and each failure artifact
matched its terminal receipt SHA-256.

The harness wrote Enter to three CLI processes. None recorded a native STOP
drain or a verified STOP receipt. The acceptance gate also required matching
device, sample count, PCM SHA-256 and session ID, plus the announced existing
TXT. No attempt published a FINAL or TXT, so WER and latency to final text
were unavailable. No candidate was promoted. Matrix harnesses, raw receipts,
and report files stay in owned TMP.

A read-only enumeration found one capture endpoint and one render endpoint in the guest. The Extent matrix
retains 24 FAIL outcomes with 144 comparison rows and linked receipts. Edge verified keyboard expansion, the
last comparison, re-collapse and the 24 entries in Fails. The separate component and suite runs passed 10
executions. The default suite skipped four native opt-ins. Nineteen unit checks and 80 governance checks
passed.

[WASAPI buffer and period semantics](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudioclient-initialize) and [exclusive format preflight](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudioclient-isformatsupported).

## 2026-11-09 — guest native mix before conversion

A/B used the same explicit High Definition Audio microphone, shared event
capture, pinned Sherpa runtime and model, and 100 ms native buffer request.
The order was A/B/B/A/B/A/A/B/A/B/B/A. The operator harness attempted Enter
after 3.5 s when the CLI was still running. Frame, queue and deadline
budgets and the verified STOP, PCM count/SHA and TXT checks were unchanged.

| Arm | Format and conversion | Effective native buffer | Failure | Verified STOP + TXT |
|---|---|---:|---|---:|
| A | Windows converts to PCM16 mono, 16 kHz | 1,600 frames | 6 later native flags, 70–224 packets accepted | 0/6 |
| B | Exact shared mix F32 stereo, 48 kHz, validated before fixed FIR | 4,800 frames | 6 position refusals on packet 2, before conversion | 0/6 |

In B, packet 1 started at position 0 and had 482 frames with the initial boundary marker. Packet 2 had 487
frames, position 404 and flags 0 In all six trials. Its QPC went back in three. The strict B gate retained the
position and timesamp fields independently. Each B receipt retined 482 accepted native frames and 160
canonical samples with separate hashes. The canonical count and SHA-256 matched the capture worker receipt in
every case. Sherpa had acknowledged zero B samples.

All 12 trials reached READY, recorded zero application-queue drops and
retained the matching CANCELLED Sherpa receipt. One A run closed stdin
while the harness attempted Enter. Its linked native failure and ASR
receipts were retained; the harness did not observe the CLI exit code for
that run. None reached a verified STOP, FINAL or TXT. There was no
controlled acoustic reference, WER, or final text latency measurement.

Three separate 3.5 s metadata-only runs read the same 48 kHz shared mix without sending native audio to the
converter or Sherpa. The dominant step was 448 position units for 487–488 PCM frames. Across regular unflagged
pairs the inferred rate was 44,100.074–44,100.271 position units/s. This is consistent with a position clock
in a different domain from the mix stream. It does not measure missing PCM samples. A separate IAudioClock2
diagnostic failed at the native call boundary, so independent rate verification is still open. Two of the
three metadata runs saw later native discontinuity flags, three in one run and one in another. These flags
were visible without conversion. Keep the strict experimental position gate distinct from the flags and
recycle the two clock rules before designing a production continuity check.

Eight scratch unit checks cover packet refusal before conversion, chunk-invariant output, count/SHA evidence
and alias suppression for the fixed 97-tap FIR. Its coefficient hash, 1 ms group delay and unrepresented
retainer of up to two native frames were explicitly in each B receiver. The converter and experimental reader
stay in TMP.

Extent retained 12 physical FAIL outcomes and 90 comparison rows. Edge
verified keyboard expansion, the final comparison, re-collapse and all
12 Fails entries, with the 240-character preview. On restored live source,
19 unit checks, 10 component executions across individual and suite
runs, six Sherpa file E2E cases and 80 governance checks passed. The
default suite skipped four native opt-ins. WER thresholds for the file
regression were unchanged.

[WASAPI mix format](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudioclient-getmixformat) and [hardware clock positions](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudioclock2-getdeviceposition).

## 2026-11-09 — guest clock calibration and direct STOP

Read-only PKEY_AudioEngine_DeviceFormat reports 44.1 kHz stereo PCM16.
GetMixFormat reports 48 kHz stereo F32. IAudioClock GetFrequency returned
384,000 units/s in all three runs, consistent with 48,000 eight-byte
frames/s. The GetPosition start sample returned QPC zero and was excluded
from rate calculation. The study used only the guest with no playback or
settings changes.

Three six-second metadata windows ran without converting microphone audio
or opening ASR. For each run the longest unflagged segment with the modal
position step and increasing packet QPC was selected. Both position and
cumulative PCM count were fit independently against guest monotonic time.
The packet-QPC cross-check returned 44,085–44,123 position units/s and
47,984–48,025 PCM frames/s.

| Run | Regular packets | Position units/s | PCM frames/s | Position / PCM | Later flags in full window |
|---|---:|---:|---:|---:|---:|
| 1 | 306 | 44,093 | 47,992 | 0.91875003 | 7 |
| 2 | 541 | 44,124 | 48,026 | 0.91875000 | 2 |
| 3 | 233 | 44,112 | 48,013 | 0.91874991 | 5 |

The property, monotonic slopes and packet-QPC cross-check agree on the
44.1/48 kHz relation (147/160) for this guest endpoint. An offline pass
applied the exact continuity gates to all possible start points in the
traces. Its longest spans were 3.098, 5.423 and 2.353 s. One trace had a
strict 3.5 s window. That observedion was metadata-only.

The direct CLI A/B used the same pinned engine, endpoint, shared event
path, 100 ms native buffer request, frame and queue settings, and all
startup, STOP and session budgets. The order was A/B/B/A/B/A/A/B/A/B/B/A.
Enter was planned 3.5 s after READY. B required the 44.1 kHz endpoint
property and exact 48 kHz mix. Its fixed-origin mapping uses floor and
ceil for sub-tick quantization of cumulative raw frames. It checks the
startup pair and retains the flag, timestamp and count/SHA/TXT gates.

| Arm | Trials reaching capture | Physical result | Verified STOP + TXT |
|---|---:|---|---:|
| A: canonical Windows conversion | 5/6 | 5 later native flags, 8–100 packets accepted. One Sherpa startup failure before capture. | 0/6 |
| B: calibrated native mix | 6/6 | Packet 2 outside the calibrated position window in all six runs | 0/6 |

After the first 482-frame packet, B required position 442–443. It observed
404 five times and 0 once. The six canonical prefix counts and hashes
matched the worker receipts. The rejected packets never entered conversion.
The 11 runs reaching capture had zero app-queue drops and linked CANCELLED
Sherpa receipts. The remaining CLI exceeded Sherpa READY at
CREATING_RECOGNIZER before starting capture. All 12 exited before Enter.
There was no verified STOP, FINAL, TXT, WER or latency to final text.

Ten experimental unit checks covered conversion, rejection before conversion,
the corrected startup window and fixed-origin drift rejection. Experimental
code and evidence remain in owned TMP.

[Endpoint format property](https://learn.microsoft.com/en-us/windows/win32/coreaudio/pkey-audioengine-deviceformat) and [stream clock position](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudioclock-getposition).

Extent retained 12 FAIL outcomes and 105 comparison rows. The Sherpa READY
expiry and physical packet rejections have separate comparisons. Edge
verified keyboard expansion, the last row, re-collapse and all 12 Fails
entries at the 240-character preview limit. The restored live-source
regression passed 19 unit checks, 10 component executions, six Sherpa file
E2E cases at the existing WER thresholds, and 80 governance checks.

## 2026-11-09 — guest microphone qualification before READY

Both A/B arms used the same 48 kHz shared native mix, 44.1 kHz position
mapping, converter, endpoint, pinned Sherpa runtime and 100 ms native
buffer request. A published READY after native Start. B first required
48,000 consecutive native frames with valid flags, QPC and rational
positions. Before READY a discontinuity invalidated only the current
qualification window. The first frame of the successful window remained
the sole clock anchor through accepted recording and STOP. Pre-READY
frames never entered the recording PCM count, hashes, ASR or transcript.

The existing workshop startup, total capture, STOP and session budgets remitted in effect. In particular, the
10 s capture wall building still started at native Start and included qualification. The harness planned Enter
3.5 s after the CLI readiness line, using A/B/B/A/B/A/A/B/A/B/B/A. The fixture checks exercised READY
ordering, no READY on qualification failure, no hash contamination and refugee of a flag, sig, sig qerter

| Arm | CLI READY | Result | Verified STOP + TXT |
|---|---:|---|---:|
| A: immediate calibrated READY | 6/6 | 6 packet-two position refusals, expected 442–443 and observed 404 | 0/6 |
| B: qualified READY | 3/6 | 3 startup deadlines during qualification and 3 later native discontinuity flags | 0/6 |

Each B launch that reached READY qualified 48,274 native frames after
one or two pre-READY window resets. The worker phase trace put
NATIVE_TIMELINE_QUALIFIED before READY_PUBLISHED. In all three cases the
first recorded packet matched the expected position from the same
anchor. The clock frame count equaled qualified frames plus recorded
frames. Canonical count and SHA-256 matched the worker receipt.

Those three B runs accepted 73–359 recording packets before a later flag, representing 35,596–175,056 native
recording frames. The harness wrote Enter in one run, whose worker reported no STOP drain or STOPPED receipt.
The other three B attempts expired with QUALIFYING_NATIVE_TIMELINE as the last worker phase. The capture
terminal receipt was unavailable in these attempts. Each preserved the Sherpa cancellation link.

All nine runs with a capture receipt reported zero queue drops. All
12 launches retained the linked CANCELLED Sherpa receipt. No FINAL or TXT
was authorized. The startup gate resolved the second-packet boundary
for the qualified runs. This experiment did not demonstrate repeatable
capture through STOP. The code and diagnostic artifacts remain in TMP.

The scratch build passed 35 unit checks and four component cases. Extent
recorded 12 physical FAIL outcomes and 84 comparison rows. Edge verified
keyboard expansion, access to the final comparison, re-collapse and all
12 Fails entries with the 240-character preview. The three capture startup
deadlines and the nine terminal capture failures have separate comparisons.

## 2026-11-09 — guest qualification diagnostics across the startup deadline

The repeated A/B uses the calibrated native path in both arms. A publishes READY immediately. B requires
48,000 consecutive native frames before READY and retains that qualification anchor for the entire recording.
The 10 s capture startup and wall budgets, 5 s STOP budget, frame and queue settings, pinned Sherpa and
terminal count/SHA/TXT checks remain unchanged. Enter is planned 3.5 s after READY, in order
A/B/B/A/B/A/A/B/A/B/B/A.

B emits an initial versioned diagnostic before native Start. A dedicated
daemon coalesces checkpoint updates at approximately 200 ms, with at
most 64 further records. The packet loop publishes state in memory.
The existing parent stderr collector retains complete lines within its
64 KiB cap. Fields include sequence, elapsed worker time, observed and
current-window native frames, reset count, anchor, latest packet
position, flags and QPC, and the last rejection category. The capture
PCM and the terminal receipts retain their separate authority.

A controlled process test withheld READY until the parent deadline
terminated the child. The parent log retained the completed snapshot
with 1,440 observed frames, a 480-frame window, one reset and exact
position, flag and QPC values. No capture terminal receipt was needed
to recover that diagnostic.

| Arm | CLI READY | Physical outcome | Verified STOP + TXT |
|---|---:|---|---:|
| A: immediate calibrated READY | 6/6 | Packet 2 outside 442–443 in all six runs. Positions 404 four times, 0 once and 448 once. | 0/6 |
| B: qualified READY with diagnostic checkpoints | 6/6 | The qualified boundary held in all six runs. Each recording then hit a later native discontinuity flag. | 0/6 |

Each B launch retained 7–16 complete diagnostic records. The qualified
window had 48,274–48,275 frames after 1–9 resets. The final qualified
checkpoint anchor matched the native terminal receipt in all six runs.
That anchor also predicted the first recorded position. The clock frame
count equaled qualification plus recording frames. Qualification frames
stayed outside the recording hashes, which reconciled with the capture
receipt. Retention across a forced startup deadline was demonstrated by
the controlled process test. All physical B launches reached READY.

B accepted 39–192 recording packets (19,017–93,623 native frames)
before a later flag. The harness sent Enter once, but the worker
reported zero STOP drain time. All 12 runs retained linked CANCELLED
Sherpa receipts, with zero app-queue drops. There was no verified
STOP, FINAL, direct TXT or acoustic quality measurement. The trial
reader and logs stay in owned TMP.

The scratch build passed 36 unit checks and four component cases. Extent
retained 12 physical FAIL outcomes and 132 comparison rows. Edge checked
all 12 Fails entries, keyboard expansion, access to the last comparison
and re-collapse with the 240-character preview. The report links the
parent-owned capture stderr log for each diagnostic check.

## 2026-11-09 — guest native packet timing after READY

Both arms required the same 48,000-frame qualification, calibrated
44.1/48 kHz mapping, single anchor, endpoint, converter and pinned
Sherpa. Qualification used the same 50 ms event wait. After qualification,
A kept 50 ms and B used a 2 ms event wait before checking the buffer
again. The existing capture startup, wall, STOP, count, SHA and TXT
checks remained in effect. Enter was planned 3.5 s after CLI READY,
with the same alternating order as the earlier matrix.

A bounded 32-row trace retained native position, QPC, flags, frame count
and the expected window before validation, including the rejected
packet. Read start and return surround the native size query, buffer
access, copy and release. Wait count, timeout count and measured wait
duration cover the interval since the preceding observed packet.
The trace also identifies reads after the worker invoked native Stop.
It keeps no audio payload and grants no completion authority.

[Win32 wait semantics](https://learn.microsoft.com/en-us/windows/win32/api/synchapi/nf-synchapi-waitforsingleobject) and [WASAPI packet metadata](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudiocaptureclient-getbuffer).

| Arm | CLI READY | Timeout returns after READY | Last raw gap QPC / worker return | Verified STOP + TXT |
|---|---:|---:|---|---:|
| A: 50 ms wait | 4/6 | 0 per ready run | 17.626–31.386 ms / 17.528–31.505 ms | 0/6 |
| B: 2 ms wait | 6/6 | 4–57 per ready run | 18.065–49.638 ms / 18.198–49.671 ms | 0/6 |

Two A launches exceeded the parent READY deadline and retained 38 and
39 diagnostic checkpoints. One worker logged READY_PUBLISHED, but the
CLI did not confirm READY and there was no terminal receipt. The other
worker log ended in qualification. The wait policy changes only after
qualification, so the READY counts do not measure a wait policy effect.

All ten recordings rejected a native flag value of 1 before native Stop.
The rejected position, QPC, flag, frame count and expected range matched
the terminal receipts. Each preceding raw row was accepted and matched
the receipt QPC. The median accepted position step was 448 ticks in each
trace. Rejected positions exceeded their expected range by about one to
three such steps. That is an observed position jump rather than a measured
loss of PCM frames.

The native read returning each rejected packet took 0.034–0.222 ms. The longer gaps were already visible
between reads and in the native QPC. All rejected reads followed a signaled wait. Each B rejection also had
one timeout in its preceding service range. The longer current wait in those B intervals ranged from 12.581 to
48.757 ms. The short requested wait changed the check cadence without eliminating the discontinuity. The
traces distinguish packet metadata from application queue drops and read-call duration. They do not
independently distinguish guest dispatch delay from a gap in endpoint packet production.

One A harness sent Enter, but the rejected packet was observed before
native Stop. The ten capture receipts reported zero queue drops and all
12 runs retained linked CANCELLED Sherpa receipts. No STOPPED receipt,
FINAL or direct TXT was authorized. Code and traces remain in owned TMP.

The scratch build passed 37 unit checks and four component cases. Extent
retained 12 FAIL outcomes and 202 comparison rows. The report separates
the two CLI READY expiries from the ten native packet rejections. Edge
verified keyboard expansion, the last comparison, re-collapse and links
to the native trace and terminal evidence with the 240-character preview.
The restored regression passed 19 unit checks, 10 component executions,
six Sherpa file E2E cases and 80 governance checks.

## 2026-11-09 — guest WASAPI wake and capture dispatch

Both arms retain the 48,000-frame qualification, the calibrated
44.1/48 kHz mapping and one recording anchor. A waits directly on the
WASAPI event. B starts a dedicated waiter after qualification. That
waiter forwards the original notification to a private auto-reset
event for the capture thread. Both use the existing 50 ms wait limit
and the same startup, capture, STOP, position, flag, SHA and TXT gates.
The harness plans Enter 3.5 s after CLI READY with six launches per arm.

The guest rejected the WPR CPU profile with 0xc5585011. The fallback
records the native packet, thread IDs and QPC calibration on one guest
timeline. A records the direct wait return. B adds the original event
wait return and brackets SetEvent on the private wake. Capture return
minus that bracket bounds the observed private wake-to-return interval.
A coalesced or unpaired notification cannot provide that interval.
The original kernel signal instant and kernel ReadyThread/CSwitch
interval remain unobserved.

The bounded trace keeps no audio and retains the previous accepted
packet and the first rejected packet. A Windows event fixture verified
the private signal pair and ordering independently of the microphone.

[Windows CPU scheduling analysis](https://learn.microsoft.com/en-us/windows-hardware/test/wpt/cpu-analysis) and [QPC guidance](https://learn.microsoft.com/en-us/windows/win32/sysinfo/acquiring-high-resolution-time-stamps).

| Arm | CLI READY | First native rejection after READY | Verified STOP + TXT |
|---|---:|---:|---:|
| A: direct event wait | 4/6 | 4 | 0/6 |
| B: relayed event wait | 5/6 | 5 | 0/6 |

The three launches without CLI READY expired during device opening
(two A) or qualification (one B). The relay starts after qualification.
All nine raw traces matched the rejected position, flag, QPC and
expected window to the terminal receipt. Flag 1 accompanied a position
overshoot of approximately one to three ordinary position steps.
For the rejection on the first recorded packet, the QPC reference is
the last qualified packet. The nine QPC gaps were 10.682–34.422 ms.

Four B failures had an uncoalesced wake paired with the rejected read.
The upper bounds from private signal to capture return were
0.1172–2.0821 ms. One other B failure had a coalesced notification and
provides no single-wake bound. The five B traces placed the relay
observedion of the WASAPI event 22.055–24.628 ms after the reported
packet QPC, using the guest calibration. That interval includes time
before the relay observed the event and is not a kernel dispatch
measurement. For the four paired cases, the short private wake interval
places most of that elapsed time before the private wake. The traces
cannot split it into endpoint production and scheduling of the waiter
on the original event.

The nine capture receivites reported zero application queuing drops. The harness sent enter once in B. The
rejected raw row preceded native Stop. All 12 launches returned linked Sherpa chancellation receivts. None
authorised STOPPED, FINAL or direct TXT. The relationship and trace remain in TMP.

The scratch build passed 38 unit checks and four component cases. Extent
retained 12 FAIL outcomes and 190 comparison rows. Edge verified all
startup and native rejection entries, keyboard expansion, access to the
last comparison and re-collapse with the 240-character preview.

## 2026-11-09 — guest ETW alternatives and WASAPI event state

The restricted VM token lacks SeSystemProfilePrivilege. A direct
StartTraceW QPC system logger with process/thread, dispatcher and
context-switch flags returned Win32 5. An ordinary QPC trace session
also returned Win32 5 before the audio provider could be enabled.
Logman returned access denied for Microsoft-Windows-Audio, out of
range for Windows Kernel Trace and provider not found for the attempted
Microsoft-Windows-Audio-Glitch-Detection name. The latter two results
describe the specific Logman attempts. The direct system logger denial
is the permission evidence for this token.
[SystemTraceProvider sessions](https://learn.microsoft.com/en-us/windows/win32/etw/configuring-and-starting-a-systemtraceprovider-session).

The scratch A arm waited directly on the WASAPI auto-reset event.
B sampled the original handle with NtQueryEvent without consuming it,
then consumed the positive event and signaled a private capture wake.
A controlled Windows event check saw the positive state twice before
the consuming wait reset it. Both arms kept the same 50 ms capture
wait, the 48,000-frame qualifier, one QPC mapping, the native position
and flag gates and the same STOP, PCM hash, count and TXT requirements.
Enter was scheduled 3.5 s after CLI READY while the process was alive.
[WASAPI event registration](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudioclient-seteventhandle)
and [auto-reset event semantics](https://learn.microsoft.com/en-us/windows/win32/sync/event-objects).

| Arm | CLI READY | Native discontinuity after READY | Verified STOP and TXT |
|---|---:|---:|---:|
| A — direct WASAPI wait | 5/6 | 5 | 0/6 |
| B — sample original event and forward wake | 5/6 | 5 | 0/6 |

One launch per arm expired during qualification. All ten remaining
launches ended before Enter and paired the first rejected packet with
the native receipt and previous accepted packet. Flag 1 accompanied
a 447–1,791 tick position overshoot and an 11.391–46.460 ms packet QPC
gap. Those ten capture receipts showed zero application queue drops.
All twelve failures linked to the cancelled Sherpa receipt. None
authorized STOPPED, FINAL or TXT.

The signal window starts immediately before the last negative state
query and ends after the first positive query. The private signal
interval uses the SetEvent entry/return bracket and capture wait return.
The table includes only B rejections whose read followed an observed,
uncoalesced private wake. Auto-reset semantics can merge original
notifications while the original handle remains signaled, so the
pairing describes the serviced read and its observed wake.

| Trial | Observed signal window | Observed signal to capture return | Private signal to capture return upper bound |
|---|---:|---:|---:|
| B5 | 46.2149 ms | 0.0241–46.2390 ms | 0.0145 ms |
| B8 | 17.3313 ms | 0.0158–17.3471 ms | 0.0093 ms |
| B11 | 42.5712 ms | 0.0185–42.5897 ms | 0.0106 ms |

B2 and B10 read the rejected packet without an intervening event wait,
so they have no per-rejection signal window. The three paired windows
were much wider than the nominal 0.5 ms sampling pause. In two of the
three cases the rejected packet QPC fell inside the signal window after
accounting for calibration uncertainty. These windows cannot separate
endpoint notification from observer scheduling or supply an exact
ReadyThread/CSwitch interval. The private signal bounds apply only
after the observer had already seen the original event.

The scratch build passed 39 unit checks and four component cases.
The trace, ETW capability results and timing summary were attached to
the physical Extent audit. They contain timing and receipt metadata.
Experimental code, captured input and generated reports stay in owned
TMP. The sampling arm adds a thread and polling and did not improve
the physical acceptance result.

## 2026-11-09 — guest elevation and live sound preflight

A VM RunAs token probe succeeded and reported an administrator token
with SeSystemProfilePrivilege present. Windows then cancelled the two
separate RunAs launches for the ETW collector before either process
started. This is an elevation cancellation, rather than a result from
StartTraceW with an elevated token. No scheduler or marker ETL was
available for the physical matrix.
[ETW session control](https://learn.microsoft.com/en-us/windows/win32/etw/controlling-event-tracing-sessions).

The TMP collector configures a QPC scheduler session with ReadyThread
and CSwitch and a separate QPC session for a capture-thread marker.
The marker records PID/TID, wait entry and return, and the first rejected
packet's native position, QPC and flags. The decoder selects raw QPC and
joins ReadyThread target TID with CSwitch's new TID. The correlator was
checked with controlled records for a unique wake, a foreign TID,
ambiguous readiness and a rejection read without an intervening wait.
Elevated collection and trace coverage remain to be exercised.
[Scheduler event fields](https://learn.microsoft.com/en-us/windows/win32/etw/thread-v2).

The physical fallback used the same recording anchor, 48,000-frame
qualification, 50 ms event wait and existing startup, STOP, sample count,
SHA and TXT gates. A waited directly on WASAPI. B sampled the original
event and forwarded a private wake. Both registered the optional marker.
The six captures reaching CLI READY retained capture TIDs with zero
ETW marker writes while the collector was absent.

| Arm | CLI READY | Native rejection after READY | Enter sent | Verified STOP and TXT |
|---|---:|---:|---:|---:|
| A — direct WASAPI wait | 3/6 | 3 | 1 | 0/6 |
| B — sample original event and forward wake | 3/6 | 3 | 0 | 0/6 |

Six launches expired during qualification. The other six paired the
rejected packet with the terminal receipt and showed zero application
queue drops. Five rejections had flag 1. B2 had flag 1 within the
expected position range. B5 had flag 0 and a position 448 ticks below
the lower bound. B2 and B5 read the rejected packet without a new wait.
B3 paired with one sampled signal window of 19.941 ms and a private
wake-to-capture-return upper bound of 0.0093 ms. This supplies user-mode
timing with no ReadyThread-to-CSwitch measurement. The Enter in A12
preceded the terminal failure but did not reach native Stop before the
rejected read. All twelve failures retained a linked Sherpa CANCELLED
receipt. No run produced FINAL or direct TXT.

The isolated build passed 39 unit checks and four component cases.
The physical Extent audit separates qualification expiry, native
rejection and unavailable kernel correlation. Experimental code,
operational audio and reports stay in owned TMP.

For the next live sound probe, preflight verified the pinned Sherpa
inputs and the reduced-level English playback fixture by SHA-256. It
prepared external capture/runtime profiles and the independent reference.
The operator runner records guest-QPC console milestones. Live acoustic
acceptance still requires audible input, a verified STOP and complete TXT.
[Controlled VM live probe](ATF_Speech_Source_Workflows.md#probă-live-controlată-în-vm).

## 2026-11-09 — guest microphone cue and elevated ETW evidence

The guest collector started separate scheduler and marker ETW sessions
with the same 10 MHz QPC. Both sessions closed and reported zero event
and buffer loss. The first attempt used the normal direct CLI worker.
The instrumented retry prepended a TMP overlay to the isolated worker's
classpath. The overlay recorded WASAPI wait entry/return, native packet
metadata and native Stop without changing capture budgets or validation.

| Attempt | Empty PARTIAL updates | READY to first empty update | Rejected native packet | Verified STOP and TXT |
|---|---:|---:|---:|---:|
| Operator cue | 3 | 253.794 ms | 54 | No |
| Marker retry | 4 | 155.371 ms | 71 | No |
| Internet playback requested through microphone | 0 | Unobserved | 2 | No |

All three reached CLI READY and rejected a native discontinuity flag. No attempt observed a non-empty PARTIAL,
FINAL or TXT. The native packet timestamps were 278.207 ms and 434.386 ms after CLI READY in the first two
attestations. In the Internet playback attested the rejected package of QPC's preceded CLI READY by 68.461 ms.
No full ASR frame was published in that attempt. The playback route and segment were not attested, and no WER
was computed. Empty updates measure transport/decoder activity rather than audible speech or text latency. No
operator STOP was sent before the failures. All three Sherpa sessions ended CANCELLED.

All 217 emitted markers in the retry decoded with the recorded PID
and capture TID 12668. Wait 72 contained one switch-out to Waiting,
one ReadyThread and one switch-in. Its first read matched the first
rejected packet by position, native QPC and flags. Blocked-to-ready
was 43.2076 ms, ReadyThread-to-CSwitch was 0.0695 ms and switch-in to
the wait-return marker QPC was 0.1448 ms. Packet QPC preceded ReadyThread
by 21.7458 ms. These fields describe one guest wake. They do not identify
the original endpoint event-set instant or partition the blocked
interval between the audio stack and the VM. The native Stop marker
came from failure cleanup, without verified STOP or TXT.

For operator-driven playback, keep the stimulus present before capture
when failures occur inside the chat cue round trip. Attest the actual
route and timed segment before calling the input audible or evaluating
WER. A marker from the playback source is required for source-to-text
latency. The reference for the planned spoken phrase does not apply to
an arbitrary Internet segment.
[Controlled VM live probe](ATF_Speech_Source_Workflows.md#probă-live-controlată-în-vm).

## 2026-11-09 — process loopback in the VirtualBox guest

The guest opens an explicit Windows process loopback with SYSTEM_LOOPBACK
and endpointId process:<pid>. Windows selects the chosen renderer and its
children. READY and STOP identify that PID through the existing wire format.
The worker owns the activation callback and runs the usual native flag,
queue, STOP and byte reconciliation checks.
[Microsoft process loopback sample](https://learn.microsoft.com/en-us/samples/microsoft/windows-classic-samples/applicationloopbackaudio-sample/).

The same 5.875 s generated WAV previously failed physical endpoint
loopback at packets 6 and 18. Process loopback produced STOPPED,
a complete TXT and matching capture/Sherpa PCM counts and SHA-256
for four controlled guest playbacks. The renderer received only the WAV.
The independent reference was applied to the completed transcript.

| VM playback | First non-empty PARTIAL from playback request | STOP request to FINAL | Acoustic verdict |
|---|---:|---:|---|
| Same generated WAV | 1223.597 ms | 1073.794 ms | WER 8.33%, one substitution in 12 words |
| Pinned synthetic-en | 1109.573 ms | 878.199 ms | WER 20%, two substitutions in 10 words, FAIL at 15% |
| Pinned synthetic-quiet-en | 1197.213 ms | 1006.365 ms | WER 20%, one substitution and one deletion in 10 words, FAIL at 15% |
| Pinned silence | No text | 826.993 ms | Empty TXT and no non-empty PARTIAL |

The four runs had zero queue drops and QPC regressions. The virtual endpoint returned position zero. Matching
PCM counts and hashes establish delivery of the bytes accepted by capture. Windowed waveform comparison found
changes in lag, including about 182 ms between highly correlated speech windows in synthetic-en. The
comparison does not isolate where the signal was altered. A separate request for the profile's 100 ms buffer
still returned 160 native frames. The route therefore uses the virtual endpoint's default buffer.

The Extent report retained four cases, two WER failures, 54 assertion rows
and the 240-character preview. The guest run artifacts remain in the owned
temporary build. The physical endpoint and microphone remain open acceptance
items, along with stable WER across process captures.

A repeat with the final guest build produced the exact original transcript
at 0% WER. The first non-empty PARTIAL arrived 1142.051 ms after the
playback request. STOP request to FINAL took 1932.472 ms. Both receipts
agreed on 121107 samples and SHA-256. The repeat supplements the Extent
matrix and does not replace its two quality failures.

## 2026-11-09 — quiet process-loopback replay comparison

Six guest runs used local WAVs. The speech gain ranged from 0.125 to
0.162 and the playback code refused any PCM peak above 4096 on the
signed 16-bit scale. The renderer submitted the entire bounded WAV in
one WaveOut buffer and recorded when Windows returned it. Independent
reference text was applied after Sherpa produced the final transcript.

| Sample | First non-empty PARTIAL from playback request | STOP to FINAL | WER |
|---|---:|---:|---:|
| Same reduced WAV, run A | 1826.018 ms | 814.639 ms | 0% |
| Same reduced WAV, run B | 1270.926 ms | 878.041 ms | 0% |
| Pinned speech, reduced | 1048.730 ms | 1578.812 ms | 0% |
| Pinned speech, one eighth gain | No capture READY | No STOP | Unscored |
| New English phrase, Zira | 3192.699 ms | 1955.494 ms | 7.69%, one substitution in 13 words |
| Silence | No text | 1441.477 ms | Empty TXT |

Five runs returned the WaveOut buffer before STOP and then produced
verified STOPPED and FINAL receipts and a complete TXT. PCM counts and
SHA-256 agreed. The remaining run hit the existing startup deadline
while preparing capture ingress, before playback.

The source WAV replay gave exact text for all speech inputs. On each
of the five completed runs, an independent replay of the verified
capture bytes reproduced the exact live transcript. The new phrase
therefore reproduces the same substitution when the original
capture is no longer running. The difference is visible in the audio
delivered from the live path, while the responsible Windows layer
remains unisolated.

High-correlation waveform windows of the same WAV showed lag spreads
of 152.75 ms and 471.50 ms in the two runs with exact text. Lag spread
uses persistent window matches and does not measure an exact lost or
inserted sample count. The observedions still prevent treating a low
WER or matching capture/Sherpa hashes as proof of preserved timing.


The one-eighth-gain input was retried with the same budgets. The retry returned the WaveOut buffer before STOP and produced a verified TXT at 0.00% WER.

## 2026-11-09 — guest render and capture on one clock

The Windows guest rendered local WAVs with peaks at or below 4096 on the
signed 16-bit scale. The test selected the guest renderer PID. It kept
the same Sherpa engine, 15% speech WER gate, 2 s queue, and 10 s and 5 s
startup and STOP deadlines. Short cases kept the 10 s capture wall limit.
Long cases used the existing 60 s default.

The diagnostic run retained all packet rows and bracketed a native QPC
sample with the worker monotonic clock. WASAPI render positions carried a
native QPC timestamp. WinMM positions were bounded by QPC reads around the
query and can be coarser. The shipping trace retains its 32-row bound and
adds an optional Windows QPC anchor at terminal write.

| Local stimulus | Cases with STOP and TXT | First text from render request | STOP to FINAL | WER |
|---|---:|---:|---:|---|
| Original EN, 5.875 s, WinMM | 1 of 2 | 1.654 s | 0.813 s | 16.67%, one unscored queue rejection |
| Original EN, 5.875 s, WASAPI conversion | 2 of 2 | 1.087–1.116 s | 1.014–1.884 s | 33.33%, 58.33% |
| Original EN, 5.875 s, native WASAPI mix | 2 of 2 | 1.146–1.518 s | 0.780–1.184 s | 8.33%, 25.00% |
| New EN, 16.830 s, WASAPI conversion | 1 of 1 | 2.313 s | 1.612 s | 40.48% |
| New EN, 33.440 s, WASAPI conversion | 1 of 1 | 1.066 s | 1.127 s | 27.91% |
| Same EN, 33.440 s, native WASAPI mix | 1 of 1 | 3.604 s | 1.855 s | 26.74% |
| Silence, 2 s, WASAPI conversion | 1 of 1 | No nonempty PARTIAL | 3.783 s | Empty TXT |

All nine completed captures and Sherpa receipts agreed with the PCM count
and SHA-256. Offline inference on those bytes reproduced the live text
exactly. Original WAV replays scored 0%, 0%, and 2.33% on the three
speech sources. One WinMM run rejected 2,560 dropped application samples
before STOP and withheld FINAL and TXT.

For the same 5.875 s input, native WASAPI reached the end after 4.075 and 5.276 s with Windows conversion, and
after 4.759 and 4.595 s in the native 44.1 kHz stereo float mix. No buffered WASAPI render underrun was
observed. Capture device positions remained zero. The common-clock comparison of persistent matching windows
in the four WASAPI speech repeats showed render-to-capture spans of about 99–133 ms, while alignment in the
stored PCM shifted by about 187–1,271 ms. Those measures use different coordinates. A fixed 472 ms correction
cannot restore the waveform. The comparisons locate the quality degradation before ASR and leave the division
between guest rendering, virtual process loopback, and their interaction unresolved. They do not identify
exact missing sample counts or validate the physical microphone path.

The final staged build repeated the 5.875 s WAV through the native mix,
without the expanded diagnostic trace. It reached first text in 1.379 s
and TXT 1.073 s after STOP, with 0% WER and matching counts and SHA-256
for 122,413 samples. The trace retained 32 of 751 rows and a guest QPC
bracket of 0.240 ms. This one repeat confirms that the production
diagnostic is present and preserves the observed STOP/TXT path. The
separate ten-case Extent report still records seven WER failures and
one rejected source.

In Edge, all four component assertion groups and all ten live evidence
groups expanded by keyboard, exposed their last comparison and collapsed
again. The reports retained the 240-character preview and the E2E Fails
view contained all eight failures. The isolated build passed 27 capture
unit tests, four component cases and 43 governance checks.

## 2026-11-09 — render endpoint reference against process loopback

The VM played local 16.830 s and 39.315 s WAVs with peaks at or below
4096 on the signed 16-bit scale. The probe retained the exact float32
stereo frames submitted by the renderer, the mix from a separate
event-driven endpoint reader and the process PCM delivered to Sherpa.
The render clock and both captures used guest QPC. The 15% WER, queue
and timeout policies were retained.

The corrected test tested the process formed in the child receipt, requested zero omitted package rows and
reconciled the frame sum with the PCM count and SHA-256 in both receipts. The earlier wee retined endpoint
evidence, but its format override had not reached the separate worker JVM. It was excluded from the comparison
format.

| Clip | Process capture format | Submitted / endpoint WER | Live process WER |
|---|---|---:|---:|
| 16.830 s | Standard PCM16 mono 16 kHz | Unavailable before playback | Startup timeout |
| 16.830 s | Stereo PCM16 44.1 kHz, local conversion | 0.00% / 0.00% | 2.38% |
| 39.315 s | Standard PCM16 mono 16 kHz | 2.04% / 2.04% | 35.71% |
| 39.315 s | Stereo PCM16 44.1 kHz, local conversion | 2.04% / 2.04% | 25.51% |

In both long runs the endpoint had a constant 1.4375 ms PCM alignment in all 117 sampled active windows.
Persistent process PCM matches varied by 3.322 s and 6.055 s. Among paired matches, the process to endpoint
QPC interval varied by 172.68 ms and 162.54 ms. These use different coordinates. The first strong endpoint
windows without a strong process match occurred at 1.60 s and 5.35 s in source audio. Replay of process PCM
reproduced all three live transcripts exactly.

The endpoint reader recorded native discontinuity flags and position jumps even where the sampled waveform and
text were prepared. The process stream reported zero device position and no native flags in the three
completed captures. The highlight places the fidelity loss on the procus-capture branch in this guest. It does
not identify the exact Windows component or an exact number of samples.

As a separate control, the existing production endpoint route rejected
the native discontinuity flag at packet 78 and withheld TXT. The
44.1 kHz experiment also failed the long-clip gate. Neither route
change was promoted. Raw taps, experimental code and HTML remain in
owned TMP. The corrected Extent reports exposed all assertion groups,
keyboard expansion through the last row, collapse, the Fails details
and the 240-character preview.

## 2026-11-09 — native process packet trace and sustained low-volume playback

The guest replayed the same 39.315 s local clip at the existing peak
limit of 4096 and repeated it three times for the 117.945 s fixture.
The comparison kept the 15% WER gate, startup and STOP timeouts,
PCM queue and capture checks. The longer fixture declared a 180 s
capture window and used the original text repeated three times.

The worker receipts confirmed both readers. The experimental reader
calls GetBuffer directly with the same process scope, capture format
and event wait. The endpoint reference used a separate event thread.
The trace retained every native packet row and aligned render,
endpoint and process timestamps on guest QPC. CRC32 was measured
in the native buffer before the JNA copy.

| Source | Process reader | Endpoint WER | Live WER | Playback wall | First partial | STOP to TXT |
|---|---|---:|---:|---:|---:|---:|
| 39.315 s | Packet-size query | 2.04% | 18.37% | 48.918 s | 1.709 s | 0.856 s |
| 39.315 s | Direct GetBuffer | 2.04% | 15.31% | 45.428 s | 1.563 s | 1.583 s |
| 117.945 s | Packet-size query | 2.04% | 19.39% | 115.551 s | 1.528 s | 1.761 s |
| 117.945 s | Direct GetBuffer | 2.04% | 17.35% | 118.527 s | 1.352 s | 1.783 s |

All four live runs verified STOP and produced a transcript. The first unmatched source windows occurred at 475
ms and 225 ms in the short runs, and at 725 ms and 475 ms in the long runs, in query and direct order.
Endpoint correlation was at least 0.9987 in those windows. Adjacent native reads completed within 0.481 ms
with flags zero. The largest event waits in those packet groups were 45–56 ms with the query reader and 11–15
ms with the direct reader. Fidelity loss remained with both readers.

Across the four runs, 30,958 of 30,960 native packet CRCs matched
published PCM. The differences occurred at packets 2036 and 8703
in the standard long run, 21.03 s and 91.06 s after its first
divergent endpoint QPC. The measurement spans two reads of the
native buffer and published PCM. These differences require a
separate boundary check. All four process PCM replays reproduced
the live text exactly.

The long runs delivered 112.327 s and 116.148 s of process PCM,
including capture boundaries. Warm accelerated inference on the
captured PCM took 0.047–0.073 times the PCM duration across the
matrix. Both long sessions completed while failing the WER gate.

The guest denied the scoped audio ETW session under the current
account. The packet traces locate the observable difference on
the process-capture branch. The responsible internal Windows
event remains unobserved. The experimental reader remains in TMP.

A separate 39.315 s capture drained the same worker into a file
with Sherpa absent. STOP verified and all 3,593 CRCs matched.
The first unmatched source window was at 1.475 s. Offline WER
was 2.04% from the endpoint and 27.55% from the process PCM.
The process waveform degradation therefore reproduced without
concurrent inference.

The Extent browser check verified all eight assertion groups, the
last row, keyboard expand and collapse, four E2E failure details
and the 240-character preview. Capture unit and component tests passed.

## 2026-11-09 — elevated audio trace and longer synthetic corpus

The VM recorded Microsoft-Windows-Audio through an elevated, scoped
Logman session. The combined WPR Audio and CPU profile returned
0x80070032. The raw ETL used guest QPC at 10 MHz. It decoded 444,033
audio events, including 28,066 within 750 ms of either side of the
first unmatched endpoint window. The header recorded five lost
buffers. The final Logman stop found no active collector after the
file reached its bound. The retained events cover the target window.

The first divergent source window was at 1.60 s. Its endpoint QPC
was 271919418487 in 100 ns units. All 3,512 packet CRCs matched the
published PCM. The event 115 and 160 payloads exposed two cross
process instances and their client PIDs. Both instances logged
FramesInPacket as zero near the target while the worker read 163
samples per packet with flags zero. The payload therefore cannot
establish a missing count. Event 35 recorded two read pointer
overwrites on the instance mapped to client PID 14740, about 1.56 s
before the divergence and before CLI READY. Neither event coincided
with the first unmatched window.

The external corpus contains six training clips spoken by Microsoft
David Desktop and two validation clips spoken by Microsoft Zira
Desktop. The eight original English scripts are the references.
The corpus contains 1,210.885 s of mono PCM16 at 16 kHz. Its CSV and
JSONL manifests include durations and SHA-256 for audio and text.
The corpus lives outside the repository under the work directory.
The longest validation clip supplied the 165.720 s benchmark.
Only its temporary playback copy was attenuated.

The experiment removed the default-quality SRC flag from the
process route while retaining automatic conversion to PCM16 mono
at 16 kHz. Worker receipts distinguish the standard and candidate
routes. The long pair ran after the audio trace stopped and used
the same source, 15% WER gate, queue and startup and STOP policies.
The 210 s capture window was declared for the 165.720 s fixture.

| Case | Source WER | Endpoint WER | Process WER | First text | STOP to TXT | CLI exit |
|---|---:|---:|---:|---:|---:|---:|
| 39.315 s, standard, traced | 2.04% | 2.04% | 23.47% | 1.060 s | 0.886 s | 0 |
| 39.315 s, default SRC | 2.04% | 2.04% | 35.71% | 1.097 s | 0.959 s | 0 |
| 165.720 s, standard | 0.51% | 0.25% | 17.47% | 1.420 s | 7.256 s | 1 |
| 165.720 s, default SRC | 0.51% | 0.51% | 17.47% | 1.199 s | 2.633 s | 0 |

Playback took 153.566 s and 155.159 s in the long pair. Published
process PCM lasted 152.252 s and 154.106 s and included capture
boundaries. The standard renderer logged one underrun. These
durations do not establish an exact lost sample count. All 36,859
compared packet CRCs matched. Offline replay reproduced all four
live transcripts exactly. Warm accelerated replay of the long
process PCM took about 0.104 and 0.131 times its audio duration.
The candidate still showed divergent waveforms and failed the WER gate.

The standard long run published STOP and FINAL receipts and the TXT.
Its CLI then failed while closing the Sherpa worker. The reported WER
describes the retained transcript. The nonzero exit remains an E2E
failure. The exact close failure requires separate timing evidence.

The Extent browser check verified the eight assertion groups, the last
assertion, keyboard expansion and collapse, Fails details and the
240-character preview. The build and corpus verification ran in the VM.

## 2026-11-09 — scheduler and PCM correlation with Sherpa close timing

The guest recorded scoped audio and scheduler ETW near the playback
cue. The first helper started the scheduler, then closed both
sessions before playback because Windows PowerShell did not accept
the numeric type alias used to enable the provider. The corrected
retry traced the first six seconds of the same 39.315 s WAV.
It provides a waveform probe without a WER verdict for that prefix.

Both retry sessions used the 10 MHz QPC clock and stopped with zero
events and buffers lost. The first unmatched source window was at
100 ms and the endpoint QPC was about 291267046249. The trace
identified capture PID 8748 and thread 15932 and verified all 881
native packet CRCs against the published PCM.

The mapped audio instance emitted 310 packet events with
FramesInPacket equal to zero in the decoded interval. The worker
read nonempty PCM at the same time, so the field cannot identify
missing frames. For three adjacent packet reads with a matched
scheduler wake, ReadyThread to switch-in was 0.11–0.28 ms and
switch-in to packet observedion was about 0.20–0.27 ms.
The matched reads give no indication of a long dispatch delay.
The underlying Windows loss mechanism remains unidentified.

The long matrix used attenuated copies of river walk at 163.140 s
and weather observedion at 165.720 s from the external corpus.
The candidate added a two millisecond high resolution timer as
a fallback to the normal WASAPI event wait. PCM format, process
scope and the existing validation gates were retained. A separate
candidate used an untimed native process wait on a platform thread
with the same two second exit deadline. This second change begins
after the CLOSE acknowledgement and does not affect PCM capture.

In the instrument matrix, 52,574 of 52,575 packet CRCs matched. The single difference was at packet 4745 in
the timer weather run, 51.30 s after its first divergent endpoint QPC. The diagnosis compared two reports
across the native buffer and the published output. It does not attribute the difference to either read.

| Case | Endpoint WER | Process WER | First text | STOP to TXT | Recognizer release | CLOSE ACK to exit |
|---|---:|---:|---:|---:|---:|---:|
| Standard 39.315 s | 2.04% | 23.47% | 2.137 s | 0.940 s | 73.828 ms | 114.330 ms |
| Standard river 163.140 s | 1.53% | 17.56% | 1.080 s | 1.272 s | 216.058 ms | 353.436 ms |
| Timer river 163.140 s | 1.53% | 10.18% | 1.120 s | 1.255 s | 287.367 ms | 450.336 ms |
| Timer weather 165.720 s | 0.51% | 14.68% | 1.106 s | 1.251 s | 247.495 ms | 365.839 ms |

All four instrumented runs returned exit zero and both capture and
ASR receipts matched. All four offline process PCM replays produced
the live text. The timer improved observed WER on the paired river
runs. Its two long runs still had divergent waveform windows. The
timer weather WER passed 15% and the CRC assertion failed. Its E2E
verdict retains that failure.

The Sherpa request to ACK measurements were 26.57–46.72 ms.
The formatter release took under 0.025 ms in the four measured runs.
The child recorded the end of recognizer release and the parent
observed exit zero within the existing two second exit budget.
These observedions do not reproduce the earlier long run close
failure or establish a benefit from changing the close wait.

The 165.720 s repeat used the integrated timer through the ordinary
CLI and standard Sherpa close, with packet diagnostic overlays removed.
Its WER score was production-weather 10.38% 41/395 and its CLI exit was 0.
The capture and ASR receipt PCM match was True.
This repeat does not supply a fresh native CRC comparison. The timer
experiment remains in TMP because the instrumented E2E integrity
assertion failed and waveform loss remains observable.

In the separate close deadline control, both wait variants accepted
a worker that acknowledged CLOSE and exited. Both rejected a worker
that acknowledged and stalled. The existing exit budget was retained.

In Edge, the component and E2E Extent reports exposed all eight
assertion groups, the final row, keyboard expansion and collapse,
the 240 character preview and all three E2E failure details.
The headless verifier was stopped after reporting the completed
checks when its cleanup did not exit.

## 2026-11-09 — native packet ownership and PCM integrity

The two external English WAVs were replayed in the VirtualBox guest.
The 163.140 s river and 165.720 s weather inputs retained their hashes,
a PCM peak no greater than 4096 and the independent 15% WER gate.
The capture queue, source and Sherpa deadlines were kept.

The prior weather packet 4745 had a 326 byte payload. Comparing the published bytes against the recurring
low-amplitude payload with the same observed native CRC localized the difference to 11 consecutive 16-bit
samples. The five full float32 pairs decode to small positive values. Their exact sequence was found only in
published process PCM, with no match in the submitted render stream, endpoint tap or WAV. This comparison does
not identify which component wrote those bytes.

The diagnostic captured two native copy paths in alternating order,
a direct native CRC and a repeat of the first copy before ReleaseBuffer.
The verified weather trial matched all 15,287 packets. The river trial
reproduced a discrepancy at packet 4749, with flags zero. The first
JNA copy was observed after 2.9 microseconds. A direct buffer copy at
15.3 microseconds, the direct CRC at 17.8 microseconds and a repeat JNA
copy at 17.9 microseconds agreed with one another and differed from the
first JNA copy. The published bytes matched the Java packet for all
14,908 packets, including the affected packet. The difference is
observable within the native read boundary before release. This result
does not isolate a specific Windows writer or an exact lost frame count.

A direct GetBuffer experiment bypassed the normal packet-size probe.
Its weather trial terminated before STOP with a Sherpa AUDIO #287
exchange deadline and a capture queue overflow. The probe remains
experimental. The observed failures do not establish causality.

Speech now preallocates worker scratch and makes the independent
Java snapshot after the native lease is released. On the explicit
render-process route, two in-lease copies must match. An unstable
packet releases zero frames and rejects the capture before ingress.
A release failure also blocks delivery. The unit seam simulates
native reuse and an unstable lease. The audited component test feeds
altered PCM through a fake source and verifies that an acknowledged
prefix never reaches FINISH after the capture digest disagrees.

The candidate and standard control used the event-driven production
wait. Their diagnostic CRC was taken from the detached Java packet,
after native release. The direct experiments report the in-lease
disagreement separately. A dash marks an unavailable full transcript.

| Guest playback | Exit | Published packet CRCs verified | First text | STOP to TXT | WER | First divergent source window |
|---|---:|---:|---:|---:|---:|---:|
| lease-weather | 0 | 15287 | 1.32 s | 2.85 s | 19.24% | 1225 ms |
| direct-weather | 1 | 4491 | 1.52 s | — | — | 975 ms |
| direct-river | 0 | 14908 | 1.23 s | 2.83 s | 13.49% | 600 ms |
| snap-weather | 0 | 14608 | 2.25 s | 2.07 s | 22.03% | 350 ms |
| snap-river | 0 | 13698 | 1.08 s | 3.13 s | 32.57% | 600 ms |
| base-weather | 0 | 13059 | 1.25 s | 2.46 s | 37.72% | 1600 ms |

On the protected river run the source occupied 163.14 s at its
declared sample rate, playback took 141.25 s in guest QPC and the
process capture delivered 139.55 s of canonical PCM. The render
clock reached the end of the submitted clip. These duration
differences guide clock correlation and do not count missing frames.
Both protected captures published STOP and TXT. Every published
packet matched its detached CRC and both receipts matched the
published sample count and SHA-256. Waveform continuity remains
unqualified. The new guard prevents forwarding an observed unstable
buffer. It cannot reconstruct a waveform already degraded upstream.

The TMP build passed 52 focused tests and five audited component cases.
Edge verified collapsible expected and actual rows in both Extent
reports, including the final row, keyboard controls and 240 character
preview. The six E2E evidence cases had 6 recorded failures.
No model, audio, report or diagnostic code was copied to the checkout.

## 2026-11-09 — renderer and PCM on guest QPC

The VM re-used the external River Walk and Weather Observation WAVs at the verified quiet gain and independent
15% WER limit. The final replays used exactly 1% of the original WAV amplitude. On a common guest QPC, the
analysis interpolated renderer positions, endpoint positions, endpoint PCM offsets and process PCM offsets in
matched one-second windows. Each slope is relative to its own declared sample rate. Endpoint position and
delivered PCM remain different coordinates. The process device position was zero on every packet in the
completed comparisons, so the raw position could not provide a lost-frame count.

The prior captures had median renderer and endpoint PCM slopes of
1.11–1.20, while process PCM stayed near 1.00. The new repeat again
showed different rates across launches with the same WAV. The float
and PCM16 smoke paths opened at 44.1 kHz stereo without the automatic
conversion flag and produced TXT. The two long float paths measured
raw frames and the actual count after local rational conversion.
The first standard long launch timed out before READY. Its replay
used the same profile and deadlines.

The additional control requested 90% of the nominal rate using
IAudioClockAdjustment on the owned renderer. It kept standard capture.
Its waveform comparison uses the independent endpoint tap after
renderer rate adjustment. The first rate-control probe could not
save its endpoint tap and lost the runner timing record. Its separate
CLI stderr retained the Sherpa CLOSE error. The retry streamed the
reference tap to bounded TMP storage and retained its failure separately.

| Attempt | Gain | Exit | Renderer | Endpoint PCM | Process PCM | WER | First divergent window |
|---|---:|---:|---:|---:|---:|---:|---:|
| base-weather | 15.4% | 1 | — | — | — | — | — |
| float-weather | 15.4% | 0 | 0.976 | 0.978 | 1.000 | 15.19% | 850 ms |
| base-weather-repeat | 15.4% | 0 | 1.133 | 1.132 | 1.003 | 22.53% | 225 ms |
| float-river | 15.4% | 0 | 1.058 | 1.054 | 1.000 | 13.99% | 975 ms |
| paced-weather | 1.0% | 0 | 0.856 | 0.944 | 0.993 | 13.67% | 725 ms |
| quiet-river | 1.0% | 0 | 1.140 | 1.137 | 1.000 | 24.17% | 600 ms |

The float-weather conversion published 2626641 canonical samples from
7239680 native frames. The expected count from the exact ratio
was 2626641. The published count and SHA-256 agreed
with both receipts.

The float-river conversion published 2449310 canonical samples from
6750912 native frames. The expected count from the exact ratio
was 2449310. The published count and SHA-256 agreed
with both receipts.

The quiet-river conversion published 2301236 canonical samples from
6342784 native frames. The expected count from the exact ratio
was 2301236. The published count and SHA-256 agreed
with both receipts.

The wider waveform search is diagnostic. It retains the narrow QPC
comparison and checks whether the first divergent window appears at
another offset within roughly four seconds.

| Attempt | Narrow process correlation | Wider process correlation |
|---|---:|---:|
| float-weather | 0.7295 | 0.8016 |
| base-weather-repeat | 0.7985 | 0.7985 |
| float-river | 0.6973 | 0.8721 |
| paced-weather | 0.6936 | 0.6936 |
| quiet-river | 0.691 | 0.691 |

On the 1% paced Weather trial, renderer consumption was 0.86 of
nominal on QPC. The independent endpoint PCM advanced at 0.94
and process PCM at 0.99. The process no longer lagged the endpoint
in aggregate, yet the first divergent window remained below 0.70
correlation after the wider search. The result isolates a mismatch
before Java publication and leaves a separate upstream fidelity issue.
The rate adjustment was scoped to the owned test renderer.

The built retains the native capture and the existing thresholds. The bound v2 track records the absolute
offset in the accepted canonical PCM behind the raw native QPC and device position. In the normal CLI smoke,
the final retained package offset plus its length matched the verified STOP count. The component double
produced both a one-sample gap and an overlay a valid frame. In both linked the current account.

The TMP run passed the focused tests and all seven component cases.
Edge exercised all assertion groups in both Extent reports with the
240-character preview and the corresponding Fails evidence. The
long E2E matrix recorded 6 failed cases out of six.

## 2026-11-09 — WASAPI PCM before conversion and long file replay

The guest replayed the same two independent WAVs at 1% of original
amplitude. A bounded diagnostic writer retained detached 44.1 kHz
float stereo payloads after native release and before local conversion.
Its packet index recorded the native QPC, observed guest QPC, position,
flags, frame counts and raw byte offsets. The endpoint tap captured
the same render separately. The diagnostic writer and capture-mode
experiment remained outside live source.

| Case | First raw divergence | Endpoint QPC in 100 ns | Endpoint correlation | Raw correlation | Raw correlation within four seconds | Live WER |
|---|---:|---:|---:|---:|---:|---:|
| raw-weather | 850 ms | 344483838000 | 1.000 | 0.620 | 0.818 | 18.23% |
| raw-river | 600 ms | 346191102303 | 1.000 | 0.689 | 0.691 | 17.05% |

The raw-weather capture retained 6715072 native frames and
published 2436307 canonical samples. The independent
offline conversion reproduced the published PCM byte for byte.

The raw-river capture retained 6440896 native frames and
published 2336833 canonical samples. The independent
offline conversion reproduced the published PCM byte for byte.

The waveform divergence is present in the raw process-loopback output
before conversion. The raw process positions remained zero, so these
correlations provide no exact native lost-frame count. The endpoint
diagnostic had post-start discontinuity flags, which the existing
live endpoint gate rejects. It is a comparison source only.

Offline replay of the independent endpoint PCM produced these
scores. The endpoint flags remain separate acceptance evidence.

- raw-weather 1.01% 4/395 endpointMarkers=845
- raw-river 2.04% 8/393 endpointMarkers=726

The production queue now takes its immutable frame snapshot without
an extra intermediate copy for full frames. The bounded partial tail
is unchanged. A synchronized mock sink holds PCM publication while
the native producer fills the queue. The test observes explicit
overflow, no successful publication and the original terminal failure.
The component cases verify the native failure, overflow and timeout
contracts after an acknowledged prefix.

The opt-in benchmark replayed four 1% WAVs without opening an audio
device. A single pinned worker was reused. Duration, timing and
artifact growth were measured separately from the unchanged WER gate.

| Replay case | Audio seconds | Replay seconds after OPEN | RTF | First text ms | Session artifact MiB | WER |
|---|---:|---:|---:|---:|---:|---:|
| river-single | 163.14 | 13.75 | 0.084263 | 159.343 | 6.19 | 1.78% |
| weather-single | 165.72 | 12.60 | 0.076040 | 108.826 | 6.31 | 0.76% |
| river-and-weather | 328.86 | 27.86 | 0.084728 | 127.438 | 14.68 | 1.14% |
| four-segment-soak | 621.77 | 49.88 | 0.080220 | 82.841 | 36.00 | 1.38% |

Observed native worker peak working set was 320.9 MiB
across 116 process samples. This covers the worker only.

The TMP run passed 53 focused tests and nine component cases.
The raw E2E and file replay reports retained their independent
quality verdicts. Edge exercised all assertion groups, the final
row, keyboard controls, Fails evidence and the 240-character preview.
The raw matrix had 2 failed cases out of two. The replay
matrix had 0 failed cases out of four.

## 2026-11-09 — guest mix and independent process-loopback clients

Both full English fixtures used the same 1% WAV bytes and the existing
15% WER gate. The owned renderer accepted Windows RAW mode through
IAudioClient2. Two process-loopback clients independently captured the
same PID as native 44.1 kHz float stereo. The endpoint reference and
each client retained its own native QPC and PCM. The primary published
STOP and TXT on both full clips. Offline conversion of its raw
payloads matched the published bytes on both runs.

| Clip | First raw divergence | Endpoint QPC in 100 ns | Endpoint correlation | Primary raw correlation | Second client correlation | Primary live WER |
|---|---:|---:|---:|---:|---:|---:|
| mix-weather | 3100 ms | 357073000028 | 1.000 | 0.534 | 0.882 | 39.24% |
| mix-river | 350 ms | 358802140047 | 1.000 | 0.769 | 1.000 | 19.34% |

The River second client retained the original source window near
the primary divergence. The full Weather comparison had a weaker
second-client correlation. The two client traces used different
native QPC phases and zero device positions. An exact packet join
by native timestamp was unavailable. The independent clients can
receive different waveforms while the endpoint preserves the
rendered source. This narrows the fault to delivery specific to the
process loopback clients. The exact Windows buffer or copy remains
unidentified.

The River second-client waveform match was -4.62 ms from the
primary search anchor. The full shadow captures retained their raw
PCM but ended with a harness error. The diagnostic sender used CRLF
instead of the capture wire LF. The corrected 12 s Weather replay
closed both clients with code zero and reproduced a raw mismatch at
475 ms. The second client matched the original
window at 1.000.

Offline decoding of the separate client payloads measured
complete-playback coverage on QPC separately from STOP.

- mix-weather 42.03% 166/395 fullQpcCoverage=true
- mix-river 20.87% 82/393 fullQpcCoverage=true

The first Weather provider acknowledgement timed out after ETW start.
That trace contains audio events but ends before the full replay
divergence. The asynchronous retry covered River and the Weather
prefix with zero ETW events or buffers lost. The audio provider
associated instances with the renderer and both capture PIDs.
Its selected packet events had zero decoded frame counts near the
windows. ETW therefore identifies the participating clients and time
interval, while the separate raw snapshots establish the waveform
difference. No exact lost-frame count follows from these events.

The virtual capture interface returned 0x80004002 for
IAudioClient2. The RAW option verified on the renderer could not be
set directly on that capture client. A separate pair of 12 s controls
waited 20 s after primary READY before playing at 1%.

| Pre-roll control | First raw divergence | Raw correlation |
|---|---:|---:|
| warm-weather | 1225 ms | 0.727 |
| warm-river | 4975 ms | 0.660 |

RAW rendering and the 20 s pre-roll remain diagnostic variants.
Neither established repeatable waveform continuity. The production
capture settings and PCM gates are retained. The TMP build passed
53 focused checks and nine mocked component cases. The two live
Extent cases retained their failures. Edge verified all assertion
groups, keyboard access, the final row, Fails and the 240-character
preview. Only the journal and active feedback were synchronized.

## 2026-11-09 — guest WASAPI packet-add and native read correlation

The VM replay used the unchanged 1% English WAV fixtures and the
15% WER gate. The endpoint tap and two process-loopback clients
observed the same owned render PID. The four initialization probes
used the same 44.1 kHz float stereo format and reported a 441-frame
buffer. This included event delivery with 0 and 100 ms requests,
the Pro Audio registration probe and a 2 ms timer poll.
The timer poll and the event control ran together for the live A/B.

| Complete clip | First native divergence | Endpoint / candidate correlation | WER | Playback request to PARTIAL | STOP to TXT |
|---|---:|---:|---:|---:|---:|
| Weather, 165.72 s | 1850 ms | 1.000 / 0.602 | 8.86% (35/395) | 1081.87 ms | 1746.56 ms |
| River, 163.14 s | 1350 ms | 1.000 / 0.792 | 5.34% (21/393) | 1023.97 ms | 1908.31 ms |

The initial instrumented Weather run emitted PARTIAL and failed
after the application queue rejected 2560 samples. The event
control hit its own diagnostic spool limit. That attempt retains
its early 3850 ms raw divergence and has no complete transcript.
The Weather retry removed ETW collection from that playback and
held native snapshots in bounded memory until capture ended.
On both complete clips, the timer client published verified STOP,
FINAL and TXT. The event control stopped cleanly and retained raw
PCM. Independent native-to-canonical conversion matched the PCM
SHA-256 and sample count exactly for the timer client on both clips.
The control matched the source window at 0.894 on the Weather retry
and 0.624 on River within the same QPC search range.

The elevated initial ETW windows reported zero events or buffers lost. The local provider manifest maps event
160 to client PID and event 115 to the packet-add timestamp, read and write cursors, frame count and packet
QPC. For Weather and River, 2487 and 2209 unique packet QPCs respectively join both capture instances. The
same QPC joins the renderer on 2486 and 2204 of those markers. Near the first raw divergences, the two
clients' packet-add records were at most 1.2 microseconds apart. Both clients reported read index 2 while
their write indices advanced. The native GetBuffer calls returned 448 available and leased frames with flags
zero in these windows. A bracket using packet-add records within 25 ms on both sides covered 8/8 timer and 8/8
event reads on Weather, and 7/8 timer and 5/8 event reads on River. No packet-add QPC matched a native
GetBuffer packet timestamp exactly in these windows.

The manifest also declares history-buffer writes as event 159. Neither captured ETW window contained that
event, and event 115 reported zero frames for the joined clients. These markers give the per-client add order
and cursor state. They cannot identify the first missing frame, inspect producer PCM or prove a ring
overwrite. The raw waveforms establish divergence before Java conversion. The polling candidate passed WER
Capture default and gates stay in place. The trace, runner and reports remain in TMP.

The TMP build passed 53 focused checks and nine component cases.
Both Extent live cases retained the native and endpoint-aligned
continuity failures. Edge verified keyboard expansion and collapse
for all groups, focus and the final comparison, the 240-character
preview and both live cases in Fails.

## 2026-11-09 — guest producer PCM leases and exact GetBuffer gaps

The owned renderer ran on a dedicated MMCSS Audio thread. It retained
the exact float stereo bytes read back from each native render buffer
before ReleaseBuffer, and the frame interval and guest QPC around
release. The independent endpoint tap and both process-loopback
modes retained native PCM. Both English files used the same 1% WAV
bytes and the same 15% WER and waveform continuity gates.

The frame join uses unique 64-frame byte matches within 400 ms of the
renderer padding clock. A forward jump requires adjacent capture
spans with disjoint source positions. The endpoint must independently
contain the full interval before the jump is counted as corroborated.
A synthetic control distinguished an injected 124-frame gap from
repetition. Unmatched frames outside exact spans are unclassified.

The first Weather playback produced TXT. Its independent control
missed the startup deadline. Its polling capture still proves the
first 448-frame jump at 1290.1587 ms, inside GetBuffer packet
130 with flags 0. The 64 frames before the gap and
384 after it came from the same native read. The endpoint retained
the entire skipped interval from the producer. The repeated Weather
run used the original startup and stop budgets. Its event client
closed cleanly. The polling client exceeded the transport deadline
at STOP, so this separate run produced no final TXT.

| Clip | Render frames | Leases | PCM digest | Poll gaps seen on endpoint | Event gaps seen on endpoint | Poll gaps covered by event |
|---|---:|---:|---|---:|---:|---:|
| producer-weather | 7308252 | 7721 | Exact | 3 | Unavailable | Unavailable |
| producer-river | 7194474 | 7847 | Exact | 0 | 0 | 0 |

| Clip | First native waveform divergence | WER | Playback to PARTIAL | STOP to TXT |
|---|---:|---:|---:|---:|
| producer-weather | 2475 ms | 46.58% (184/395) | 1466.29 ms | 1601.28 ms |
| producer-river | 350 ms | 41.98% (165/393) | 4899.68 ms | 1569.46 ms |

On producer-weather, the first exact polling gap was 448 frames at
1290.1587 ms. The endpoint retained 448 exact frames and the
event client had no aligned trace for that interval.

A separate count check permits up to 448 unclassified capture frames
between unique exact anchors. It measures the positive source-frame
deficit across the interval when the endpoint has full exact coverage.
It preserves uncertainty about which intervening frames were lost.
The selected producer-weather polling trace had 40 bounded deficits.
The first polling deficit was 448 frames near 1065.2154 ms.
For producer-river, polling and event had 36 and 26 bounded deficits.
The first polling deficit was 448 frames near 4529.3424 ms.
The separate Weather event trace matched 4278664 producer frames
and had 37 bounded deficits backed by the endpoint.
Its first deficit was 1792 frames near 1400.4535 ms.

The render PCM readback and endpoint stable that the product submitted the skipped content. The short spans
around it already appeared playing in native GetBuffer before Java conversion. The exact internal Windows
write or copy is outside the meant boundary. Dedicated rendering and the 2 ms timer did not qualify
continuity. The live capture implementation and threshing stay in place.

The TMP build passed 53 focused checks and nine component cases.
Edge verified expansion and collapse of every assertion group,
keyboard access, the last row and the 240-character preview.
Both live cases retain their independent quality and PCM verdicts.

## 2026-11-09 — guest WASAPI stack correlation and long capture limits

Both local English fixtures played through the end at 1% in each of
the two lanes. Native render lease readback matched the intended PCM.
The explicit Windows endpoint route rejected the first post-start
discontinuity on packet 84 for Weather and packet 7 for River. The
runner retained the rest of each playback and the independent native
endpoint PCM after the production client failed.

| Process-loopback clip | Exact skipped intervals | Bounded net deficits | STOP and TXT | WER |
|---|---:|---:|---|---:|
| Weather | 1 | 57 | Capture queue overflow, no TXT | Unavailable |
| River | 0 | 59 | Verified STOP and final TXT | 19.59% |

Weather rejected a 2,560-sample block when the application queue
filled. The separate native trace already had a bounded 448-frame
deficit at source 4234.7392 ms with flag zero on both adjacent reads.
The larger 3136-frame exact skip and the earlier 448-frame skip from
the previous playback are separate observedions.

The 30-second ETW windows have zero lost events or buffers. The
Weather process capture instance joined to AudioDG PID 3544 and TID
6636 at GetBuffer packet 479. Between the surrounding event 158
records, 41.2427 ms apart, device position advanced 1792 frames and
stream position advanced 1344 frames. Their 448-frame difference
agrees with the bounded PCM deficit at this anchor. Four other
Weather anchors had equal device and stream advances in their
selected brackets, so the relationship is demonstrated for one
window.

The matching Windows public symbols resolve the event 115 stack to
AudioPump, AudioProcessor, ReleaseOutputDataPointer and
AddTimestampMessage. The event 158 stack contains GetOutputDataPointer
and SetCurrentTimeStamp. Event 160 records ProcessingComplete.
Event 115 retained the cursor snapshots and reported zero frames.
Event 159 did not appear. The traces observe the engine's position
and packet publication steps and leave the actual PCM copy
unobserved. The River ETW window began 57.98 s after the playback
request, beyond its first bounded deficit.

The existing continuity and 15% WER gates reject the device routes
on this VM. The process-loopback handoff remains open. The endpoint
route stays explicit, with its native discontinuity refusal intact.

The 28 min 55.54 s local replay uses 27,768,640 of the pinned 28,800,000 session samples. Accelerated replay
was 132686 ms with RTF 0.076453, WER 1.40% and verdict PASS. Its reference concatenates the pinned segment
references in playback order. The first run exceeded the unchanged 64,000,000-byte artifact budget at
14,167,040 acknowledged samples. Its snapshot journal reached 35,659,661 bytes. The revised JSONL uses
reconstructable UTF-16 prefix and suffix fields for PARTIAL, and retains the full FINAL. The retest journal
has 10849 rows and 2361584 bytes. Every revision reconstructed in sequence and FINAL matched the TXT. Once all
audio reached FINAL, the second run hit the full-matrix WER work limit. The explicit bounded-band evaluator
completed the final replay within the same 4,000,000-cell budget. An independent oracle verified the existing
edit counts and tie-break, including repeated words.

The mock component suite passed 5 cases, including 10, 30 and
60 minutes of generated samples and two faults near STOP. The
13 ingress checks include a 30-minute prefix followed by a burst
at the unchanged queue capacity. Edge verified every assertion
group and the 240-character limit in the component, live evidence
and accelerated replay reports. Nine Sherpa session checks and six WER oracle checks passed.

<a id="2026-11-17--speech-lab-web-și-android"></a>
## 2026-11-17 — Speech Lab Web and Android

Chess Lab in J7, seen at the base of `09ad5fb`, provided the model adapters, action grouping and visual cups.
J3 audio keys validation and difference in Java. The release from CLI and HTTP uses the same file operation.
The browser and APK open the same page in Romania.Gradle remains separated from the Maven reactor. See [flow
and instructions](../architecture/ATF_Speech_Interfaces.md).

Builds ran in TMP. APK debug checked with apksigner and started in emulator. On the actual transcript, the
service received WAV and the engine confirmed version 1.9.5, but did not produce a transcript. Timeout client
was 75s; the engine profile remained unchanged. Separate native invocation blocked with both one and four
threads. There is no actual WER or TXT for this run. Remaining coverage is in
[feedback](../feedback/ATF_Speech_Interface_Feedback.md).

Component samples check origin, authentication, size, fulltext, exclusive access, and cleanup. The first
negative sample caught a race between response and cleanup. The answer is now written after releasing the
engine. The component report has one collapsible group and limit of 240 for each case preview.


In Chromium, the engine-controlled sample checked at 360 and 1120px data choice, SHA-256, return after
invalid file, focus, and intact text download UTF-8, including line breaks. `SpeechWebComponentTest` went
individually and through `SpeechWebComponentSuite`. Passed 58 governance checks. The full flow through the
Android selector remains to be qualified.

<a id="2026-11-17--microfon-și-text-live-în-browser"></a>
## 2026-11-17 — Microphone and live text in browser

Speech Lab uses the Chess Lab compact menu as a reference for the capture and transcription panels.
AudioWorklet sends PCM16 mono to 16 kHz to HTTP adapter. Session Sherpa commits samples and publishes
revisions that replace only the tail of the text. Stop closes the capture, sends the last fragment, and
waits for the final result before issuing TXT.

Chromium received the WAV JFK through the microphone device for testing. The actual Sherpa engine
processed 179,072 samples through 70 continuous HTTP fragments. On this run, the first text appeared 4.04
s after "Listening" and the final result 0.56 s after stopping. Comparison with the independent reference
yielded 0 errors out of 22 words. The downloaded TXT matches the final text byte by byte. First boot timed
out in native load stage. Rerolling preserved profile boundaries.

At 360 and 1120px I checked the panels and the transcription area. With 70 rows and four consecutive
updates, reading in an older area has retained position. The backspace button worked from the keyboard.
The component test also covers the PCM order, canceling, separating partial text from the result, and
revision to a Unicode boundary.

[Web instructions](../architecture/ATF_Speech_Interfaces.md#pornire-web) start local service. The
[Feedback](../feedback/ATF_Speech_Interface_Feedback.md) follows the physical microphone, cold boot and
qualification of the APK.


The first sample on the default port lost the start of the sample when the browser opened the device during
engine startup. The page now waits for confirmation from Sherpa before asking for the microphone. In the
regression test we delayed the HTTP request by 4.2s and verified that the browser had not yet requested the
device. With a cold-started worker, 180,480 samples arrived via 71 fragments. The first text appeared 3.20 s
after "Listening" and the final 0.58 s after stopping. The final text matched the 22-word reference and the
107 bytes in TXT. The check uses a Chromium test audio device.

<a id="2026-11-17--sanity-web-și-regresii-de-componentă"></a>
## 2026-11-17 — Sanity Web and component regressions

Web review reproduced loss of previous transcript after permission denied on second start and loss of
focus on state change. The page now keeps the final output and export until the next capture starts. The
start, stop, and export commands get focus when the action came from the keyboard. The active command uses
the Chess Lab menu highlight.

Seven HTTP instances passed through the SpeechWebComponentSuite suite, eight Sherpa regressions, three
AudioWorklet samples, and 58 governance checks. Sanity browser checks three starts, permission denied, TXT
keep focus, and scroll newtext. The widths checked are 320, 390 and 1180px. All seven Extent cases
expanded and displayed last assertion with limit 240 for preview.

In the brief acoustic test, the Chromium audio device delivered the WAV JFK to the real Sherpa engine.
177,664 samples were confirmed by 70 fragments. The first text appeared 3.47 s after the start of the
capture and took 0.42 s to complete. The independent comparison yielded zero errors out of 22 words. TXT
matched the final result. There were also starts timed out before READY and a rerun with no text part way
through the trial. Physical stability and cold start remain open.

The publishing checkout exposed the CRLF conversion of some POMs deliveries. The Git rule for lib prices
published bytes. POM were checked against the copies included in the existing JAR prior to government
repetition. All output runs remaining in TMP.

<a id="2026-11-17--probă-web-live-și-nivelul-microfonului"></a>
## 2026-11-17 — Live web sample and microphone level

The open page from the web address of README now displays the captured PCM level. The indicator resets after
shutdown. Sanity of the browser also checks its variation, keeping the result on permission denied, focus and
scroll. In the video capture with the Chromium test audio device and the real Sherpa there were nine revisions
before stopping. With the JFK reference and a short quiescent tail, 211,072 samples were confirmed across 83
fragments. The first text appeared in 3.54 s, completion took 0.38 s, and the comparison yielded zero errors
out of 22 words. TXT matches the final text.

Physical capture through Edge delivered PCM and ended the session, but produced no text from playback at
1% volume. Sample B enabled automatic level adjustment and noise reduction. The result remained empty,
even when reprocessing that boost input without clipping. Physical acceptance remains in feedback. The A/B
variants have not changed the model's profile or thresholds, and the product's capture settings are
preserved.

<a id="2026-11-17--web-găzduit-și-inferență-în-browser"></a>
## 2026-11-17 — Hosted web and browser inference

The web link in the README moves to GitHub Pages, after the APK ToDo link. The static adapter reuses the
existing interface and the official Sherpa 1.13.5 WebAssembly decoder with EN 2023-06-21 model. Microphone
remains an explicit command. AudioWorklet passes PCM to the local worker; there is no audio loading on a
server and no Java process running on the VM is required. Build checks the official archive through SHA-256,
extracts only four runtime files, and produces a manifest with runtime/<SHA-256> addresses. Models and
compilation remain in TMP. The four Maven modules are retained.

The JS components check for PCM positions, conversion, full Unicode text, padding excluded from duration,
session release, and 5s timeout. The browser sample performs real inference on SHA-verified fixture with
the corpus-independent reference and threshold. The receipt audit is done in Java and publishes
assertions Extent, with a preview of 240 characters. This sample is not acceptance for the physical
microphone.

A/B Chromium separated bug from harness: without dedicated fake UI option, getUserMedia refuses capture
with NotSupportedError; with it, both the original fixture and the simplified header version open. There were no
modified ASR thresholds nor product permissions.

Rating correction: zero errors from the previous exploratory note meant unscored comparison. WER
contractually uses NFC, lowercase letters and spaces, preserving punctuation. We don't use that
exploratory value to close quality. Initial WASM sample yielded 3/22 = 13.64%, below existing 20%
​​threshold, 21 revisions, first text at 921ms and STOP at 519ms. Final results and limits remain in
interface feedback. A/B resampling explicitly retained failure 16 kHz, WER 6/22. Hosted Web now uses
native AudioContext rate, with official Sherpa conversion to model rate. Padding and positions use the
same rate. The 11 JS components include 44.1/48 kHz. Two native samples 44.1 kHz retained the full JFK
phrase and WER 3/22; the one on the a272df97 package gave 21 revisions, first text at 1757ms and STOP at
567ms. This does not certify the physical microphone and does not eliminate the need for long samples. On
the native a272df97 packet, the silence sample gave zero words and STOP 481ms. Sanity HTTP isolated passed
the three sessions, permission denied, keep previous text, keyboard and scroll at 70 lines. A concurrent
run with build had not reached completion after STOP; we do not declare it fixed by mere repetition.
Feedback requires trace AudioContext/worklet under load and recovery after timeout.

<a id="2026-11-17--subtitrări-independente-litere-și-endpoint-web"></a>
## 2026-11-17 — independent subtitles, letters and Web endpoint

The Synel development corpus uses 120s video MDN, public WebVTT EN and three selected windows before
difference. Source commit/SHA, FFmpeg and WAV are fixed in the manifest. The media remains in the external
collection C:/work/atf-j3-audio-collections; explicit preparation was reproduced with the same hashes. The
public transcript of the movie YouTube was accessed and exported to the MCP Browser. His times are not THOSE
of the passage; we do not excert.

The production worker presents uniform caps with natural letters, preserves the raw text, and integrates
the official endpoint Sherpa with reset that retains the preceding segments. It doesn't semantically infer
all questions or commas. The prefix, flush, rate, decoder and thresholds are unchanged.

| Local test | Baseline public | Candidat | Candidate status |
|---|---:|---:|---|
| Sintel A · 8.8 s | WER 2/12 = 16,67% | 0/12 = 0%; STOP 416 ms | PASS |
| Sintel B · 9 s | 5/17 = 29,41% | 3/17 = 17,65%; STOP 283 ms | PASS |
| Sintel C · 23.85 s | 13/29 = 44,83% | 12/29 = 41,38%; STOP 309 ms | FAIL kept |

These are real, accelerated WASM inferences via the worker built and verified via manifest, without a
browser or microphone. WER is recomputed by Java, with punctuation and diacritics. We do not equate
lexical recognition with the enhancement of added presentation points. The last omission in C requires
audio-reference audit before it is attributed to a PCM or decoder loss.

16 Node components and Java suite with 12 cases passed. The five new benchmarks check hashes, timeline,
cues cut/overlaid, automatic or translated reference provenance, full text over 240, and WER strict. The explicit audit of the
three receptions produced two PASS, one FAIL, zero ERROR/SKIP and exit Maven non-zero. Extent keeps the
same state, full reference, S/D/I, TXT, collapsible assertions and last row FAIL; was inspected in the MCP
Browser.

In the previous physical sample, public URL produced 22 revisions, TXT of 181 bytes and STOP of 454 ms on real
HDA microphone, with no independent reference. There is no physical WER. The old external driver failed to
close the browser; we don't call that E2E test run a complete success. The confirmed capture of 55.77 s over a
longer window still requires clock tracing. MCP session TXT was saved locally on Windows; private transcripts
are not published in the repository.

RO remains active requirement, no qualified RO model on public page. RO formatting from components does
not prove RO recognition. The new corpus guide owns the running steps; feedback of the interface keeps C
quality, semantic punctuation, RO profile and physical acceptance open. The four modules and ownership
Reporting J0 are retained; parallel sources and J25 do not enter this increment.

The release candidate check, isolated from parallel changes, passed 79 governance checks, with a platform
SKIP, plus 12 Java components and 16 Node tests. On snapshot dirty live, the governance has a separate
FAIL for the `assertAll` import of the parallel long test; is stored in feedback by engineering. J24 from
main and J25 from live kept the same verdicts for Sintel receptions; upgrade parallel binary not
published. Fixture VTT is marked `-text` to keep SHA accurate and on Windows.

<a id="2026-11-17--pauze-punctuație-și-replay-en-cu-subtitrări"></a>
## 2026-11-17 — breaks, punctuation and EN replay with subtitles

Web recognition remains EN-only. The formatter preserves `...`, `…`, comma, semicolon, colon, and dash at
endpoint; no longer add a contradictory point. The 18 Node tests check both the format and commit of the
segments. The words, numbers and rating of WER remain unchanged.

The check mapped eight Sintel VTT cue gaps to the PCM timeline: 1300 ms in A, 300/450 ms in B and
400/1200/500/1200/2850 ms in C. Median RMS over 10ms windows ranged from 0.00071 to 0.00290. These are energy
observedions, not silence classification; cue does not exactly mark phonemes. Each new WASM revision keeps the
sample index of the confirmed PCM block when it occurs, separate from the processing time; is not word
alignment timestamp.

The strict comparison remains A 0/12, B 3/17 and C 12/29, with a threshold of 0.20. The punctuation
experiment reduced a single edit on B, with no gain on A/C; we do not integrate runtime additionally.
Web/caption component passed 13/13. The gate on actual receptions yielded two PASS and one FAIL retained
for C (WER 41.38%); the verdict and the threshold were not relaxed.

HTML Extent and XML Surefire have been structurally verified; Browser MCP refused report URL `file:`, so
visual rendering is not confirmed this round. Replay currently uses WAV MDN with public VTT, not live
capture from YouTube player nor offset full movie. Next Gate fixes same YouTube/VOD window and original EN
subtitle before any live calibration; Tears of Steel remains a contender.

<a id="2026-11-18--reverificare-în-snapshot-ul-live-j25"></a>
## 2026-11-18 - recheck in snapshots -ul live J25

I built a TMP Snapshot from live dirty status, with Reporting J25 and parallel catch changes retained.
`SpeechWebComponentSuite` has passed 13/13. Re-evaluarea Same receptors kept A/B PASS and C FAIL, with WER
0,413793 and THRESHAD 0,20; J25/quality changes live, they haven't changed the verdict. HTML J25 contains the
tests A/B/C and verdict FAIL; verification was structural without visual inspection, as Browser MCP blocks
protocol `file:`. The separate public commit is 96ed065; I didn't commit parallel dirt changes.

<a id="2026-11-18--sesiuni-web-cumulative-și-schimbarea-vocii"></a>
## 2026-11-18 — cumulative web sessions and voice change

WEB-01 and SPEAKER-01 added to requirements and active feedbacke. At a subsequent Start, the previous final
text is preserved; partial only rewrites the active segment, and STOP concatenates it exactly once.
Pause/Continue and Clear Text have separate contracts, including protection against delayed callback. TXTs
already saved are not deleted when clearing the field.

Voice change is a possible speaker segment start, not proof of identity and not a punctuation mark. Mocked
component samples and EN acoustic acceptance on holdout with independent annotations remain separate; WER,
Thresholds, Latency, and Resources metrics do not have relaxed thresholds. The comparison used local pretrained candidates under the workspace rules. Model training, application code, and runtime changes were outside scope.

Documentation update passed 20 anchor and 18 Markdown structure checks in a TMP stage. No component or E2E checks
samples run for these requirements, as implementation remains open. Owners are Web/lifecycle in Speech and
composition/oracles in test; Generic Reporting remains at J0.

## 2026-11-18 — corpus component checks for English film dialogue

I've fixed * Tears of Steel * from official Blender source (CC BY 3.0), with published EN SRT, attribution and
SHA-256 for film, subtitles and FFmpeg 8.1.2. Filmul de 734,167 ms and receivers remain in the external
collection; only five extracts are in the test PCM16 mono 16 kHz, between 240,078 and 512,078 bites. The
intervals were chosen on complete cues prior to comparison WERThe last fragment is intentionally opened and
does not enter into the evaluation of a complete sentence.

`CaptionTrack` read now the strict subset of SRT fixed alongside WebVTT existent: the hash be checked
on original bytes and spaces only at the edge of SRT lines are normalized to the text form-uluiNew component
checks. hash/timeline/text integral, coverage-ul Cues through groups of sentences and towers, unawarded
scenarios, SRT proxy rates and refusals timing/ID ambiguu. 240-character assertion preview-ul and development
threshold 0.20 be kept.

`FilmDialogueCorpusComponentTest` has passed 8/8; `CaptionReferenceComponentTest` has passed the existing
regression 6/6. Two reports were generated. Extent is in TMP. Isolated influence used the WASM Sherpa qualified,
not browser or microphone: all five clips have count/ack PCM identical, TXT and STOP minus five seconds. FAIL:
opening 9/38 (S/D/I 8/0/1), rapid exchange 17/33 (11/5/1), scenes with interruption 9/13 (8/1/0), Celia/Thom
rapid 7/29 (7/0/0). STOP times were 115/191/196/127 ms. The continuation of 5–8 did not receive WER because of
subtitles end with open ellipse; Receipt her just passed the checks integritate/STOP/TXTThe ratio of
difference keeps four. FAIL, zero ERROR/SKIP, and Maven came out non-zeroNo threshed, reconnaiser or blind
corpus has been changed.

Feedback -ul SPEAKER- 01 reflects that development fixtures are ready, but neither the detector nor the mocked
samples of its port, nor the independent acoustic -ul oracleZX are delivered. Celia/Thom remains temporary
context annotations; SRT officially does not label the speakers. These tests validate the separation of
reference data and do not require diarisation.

The visual inspection of the component report opened the TEST BODY and the table with all of the 11
comparisons expected/actual/result. In the ratio of inference we opened the WER verdict and checked the full
reference text and result near FAIL; the extensions are functional by report control and did not require CSS
or changes in Reporting.

A first exploratory call Maven accidentally used checkout live; it did not alter the sources tracked, but
may have refreshened the ignored directories `target`. No result of that call is accepted. Build, the tests
and reports cited above come only from the verified Snapshot TMP.

Explicit selection `FilmDialogueComponentSuite` was then run in the same stage: those 8 Nested checks have
passed, and Extent produced a new report. `FilmDialogueComponentSuite,CaptionReferenceComponentTest` passed
14/14 and issued two HTML reports Extent new. After the latest documentary adjustments, the anchors, the
Markdown structure and the body pinning rule have passed again: 39/39. Full check of governance had. 47 PASS and
FAIL of 48: be rejected `LongFilePerformanceE2eTest.java` parallel, using `assertAll` directly. Marking
anchors/structure (38), source assessment rules (6) and the government of the corpus pine has passed. This
pre-existing defect is not masked by the result of the corpus and remains open to the long test owner.

Synchronization in checkout -ul live used AtfPromotionGuard Core C4 and an explicit list of 25 of horses: 11
new files and 14 updates. Baseline -ul and backup -urile live has in
`%TEMP%/atf-j3-film-dialogue-bca98cc5c24e4b35a1b61414b7d805a9/promotion-film-dialogue/`;
`post-promotion-integrity.tsv` confirm SHA-256 and size for all those 25 No reports, target Mavenfilm or
Receipt hasn't been promoted.

<a id="2026-11-18--referințe-online-librispeech-în-snapshot-ul-live-reconciliat"></a>
## 2026-11-18 - LibriSpeech online references in snapshots -ul live reconciled

I rebuilt staging from the latest dirty checkout and applied the corpus while preserving concurrent
Tears of Steel files. Before inference, I pinned six utterances from OpenSLR SLR12 (CC BY 4.0), with three speaker IDs per validation.clean/other split. The small public corpus pins the upstream and PCM hashes. Operational data and receipts stay in the external collection. The read-only external audit reconciled 6/6 chains.
Original FLAC → derived WAV → receipt: SHA-256 values and frame and acknowledgement counts match. The site identity in the run manifest matches the generated manifest.

| Current sample | Result | HTML Extent in TMP |
|---|---:|---|
| LibriSpeechComponentSuite | 7/7 PASS | reports-reconciled-component/speech-audit-extent-2026-11-18T07-20-49.929599900Z-d1bacb21.html |
| LibriSpeechInferenceEvidenceComponentTest | 7/7 PASS | reports-reconciled-inference/speech-audit-extent-2026-11-18T07-21-12.488385500Z-a132631d.html |
| FilmDialogueComponentSuite + CaptionReferenceComponentTest | 14/14 PASS | reports-reconciled-film-component, two HTML reports |
| Anchors / structure / corpus / workspace governance | 47/48 PASS | TMP build. The only failure was the ownership check for the long test |

Inference WASM keep the gate tight 0,15 on each case and reconciled 144 words: 11/0/0 S/D/I, WER
7,6389%; clean 3/75 = 4,00%, other 8/69 = 11,59%The comparison of complete texts shows seven final punctuation
substitutions and four lexical; none of the scores are removed. Receipt show samples/ack egale, 19–30
revisions monotone, TXT complete and STOP sub 5 s; they do not measure live latency or quality of dialogue.

The yield of Extent was checked on HTML Current reports in Edge headless. In the component, zero nodes remined
collapsed and all 7 disclosures opened. In the fallback report, zero nodes stayed collapsed and all 37 disclosures opened. TEST BODY includes EXPECTED/ACTUAL/RESULT for the hash, sample count, each gate, and totals
11/0/0 and last row Other strictly development WER. The catches are extent-reconciled-component-expanded.png
and ecstasy-reconciled-inference-expanded.png in the same TMP. Preview-ul 240 and Reporting J25 they haven't
been changed.

The government has identified a single pre-existing flaw in LongFilePerformanceE2eTest.java: import/utilizare
JUnit assertAll directly. I did not change the file or status of the owner and I did not run E2E The TOS
keeps the four separate. FAIL WER from previously reported inference; no threshed, model, score or
normalisation has been adjusted. Reporting states at the owner J0. Live promotion used AtfPromotionGuard from
Core C4 for precisely 19 adapted routes: 11 us and 8 updated. Baseline -ul, 8 backup and post
-promotion-integrity.tsv has in% TEMP% / atf-j3-known-results-20261118-5efdd64be9b74a69a33e118178f84079 /
promotion-librispeech /; SHA-256 and the size has been checked for all 19 destinations. HTML, built -ul and
the Maven cache stayed in TMP. There was no

<a id="2026-11-18--sesiuni-web-cumulative-și-referințe-en-din-două-filme"></a>
## 2026-11-18 - cumulative web sessions and EN references in two films

Start does not clean up the existing text. The active segment is updated without partial duplication results;
STOP add it once. Break empty PCM accepted and tail HTTP before they stop track-ul, and Continue resume the
capture in the same decoder session. Clean only the editor and export future; TXT already downloaded exports
remain unchanged. E2E mocked keep the first response late PCM of the second session and visually verify
that the previous text remains.

Node passed 20/20 samples for accumulation and flush / break Worklet. Edge headless browser passed E2E
with source PCM simulated under 1% full-scale: three sessions, including cumulative session, Break / Continue
without PCM On break, STOP, TXT and Clean; denied permission and cancellation remain verified. The layout was checked at 320, 390, and 1180 px, with no horizontal overflow. This is not physical microphone sample or
quality ASR.

TMP component selection passed 29/29 metode: TOS 8, LibriSpeech 7, SpeechWeb 8 and Sintel reference 6.
`CaptionReferenceComponentTest` rulat separat passed 6/6 and produced a HTML Extent In the Web suite report
we expanded 8/8 teste SpeechWeb and 6/6 teste CaptionReferenceAll of them. 43 de noduri
phase/request/assertion and all details: zero bodies or collapsed details.-gap keep the values
expected/actual/result Visible. The suite's capture is
`reports/component-final/component-suite-expanded-final.png`; autonomous
`reports/caption-isolated/caption-reference-expanded-final.png`The autonomous ratio is.
`reports/caption-isolated/speech-audit-extent-2026-11-18T09-28-58.657950800Z-3351324c.html`.

Replay WASM al celor opt ferestre TOS/Sintel a produs cinci FAIL WER, two PASS and a non-score
continuation, only with gate existent 0,20. Sintel A: 0/12; B: 3/17 (17,65%); C: 12/29 (41,38%The TOS
remains with four. FAIL (23,68%, 51,52%, 69,23%, 24,14%); continued with open ellipse only passes integrity,
STOP and TXT. Maven came out non-zero intended for the five FAIL; zero praguri, output times references
have been relaxed. HTML reports Extent TOS/Sintel and the extended catches are in `reports/inference-final/`.
STOP timings represent local WASM replay. Live latency needs a separate measurement. J3 Verbatim versus audio are not guaranteed; scores are
calibration on caption.

The TOS voice labels remain provisional and SRT/VTT do not give acoustic oracles for dialization.There is no
detector, testable port or independent evaluation of the -vorbitor. `SPEECH-SPEAKER-01` remains open: the next
step is a segmentation port with mocked tests for the same voice, change, pause, overlap, noise and ambiguity;
then requires acoustic corpus with adjudicated towers and blind split.

building and reports reported in the stage own
`%TEMP%/atf-j3-web-film-reconcile-bfefea6265ae47709ec62cbbae87aa09/`; any full, recipt or output model Maven
Feedback has not been promoted .-ul SPEECH- WEB-01 is closed only for lifecycle-ul UI, and SPEECH- SPEEKER-01
keep the lack of detector and acoustical reference as open priorities. The selected government for Markdown
anchors, structure, corpus pins and ownership-ul assertion passed 49/49 PASS TMP.
`LongFilePerformanceE2eTest` has been aligned to `RecordedAssertions` and compiled; E2E Long has not been
executed. Reporting states at the owner J0. The live timing promoted 18 avenues adapted by `AtfPromotionGuard`
Core C4After individually backup. `post-promotion-integrity.tsv` check SHA-256 and size of the 18/18
destinations; the manifest and the backups are in
`%TEMP%/atf-j3-web-film-promotion-bfefea6265ae47709ec62cbbae87aa09/`. Reports, builds,
audio or models and no commits were created or pushed.

<a id="2026-11-18--fereastră-de-context-validă-pentru-sintel-c"></a>
## 2026-11-18 - valid context window for Sintel C

The audit takes the first attempt at 35,500 ms: with -ul 4 ends at 35,800 ms, so the fragment cuts it with 300
ms. The results of that window do not fit in the quality comparison. We kept the external rejected sample and
added a regression to the component that explicitly refuses the invalid start.

Varianta A/B Valid starts exactly at 35,800 ms, after cue complet 4, and includes complete couches 5–12 up
to 67,500 ms. the WAV file are 31,7 s, PCM16 mono 16 kHz, 507,200 frames and SHA-256
`a644f44a4c08e8c19487b21aa6d5f58f9890865d2ff3f8e2600cd42f0dbb50ae`. Seek-ul precis al FFmpeg reproduce the hash
valid; seek-ul Quick for the invalid attempt of the hash product-ul
`023dcf63b43f5b1c010867b54e384cf21c24ab18b3859b9b962c559cc96a8c1b`, and the precise seek for that window
invalide `90ae181f87e90eb53bfefdddb3f9a3f94978a0737bf12c18d57bcf120ebf1d7b`The valid collection is in.
`C:\work\atf-j3-audio-collections\sintel-context-final-20261118-b453d4f1`; WAV files and video stay out of the repository.

Two replicays on the same bundle Sherpa WASM
(`6d313cc3200a7ba03885385bd4930109869624e806a95b15b3a3676828add09d`) produced identical transcripts; for both
the sample count and the acknowledgement are 507,200. The Java evaluator strictly, with existing normalization
and 0,20 threshold, measures:

| Comparison | S/D/I | Errors / words | WER | Result |
|---|---:|---:|---:|---|
| Baseline S-C, with 6–11 | 8/2/2 | 12/29 | 41,38% | FAIL |
| Context designed on the same 6–11 cues | 7/0/2 | 9/29 | 31,03% | FAIL |
| Full context, cues 5–12 | 7/0/2 | 9/41 | 21,95% | FAIL |

9/29 score is just a diagnosis designed on common cues, not a lexical alignment. 9/41 complete score remains
the criterion for the experiment; it exceeds the gate with an edit. The improvement of the window has reduced
errors on the common core, but does not justify changing the model, normalization or threshold. Decoder and
product have not been modified.

`CaptionReferenceComponentTest` checks that the A/B comparison stays separate from the three original cases and verifies complete cues,
marginea de 35,800 ms, respingerea ferestrei vechi, the hash/seek-ul declared and threshold unchanged.
`CaptionReferenceComponentTest` and `FilmDialogueCorpusComponentTest` passed 15/15; governance of Markdown,
corpus and ownership passed 43/43 In TMP. Explicit running of `CaptionInferenceEvidenceComponentTest` has four
cases: Sintel A and B pass; C and context intentionally fails on WER, without relaxing gate.

HTML reports Extent they stayed in the stage TMP
`atf-j3-sintel-context-recheck-5035c704085e41fab203361febeb208e`: the two component reports are
`speech-audit-extent-2026-11-18T10-44-50.116610Z-417f2486.html` and
`speech-audit-extent-2026-11-18T10-44-56.346041600Z-ef1ad5d5.html`; The ratio of indifference with the two
FAIL quality is `speech-audit-extent-2026-11-18T10-38-42.385773400Z-d4e69511.html`The verified yeather shows
the table of assertions with expected/actual/result for geometry cups and for complete transcript, including
WER, sample count 507,200 and verdict FAIL. Preview-ul 240 ratio The expansion used by the test is accessible
with the keyboard; in the checked frames no horizontal overflow appears.
`render-audit/caption-reference-context-assertions.png` and
`render-audit/caption-inference-context-expanded.png` in the same TMP.

The priority remains lexical: `land of/or`, `someone/some one` and final punctuation are not resolved. MDN
subtitles remain independent, not guaranteed acoustic truth. The following corpus must add a third EN film
with window and cues fixed prior to inference; the assessment of the speaker differences remains blocked up to
acclaimed acoustic references. Reporting/J0 and the production code have not been changed.


Promovarea live a folosit `AtfPromotionGuard` Core C4 and explicit manifest for the seven paths: manifest and
backup individual patients are
`%TEMP%/atf-j3-sintel-context-recheck-5035c704085e41fab203361febeb208e/promotion-sintel-context-ec4db45cddb0431f8cbce844908e2c28/`.
Integritatea SHA-256/ size checked 7/7; inventarul non-ignorat live stayed at 446 files with zero drift
outside the scope. builds, Extent captures, and reports remain in TMP. They were kept out of the repository
and no commits were created or pushed.

<a id="2026-11-18--al-treilea-dialog-filmat-și-separarea-rolurilor-de-propoziții"></a>
## 2026-11-18 - third film dialogue and separation of sentences roles

I added as development an extract of 20 s from * Cosmos Laundromat - First Cycle *, with EN complete 21–28 and
source video/subtitrare published by Blender Foundation on Wikimedia Commons. The WAV file PCM16 mono 16 kHz
has 320.000 frames, 640.078 b. SHA-256 `d133e12c7ac36132c1346abb22524c4aa220c4276b4101b97bb72b5ad5462a8c`; The
limit of fixture retains 1 MB. The origin of the video pin, the original SRT and the extract cleared
separately, FFmpeg 8.1.2 and CC BY-SA licensed 3.0. film, full track and Receipt.-urile stay in the external
collection.

Two rebuttal lines on the same bundle Sherpa WASM have confirmed the identical final transcript; and
320.000/320.000 Confirmed samples. 2,42 s, difference 3,89–5,29 s and STOP 456–171 ms; these are local
replicay costs, not live latency. WER strictly Java, without changing normalisation or THRESHAD 0,20, is 13/36
= 36,11%, S/D/I = 12/1/0. A separate lexical diagnosis 2/36, S/D/I = 1/1/0, and localize `Do` omitted; `Franck`
→ `frank`; Remains diagnostic, does not bear acceptance. Captions group with 26 -28 ed-o finish line, and the
transcript does not produce speaker ID.

The component checks 8/8 complete, nine sentence heads and role indices kept separately; with -ul unmarked 27
remains unresented. `[man]` / `[sheep]` labels are the context published by subtitles, not diarised truth.
There is still no segmentation port to test a mock, so feedback leaves explicit the implementation of the
detector, its mocked samples and the acclaimed acoustic reference as open works.

Before Cosmos, Development-ul TOS/Sintel avea 8 ferestre complete, 6 FAIL, 2 PASS and a continuation with no
score ellipse. Cosmos brings a new complete window: the result becomes 7 FAIL/2 PASS; does not replace
existing cases.Baseline components have passed 17/17; governance of corpus, Markdown and ownership has passed
50/50. Cosmos' inference sample came out non.-zero expected: 1 FAIL WER, 0 ERROR/SKIP.

Extent new and catches are in `%TEMP%/atf-j3-cosmos-dialogue-8c6cd4936f3640a299dfb4971062c76b/`:
rapoartele component `speech-audit-extent-2026-11-18T11-50-46.095473800Z-c5eb6b95.html` and indifference
`speech-audit-extent-2026-11-18T11-51-12.419559200Z-eeaeffe7.html`The DOM inspection confirmed all those. 10
expanded nodes and discharges; catch of the row WER shown expected, current and FAIL wholly, with the width of
the document 739 px la viewport de 754 px. Catch remaining in `render-audit/`. READMEs THE BODY, THE TESTING
AND FACILITIES GUIDELINE SPEAKER-01/ quality have been reconciled with the new number of windows and the real
limits.

Unique stage: `%TEMP%/atf-j3-cosmos-dialogue-8c6cd4936f3640a299dfb4971062c76b/`; build, cache Maven, logs,
receipts and HTML reports are not promoted. Reporting remains at the J0 host. No model change, threshold,
normalization or production pipelines are included in the increment.

Live promotion used Core C4 `AtfPromotionGuard` with the explicit manifest
`promotion/promotion-manifest.json`: 18/18 hashes post-promovare match the bytes tested in staging.
Inventarul non-ignorat a crescut 446→450 only through the four new Cosmos files; drift outside those 18
approved ways: zero. Backup celor 14 pre-existing destinations are in `promotion/backup/`. builds,
the lobes, receptions, catches and HTML reports Extent have remained in TMP; no commits were created or pushed.

<a id="2026-11-18--continuări-de-dialog-și-testarea-textului-așteptat"></a>
## 2026-11-18 - continued dialogue and testing of the text expected

We separated the text's deterministic formatting in the staging (`SpeechText`) sound recognition. Explicit
signs at the end (`;`, `...`, `…`, `-`, `—`) allow the next fragment to be glued with space and without
punct/capitalizare Invented; boundaries after `?` remain distinct rows. Java component expands fixture
TOS assertions use exactly four published cues. The Node tests send endpoint sequences through
`BrowserSpeechSession`Not directly to an isolated formatter.

```mermaid
flowchart LR
    Cues["TOS / Cosmos: subtitles EN"] --> Fixture["Java: hash, time, cue, license"]
    Mock["endpoints text mock"] --> Session["BrowserSpeechSession"]
    Session --> Format["SpeechText"]
    Format --> Expected["continue / new row"]
    Audio["WAV pinned"] --> Wasm["WASM ASR real"]
    Wasm --> Receipt["TXT + revizii + samples"]
    Receipt --> Strict["WER strict 0,20"]
    Cues --> Strict
    Format -. "without diarization" .-> Speaker["speaker ID"]
```

`node --test atf-test-speech/src/test/js/speech-text.test.mjs atf-test-speech/src/test/js/browser-session.test.mjs` has passed 19/19. `FilmDialogueComponentSuite` has
passed 10/10 (8 TOS + 2 Cosmos), with `speech-audit-extent-2026-11-18T15-28-22.845494800Z-5c601196.html`
ratio. The samples check only the reference and presentation; do not assign the ID speaker and do not claim
that SRT is acoustic truth. `CELIA` can reach `celia`; we did not add the film-specific lexical list.

We rebuilt the bundle-ul in TMP after synchronisation `index.html` omitted from the staging copy; Hash
Synchronized with live file was `b36a43482190f45a1f8be6b452728dc3d32c963352a432574509a12dfce5dc15`. Bundle-ul
candidate has the identity `30bcca6fad0f903067dd7ce58800d76ba1e25063b190ccc372f25e83072f14ff`. WASM has
processed 184.000, 248.000, 208.000, 256.000 and 120.000 for the five WAV files TOS and 320.000 for Cosmos;
Sample acknowledgement-ul, revisions and the TXT File were complete in all six. READY varietal 2,05–2,60 s,
accelerated difference 2,41–7,07 s and STOP 169–499 ms; these values are not live latents.

The difference sample perforated six Receipts and finished non-zero intented: five FAIL WER and an open case
without WER, only accepted on the integrity of the receipt-uluiThe five full comparisons remain TOS opening.
9/38 (23,68%), 17/33 (51,52%), TOS interruption 9/13 (69,23%), TOS Celia/Thom 7/29 (24,14%) and Cosmos 13/36
(36,11%); The threshold is unchanged at 0,20. Extent ratio is
`speech-audit-extent-2026-11-18T15-36-47.600294500Z-ab3a887e.html`The modification only improvements the
display of fragments with explicit signs; does not change WERrecognition of questions or diarisation.

Sherpa Online English punctuation was downloaded only in TMP (archive SHA-256
`9f5e5a72c7d2829635bd074fce92b6bbd5b78da8a52e7ad8ed1be933f366b99d`) and tested with JNI 1.13.5, 1.13.8 and
2.0.1. They all used ONNX Runtime. 1.17.1 and refused the model: he requests API 28, and runtime offer API only
1/17.The model does not enter the Web and no run version has been changed.

Staging-ul this increment is `%TEMP%/atf-j3-dialogue-punctuation-2a7fa8dc05f146fb83855191b66f6688/`; build,
cache Maven, model, Receipts and reports remain in TMP. Reporting Stick to J0. Feedback SPEECH- SPEEKER- 01
mark separately the mock contract delivered and keep open the restoration of punctuation, capitalization of
names, voice detector and evaluation on multi audio-vorbitor awarded independently. After updating READMEs and
feedback, `SpeechCorpusGovernanceTest` passed 6/6 no build in checkout. MCP browser refused local opening
`file://` through URL policy; we have not tried a workshop. Static check of the two HTML reports confirm
`expected` / `actual`, the dialogue texts and the five values WER in the ratio of indifference; visual
rendering and expansion in the browser remaining unchecked.

The promotion to live used `AtfPromotionGuard` Core C4 for exactly nine paths after individual backup.
Baseline manifest, copies and post verification-promovare are in
`%TEMP%/atf-j3-dialogue-punctuation-2a7fa8dc05f146fb83855191b66f6688/promotion-dialogue-format/`;
`post-promotion-integrity.tsv` confirm 9/9 hashes stage/live. Builds, models, Receipts and HTML reports
remanded in TMP.-a made commit/push; The local -ul branch`main` was two comms.-uri following `origin/main`and
the unconnected changes remined untouched. `git fetch origin main:refs/remotes/origin/main`, I checked and the
two commits New for uncertain punctuation / timelines and requirements Web/speaker. Working three-ul
already contains these relevant changes, along with the new state of implementation; we have no run
merge/rebase over dirty changes. `CaptionReferenceComponentTest` has separately passed 7/7 with Gap VTT
and `FilmDialogueInferenceEvidenceComponentTest` checked the position PCM monotonic in the six candidate
Receipts. `main` Remens 0/2 vs `origin/main` at commit level; no commits were created or pushed.

<a id="2026-11-18--corpus-de-dialog-elephants-dream-și-diagnostic-candidat-alternativ"></a>
## 2026-11-18 - Corpus dialog Elephants Dream and alternative candidate diagnosis

We added four EN fragments from Elephants Dream to the stage
`%TEMP%/atf-j3-dialogue-corpus-df42f19a8f184722b373d85c188f678e/`The manifest sets the source. MP4 (SHA-256
`9766c83b135ef10df2d7f5b232058e93cef9199556b2cc44ca234b75e39b1e30`), the Commons track
(`8b1d6e46bf7b1161f08c296a008c36f45f1c3a3d26e0a36b411f72c5a4eba62a`), FFmpeg 8.1.2 and the four WAV PCM16 mono
16 kHz, toate sub 1 MB. Assigning and source licenses are recorded separately. Captions are a published
comparator, not acoustic review; speaker IDs they're not invented.

Fragments cover cues 25–33, 34–37, 38–43 and 44–46. The first contains `One move out of place...` / `...and you're ground to a pulp.`; the second keeps `Why? - Now!`; the rest cover questions, repetitions and interruptions.
The component fixes the ranges, cue order, text, hashes, sample count, partial cue / language refusals and
status `UNRESOLVED`.

`node --test atf-test-speech/src/test/js/*.test.mjs`: 24/24 PASS. Testele `speech-text` + `browser-session`:
20/20 PASS; inject mock text instead of audio. `FilmDialogueComponentSuite`: 16/16 PASS (TOS/Cosmos/Elephants
Dream). `SpeechCorpusGovernanceTest`: 7/7 PASS after limiting the fixture count. The first run caught a short interval that cut cue 33. The window and its checksum were regenerated before validation.

Sherpa WASM kept the Receipts complete/STOP/TXTbut all four cases have WER FAIL at 0,20: 45,45%, 66,67%,
42,11%, 53,33% (S/D/I: 17/2/1, 3/2/1, 13/1/2, 6/0/2). Whisper.cpp 1.9.5 / `base.en` failed everything 4/4:
47,73%, 55,56%, 34,21%, 46,67% (16/1/4, 4/1/0, 11/1/1, 6/0/1). He is a diagnostic candidate, not accepted;
The runtime and thresholds stayed the same. Different harnesses produced these timings, so they cannot be compared directly.
Before conclusions about ASR independent acoustic review and alignment audit are required captions/audio.

Rapoarte Extent in TMP: component PASS `speech-audit-extent-2026-11-18T16-33-08.713686400Z-b66bd865.html`;
Sherpa FAIL `speech-audit-extent-2026-11-18T16-39-46.550763400Z-3ff82581.html`; Whisper.cpp FAIL
`speech-audit-extent-2026-11-18T16-46-36.911257900Z-4ca177c8.html`. Gate quality remain non-zero; any
FAIL documentation is reconciled to 13 Full windows in four films (11 FAIL, 2 PASS), 20/20 muck and 16/16 film
references. Reporting Stick to J0; Speech is production does not was changed.

The final structural report is
`atf-test-speech/target/speech-reports/speech-audit-extent-2026-11-18T17-10-29.190394300Z-08ec801a.html`
(2.557.698 bytes). Static verification finds 19 discharges, expected references, `expected` / `actual` and all
four IDs. Visual renderisation in the browser was not available.

After the document reformatting, government Markdown/corpus/workspace passed 50/50 and
`FilmDialogueComponentSuite` 16/16. Complete Node tests have passed 24/24. builds, reports and Receipts remain
in TMP. Live promotion used `AtfPromotionGuard` Core C4 for 20 adapted pathies with external manifest
`promotion-final/promotion-manifest.json`. Hash is the
`4668FEA0AB5563DD618AB4C578115174521654E285036D41373C324CC3072772`. Guard reported equal 20/20 Copy files and
hashes stage/live; 12 existing destinations have backup in `promotion-final/backup/`The jogging is
synchronized immediately after the event.-o promotion Core separated from one route, documented in
`promotion-final/promotion-journal-manifest.json`.

builds, rapoartele Extent and Receipts remain in TMP; no execution artifact entered the reposition.-ul
confirmed that `origin/main` is with two commits before `HEAD`I didn't. merge/rebase/push over the working
tree with many parallel changes; relevant code and commitsle Remotely fetched were checked separately
prior to the promotion.

<a id="2026-11-18--fixarea-provenienței-timedtext"></a>
## 2026-11-18 - fixing the provenance of TimedText

The second audit of the source has established the Wikimedia TimedText `180598373` revision and the terms CC
BY-SA 4.0 separate from the CC BY-SA 2.5 license of the Commons video. The manifest records the source page,
revision, URL and the video page / license page. The component and governance check each field.

The first combined run given the checks of the new source accidentally addressed to the Tears of Steel
manifestation. the areas of Brānču, TOS and Cosmos keep their own contracts. `FilmDialogueComponentSuite`
16/16, `SpeechCorpusGovernanceTest` 7/7 and government rules / Markdown 50/50. Node tests for browser -session
and text have passed 24/24 before this follow -up limited to Java and documentation.

Raport Extent: `speech-audit-extent-2026-11-18T17-40-27.774651800Z-d2685814.html` (2.562.028 The static
inspection confirms 19 collapsible disclosures, all four Elephants Dream IDs, and assertion tables with
expected/actual for text, hash, revision and license. Visual preview in browser not performed. Audio and
WER thresholds remained unchanged during this follow-up.

Core C4 has promoted the 7 license / provenance pathways separately.
`promotion-final/license-audit-manifest.json` The manifest has SHA-256
`B19D2CF5F9593EB1E64C121A6B8E56ACEA7123D46446ED63FD8D8BB319D83C8D`. Safety copies and 7/7 stage/live
verification are in the `promotion-final/license-audit-*` directory of TMP.

<a id="2026-11-18--sintel-full-film-pauză-elipsă-și-turn-textual"></a>
## 2026-11-18 - Full -film: pause, ellipse and textual tower

I synchronized staging from the live snapshot after `git fetch origin`. The `main` branch was two
commits behind him `origin/main` (`96ed065`, `322e305`); I didn't merge/rebase/push over the working tree
The crement does not alter production sources, Reporting, modele sau checks.

External collection `C:\work\atf-j3-audio-collections\sintel-full-dialogue-20261118-01` fix film MP4
(77.410.288 bytes, SHA-256 `93df4e31869e879354a5055a8549fb9335df0f5f73f4963c9bf0db2c888bb704`), SRT oficial
EN (1.514 bytes, SHA-256 `4ed7e1f1bc5ff69fe33606960e4c048ba6766237bf33b132fef76e1a92cb64b2`), FFmpeg 8.1.2 and
the two WAV files. The source and mirror SRT hashes match. `sintel-long-pause` has 352.000 frames over 22 s;
`sintel-dragonlands-turn` are 298.400 frames/18,65 s. In the interval between the cues. 14–15, 100 ms RMS
median is 0,008728, p95 0,019638, peak 0,142334 and samples zero 0,314%; gap The metadata and
reproduction are in `preparation.json`; the film, runtime published, Receipts and TXT Exports stay outside
the repository.

The SRT was cross-checked against [Wikisource revision
13782796](https://en.wikisource.org/w/index.php?title=Sintel&oldid=13782796) transcript. It marks 20 as Synth
and 21–23 as Shaman; these labels are `SCRIPT_CONTEXT_ONLY`, not acoustic validation. No manual adjudicated
listening to fragments in this increment has been made.

Sherpa WASM published, identity `3cf57d77a16be58ffe576e818e01871fccefcb385ebaa6a9e45e55c1b8418231`, has
processed PCM exactly. 0,20, `sintel-long-pause` is 50,00% FAIL (S/D/I 3/0/0) and `sintel-dragonlands-turn`
15,79% PASS (3/0/0). First losses commas and transforms `Scales` ed `skills`; the second changes `see...` ed
`see.`, losses comma after `lands` and transform `Sintel` ed `scinto`. Replay is Burst-fed: READY 2,09–2,69
s, inference 5,74–5,79 s, STOP 143–201 ms; there are no live latents.

`FilmDialogueComponentSuite` passed 19/19; governance; Markdown/corpus/workspace 51/51 (20 Anchors, 18
structure, 8 corpus and 5 workspace); the `speech-text` and `browser-session` Node tests passed 20/20. Extent structural
`speech-audit-extent-2026-11-18T19-05-36.803023300Z-bfc2b607.html` are 2.593.877 bytes, 22 initially collapsed
dysklosures and 559 rows expected/actual for the RMS Gap, cues, hashes and role indicators. The explicit test
of the two Receipts produced `speech-audit-extent-2026-11-18T18-45-32.350426100Z-8ec3b234.html`; exit
non-zero is expected for that a gate WER The project remains with SPEAKER-01 open: fixtures exist, but there
is no detector, acoustic oracles or mocked port segmentation.

## 2026-11-19 — Sprite Fright, cinci probe de dialog EN

Staging TMP `atf-j3-sprite-fright-20261119-075510-42681ac7` received five WAV fragments (89,792 s total),
manifest pinned, SRT source revision 1067494470, curation limited to italic tags, loader, component test and
inclusion in `FilmDialogueComponentSuite`. No modified -a runtime code or model. The governance verifies the
licences, provenance, hashes, 0,20 threshold, speaker unresolved and limit 1 MB separately.

The structural run passed 25/25 and the Extent ratio is
`speech-audit-extent-2026-11-19T06-02-57.810140700Z-dbed2316.html`. Actual -ul replicayXA0003ZX of the
published workshop has identity `3cf57d77a16be58ffe576e818e01871fccefcb385ebaa6a9e45e55c1b8418231`; integrity,
accounting, timeline, STOP and TXT pass for 5/5. In WER 0,20, four complete cases FAIL: 75,00%, 39,77%, 84,21%
and 71,05%; with -ul open `moss…` The report is
`speech-audit-extent-2026-11-19T06-03-22.667744600Z-f5db9cda.html`, exit non-zero expected for the four
quality failures.

Replay is offline and Burst-fed; READY 4,47 -8,48 s, inference 3,90–17,77 s and STOP 113 -477 ms do not
represent live latency. The commons subtitles warn on missing lines and contain no speakers. The set expands
development, does not holdout and does not probe diarised. The next step of quality is independent acoustic
revision of complete cases, then a corpus with spawns before any adels.

Additional final checks in staging: `SpeechCorpusGovernanceTest` 9/9; `SpeechWorkspaceGovernanceTest`,
`MarkdownAnchorRulesTest` and `MarkdownStructureRulesTest` 43/43; Node `speech-text` and `browser-session`
20/20 tests. The structural ratio has 28 initial collasse details, and 736 rows; indifference ratio has 24 the
details collapsed and 204 rows, with all five cases and transcripts kept. Documentation governance confirms
the modified links and tables. The promotion to live used `AtfPromotionGuard` Core C4 for 18 The manifest is
in
`%TEMP%/atf-j3-sprite-fright-evidence-20261119-42681ac7/promotion-sprite-fright-02/promotion-manifest.json`;
-urile backup to 10 Preexisting files has `promotion-sprite-fright-02/backup/` and
`post-promotion-integrity.tsv` confirm 18/18 b. SHA-256 stage/live. The eight new resources and classes are
added. Build, cache Maven, receipts, rapoartele Extent and Surefire failures remained in TMP / external
collection.-ul final, `main` was two comms.-uri following `origin/main` (`322e305`, `96ed065`); working
tree contain other dirty changes, untouched by the promotion.-a Made go, rebase, commit or push.

<a id="2026-12-07--dialoguri-en-ritmate-și-recuperare-după-întrerupere"></a>
## 2026-12-07 - Rated EN Dialogues and recovery after interruption

Two AIPS, Station and Emergency dialogues use David and Zira voices and text fixed prior to indifference. The
added breaks are 600 ms and 120 ms respectively. Sintel Dragonlands uses development reference from the
published EN track. `C:/work/atf-j3-audio-collections/dialogue-live-20261207-a0766c8b` external collection
retains the replica script, WAV files, gain-ul, hashes and thresholds.

| Rated browser test | Technical coverage | WER strict |
|---|---|---:|
| Station control | PARTIAL 1,45 s, STOP 2,23 s, TXT identic; 546.048 cadre confirmate la 44,1 kHz | 0/17 PASS |
| Station gain 0,02 | PARTIAL 2,14 s, STOP 2,77 s, TXT identic; 545.152 cadre confirmate la 44,1 kHz | 8/17 FAIL (47,06%) |
| Urgent gain 0,02 | PARTIAL, then `MIC_LAG` before STOP | neevaluat |
| Sintel Dragonlands gain 0,02 | `MIC_LAG` prior to completion | neevaluat |

At Station attenuated, the completed output contains the end of the first line and the middle line. The
confirmation of the frames measures PCM seen by the browser. Thus, the lack of words requires a A/B with PCM
captured and the isolated workshop before an adjustment to the recogniser. The sample hosting is local, with
live web sources copied into TMP and Sherpa ventor checked to hash. WAV control files have run through the
test capture, with the mute output.

The VM microphone sample noted prefixes of 197.568 and 28.224 frames at 44,1 kHz with positions and concording
ack for the prefix sent. The application indicated `MIC_LAG`. The playback process expired prior to full
confirmation, so the physical round does not provide STOP/TXT or WER. The output level returned to its
original value.

The component controlled test reproduced the wrong export after a `ended` event: partial words of the failed
session entered the TXT file following. The controller keeps the partial text for error inspection and starts
the new session based on the previously completed text. Mocks for the device and backlog also check the
delayed response after cancellation. All 30 JS tests pass, including the refusal of gap/overlap/replay to
offset and the equivalence of WER space cases with Java. The limits of the codes and thresholds quality
remained unchanged.

[Feedback Web](../feedback/ATF_Speech_Interface_Feedback.md#speech-web-02--dialog-ritmat-cu-semnal-slab-și-coadă-saturată)

<a id="2026-12-07--ami-es2002a-pentru-dezvoltare"></a>
## 2026-12-07 — AMI ES2002a development corpus

I pinned three windows from an AMI scenario meeting with real speakers. The four word tracks come from the
official manual archive 1.6.2. Track-ul Mix--Headset came from the mirror with fixed revision after HTTP 503
official source. SHA-256 file corresponds to the LFS object of the mirror. Full files remain in the external
collection `C:/work/atf-j3-audio-collections/ami-es2002a-20261207-5a8bcf4e`.

| Case | Samples confirmed in the reply | Result |
|---|---:|---|
| Short handoff | 59.520 | WER 7/7, FAIL at 0,20. First offline start expired; the repeat has reached FINAL and TXT. |
| Complete handoff | 84.640 | WER 6/12, FAIL la 0,20. |
| Overlapping introductions | 184.800 | FINAL and TXT. Overlay pistols shall keep reference on speakers; WER linearly is excluded. |

Incremental replay uses the same pinned Sherpa WASM from the preceding staging run. The WAV hash, final position, and TXT file match in all three receipts. These timings describe local replay.
There was no play on the speaker in this increment. The failures remain developmental evidence without
changing the threshold. [Collection and
provenance](../audio/ATF_Speech_Caption_Corpus.md#ami-es2002a--dialog-de-ședință-cu-adnotări-manuale)

<a id="2026-12-07--controlul-ami-pentru-replica-scurtă"></a>
## 2026-12-07 - AMI control for short replica

We rebuilt the WASM package from snapshots -ul live in TMP. The identity is the same as in the previous run.
All windows include those 59.520 original frames, checked through SHA-256 of the common section.

| Entry to the greedy decoder | Cadre | First line in the gross text |
|---|---:|---|
| Short | 59.520 | Absent |
| 1,6 s forward | 85.120 | Retrieved |
| 1,6 s after | 85.120 | Absent |
| 1,6 s in both directions | 110.720 | Retrieved |

The short window produces the first revision at the 3,520 audio position. With real prefix, it appears at
2,240 s from the extended window, i.e. 0,640 s after the start of the common section. In the diagnostic -ul
replicayZX, all the windows in the table confirmed the frames and produced TXT. Some runs exceeded the
standard limits of RADY or STOP on VM. Diagnostic sample keeps the measurements even if the limit is exceeded.
Gate normal and the application speed remains unchanged.

| Control on the short window | WER strict | What did it look like? |
|---|---:|---|
| Greedy, audio original | 7/7 | Reproduce omisiunea. |
| Greedy, 2 × amplitude, without clipping | 4/7 | The first line reappears. |
| We were drinking with four paths, original audio | 4/7 | The first line remains incomplete. |
| Four-way beam, 2 × amplitude, 800 ms padding | 2/7 | An additional word appears and changes terminal punctuation. |
| Four-way beam, 2 × amplitude, 400 padding or 600 ms | 0/7 | Both replays match the reference. The amplified PCM has zero clipped frames. |

400 ms candidate uses a single decoder per session. Controls face the current profile and experimental
combination.

| Control | Current WER | Candidate WER | Candidate gate |
|---|---:|---:|---|
| ami-complete | 6/12 | 3/12 | FAIL |
| sintel-quiet | 9/19 | 6/19 | FAIL |
| station-quiet | 5/17 | 1/17 | PASS |
| urgent-quiet | 15/20 | 10/20 | FAIL |
| sintel-control | 3/19 | 4/19 | FAIL |
| station-control | 1/17 | 1/17 | PASS |
| urgent-control | 3/20 | 3/20 | PASS |

Fixed amplification cuts 250 frames at Station Control and 241 to Emergency Control. The weak signal Synl and
fast emergency remain over its own thresholds. The result of AMI exactly remains evidence of development.

The delay of the reset to an endpoint without words has exactly preserved the raw outputs from six samples.
Padding-ul final, between 0 and 800 ms, does not recoup the opening on the original; it only changes the tail.
The first replica is missing before formatting in short run. The level of − 46,7 dBFS RMS and context and
amplitude controls indicate sensitivity to the signal and the initial acoustic state. The matrix does not
isolate a single internal parameter of the model. No candidate in the table enters into production.

[Test contract and diagram](../audio/ATF_Speech_Caption_Corpus.md#replica-scurtă-și-controlul-de-context) ·
[Open actions](../feedback/ATF_Speech_Quality_Feedback.md#ami-es2002a--replici-scurte-și-cuvinte-suprapuse)

<a id="disponibilitatea-aplicației-găzduite-și-retrieval"></a>
### Availability of the hosted and retrieval application

GitHub rejected Pages on the private deposit plane. After the adapted change of visibility, work flow-ul on
main published -ul site and the manifest. Both asked HTTP 200 at the address in RADME. SHA-256 of HTML
corresponds to the deliver manifest. In Chromium, the public package has passed READY, dynamic text, STOP and
TXT identical to the texture, with a simulated input test and disabled playback. STOP completed. This is a lifecycle
sample, no score WERThe public reflects the Romanian version of the Romanian version of the Romanian version
of the Romanian. origin/main.

J8 local retriever found 16 citations on the station sources, including AMI control contract. Each citation
was checked against SHA-256 and source lines. Smoke-ul ran in TMP. J3 does not integrate retrieval or
LangGraph into Speech Lab.

[Web application](https://crististefanita.github.io/atf_j3/) · [Deploy
verificat](https://github.com/crististefanita/atf_j3/actions/runs/47864853333)

<a id="meniu-en-captură-windows-și-review-local"></a>
### EN menu, Windows catch and local review

| Surface | Proof |
|---|---|
| GitHub Pages | `967ec95` publish the EN interface. HTML public are `lang="en"`, and the package identity matches the TMP build. |
| Microfon VM pe pachetul anterior | 15 revisions prior to `MIC_LAG` at the rendering of 2%. 931.392 samples dispatched have been confirmed. |
| VM microphone with the English build, Chromium headless | `Listening` with Windows device to 48 kHz; 84.672 samples dispatched and confirmed. Processing stopped before the first revision. |
| Smoke public EN, Chromium headless | Fixture Station produced dynamic text. STOP completed the first sentence, and the TXT file coincides with the texture. |
| Local review | Four Node tests passed. The CLI returned three verified citations for the capture question and no citations for the unsupported question. The JUnit audit with Extent passed for both receipt cases. |

JFK audioprobe injected to 44,1 kHz met the same delay after 70.560 The investigation also includes the
decoder without physical device. HTTP exceeds the deadline-ul In the combined selection they switched to
isolated repetition. Maven parallel display in the browser the same status as Interruped Capture, with 00:02
shown and the text is empty. Reception confirms the playback of 2%, 127.008 samples dissigned and confirmed
and zero revisions prior to MIC _ LAG. In both physical samples, the session failed prior to STOP. The
complete text, the TXT Final tables and WER The number of confirmed samples means the blocks accepted by the
worker. The worklet → tail → decoder gap remains to be measured on the same clock. The existing thresholds
remain active.

[Deploy EN](https://github.com/crististefanita/atf_j3/actions/runs/47873695115) ·
[Review RAG](../assessment/ATF_Speech_Rag_Review.md) · [Feedback Web](../feedback/ATF_Speech_Interface_Feedback.md)

<a id="review-de-impact-și-livrare-android"></a>
### Impact and delivery review Android

| Test | Proof |
|---|---|
| RAG | Six Node tests. The documented selection finds the Web/Android guide and sample; POM without a rule remains for review. |
| Assertions | The reception is distinguished between response, abstinence and impact selection. JUnit restores the hash and the range quoted. |
| Android | The adapter opens -ul EN. The permission is required for audio capture from the selected page, and TXT passes through Android selector. |
| VM | Android Emulator without acceleration stopped during boot. The sanity check runs on the accelerated emulator in GitHub Actions. |

[Strategia RAG](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare) ·
[Ghidul Android](../architecture/ATF_Speech_Interfaces.md#aplicația-android)

Pe API 35, installation and launch of activity have passed with build de test. WebView displayed the
connection error. APK-ul signed release is published with SHA-256 The compatibility test shall install it from
the relays and shall keep the verdict of the charge separately.

[Proba API 35](https://github.com/crististefanita/atf_j3/actions/runs/47883744892) Repetarea API 35 a instalat
the exact public APK with a verified SHA-256. The Activity loaded the English page and the XML contains Start and Stop
checks. Sanity-ul marked failure due to the native label CHANGE ADDRESS, converted into capitals of AndroidThe
engine was in charge, without any evidence of catch, or TXT. [APK signed
reception](https://github.com/crististefanita/atf_j3/actions/runs/47885917088)

<a id="2026-12-07--strategie-ghid-de-testare-și-graf-langgraph"></a>
## 2026-12-07 - Strategy, test guide and graph LangGraph

[Strategia](ATF_Speech_Testing_Strategy.md) establishes the level and conditions of acceptance.
[Ghidul](ATF_Speech_Testing.md) inventories the selections and differentiates the simulated -ul, replicay-ul
WASM and the physical microphone. The dated results of the corpus remain separate from the inventory.

[review RAG](../assessment/ATF_Speech_Rag_Review.md) diagram follows the execution nodes and distinguishes the absence
of error in the verification of a subpoena. The documentation review uses the structure rules and local
rankings verification, with evidence in TMP staging.
