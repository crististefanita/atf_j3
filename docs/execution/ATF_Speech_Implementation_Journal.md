<a id="atf-speech--jurnal-de-implementare-și-reconciliere"></a>
# ATF Speech — implementation and reconciliation log

<a id="pe-scurt"></a>
## In short

The log keeps decisions and evidence of increments. Stable contracts belong to README owners; active gaps
belong to [feedbackui](../feedback/README.md). No fixture PASS closes real ASR.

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
| calitate | the two speech files were transcribed exactly | WER 0 each |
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
- TAB audit revealed that `Phase.detail` is J6 internal context, not public evidence. The transcript comparison now uses assertion-step, with the `TranscriptAssessment` verdict calculated only once; full observations are in external `acceptance-observation.json`.
- The requirement for a public channel non-transport has also been raised to owner, in `atf_j0/docs/feedback/ATF_Reporting_Feedback.md`, under REPORT-PUBLIC-API-43. Do not modify J6 and do not manufacture requests HTTP.
- Cleanup of observed children is sampled; containment very quickly detached children remains open.
- A replay caught a Windows run on cleanup after output overflow: the process was reported dead, but CWD remained stuck. drain also explicitly expects termination; regression iterates ten times and checks to free the directory before returning.
- Timed waitFor from JDK Windows can return to publishing exit-code; local JDK source check and regression required an untimed native wait, executed on virtual thread with bounded caller wait. The first timed wait attempt did not close the race.
- Sync periodically reconciled three Core files from J0: independent POM and two test classes with deterministic deadline. The 15 affected Core cases passed; the production source Core is unchanged.
- The number of modules remains eight, and the Reporting J6 and its historical provenance remain unchanged.
- A path error of staging created eight files in a new directory in demo2; were moved to TMP and directories removed only after verifying they were empty.
- The test Audio is included in the source; captures and operational transcripts remain external.
- Governance verifies the use of audited assertion API in component/E2E/probe; assertion JUnit singles remain allowed in unit tests. WAV rejects also use audited assertThrows.

</details>

<a id="increment-2026-10-31--vad-observations-j7-și-comandă-operațională"></a>
## Increment 2026-10-31 — VAD, observations J7 and operational order

This increment replaces the red state described above; the previous section remains historical. Scope is
EN/local, exactly eight modules, preview 240 and build in TMP. The microphone or a SUT web/broker were not
turned on.

| Area | Change and sample |
|---|---|
| lack of speech | Silero VAD 6.2.0 pin-uit; silence/noise without words or segments; voice / 8 and rests retain the original thresholds |
| protocol | scheme Whisper 2, VAD mandatory; native quantization 10 ms, upper bound ceil; Invalid JSON remains denied, without clamp/regex |
| corpus | 6 WAV files fixed before inference; JFK S/D/I 2/0/0, synthetic prompt 1/0/0; without punctuation normalization to produce zero WER |
| Reporting | observations INFO at J0; typed publishing of fields/body/artifact, redaction/escaping, own glyph and body scroll handler |
| consumer metadata | origin, hashes, VAD, segments, times, run IDs and full URIs; receipt v2; setup-only abort and original cause kept on receipt IO failure |
| media | FFmpeg 8.1.2 pin-uit, first audio track, downmix/resampling explicit; the original and PCM have distinct identities; no hidden clipping |
| operational | command in Speech, port neutral for port; the optional adapter in the consumer main; TXT near source, JSON/Extent optional INFO |
| Unicode Windows | real sample found loss in argv and then stdout; the request is JSON UTF-8, and stdout/stderr are explicit UTF-8; regression with charset legacy |
| future catch | frames immutable, port, replay bounded and buffer with explicit gap/duplicate/overflow; without device or ASR streaming implemented |

<a id="dovezi-executate"></a>
### Evidence executed

- 52 Reporting natives, 11 composition/browser regressions and Extent/fallback physical gate.
- Two identical clean JARs; symbols 4193 → 4267, zero eliminations.
- J1 and J2 have distinct acceptances on J7; Source/harness does not enter live consumers.
- J3: 25 nominal PASS in Extent and 25 in fallback; separate 1 deliberate FAIL and 1 SKIP per renderer, no unexpected ERROR.
- The actual command processes corpus-derived MP4 with spaces/diacritics/CJK; produces TXT implicitly and explicitly, JSON and Extent operationally. Console paths remain Unicode.
- Unit we check lossless replay, output collisions, config and UTF-8 console; the governance evidence preserves eight modules and the separation of owners.

`tes1.mp4` is the context provided by the user. We do not claim that that private file was replayed;
expected of samples is the text of the project, fixed before ASR. The times represent the local cold
profile, without an SLA or overall accuracy measurement. PTS/edit lists/delays from video are not mapped
back from timeline WAV.

<a id="ownership-și-sincronizare"></a>
### Ownership and synchronization

J0 holds API/renderer/regresii; Speech owns the conversion, process, VAD/ASR, quality and command; the
consumer keeps the Reporting and JUnit adapter separately. No s-au added modules. J3 keeps source Core in
required catalog; adopting Core C1 in J1/J2 does not automatically move this deployment.

Baseline and hash are revalidated before selective promotion through AtfPromotionGuard. Concurrent Setup
changes in J2 are off the charts. The old J6 pairs are kept as an external backup and their provenance
remains a matter of history. Reports, natives, models, cache and captures are not promoted.

Root evidence of this increment:
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-vad-evidence-6884be5629984187bd11bdd73d390213`. Final logs
`review-extent.log` / `review-fallback.log` and controls `review-negative-extent.log` /
`review-negative-fallback.log` are separated. `binary-gate-final-proof.log` and
`operation-delivery-proof.log` keep samples on hash final J7. Screenshot `final-extent-audit.png` and
`final-fallback-audit.png` are in the same TMP.

Manual audit found a Extent selector that was hiding the inner observation on initialization; Expand all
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

Guard stopped J2 when live register s-a changed after preflight. The J7 control was reapplied over the new
register, keeping VALIDATION-STRICT-93 and EVT-IDENTITY-94. Another 30 concurrent files were reread in
staging; the 3 components and 14 J2 checks passed on this snapshot in `j2-reconciled-final-adoption.log`.
No Reporting or harness sources were copied to the consumers and no live Git was modified.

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
codul/testele coincide; README internal Security exists only at owner and is not copied with foreign atlas
links. The catalog remains eight.

The new default run has 559 cases reported: 553 PASS and 6 SKIP opt-in, no FAIL/ERROR. Separately, 6 media
components and 6 E2E audio pass through. External samples reproduced additional coercions/documents in
profiles, false PASS in Validation and WER refusal for identical texts of 2001 words. WER profiling
measures cumulative allocations, not peak RSS or a p95 benchmark.

The new media report was manually inspected: assertions expand, but the successful conversion observation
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
  calea/ID as context reference, no physical dependency for J3 build.
- Current Native J3: 6 E2E audio and 2 non-speech components in each renderer, all PASS; 16 runs, without
  threshold relaxation.
- Explicit native controls in each renderer: 1 deliberately wrong reference FAIL, 1 controlled SKIP, zero
  ERROR and exit Maven 1. Initial selection without native flag produced two SKIPs, exit 0; was not
  counted as a negative sample ASR. The full command is now in the test guide.
- LibriSpeech: 12 records, four speakers, 85.125 s, 210 words; three rows each from offset 0 and 500 from
  test clean/other. Manifest, references and hash were fixed before ASR. It is diagnostic development, not
  a training holdout or a representative corpus.
- J3 basis: 12 true inferences, 38 errors under the original policy and 13 under the separate diagnostic
  lexical policy. JiWER 4.0.0 confirmed J3 integral distance; no production policy has been changed.
- Nemotron: 54 accelerated sessions (18 entries × 3 reps) and 7 paced replays, via persistent local
  server. The 12 external clips have 8 lexical errors in each repetition; the wrong text `Concord → common
  cord` remains visible.
- sherpa: 54 batch CLI decodes, then 54 serial Java/JNI and 7 paced replays sessions. The 12 external
  clips have 10 lexical errors in each repetition; `today → to day` error remains in synthetic samples.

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

Java/JNI sherpa used the official JVM/native 1.13.5 pair, with both hashes checked before release.
Python was only used in external harnesses and for JiWER/WebSocket/measurement, with packages in its own
TMP directory; no Python runtime was added in J3.

Root of evidence is `C:/Users/Cristi/AppData/Local/Temp/j3-realtime-5645ac678046`. `corpus/manifest.json`,
`audit/*acquisition.json`, commands, versions and hash packages retain entries.
`whisper-development.json`, `nemotron-development.json`, `sherpa-jni-development.json`, summaries and raw
events keep each result; missing an artifact is not interpreted as a success.
`nemo-no-batch-control-v2.log` retains the refusal.

Browser manually opened scenario → TEST BODY → evidence → internal disclosure in Extent, without Expand
all, then comparison WER. In fallback, Enter expanded the table with expected/actual/verdict; preview 240
is visible in Overview/System. The poor contrast of the PASS links was observed, recorded at the J0 owner
through STYLE-04, without the JAR J7 modification. PCM component has TEST BODY and assertions initially
collapsed; manual expansion also shows the last line of provenance. The native negative fallback control
shows 0 PASS / 1 FAIL in Overview and both causes in Fails, with the actual transcript.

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
| Audit / consumer main | observation independent of ASR, separate projection and blinds, receipt scheme 3, no dummy Transcript/quality PASS; references persist after the test is closed |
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

The implementation of Core does not change s-a and does not require a new Core. Failsafe JUnit of 5 s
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
git-reconciliation.json and live-reconciled logs. No s-a rewritten Git workspace live.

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
owner J0 kept in text. No s-a relaxed guard to allow absent targets. J8 binaries are the same as live; the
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
typed media preparation, Kit numeric audit and schema-3 observation store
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
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-markdown-audit-e59ad4075dc3423aa6f5b0530599ad37`:
`j3-final.log`, `kit-*.log`, `governance-j*.log`, `speech-*.log`, `missing-*.xml`,
`mutation-results.json`, HTML reports and browser captures. Build and runtime remain in TMP. The policies
delivered are in README to the owners; feedback retains only remaining criteria and grades do not confuse
governance or code quality with readiness of a new model.

<a id="2026-11-01--cele-cinci-eșecuri-de-calitate-sherpa-închise-în-smoke"></a>
## 2026-11-01 — the five Sherpa quality failures closed in smoke

The old profile was reproduced on the reconciled code: the six WAVs and the two codecs have five quality
FAILs, zero ERROR/SKIP, exit non-zero. The three synthetic WAV files and MP3/MP4 are correlated cases, not
five independent voices. A first launcher pointed to the wrong media directory and produced two ERRORs;
only `baseline-corrected.log` is the comparative proof used.

The new profile Kroko EN 2025-08-06 is pin-uit at the revision `572aaf4e2e0c603c3fc2a574d096e755a178faa1`;
SDK/JNI 1.13.5 remain the same. Encoder/decoder/joiner and vocabulary have immutable URLs and SHA-256.
The model has owner-declared community license CC-BY-SA, separate from the runtime; provenance remains in
manifest and all weights remain in external TMP/runtime. Nothing is downloaded from default tests or
lifecycle Maven.

The initial sample with the new model recognized `today`, but the old formatter added punctuation again:
`folder..` and `today,.`. The fix is ​​for owner Speech: `SherpaTextFormatter` explicitly chooses native
text or restoration. Scheme 2 requires exact mode and the corresponding set of six/eight pins; scheme 1
and existing builders retain the original policy. Read remains strict after explicit migration; null,
arrays, ordinals and coercions do not become valid profile. `FinalTextIntegrity` not s-a changed. There is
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
s-au changed.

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
initialization alone did not warm up binding Request/Reply. An extended warmup was tried in TMP only, but
did not remove timeout from startup. It is not promoted; Original fixture and timeout remain byte-identice
with live. The three failed logs are kept; the default reactor is not declared green.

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

The browser checked both J9 renderers: assertion-step separately, component table with 99 comparisons, End
on last row, Enter/Space on nested disclosures, and L1/speaker/condition/hash metadata. In the long case,
the comparison preview has exactly 240, and the Transcript / complete has all 527 characters, without
losing the tail. Derived Summary now has category DERIVED, permanently checked in both renders, with no
inherited LOCAL_INFERENCE. browser-extent-complete.png and browser-fallback-complete.png captures are in
TMP, along with the logs.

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
Witness native final executed exactly edacc-00664-CLEAN: one FAIL WER expected, nil SKIP/container FAIL,
exit 1. HTML simultaneously keeps WAV link verified and manifest. It's not a new blind holdout.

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

An independent TMP-only NAudio 2.2.1 comparator recorded five later glitches
at native 44.1 kHz/stereo float and six at canonical PCM in two-second runs.
It had no JNA/ASR and saved no audio. NuGet package/assembly provenance stays
in the owned diagnostic directory; no .NET product runtime was introduced.
This rejects a Java-only explanation, without proving a sole hardware cause.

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

Both fresh J10 renderers were inspected in TAB. Five-row assertion tails and
complete capture JSON remain accessible. In Extent, mouse/Enter/Space on the
microphone scenario preserve the system scenario's expanded body and final
assertion; AX state and rendered geometry were checked. Native fallback
disclosures remain independent and keyboard operable. Both show effective
preview 240. The common System asymmetry remains six fields versus one,
raised historically as METADATA-05 at J0; the [display contract](../governance/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) defines the subsequently adopted behavior; the existing navigation-contrast gap remains separate.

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

The browser independently confirmed J10 System: six facts in Extent versus one in fallback, on the same
two replay scenarios. Preview is 240 in both. Feedback surgical REPORT-SYSTEM-METADATA-117 belongs to J0;
implementarea/regresiile Reporting are not copied to Speech. PNG browser-j10-system-extent/fallback are
kept in the increment directory.

On the final combined source, the exact selection of three component iterations and one E2E JFK has **4/4
PASS in each renderer**, zero FAIL/SKIP/container failures. Witness EdAcc is separated: one executed case,
one quality FAIL, zero SKIP or container failure, exit 1; verified and manifest WAV links are preserved.
It's not a new blind selection and it doesn't hide the original 94 failures. The new reports are
capture-final-EXTENT/FALLBACK and capture-final-witness; Presentation replay is separated in
capture-final-render.

In the browser, CLEAN has 99 comparisons and each noise condition 163. End reaches the final line of
CLEAN; Space on scenario SNR20 keeps scrollTop 5774.4 of CLEAN table. Fallback E2E starts collapsed, Enter
opens comparison WER 1/22 to original 0.20 threshold, and evidence keeps LOCAL_INFERENCE origin and
measured times distinct. Corpus tests keep the 0.15 threshold; the JFK gate difference is pre-existing and
not a relaxation.

Final governance denied a new local link outbound to workspace J0. The handoff reference is now ID + text
path, keeping the J3 document limit without the guard relaxation. The original 66/67 log remains. TAB on
the combined source reports again confirms all 55 groups and End to tail in both renders; preview 240
remains separate from full bodies. Final captures are in TMP, no new inference.

Selective delivery via Core guard promoted the 38 approved files. Live check of the 426 files in the
reconciled manifest has zero differences; the 16 protected inputs, C2/J10 pairs and seven modules are
retained. After passing, the eight tests corpus/workspace have 8 PASS on live, with classes and output
only in TMP. The final full governance from the internship has 67/67 PASS. Feedback J0 was promoted
separately, single document, with verified hash; no s-a modified Reporting implementation.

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

Fresh browser QA covered both native failure reports and both fixture reports:
collapsed assertions, all five comparison rows, mouse/Enter/Space disclosure,
independent neighboring scenario state, complete capture JSON and End through
`workerCpuNanos` plus closing brace. JSON scroll reaches 496.8/995 px in Extent
and 476/976 px in fallback. The native failed receipt reference retains its
full URI and SHA-256. Effective preview is 240 in both renderers. The existing
System metadata asymmetry remains six fields versus one, already owned by J0;
no Reporting implementation or library bytes are changed here.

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

Development EOF 0.8 s: 48 quality FAIL, micro-WER 45.64%. EOF 1.6 s: 48 quality FAILs, 45.80%. EOF 2 s: 22 quality FAIL and 26 errors after exchange deadline; summary is additional FAIL in each case. de-al third candidate's partial rate is not eligible. No new profile adopted, no s-au raised timeout and no automatic retry. The T=141/chunk=128 hypothesis does not become a single fix.

Coverage typed is in the consumer's main: expected/evaluated/missing and COMPLETE/INCOMPLETE/UNKNOWN; summaries V1/study explicitly pass scope. The assessment and verdict remain independent. The first focused tests have 20 PASS: 15 units and five components; later extension adds payload WAV comparison via independent reader.

The first portable sample redid audio, but refused manifest hash: Map order per JVM changes serialization. I did not change the authority after ASR. The preparer now compares all values ​​with the original pins and copies exactly bytes of the frozen resource. The first compile error and incorrectly quoted command Maven are also preserved; later corrected runs have 12/12 and then 20/20 PASS.

At the user's request, the ambiguous case does not condition continuation. Added JFK pin-uit control with strict 0.15 threshold and end check. V1 remains intact and the control does not declare conversational acceptance. The review package remains a facility test-only without autoplay/ipoteze ASR/automatic approvals.

External evidence: C:/Users/Cristi/AppData/Local/Temp/atf-j3-reference-audit-3cbe9813ce2a4abeb901acd51ace703e. Initial/final plans, amendment, pre-inference pins, source sync, native logs, portable manifests and reports delineate each claim.

<a id="checkpoint-final-de-referințe--verificări-și-rezultate-roșii-păstrate"></a>
### Final Reference Checkpoint — Retained Red Checks and Results

The periodic synchronization took 18 files of the device increment and additively reconciled the three common documents without losing the parallel contribution. A new build targeting the pooled source has passed. After completing the audit attachments, final-artifact-targeted-gate.log has 93 PASS: 4 WER units + 22 consumer units + 67 governance; zero FAIL/ERROR/SKIP. This is the selection declared in REFERENCE-STUDY-J3, not ASR support or full default reactor.

The previous default try, final-default-reactor.log, runs 666 cases before shutting down the reactor in Speech: 661 PASS, four FAIL and one ERROR, no SKIP. All five are in unchanged NativeProcessTest: stdout/stderr timeout, three overflow retries with TIMEOUT instead of OUTPUT_LIMIT, and the lack of PID on the interrupt sample. isolated-native-process.log subsequently has 14/14 PASS on the same class. We don't automatically attribute the cause to the environment and increase the five seconds. ENGINE-01 retains the cold/warm/readiness diagnostic and distinct phases. The complete output of the device agent is documented separately in its entry and does not replace this log.

The first strict JFK selection has 3/3 PASS per renderer. Reconciled recheck Extent has two PASS and one startup ERROR at BASELINE; the worker timed out in the handshake, with startupTimeoutMillis=30000, not in a WER comparison. Stderr and startup-failure.txt are kept in sherpa-engine-3826610149123272533. There is no hidden retry. The final fallback selection is 3/3 PASS, including separate assertion for the last token and all 176,000 samples. We do not claim repeated stability or an EOF advantage from this difference.

artifact-proof-audit-EXTENT.log and artifact-proof-audit-FALLBACK.log each have 5/5 PASS, zero SKIP/container failure. They rechecked all 96 original proofs, including SHA payload WAV → native PCM, and the 84 study variants. ARTIFACT_REPLAY audit has no result ASR new: expected=false / actual=false comparison retains original FAIL verdict. In the browser I noticed the absence of the full inventory from the first version of this new report; the J3 adapter now attaches the exact read copy and V1 selection/pins via URI/SHA. No s-a modified rendering policy J0. The three preparation refusals are existing output, checkout output, and corrupt cache; did not start build/ASR/network or created output refused.

The two artifact-proof-e2e each have a witness DEVELOPMENT/edacc-00711/CLEAN/Catalan, with WER strict 35%, S/D/I=4/3/0 and 20 reference words: quality FAIL, exit 1, zero ERROR/SKIP/container failure, all 105,760 samples delivered. The integral reference and assumption are the same in Extent/fallback. This witness does not consume V2. None of the three EOF development candidates is adopted; the 94 V1 failures remain intact.

Browser QA on final reports: mouse/Enter/Space, initially collapsed comparisons, independent neighbor and End to last comparison in both renders. The CLEAN table has 354 comparisons and 355 header rows; viewport bounded is 500px. Last line edacc-09037 keeps false/false. Extent reaches about 31,367 px, fallback to 23,703 px. Archived attachments are local references with visible URIs and SHAs; we do not claim that their entire JSON is inline. Case E2E has separate Reference / complete and Transcript / complete inline. Replay derivative of the three summaries explicitly shows INCOMPLETE and 48 / 22 / 26 in both renderings; partial rate does not receive full acceptance. Preview effectively remains 240.

Evidence includes final-extent-audit.png, extent-coverage-browser.png, preparation-negative-proof.json, portable-study-proof-corrected.log, and the aforementioned logs under the TMP root of this increment. The positive portable build redid all 84 variants and the exact 254e7e95ecc9e72bc4fb415f51acf1c5e8ef627624a868e5d9abb19ac19574ec manifest before the final audit metadata was populated. The technical score remains 87/100; development of the next candidate and independent review V2 have active criteria, no duplicate ToDo for mechanisms already delivered.

Selective promotion via AtfPromotionGuard delivered 42 files, preserving parallel contributions. post-promotion-integrity.json checks all 431 baseline entries and 42 approved results: zero differences. post-live-governance.log has 67/67 PASS, zero FAIL/SKIP/container failure, with classes compiled in TMP and actual reading from live; not s-a compiled in checkout. Core C2, Reporting J10, the seven modules and fixture protected audio are unchanged. The approved manifest, backup and promotion.log remain in the TMP root of this increment.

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

Final real matrix uses the generated profile in prepared-guest-runtime,
with every effective thread/frame/resource/deadline setting compared with the
original two-thread run profile before execution. Both renderers execute
18 cases, zero SKIP or container failures. Twelve independently started native
workers publish READY; no startup TIMEOUT remains in that finite matrix.
Six original WAV quality cases and all four paced/cancel session cases PASS
in each renderer, preserving the 1000 ms tail and original WER gates.
Extent has 13 PASS / five ERROR: the two projection fixtures and one finite
microphone capture/ASR lifecycle pass; five source attempts reject a later
native discontinuity. Fallback has 12 PASS / six ERROR: all six source
attempts reject later discontinuity. No failed source becomes a complete
transcript. One finite microphone technical result is not stable continuity
or independent acoustic acceptance.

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

No guest sample was confirmed in that window; guest export and correlation on the same ID are missing.
Handoff remains open until the VM owner runs a precompiled device sample after `ATF_HOST_TRACE_READY`,
exports exactly the artifact on the same ID, and WPR completes `-stop` within the stated bounded deadline.
Receipt original host and save files remain in the TMP directory above; no s-a rewritten receipt as
success.

<a id="reconcilierea-probelor-de-diagnostic-și-raportare"></a>
## Reconciliation of diagnostic and reporting evidence

The 2026-11-01 revision kept three distinct results for diagnostic scripts. The selection in the reactor exceeded the wrapper budget of 60 s. An isolated selection later failed in the controlled child at its 10 s budget.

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
reports carry local transport comparisons as observations, without an
acoustic verdict. All audio, profiles and reports remain in owned TMP.

## 2026-11-08 — referenced YouTube window and guest trace

The operator-selected [QA Teams video](https://www.youtube.com/watch?v=efFkyPJzO8w)
provided automatic captions only. J3 replayed its first 35 s as a separate
timing observation. The 16 s [NASA Video window](https://www.youtube.com/watch?v=xSdHina-fTk)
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
overlap. These observations cover local files and replay. The upstream
loss and broadcaster-to-text delay are still unmeasured. A separate
punctuation-insensitive NASA diagnostic gave 40.63% over 32 words. The
existing WER normalization remains the authority for the 45.45% result.
Extent and fallback classify both WER observations as informational.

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

The worker lifecycle verification exposed a race in the STOP fixture. Its
synthetic producer could continue after the intended fourth packet until the
controller consumed STOP and could overflow its queue. The fixture now sends
exactly four packets in that scenario. The explicit overflow and deadline
fixtures still produce continuously.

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


<a id="2026-11-17--speech-lab-web-și-android"></a>
## 2026-11-17 — Speech Lab Web and Android

Chess Lab in J7, seen at the base of `09ad5fb`, provided the model adapters, action grouping and visual
cues. J3 keeps audio validation and inference in Java. The release from CLI and HTTP uses the same file
operation. The browser and APK open the same page in Romanian. Gradle remains separate from the Maven
reactor. See [flow and instructions](../architecture/ATF_Speech_Interfaces.md).

Builds ran in TMP. APK debug checked with apksigner and started in emulator. On the actual transcript, the
service received WAV and the engine confirmed version 1.9.5, but did not produce a transcript. Timeout
client was 75s; the engine profile remained unchanged. Separate native invocation blocked with both one
and four threads. There is no actual WER or TXT for this run. Remaining coverage is in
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
[Feedback-ul](../feedback/ATF_Speech_Interface_Feedback.md) follows the physical microphone, cold boot and
qualification of the APK.


The first sample on the default port lost the start of the sample when the browser opened the device
during engine startup. The page now waits for confirmation from Sherpa before asking for the microphone.
In the regression test we delayed the HTTP request by 4.2s and verified that the browser had not yet
requested the device. With a cold-started worker, 180,480 samples arrived via 71 fragments. The first text
appeared 3.20 s after "Listening" and the final 0.58 s after stopping. The final text matched the 22-word
reference and the 107 bytes in TXT. The check uses a Chromium test audio device.


<a id="2026-11-17--sanity-web-și-regresii-de-componentă"></a>
## 2026-11-17 — Sanity Web and component regressions

Web review reproduced loss of previous transcript after permission denied on second start and loss of
focus on state change. The page now keeps the final output and export until the next capture starts. The
start, stop, and export commands get focus when the action came from the keyboard. The active command uses
the Chess Lab menu highlight.

Seven HTTP instances passed through the SpeechWebComponentSuite suite, eight Sherpa regressions, three
AudioWorklet samples, and 58 governance checks. Sanity browser checks three starts, permission denied, TXT
keep focus, and scroll newtext. The widths checked are 320, 390 and 1180px. All seven cases Extent s-au
expanded and displayed last assertion with limit 240 for preview.

In the brief acoustic test, the Chromium audio device delivered the WAV JFK to the real Sherpa engine.
177,664 samples were confirmed by 70 fragments. The first text appeared 3.47 s after the start of the
capture and took 0.42 s to complete. The independent comparison yielded zero errors out of 22 words. TXT
matched the final result. There were also starts timed out before READY and a rerun with no text part way
through the trial. Physical stability and cold start remain open.

The publishing checkout exposed the CRLF conversion of some POMs deliveries. The Git rule for lib
preserves published bytes. POM were checked against the copies included in the existing JAR prior to
governance repetition. All output runs remain in TMP.


<a id="2026-11-17--probă-web-live-și-nivelul-microfonului"></a>
## 2026-11-17 — Live web sample and microphone level

The open page from the web address of README now displays the captured PCM level. The indicator resets
after shutdown. Sanity of the browser also checks its variation, keeping the result on permission denied,
focus and scroll. In the video capture with the Chromium test audio device and the real Sherpa there were
nine revisions before stopping. With the JFK reference and a short quiescent tail, 211,072 samples were
confirmed across 83 fragments. The first text appeared in 3.54 s, completion took 0.38 s, and the
comparison yielded zero errors out of 22 words. TXT matches the final text.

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
server and no Java process running on the VM is required. Build checks the official archive through
SHA-256, extracts only four runtime files, and produces a manifest with runtime/<SHA-256> addresses.
Models and compilation remain in TMP. The four Maven modules are retained.

The JS components check for PCM positions, conversion, full Unicode text, padding excluded from duration,
session release, and 5s timeout. The browser sample performs real inference on SHA-verified fixture with
the corpus-independent reference and threshold. The receipt audit is done in Java and publishes
assertions Extent, with a preview of 240 characters. This sample is not acceptance for the physical
microphone.

A/B Chromium separated bug from harness: without dedicated fake UI option, getUserMedia refuses capture
with NotSupportedError; with it, both the original fixture and the simplified header version open. No s-au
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

The Sintel development corpus uses 120s video MDN, public WebVTT EN and three selected windows before
inference. Source commit/SHA, FFmpeg and WAV are fixed in the manifest. The media remains in the external
collection C:/work/atf-j3-audio-collections; explicit preparation was reproduced with the same hashes. The
public transcript of the movie YouTube was accessed and exported to the MCP Browser. His times are not
those of the passage; we do not exchange them.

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

In the previous physical sample, public URL produced 22 revisions, TXT of 181 bytes and STOP of 454 ms on
real HDA microphone, with no independent reference. There is no physical WER. The old external driver
failed to close the browser; we don't call that E2E test run a complete success. The confirmed capture of
55.77 s over a longer window still requires clock tracing. MCP session TXT was saved locally on Windows;
private transcripts are not published in the repository.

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

The check mapped eight Sintel VTT cue gaps to the PCM timeline: 1300 ms in A, 300/450 ms in B and 400/1200/500/1200/2850 ms
in C. Median RMS over 10ms windows ranged from 0.00071 to 0.00290. These are energy observations, not
silence classification; cue does not exactly mark phonemes. Each new WASM revision keeps the sample index
of the confirmed PCM block when it occurs, separate from the processing time; is not word alignment
timestamp.

The strict comparison remains A 0/12, B 3/17 and C 12/29, with a threshold of 0.20. The punctuation
experiment reduced a single edit on B, with no gain on A/C; we do not integrate runtime additionally.
Web/caption component passed 13/13. The gate on actual receptions yielded two PASS and one FAIL retained
for C (WER 41.38%); the verdict and the threshold were not relaxed.

HTML Extent and XML Surefire have been structurally verified; Browser MCP refused report URL `file:`, so
visual rendering is not confirmed this round. Replay currently uses WAV MDN with public VTT, not live
capture from YouTube player nor offset full movie. Next Gate fixes same YouTube/VOD window and original EN
subtitle before any live calibration; Tears of Steel remains a contender.

<a id="2026-11-18--sesiuni-web-cumulative-și-schimbarea-vocii"></a>
## 2026-11-18 — cumulative web sessions and voice change

WEB-01 and SPEAKER-01 added to requirements and active feedbacke. At a subsequent Start, the previous final
text is preserved; partial only rewrites the active segment, and STOP concatenates it exactly once.
Pause/Continue and Clear Text have separate contracts, including protection against delayed callback. TXTs
already saved are not deleted when clearing the field.

Voice change is a possible speaker segment start, not proof of identity and not a punctuation mark. Mocked
component samples and EN acoustic acceptance on holdout with independent annotations remain separate; WER,
Thresholds, Latency, and Resources metrics do not have relaxed thresholds. No s-a trained a model and no
s-a added code or a runtime; only local pretrained candidates are compared according to rule workspace.

Documentation update passed 20 anchor and 18 Markdown structure checks in a TMP stage. No s-au/E2E
component samples run for these requirements, as implementation remains open. Owners are Web/lifecycle in
Speech and composition/oracles in test; Generic Reporting remains at J0.
