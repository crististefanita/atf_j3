# ATF J3 — feedback activ pentru transcriere audio

## Pe scurt

Scope: **EN → EN, local, șapte module Maven plus Core binar, opt componente; fișiere și prototipuri device explicite**.
Contractele livrate sunt în README-urile ownerilor și în
[cerințe](../ATF_Speech_Requirements.md). Aici rămân diferențele reproductibile
și criteriile încă nedemonstrate, în ordinea impactului.

| Ordine | Criteriu / owner | Prioritate /100 | Dovada rămasă |
|---:|---|---:|---|
| 1 | [Model/engine benchmark](ATF_Speech_Engine_Feedback.md#speech-engine-choice-02--default-pe-holdout) | 98 | candidat calificat pe development; fără WER parțial sau tuning pe V2 |
| 2 | [Corpus/oracle](ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) | 97 | audit structural 32/96 livrat; review semantic, candidat și acceptanță V2 rămase |
| 3 | [Fișiere lungi / resurse](ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar) | 95 | plan adaptiv și îmbinare fără pierderi; fără plafon arbitrar |
| 4 | [Sesiune audio în timp real](ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil) | 94 | smoke Kroko și cele cinci eșecuri remediate; rămân holdout, endpointing și acceptanță continuă calitate/latență |
| 5 | [Explicit device continuity](ATF_Speech_Live_Audio_Feedback.md#speech-microphone-01--captură-și-transcript-final-fără-pierderi-ascunse) | 94 | controls implemented; native-mix/canonical loopback glitches independently reproduced; joint acceptance open |
| 6 | [Distribuție și publicare](ATF_Speech_Usability_Feedback.md#speech-ux-02--distribuție-publicare-și-operare-reproductibilă) | 92 | launcher preconstruit, eșec parțial, PTS și retenție |
| 7 | [Speech presence](ATF_Speech_Engine_Feedback.md#speech-silence-02--robustețe-dincolo-de-smoke) | 91 | muzică, zgomote și false negative pe voci distincte |
| 8 | [Performanță repetabilă](ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile) | 90 | separarea costurilor și comparație sesiune/worker/proces |
| 9 | [Hardening engine](ATF_Speech_Engine_Feedback.md#speech-engine-01--integrarea-rămasă-după-pcm-canonic) | 88 | startup/phase diagnostics, proces izolat versus reactor, containment și concurență |
| 10 | [Terminal process output](ATF_Speech_Engine_Feedback.md#speech-process-boundary-03--terminal-structured-output-budget) | 88 | recheck structured bytes at exit; retained counterexample, no threshold increase |
| 11 | [Diagnostic script evidence](ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence) | 87 | retain phase/child result beyond temporary JUnit cleanup |
| 12 | [Audit erori/timing](ATF_Speech_Reporting_Feedback.md#speech-audit-01--robustețe-și-măsurare-dincolo-de-smoke) | 85 | publicare/flush și erori simultane |
| 13 | [Responsabilități OOP](ATF_Speech_Engineering_Feedback.md#speech-oop-02--separați-noile-motive-de-schimbare-înainte-de-chunking) | 82 | orchestrare injectabilă înainte de chunking; receipt/proiecție deja separate |
| 14 | [Guvernanță](ATF_Speech_Engineering_Feedback.md#speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis) | 78 | fidelitate factuală, ONNX și ramuri de publicare; ancore/tabele/audit minim livrate |

Prioritatea = impact /40 + lacună /30 + lucrabil /20 + documentare /10.
Aceste valori nu sunt note de calitate sau acuratețe și nu trebuie crescute
artificial spre 93. Catalogul cerut de șapte module nu este penalizat.

Validation strictă are owner J0 și contract local în
[README-ul Validation](../../atf-validation/README.md#contract-json-și-subset-de-schemă).
Referința de mentenanță J0 nu este o dependență documentară a build-ului izolat.

## Explicit device increment and conditional alternatives

- [Device capture](ATF_Speech_Live_Audio_Feedback.md#speech-microphone-01--captură-și-transcript-final-fără-pierderi-ascunse) is an active explicit increment, priority 94. Contracts are implemented; joint native/quality/latency acceptance remains open.
- [Python](ATF_Speech_Engine_Feedback.md#speech-python-01--opțiune-condiționată-de-benchmark)
  este alternativă numai după avantaj demonstrat. Absența lui nu scade nota J3.

## Reconciliere

- Ancorele/tabelele/disclosures și auditul minim TEST BODY au contractele la owner; GOVERNANCE-02 păstrează fidelitatea factuală și extensiile modelelor.
- Validation strictă, CONFIG-02, MEDIA-AUDIT-03 și WER-02 au contractele la owner și acceptanțe distincte.
- SILENCE-01, EVIDENCE-02 și comanda cerută în UX-01 au și ele contractele la owner; nu mai apar ca defecte active.
- Restanțele au ID-uri distincte, fără a redeschide API-ul J7 pentru o lipsă a adaptorului media.
- Niciun fișier de feedback nu este eliminat cât timp păstrează criterii reale neînchise.
- Referința către ownerul J0 nu cere copierea surselor ori a documentației sale în deployment-ul J3.

[Jurnal](../ATF_Speech_Implementation_Journal.md) ·
[testare](../ATF_Speech_Testing.md) · [folosire](../ATF_Speech_Usage.md) ·
[performanță](../ATF_Speech_Performance.md).

## Note și riscuri moștenite

[Evaluarea curentă](../ATF_Speech_Assessment.md) acordă 87/100 implementării
pe fișiere, cu scoruri distincte pe cele opt componente și axe. Fiecare creștere
propusă spre 93 cere dovezi; prioritățile din tabel nu sunt note de calitate.

- [Platforma comună](ATF_Speech_Engineering_Feedback.md#platforma-comună--contracte-livrate) descrie parserul strict comun C2 și contractele Mock livrate de owner J0.
- MIME semantic și proba Core de deadline sunt închise separat; nu certifică implicit ASR.
- Parserul JSON strict C2 este livrat separat.
- Niciun README de feedback nu este șters cât timp deține criterii deschise, iar istoricul jurnalului nu este rescris ca și cum toate limitele vechi ar fi încă active.

- The persistent/local-media prototype now has its contracts in the [atlas](../ATF_Speech_Sherpa_Prototype.md).
- STREAM-02 retains quality, endpointing, long-session revision cost and representative joint acceptance.
- [Live acquisition](ATF_Speech_Live_Audio_Feedback.md#speech-source-live-03--achiziție-de-sursă-live-increment-condiționat) remains conditional for network URLs; device loopback has its own local boundary.
- [Scores](../ATF_Speech_Assessment.md#incremental-prototype--separate-readiness-scores) separate implementation quality from model/source readiness.

## Live review — 2026-11-01, feedback-only checkpoint

Review grades /100: **code 89, documentation 90, quality-axis mean 81**.
These are engineering judgements, not accuracy percentages or TODO priorities.

The equal-weight axes below include operational readiness; the historical
86.50 weighted assessment has different weights/scope and is not overwritten.

| Module | Code /100 | Owner README /100 | Remaining concern |
|---|---:|---:|---|
| Test Kit | 92 | 91 | reuse neutral scope/failure support; avoid audio/runtime dependencies |
| Mock | 93 | 88 | strong common implementation; current/historical prose needs reconciliation |
| Validation | 94 | 91 | pure strict contracts; retain clear active-scope boundaries |
| Console | 93 | 92 | preserve effective configuration and final-publication policy |
| Speech | 87 | 92 | terminal process output gap, long-session resources and native continuity |
| Test Speech | 90 | 91 | independent references remain essential; partial corpus results cannot qualify a model |
| ATF Tests | 86 | 90 | ONNX gap, earlier script failures and missing retained diagnostics |

Root README: 91; device/context atlas: 93; source usage guide: 90; Tools
README: 91. The atlas distinguishes selected guest mix from all host audio,
clock correlation from shared IDs and delivery from acoustic quality.
Do not add scores for an unexecuted host trace.

Shared modules were source-
compared with J2; byte differences caused by line endings are not semantic
implementation drift. Their J2 tests do not become fresh J3 executions.

<details>
<summary><strong>Quality axes and evidence limits</strong></summary>

| Axis | Score /100 | Constructive next proof |
|---|---:|---|
| Architecture / ownership | 92 | injectable orchestration; keep production process ownership in Speech |
| Correctness | 88 | terminal output boundary and complete source/session identity |
| Failure diagnostics | 84 | retained script failure phases and simultaneous cleanup/publication |
| Resource bounds | 82 | terminal-file check, continuous rotation and bounded artifacts |
| Audit / report integration | 89 | J0 metadata parity and J3 category labels |
| Tests / governance | 87 | ONNX negatives and diagnostic failure evidence retained after JUnit |
| Performance evidence | 72 | comparable cold/warm, RSS, p95 and complete repeated runs |
| Operational acceptance | 45 | representative ASR and repeatable physical capture remain unqualified |
| Documentation | 90 | remove current-version drift; preserve honest historical evidence |

| Executed review evidence | Result and interpretation |
|---|---|
| initial selected reactor | Kit 133, Speech 219 and consumer 58 pass; 26 opt-in skips; governance 68 pass / one script-contract failure |
| controlled process counterexample | 4,096 terminal bytes accepted against 64-byte structured budget; real child, configured clock seam; no inference |
| isolated script contracts | parser passes; functional branch fails at literal argument child; preserve both this and the preceding wrapper timeout |
| WAV component renderers | seven assertions-driven invocations pass per renderer; browser verifies disclosure and last negative comparison; no model/device |
| native/host correlation | live journal records FAILED/CANCELLED host acquisition with a recovered partial ETL, without a correlated guest probe; this review did not start capture |

</details>

SPEECH-PROCESS-BOUNDARY-03 (88) and SPEECH-DIAGNOSTICS-03 (87) are actionable
local correctness/diagnostic gaps. They do not replace ENGINE-CHOICE-02 or
CORPUS-01, nor close MICROPHONE-01. Keep ASR profile readiness and microphone/
loopback readiness separate; the earlier 45/35 physical-readiness scores are
not raised by passing file fixtures.

The common support candidate is maintained at J0 in
atf_j0/docs/feedback/ATF_Common_Test_Support_Feedback.md; this is a maintenance
reference, outside the standalone J3 documentation boundary. Reporting metadata/profile defects remain
at J0. No production/test implementation, thresholds, models or VM settings
were changed by this feedback increment.

### Concurrent live reconciliation

- Live commit e6954b9 updates the WPR selector and records the operator host handoff. Those three concurrent source/documentation changes are preserved.
- Read-only wpr -profiledetails accepts the current .Light selector and rejects the former .Light.Memory selector; no recording is started.
- On that reconciled module, the isolated diagnostic selection passes 2/2 in 15.266 seconds, including all 60 controlled checks. The earlier wrapper timeout and child failure remain separate evidence; no threshold or policy changed.
- The reported host run remains FAILED/CANCELLED with a partial recovered ETL and no correlated guest capture. This is journal evidence from the owner, not an independently inspected host ETL in this guest. Physical quality/readiness scores remain unchanged.

## Final review of the improvement feedback

The feedback is constructive when it separates code, quality and operational
proof. Keep the existing J3 grades **89 / 90 / 81**; this producer review does
not rerun recognition, qualify a model or increase native readiness.

| Track | Current conclusion | Next evidence, without relaxed gates |
|---|---|---|
| model / oracle | smoke passes do not close general EN recognition; V1 is seen | complete development candidate and independent reference review before V2 |
| process / diagnostics | terminal-file bug and retained failure context remain actionable; later isolated script selection passes | native bounded failure regressions and retained phase evidence |
| host / guest | selector fixed; journalled stop timeout and partial salvage, no paired guest proof | one precompiled source probe per coordinated window; raw receipt/coverage/clock review |
| long-file / live recovery | planner and committed recovery protocol remain design work | distinguish clean checkpoints from uncertain AUDIO and preserve exact segment identity |
| shared platform | Core/Kit source findings have owner J0; metadata/profile remain Reporting criteria | future separate J3 adoption, without claiming that HTTP fixes repair audio |

The detailed recovery clarification is in
[Usability](ATF_Speech_Usability_Feedback.md#longfile-01--recovery-boundary-needs-an-explicit-contract).
The host/guest evidence boundary remains in
[Live Audio](ATF_Speech_Live_Audio_Feedback.md#review-of-the-host-improvement-handoff--scope-and-missing-evidence).
No implementation is changed by this feedback revision.

The Test Kit code score is reconciled to **92** after the producer Unicode
counterexample; this supersedes its earlier consumer-only 94. Deployment
totals retain their stated scope, with no new saga/ASR/device acceptance.


## Console and Mock library ownership

[J0 owns common library criteria](../ATF_Platform_Libraries.md#maintenance-ownership); [the current adoption contract](../ATF_Platform_Libraries.md) defines the flat binary distribution. Consumer adapters, catalogs and domain acceptance remain local. Closed extraction requirements are retained as contracts, not duplicated TODOs.
