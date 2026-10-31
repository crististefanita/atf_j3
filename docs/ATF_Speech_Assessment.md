# ATF J3 — evaluare tehnică și traseu spre 93

## Pe scurt

Revizia actualizată la 2026-11-01 acordă **86/100** fluxului implementat pe fișiere,
cu medie ponderată **85,85**. Notele sunt judecăți tehnice bazate pe probe,
nu procent de acoperire, acuratețe ASR sau priorități ale backlog-ului.

Catalogul de opt module și Java fără Python sunt decizii acceptate și nu
scad nota. Microfonul fizic și ASR-ul incremental au readiness separat;
bufferul/replay-ul existent nu certifică aceste extensii.

## Dovezi și limite

| Probă proaspătă | Rezultat și perimetru |
|---|---|
| J3, reactor implicit | 759 cazuri: 753 PASS, 6 SKIP opt-in, zero FAIL/ERROR; opt module |
| Owner comun J0 | Core 239 și Validation 217, toate PASS; Core production neschimbat |
| Consum binar J1/J2 | 165 cazuri Validation per deployment, pe C1/J7 fizice; acceptanțe separate |
| MIME și audit API | 160 HTML-uri sintetice, 40 per deployment, Extent/fallback; oracles de valori/verdict și mutații |
| Deadline Core | 20 repetări JUnit; două frontiere deterministe; trei mutații refuzate și 50 probe directe pozitive per mutant |
| Speech, două renderere | un component canonic și un E2E MP4 per renderer: patru PASS, patru HTML-uri proaspete |
| Randare în browser | disclosure imbricat, Enter/Space, acces la ultimul rând; PT0S la conversie canonică; WER MP4 0,10 / prag 0,15 |
| Contraexemple publice | Core/Mock acceptă JSON cu trailing content; inventarul J3 ratează checkout-with-target și link guard-ul ratează fragmentul lipsă |

Aceste probe nu măsoară stabilitatea ASR pe multe repetări, un holdout
reprezentativ, peak RSS, p95 ori ore de audio. Corpusul de șase fișiere și
măsurătorile WER anterioare rămân smoke, respectiv benchmark al evaluatorului.

Dovezile run-ului sunt externe, în
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-mime-core-0c7dcea2be1c4d5e9c2b9d097ced8554`.
`delivery-result.json`, manifestele și verificarea SHA delimitează livrarea;
`live-contract-review.log` și `governance-*.log` păstrează contraexemplele.

## Note pe cele opt module

Notele modulelor au scope-uri diferite și nu se mediază aritmetic.
Readiness-ul unui motor/model nou nu se deduce din scorul bibliotecii comune.

| Modul | Notă /100 | Motiv demonstrat și ce lipsește pentru 93 |
|---|---:|---|
| [Test Kit](../atf-test-kit/README.md) | 94 | 123 regresii, audit neutru, timing și verdict JUnit păstrat; menține probele la extinderea lifecycle-ului |
| [Core](../atf-core/README.md) | 88 | 239 regresii și deadline întărit; JSON complet/duplicate/null rămân contract de închis la J0 |
| [Mock](../atf-mock/README.md) | 82 | 18 regresii nominale; fixture/expected strict și precizia numerică cer acceptanță proprie, fără import automat din J2 |
| [Validation](../atf-validation/README.md) | 94 | 217 regresii, JSON strict, prezență, scalar și MIME semantic; rendererul nu reevaluează verdictul |
| [Console](../atf-console/README.md) | 93 | 38 regresii; calea raportului după close și opt-in probate; consola comenzii Speech este boundary distinct |
| [Speech](../atf-speech/README.md) | 85 | 92 unit-uri, pinning, VAD, media typed și WER cu oracle; lipsesc holdout, planul pentru audio lung și hardening complet |
| [Test Speech](../atf-test-speech/README.md) | 88 | 19 PASS / 6 SKIP în implicit, plus E2E explicit; assertions colapsabile, dar publicare/flush și erori simultane incomplete |
| [Governance](../atf-tests/README.md) | 77 | șapte verificări utile în scope; bypass demonstrat prin numele checkout-ului, fragmente neverificate și audit bazat pe import |

Reporting este bibliotecă J7 consumată, nu al nouălea modul. Scorul de audit
de mai jos include integrarea J3 și limitele rendererului observate; implementarea
și regresiile generice rămân exclusiv la J0.

## Axe și ponderi

| Axă | Notă /100 | Pondere | Limită principală / feedback |
|---|---:|---:|---|
| Arhitectură și OOP | 89 | 15% | [OOP-02](feedback/ATF_Speech_Engineering_Feedback.md#speech-oop-02--separați-noile-motive-de-schimbare-înainte-de-chunking): orchestrare injectabilă înainte de chunking |
| Contracte și configurație | 92 | 15% | MIME/profilurile stricte sunt livrate; [Core/Mock](feedback/ATF_Speech_Engineering_Feedback.md#platforma-comună--limite-confirmate-în-j3) au limite JSON distincte |
| Calitate ASR demonstrată | 79 | 15% | [CORPUS-01](feedback/ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă): voci independente, holdout și micro-WER |
| Performanță și fișiere lungi | 75 | 10% | [LONGFILE-01](feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar): resurse măsurate, ferestre și continuitate |
| Audit și raportare | 91 | 15% | [AUDIT-01](feedback/ATF_Speech_Reporting_Feedback.md#speech-audit-01--robustețe-și-măsurare-dincolo-de-smoke): publicare/flush și ramuri de eroare; contrast/disclosure la J0 |
| Robustețe operațională | 83 | 10% | [ENGINE-01](feedback/ATF_Speech_Engine_Feedback.md#speech-engine-01--integrarea-rămasă-după-pcm-canonic) și [UX-02](feedback/ATF_Speech_Usability_Feedback.md#speech-ux-02--distribuție-publicare-și-operare-reproductibilă): containment, retenție, eșec parțial |
| Testare și guvernanță | 84 | 10% | [GOVERNANCE-02](feedback/ATF_Speech_Engineering_Feedback.md#speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis): probe negative executabile și selecție precisă |
| Documentație | 90 | 10% | contracte reconciliate și feedback curățat; verificarea semantică automată rămâne incompletă |

Rubrica documentației: fidelitate 17/20, ownership 18/20, navigare 18/20,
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
Core; controalele sunt VERIFIED în [baseline](ATF_Test_Changes_Baseline.md).
CONFIG-02, MEDIA-AUDIT-03, WER-02, SILENCE-01 și EVIDENCE-02 nu redevin TODO-uri.

LONGFILE-01, STREAM-02, holdout, hardening, publicare/flush și guvernanța
păstrează criterii reale. Fișierele lor nu se șterg; jurnalul păstrează istoricul,
iar [indexul activ](feedback/README.md) indică numai restanțele curente.

Evaluarea se reface după schimbări live relevante și după probele lipsă.
Un benchmark extern de streaming sau un candidat J2 nu reprezintă o livrare J3.
