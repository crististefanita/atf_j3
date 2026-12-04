# ATF J3 — feedback activ pentru transcriere audio

## Pe scurt

Scope **EN → EN, local, patru module Maven și bibliotecile comune din `lib`**, cu transcriere de fișiere și prototipuri device activate explicit.
Contractele livrate sunt în README-urile ownerilor și în
[cerințe](../architecture/ATF_Speech_Requirements.md). Aici rămân diferențele reproductibile
și criteriile încă nedemonstrate, în ordinea impactului.

| Ordine | Criteriu / owner | Prioritate /100 | Dovada rămasă |
|---:|---|---:|---|
| 1 | [YouTube live](ATF_Speech_Live_Audio_Feedback.md#speech-source-live-03--acceptanță-youtube-live) | 99 | preview pe pipe; broadcast real, continuitate și live edge de demonstrat |
| 2 | [Microfon și continuitate device](ATF_Speech_Live_Audio_Feedback.md#speech-microphone-01--captură-și-transcript-final-fără-pierderi-ascunse) | 98 | PCM verificat înainte de FINAL; acceptanță fizică separată |
| 3 | [Model/engine benchmark](ATF_Speech_Engine_Feedback.md#speech-engine-choice-02--default-pe-holdout) | 98 | candidat calificat pe development; fără WER parțial sau tuning pe V2 |
| 4 | [Corpus/oracle](ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) | 97 | audit structural 32/96 livrat; review semantic, candidat și acceptanță V2 rămase |
| 5 | [Fișiere lungi / resurse](ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar) | 95 | plan adaptiv și îmbinare fără pierderi; fără plafon arbitrar |
| 6 | [Sesiune audio în timp real](ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil) | 94 | smoke Kroko și cele cinci eșecuri remediate; rămân holdout, endpointing și acceptanță continuă calitate/latență |
| 7 | [Distribuție și publicare](ATF_Speech_Usability_Feedback.md#speech-ux-02--distribuție-publicare-și-operare-reproductibilă) | 92 | launcher preconstruit, eșec parțial, PTS și retenție |
| 8 | [Speech presence](ATF_Speech_Engine_Feedback.md#speech-silence-02--robustețe-dincolo-de-smoke) | 91 | muzică, zgomote și false negative pe voci distincte |
| 9 | [Performanță repetabilă](ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile) | 90 | separarea costurilor și comparație sesiune/worker/proces |
| 10 | [Sesiuni Web cumulative](ATF_Speech_Interface_Feedback.md#speech-web-01--sesiuni-cumulative-și-controale-explicite) | 89 | păstrare/concatenare fără duplicate, pauză/continuare și curățare explicită |
| 11 | [Hardening engine](ATF_Speech_Engine_Feedback.md#speech-engine-01--integrarea-rămasă-după-pcm-canonic) | 88 | startup/phase diagnostics, proces izolat versus reactor, containment și concurență |
| 12 | [Terminal process output](ATF_Speech_Engine_Feedback.md#speech-process-boundary-03--terminal-structured-output-budget) | 88 | recheck structured bytes at exit; retained counterexample, no threshold increase |
| 13 | [Diagnostic script evidence](ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence) | 87 | retain phase/child result beyond temporary JUnit cleanup |
| 14 | [Schimbare de voce și segment nou](ATF_Speech_Live_Audio_Feedback.md#speech-speaker-01--schimbarea-vocii-și-segment-nou) | 86 | detector local EN, oracle multi-vorbitor, praguri și cost măsurate |
| 15 | [Audit erori/timing](ATF_Speech_Reporting_Feedback.md#speech-audit-01--robustețe-și-măsurare-dincolo-de-smoke) | 85 | publicare/flush și erori simultane |
| 16 | [Responsabilități OOP](ATF_Speech_Engineering_Feedback.md#speech-oop-02--separați-noile-motive-de-schimbare-înainte-de-chunking) | 82 | orchestrare injectabilă înainte de chunking; receipt/proiecție deja separate |
| 17 | [Guvernanță](ATF_Speech_Engineering_Feedback.md#speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis) | 78 | fidelitate factuală, ONNX și ramuri de publicare; ancore/tabele/audit minim livrate |

Prioritatea = impact /40 + lacună /30 + lucrabil /20 + documentare /10.
Aceste valori nu sunt note de calitate sau acuratețe și nu trebuie crescute
artificial spre 93. Catalogul celor patru module este declarat în POM.

Validation strictă are owner J0 și contract local în
[README-ul Validation](../../atf-validation/README.md#contract-json-și-subset-de-schemă).
Referința de mentenanță J0 nu este o dependență documentară a build-ului izolat.

[Interfețe Web și Android](ATF_Speech_Interface_Feedback.md) urmărește progresul, anularea, microfonul și calificarea pe dispozitiv.

## Feedback pentru biblioteci

Constatările despre Core, Reporting, Console, Mock și Test Kit se înregistrează la ownerul J0, conform [ghidului bibliotecilor](../../lib/README.md). Aici rămân problemele de transcriere și integrare locală, cu trimitere la criteriul comun.


## Explicit device increment and conditional alternatives

- [Device capture](ATF_Speech_Live_Audio_Feedback.md#speech-microphone-01--captură-și-transcript-final-fără-pierderi-ascunse) is an active explicit increment, priority 98. Contracts are implemented; joint native/quality/latency acceptance remains open.
- [Python](ATF_Speech_Engine_Feedback.md#speech-python-01--opțiune-condiționată-de-benchmark)
  este alternativă numai după avantaj demonstrat. Absența lui nu scade nota J3.

## Reconciliere

- Ancorele/tabelele/disclosures și auditul minim TEST BODY au contractele la owner; GOVERNANCE-02 păstrează fidelitatea factuală și extensiile modelelor.
- Validation strictă, CONFIG-02, MEDIA-AUDIT-03 și WER-02 au contractele la owner și acceptanțe distincte.
- SILENCE-01, EVIDENCE-02 și comanda cerută în UX-01 au și ele contractele la owner; nu mai apar ca defecte active.
- WEB-01 și SPEAKER-01 sunt cerințe deschise, nu funcționalitate pretinsă ca livrată; limita de vorbitor nu înlocuiește punctuația, iar pragurile de calitate rămân neschimbate.
- Restanțele au ID-uri distincte, fără a redeschide API-ul J7 pentru o lipsă a adaptorului media.
- Niciun fișier de feedback nu este eliminat cât timp păstrează criterii reale neînchise.
- Referința către ownerul J0 nu cere copierea surselor ori a documentației sale în deployment-ul J3.

[Jurnal](../execution/ATF_Speech_Implementation_Journal.md) ·
[testare](../execution/ATF_Speech_Testing.md) · [folosire](../execution/ATF_Speech_Usage.md) ·
[performanță](../assessment/ATF_Speech_Performance.md).

## Istoric și limite

[Evaluarea](../assessment/ATF_Speech_Assessment.md) păstrează scorurile și scope-ul lor. [Jurnalul](../execution/ATF_Speech_Implementation_Journal.md#reconcilierea-probelor-de-diagnostic-și-raportare) păstrează selecția cu timeout, proba izolată ulterioară și limita corelării host–guest. Criteriile încă deschise sunt indexate mai sus.
