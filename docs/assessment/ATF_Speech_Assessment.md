<a id="atf-j3--evaluare-tehnică-și-traseu-spre-93"></a>
# ATF J3 — technical assessment and route to 93

<a id="pe-scurt"></a>
## In short

The assessment on **1 November 2026** awarded **87/100** (weighted mean
**86.50**) based on the evidence available then. The tables keep the original
scores and checkpoints. The holdout found quality gaps beyond the smoke checks.
Detecting those failures supports the audit score.

| What to look for | Where to read |
|---|---|
| Assessment scores and results | [Evidence](#dovezi-și-limite) · [Weights](#axe-și-ponderi) |
| Modules and JARs in the current checkout | [POM](../../pom.xml) · [Provenance](../../library-provenance.json) |
| New checks and open criteria | [Journal](../execution/ATF_Speech_Implementation_Journal.md) · [Feedback](../feedback/README.md) |

The assessment used a seven-module catalog and the Core C2 binary. The
later acceptance run used Reporting J10. The assessment treated component
counts and the choice of Java separately from the quality score.

<a id="dovezi-și-limite"></a>
## Evidence and limits

| Sample | Result and interpretation |
|---|---|
| Kroko smoke check before the J8 increment | 23 native PASS per renderer; five old failures solved without relaxed thresholds; six WAV / two codecs are correlated |
| Re-acceptance J10 | 81 PASS technical checks; three components + one real E2E pass per renderer; the first fallback with startup TIMEOUT is preserved |
| First EdAcc V1, physical C2/J9 | 96 entries evaluated: 2 PASS, 94 quality FAIL, zero ERROR/SKIP; separate FAIL summary |
| Micro-WER strict | clean 48,41%; white 20 dB 49,68%; white 10 dB 53,38%; ALL corelat 50,49% |
| Replay ritmat | two fixed pairs: identical PCM and raw/final; does not certify all 96 cases or p95 |
| Final Focused Technical Check J10 | 81 PASS: 4 micro-WER, 10 fixture/projection and 67 governance; it does not replace the default reactor |
| Final default reactor C2/J10, corpus + reconciled devices | 791 cases: 770 PASS, 21 SKIP opt-in, zero FAIL/ERROR; 11 PASS protocol samples, no relaxed timeout |
| Corpus projection | permanent samples for both renderings, empty-reference and summary without invented quality |
| Reproducible preparation | 96 files restored from cache read-only; identical manifest; corrupt cache denied before build |
| Revalidare Extent | pass components/projection; 21 ERROR after a trade deadline, without replay; it does not replace the first full assessment |
| Fallback revalidation | all 96 evaluated, 95 quality/summary FAIL and a separate cleanup ERROR |
| Order Whisper, before sync process | isolated build succeeded; the first operational sample expires in the sample version before ASR; it is not PASS operational on subsequent implementation |

[Holdout](../audio/ATF_Speech_Holdout.md) fixes selection, rights, pins and results; [the journal](../execution/ATF_Speech_Implementation_Journal.md) keeps runs and incidents. The V1 corpus is held-out for the project; overlap drive model is unknown. Duration anomaly/reference edacc-06607 requires independent audit; the observed percentage is not a clean measurement of the model's acoustic error.

<a id="note-pe-componente"></a>
## Notes on components

The component grades have different scopes and are not arithmetically averaged. The healthy evaluation code and the recognizer's readiness are separate measures.

| Component / owner | Grade /100 | Evidence and what is missing for 93 |
|---|---:|---|
| [Test Kit](../../lib/README.TestKit.md#scope-și-integrare) | 94 | neutral audit, TEST_BODY, timing and cause JUnit preserved; lifecycle extensions require new samples |
| [Core C2 binar](../governance/libraries/ATF_Core_Consumer.md) | 93 | strict common parser and physical provenance; Generic implementarea/regresiile are at J0 |
| [Mock](../governance/libraries/ATF_Platform_Libraries.md) | 90 | full parser and numerical precision adopted; externe/concurente scenarios require separate acceptance |
| [Validation](../../atf-validation/README.md) | 94 | JSON strict, scalar/presence and semantic MIME, renderer-independent verdict |
| [Console](../governance/libraries/ATF_Platform_Libraries.md) | 93 | absolute path after close, opt-in and scope; boundary of the speech command remains separate |
| [Speech](../../atf-speech/README.md) | 90 | typed, engine bounded and micro-WER exact contracts; pressure cleanup and open long rotation |
| [Test Speech](../../atf-test-speech/README.md) | 93 | pre-recorded holdout, negative evidence, corpus audit and faithful red gate; oracle audio and population expansion remain open |
| [Governance](../../atf-tests/README.md) | 92 | AST and body audit executable; ONNX and prose fidelity have stated limits |

<a id="axe-și-ponderi"></a>
## Axes and weights

| Axis | Grade /100 | Pondere | The remaining constructive criterion |
|---|---:|---:|---|
| Architecture and OOP | 92 | 15% | [OOP-02](../feedback/ATF_Speech_Engineering_Feedback.md#speech-oop-02--separați-noile-motive-de-schimbare-înainte-de-chunking): Injectable orchestration before chunking |
| Contracts and configuration | 94 | 15% | C2 strict and fixed manifests; source extensions keep the rejects |
| ASR quality demonstrated | 65 | 15% | [CORPUS-01](../feedback/ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă): oracle audit, disjoint development and blind V2, no relaxed threshold |
| Performance and long files | 78 | 10% | [LONGFILE-01](../feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar): RSS, continuity and rotation based on resources |
| Auditing and reporting | 93 | 15% | [AUDIT-01](../feedback/ATF_Speech_Reporting_Feedback.md#speech-audit-01--robustețe-și-măsurare-dincolo-de-smoke): Branches of publication and flush and acceptance on the physical artifact |
| Operational robustness | 84 | 10% | [STREAM-02](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil): deadline/cleanup and measured pressure |
| Testing and Governance | 93 | 10% | [GOVERNANCE-02](../feedback/ATF_Speech_Engineering_Feedback.md#speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis): Factual Evidence and Delimitation of Extensions |
| Documentation | 93 | 10% | fidelity 18/20, ownership 19/20, navigation 19/20, readability 18/20, verifiability 19/20; AST does not certify Prose or Mermaid |

## Incremental prototype — separate readiness scores

| Scope | Grade /100 | Demonstrated limit |
|---|---:|---|
| Session and protocol | 91 | persistent, partial/final and denials; deadline/close under load requires dedicated samples |
| Incremental local conversion | 90 | eight formats and full PCM; finite source |
| Adoption Sherpa for general conversation | 45 | the pilot does not pass; reference alignment and quality must be separated before a general conclusion |
| Formatter security | 94 | native policy/explicit restore and raw preserved; does not repair lexically after expected |
| Evidence of latency | 84 | two new rhythmic pairs; without representative p95/RSS or measured live-edge |
| Continuous sources / rotation | 45 | bounded budgets and refusals, no acceptance on audio hours |
| YouTube / network live | 10 | without resolver/live-edge; the Windows render mix capture is implemented separately and not yet physically supported |

<a id="documentație-și-feedback-curățat"></a>
## Documentation and feedback cleaned up

The scores in this table belong to the November checkpoint.

| Revised document | Grade /100 | Remaining limit |
|---|---:|---|
| Main README | 93 | delineation of pilot/smoke and its eight components; manual semantic fidelity |
| Speech | 94 | pure evaluator and micro-WER; the long operational contract remains open |
| Test Speech | 94 | levels of evidence, corpus, source metadata and explicit derived summary |
| Atlas holdout | 93 | pre-registration, rights and reproduction; oracle audio requires human auditing |
| Source guide | 92 | practical steps and honest boundaries; the actual purchase YouTube/Teams was not executed |
| Tools | 93 | explicit training and verified cache; the prebuilt distribution remains UX-02 |

Micro-WER, pilot freeze and corpus metadata are moved to owner contracts. Feedback retains audio-reference audit, blind V2, critical errors, resources, publishing and live capture. We do not delete READMEs with actual open criteria and do not rebase historical controls. [The active index](../feedback/README.md) holds the priorities, which are not these notes.

## Device increment — scoped engineering and readiness

These are evidence-based engineering judgements, not accuracy percentages or
new grades for untouched common modules. The weighted assessment above includes the holdout evidence; physical acceptance
remains a separate axis. Producer checkpoints below retain their original scope.

| Axis | Score /100 | Basis and remaining gap |
|---|---:|---|
| Device contracts and failure integrity | 94 | 45 focused ingress/configuration/worker/process/composition cases; explicit stop, no empty-source success or replay |
| Process ownership and cleanup | 92 | real child/controlled monotonic deadline, separate real-clock gate, pipe overflow and interrupt; no detached-descendant Job Object claim |
| Capture observedion consumer | 94 | typed effective policy, counters/hash, raw body and retained references; original verdict remains independent |
| Microphone repeatable native readiness | 45 | historical finite capture/ASR smoke passed; current C2/J9 component, ASR and controlled-speech probes reject later discontinuities in both renderers; no joint acceptance |
| Selected system-output readiness | 35 | later discontinuities reproduce in Java and independent native-mix/canonical NAudio probes; complete result is rejected |
| Current ASR profile | unchanged | the concurrent Kroko/native-text evidence above owns the closed synthetic smoke criterion; capture does not rescore it |
| Device README / context atlas | 94 | source/worker/ASR/report ownership, clocks, retention, explicit commands and reproduced limitations |

The device increment adds no Reporting source or new deployment module.
Before reconciliation, the original eight-module/J8 stage passed 927 cases: 911 PASS, 16 opt-in SKIP. Those are historical source-stage results, not verification of the current seven-module C2/J9 deployment. A default PASS does not certify physical capture.
Native run outcomes and renderer inspection remain in the implementation journal.

The useful next priority is stable loopback continuity and joint independent
quality/latency acceptance, followed by continuous bounded rotation. A bigger
buffer, a changed renderer or suppressed flags cannot close that criterion.

### C2/J9 verification before J10 reconciliation

The reconciled seven-module default reactor passes **773 cases: 756 PASS,
17 explicit opt-in SKIP, zero FAIL/ERROR**. Capture/process focus passes 53
cases; the revised independent Sherpa protocol adversary passes all 11 cases.
These are engineering checks, not 820/927 historical source-stage results.

The fresh Extent native selection has 11 protocol-unit PASS plus 14 consumer
cases: four PASS and ten ERROR. Four file cases exceeded startup; the padded
speech case has WER 0.00 at unchanged maximum 0.15 and noise remains empty.
All six physical capture cases reject later native discontinuities. Fallback
repeats the eight-case source suite: two fixture PASS and six physical ERROR.
Twelve rejected source directories contain no delivery or composite FINAL.
This does not reopen the former Kroko lexical correction, certify a startup
SLA or demonstrate usable continuous capture on this host.

Browser inspection confirms collapsed defaults, five complete assertion rows,
keyboard operation, raw capture JSON and source diagnostics. Both System
tables show effective preview 240, but common host metadata differs: six rows
in Extent versus one in fallback. That separate common-owner gap is
[display contract](../governance/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract).

### Current C2/J10 consumer

The later delivered pair is preserved. J10 consumer/governance reacceptance
has 111 cases: 94 PASS, 17 explicit SKIP, zero FAIL/ERROR. The four-case capture
selection in each renderer has two fixture PASS and two physical ERROR:
later discontinuity in Extent, source-startup deadline in fallback. Sixteen
rejected source directories across both binary checkpoints have no complete
delivery/composite FINAL. Source readiness scores remain provisional and low;
J10 packaging and the default PASS do not establish acoustic acceptance.

Browser checks of current J10 verify scenario-neighbor independence through
mouse/Enter/Space, complete bodies, assertion tails and effective 240. The
System metadata asymmetry persists. The full 773-case proof above remains
explicitly J9; no unchanged-module rerun or new model accuracy is invented.

<a id="revalidarea-comună-holdout--device"></a>
### Joint holdout + device revalidation

Reconciled default C2/J10 reactor has **791 cases: 770 PASS, 21 SKIP opt-in, zero FAIL/ERROR**. Build is
in TMP, with its own Maven repository; did not start physical capture or models ASR. The 11 protocol
samples pass on the adversary JDK-only and lifecycle platform-thread brought by the device agent.
Historical startup failures remain in the diary; this execution closes the technical reverification of the
combined source without certifying the SLA or ASR.

On this combined source, the small selection has 4/4 PASS per renderer (three components and a native
JFK). A separate witness EdAcc preserves the original FAIL, exit 1, zero ERROR/SKIP/container failure. No
green JFK or default run closes CORPUS-01. The grades remain 87/100 weighted, with separate physical
readiness; they are not increased by choosing green cases.

<a id="checkpoint--referințe-și-study-disjunct"></a>
## Checkpoint — references and study disjunct

Technical rating 87/100 remains distinct from ASR acceptance. Audit surselor/receipt and guard partitions improve verifiability without turning red WER into accepted quality. [The new atlas](ATF_Speech_Reference_Study.md) preserves the full matrix and exact partial rate qualification.

Existence of V2 and passing binding checks is not V2 acceptance. Case 06607 remains semantically unconfirmed, and the JFK control is scoped separately. We do not penalize the number of components or the absence of Python, and we do not increase the recognizer's readiness based on structural tests.

New technical Gate has 93 PASS; the final audit has five PASSes per renderer. These results do not clear
the default attempt stopped by five process samples or startup Sherpa failed to recheck a JFK. The
documentation preserves the full, isolated and WER E2E 35% results with a FAIL verdict. We do not raise
the grade to 93 by excluding red runs or by tuning on V2.

The J11 library increment reaccepts System defaults and the neutral fallback index with fresh PCM fixture reports. Historical device/ASR measurements above retain their original binaries and outcomes.
