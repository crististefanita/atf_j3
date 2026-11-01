# ATF J3 — evaluare tehnică și traseu spre 93

## Pe scurt

Revizia actualizată la 2026-11-01 acordă **89/100** fluxului implementat pe fișiere,
cu medie ponderată **88,55**. Notele sunt judecăți tehnice bazate pe probe,
nu procent de acoperire, acuratețe ASR sau priorități ale backlog-ului.

Catalogul de opt module și Java fără Python sunt decizii acceptate și nu
scad nota. Microfonul fizic și ASR-ul incremental au readiness separat;
prototipul persistent și conversia locală incrementală sunt acum livrate, dar
profilul Kroko trece smoke-ul original; holdout-ul reprezentativ rămâne deschis. Captura fizică rămâne separată.

## Dovezi și limite

| Probă / moment | Rezultat și perimetru |
|---|---|
| J3, reactor implicit pe J8 | 883 cazuri: 870 PASS, 13 SKIP opt-in, zero FAIL/ERROR; opt module; opt-in SKIP separate de acceptanța nativă |
| Platformă comună în J3 | Core 239 și Validation 217, toate PASS în rularea J8; Core production neschimbat |
| Consum binar J1/J2 | 165 cazuri Validation per deployment, pe C1/J7 fizice în incrementul anterior; acceptanțe separate |
| MIME și audit API, increment anterior | 40 HTML-uri J3 pe J8, Extent/fallback; oracles de valori/verdict și mutații; matricea anterioară J7 a avut 160 în patru deployment-uri |
| Deadline Core, increment anterior | 20 repetări JUnit și două frontiere deterministe în dovada anterioară; cele trei mutații și 50 probe directe per mutant aparțin incrementului anterior |
| Speech, două renderere | un component canonic și un E2E MP4 per renderer: patru PASS, patru HTML-uri proaspete |
| Sherpa remediat | 23 native PASS per renderer; cinci cazuri anterior FAIL au WER 0,00; schema 1 reproduce cinci FAIL; șapte noi probe strict mode/formatare |
| Randare în browser | disclosure imbricat, Enter/Space, acces la ultimul rând; PT0S la conversie canonică; WER MP4 0,10 / prag 0,15 |
| Markdown/audit curent | 66 regresii guvernanță, 133 Kit per deployment, două teste adaptor în ambele renderere; patru mutații refuzate |
| Audit negativ nativ | câte un FAIL fără ERROR/SKIP per renderer; inferență reală și WER 0,10 acceptat, dar zero comparații de corp |
| Inventar J3 | 15 regresii reexecutate; patru probe de mutație din incrementul precedent; output-uri declarate excluse, source și Markdown protejate de bypass-ul target |
| Contraexemple rămase | Core/Mock au limite JSON distincte; politica de extensii nu acoperă încă ONNX; proza factuală nu este certificată de AST |

Aceste probe nu măsoară stabilitatea ASR pe multe repetări, un holdout
reprezentativ, peak RSS, p95 ori ore de audio. Corpusul de șase fișiere și
măsurătorile WER anterioare rămân smoke, respectiv benchmark al evaluatorului.

Dovezile run-ului sunt externe, în
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-markdown-audit-e59ad4075dc3423aa6f5b0530599ad37`.
Logurile, mutațiile și manifestele delimitează acest increment și livrarea.
Dovezile MIME/deadline/inventar anterioare rămân în rădăcina TMP a incrementului
`atf-j3-governance-0cfcc97c0dd24ca19f9335218e474e6a`, descrisă în jurnal.
Contraexemplele Core/Mock rămân deschise la owner.

## Note pe cele opt module

Notele modulelor au scope-uri diferite și nu se mediază aritmetic.
Readiness-ul unui motor/model nou nu se deduce din scorul bibliotecii comune.

| Modul | Notă /100 | Motiv demonstrat și ce lipsește pentru 93 |
|---|---:|---|
| [Test Kit](../atf-test-kit/README.md) | 94 | 133 regresii, TEST_BODY opt-in, audit neutru, timing și verdict JUnit păstrat; menține probele la extinderea lifecycle-ului |
| [Core](ATF_Core_Consumer.md) | 88 | 239 regresii și deadline întărit; JSON complet/duplicate/null rămân contract de închis la J0 |
| [Mock](../atf-mock/README.md) | 82 | 18 regresii nominale; fixture/expected strict și precizia numerică cer acceptanță proprie, fără import automat din J2 |
| [Validation](../atf-validation/README.md) | 94 | 217 regresii, JSON strict, prezență, scalar și MIME semantic; rendererul nu reevaluează verdictul |
| [Console](../atf-console/README.md) | 93 | 38 regresii; calea raportului după close și opt-in probate; consola comenzii Speech este boundary distinct |
| [Speech](../atf-speech/README.md) | 90 | 134 unit-uri, worker persistent și decodor incremental, pinning și refuzuri; holdout-ul noului model și audio-ul lung rămân deschise |
| [Test Speech](../atf-test-speech/README.md) | 91 | 25 PASS / 13 SKIP în implicit; native individual/suită pe J8, opt formate și gate-ul original trecut de Kroko; profilul vechi păstrează FAIL; holdout/erori simultane rămân incomplete |
| [Governance](../atf-tests/README.md) | 92 | AST ancore/tabele/details și audit runtime per invocare; mutații refuzate; extensiile ONNX și fidelitatea prozei rămân deschise |

Reporting este bibliotecă J8 consumată, nu al nouălea modul. Scorul de audit
de mai jos include integrarea J3 și limitele rendererului observate; implementarea
și regresiile generice rămân exclusiv la J0.

## Axe și ponderi

| Axă | Notă /100 | Pondere | Limită principală / feedback |
|---|---:|---:|---|
| Arhitectură și OOP | 92 | 15% | [OOP-02](feedback/ATF_Speech_Engineering_Feedback.md#speech-oop-02--separați-noile-motive-de-schimbare-înainte-de-chunking): orchestrare injectabilă înainte de chunking |
| Contracte și configurație | 93 | 15% | MIME/profilurile stricte sunt livrate; [Core/Mock](feedback/ATF_Speech_Engineering_Feedback.md#platforma-comună--contracte-livrate) au limite JSON distincte |
| Calitate ASR demonstrată | 79 | 15% | [CORPUS-01](feedback/ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă): voci independente, holdout și micro-WER |
| Performanță și fișiere lungi | 78 | 10% | [LONGFILE-01](feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar): resurse măsurate, ferestre și continuitate |
| Audit și raportare | 93 | 15% | [AUDIT-01](feedback/ATF_Speech_Reporting_Feedback.md#speech-audit-01--robustețe-și-măsurare-dincolo-de-smoke): publicare/flush și ramuri de eroare; contrast/geometrie la J0; disclosure-ul API este revalidat pe J8 |
| Robustețe operațională | 86 | 10% | [ENGINE-01](feedback/ATF_Speech_Engine_Feedback.md#speech-engine-01--integrarea-rămasă-după-pcm-canonic) și [UX-02](feedback/ATF_Speech_Usability_Feedback.md#speech-ux-02--distribuție-publicare-și-operare-reproductibilă): containment, retenție, eșec parțial |
| Testare și guvernanță | 92 | 10% | [GOVERNANCE-02](feedback/ATF_Speech_Engineering_Feedback.md#speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis): probe negative executabile și selecție precisă |
| Documentație | 94 | 10% | contracte reconciliate și feedback curățat; fidelitatea factuală și randarea Mermaid rămân parțial manuale |

Rubrica documentației: fidelitate 19/20, ownership 19/20, navigare 19/20,
lizibilitate 18/20, verificabilitate 19/20. Corectarea unor afirmații stale nu
certifică toate propozițiile printr-un guard de linkuri verde.

## Cum poate crește nota

Scorul 93 cere probe pe ramurile și familiile declarate, nu doar mai multe
teste nominale sau refactorizări care cresc numărul claselor.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Live["Cod + contract live"] -->|reproduce| Probe["Probă nominală + negativă"]
    Probe -->|delimitează| Gap["Owner + criteriu rămas"]
    Gap -->|implementează| Fix["Schimbare în TMP"]
    Fix -->|revalidează| Evidence["Test + artifact + sync"]
    Evidence -->|justifică| Score["Notă actualizată"]
```

<details>
<summary><strong>Legendă — creșteri condiționate de dovezi</strong></summary>

- **Calitate:** holdout independent, familii de voci/zgomot și erori critice; micro-WER din sume, nu media procentelor.
- **Performanță:** același host/model, cold/warm, throughput, peak RAM și continuitate la frontiere; fără plafon arbitrar al clipului.
- **Robustețe/OOP:** orchestrare injectabilă, eșecuri simultane, publicare parțială, cancel și retenție, cu cauza primară păstrată.
- **Guvernanță:** aceeași intrare invalidă este refuzată în orice checkout; ancore și audit comportamental, cu nominale care trec.
- **Audit/documentație:** reacceptanță pe JAR-ul livrat de J0, ramuri de eroare și contradicții eliminate la owner; fără override de renderer în Speech.

</details>

## Curățarea feedback-ului

MIME semantic și proba deadline au contractele în README-urile Validation și
Core; inventarul relativ este livrat în ownerul Governance. Controalele sunt VERIFIED în [baseline](ATF_Test_Changes_Baseline.md).
CONFIG-02, MEDIA-AUDIT-03, WER-02, SILENCE-01 și EVIDENCE-02 nu redevin TODO-uri.

LONGFILE-01, STREAM-02, holdout, hardening, publicare/flush și guvernanța
păstrează criterii reale. Fișierele lor nu se șterg; jurnalul păstrează istoricul,
iar [indexul activ](feedback/README.md) indică numai restanțele curente.

Evaluarea se reface după schimbări live relevante și după probele lipsă.
Un benchmark extern de streaming sau un candidat J2 nu reprezintă o livrare J3.

## Incremental prototype — separate readiness scores

The weighted 88.15 evaluates the implemented file flow and ATF engineering;
it is not an average of recognizers or an ASR accuracy percentage. Common
module scores retain the reconciled owner evidence. The new work primarily
changes Speech and its acceptance consumer.

| Axis / declared scope | Score /100 | Evidence and limitation |
|---|---:|---|
| Session and protocol implementation | 92 | loaded child reused; partial/final, cancel, strict replies, budgets and negative process tests |
| Incremental local conversion | 90 | eight formats preserve decoded PCM count/hash into ASR; real partial before decoder exit; finite-file source only |
| New sherpa profile / adoption readiness | 80 | original eight quality cases and all 23 native component/E2E cases pass per renderer; representative holdout and continuous use remain open |
| Formatting safety | 94 | explicit native/restoration policies avoid double punctuation; raw retained; word boundaries, numbers, sign/currency/percent protected; linguistic punctuation still imperfect |
| Measured latency evidence | 85 | six paced WAV and two paced media sessions, distinct clocks; no representative p95/RSS or original PTS/live-edge measurement |
| Continuous/long-running source readiness | 45 | bounded sessions fail explicitly; rotation, endpointing and revision-log growth remain open |
| YouTube/network live | 10 | architecture/criteria only; local files were selected; no resolver, live-source test or certification |

These readiness scores are separate from code quality. Technical codec PASS
does not compensate for acoustic FAIL. The old five failures and the new eight
quality passes are correlated smoke cases, not independent voices or a general error rate.

| README / atlas reviewed | Score /100 | Remaining limit |
|---|---:|---|
| root README | 94 | links and current scope reconciled; semantic guards remain partial |
| Speech module | 94 | separates file, stream, media and quality; long-input operations remain open |
| Test Speech module | 95 | explicit native/fixture labels, scopes, gates and artifact ownership |
| streaming API atlas | 95 | clock/lifecycle and caller ownership explicit; no device implementation |
| sherpa worker atlas | 94 | bounded protocol, pinning, cancellation and raw/final policy |
| media decoder atlas | 94 | finite source and PTS/live limitations explicit; no network resolver |
| reporting consumer atlas | 94 | independent verdicts, raw artifacts and projection owner; renderer gaps stay at J0 |
| preparation tools README | 92 | explicit verified preparation; shared FFmpeg-only provisioning/packaged CLI remains UX-02 |

Prototype delivery acceptance: 820 default cases (807 PASS, 13 opt-in SKIP); native
sherpa/media per renderer 23 cases (18 PASS, five quality FAIL, zero ERROR/SKIP).
Whisper regression has eight PASS per renderer. Focused native decoder/error
checks and fixture projection controls were also rerun after final audit
metadata changes. Those are historical results of the older 2023 profile.
The new Kroko/native-text increment passes 23 native cases per renderer; the
same five correlated cases now have WER 0.00 with maximum 0.15 unchanged.
JFK is 1/22 and silence/noise stay empty. Global quality remains 89/100: the
profile improvement does not replace representative holdout or stability proof.

The next useful work is joint acoustic/formatting acceptance on independent
holdout, then bounded long-input/session rotation and operator packaging.
Do not fix the known sentence with a literal replacement or raise thresholds.
The [prototype atlas](ATF_Speech_Sherpa_Prototype.md) and
[active feedback](feedback/README.md) provide the precise owner boundaries.

## Deployment curent al platformei

Core C2 și Reporting J9 sunt biblioteci externe; catalogul local are șapte
module. Rezultatele istorice pe J8 rămân etichetate distinct, fără a atribui
împachetării o nouă acceptanță ASR. Sursa și nativele Core sunt numai în J0.
