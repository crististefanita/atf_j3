# ATF J3 — feedback activ pentru transcriere audio

## Pe scurt

Scope: **EN → EN, local, opt module, fișiere înaintea microfonului**.
Contractele livrate sunt în README-urile ownerilor și în
[cerințe](../ATF_Speech_Requirements.md). Aici rămân diferențele reproductibile
și criteriile încă nedemonstrate, în ordinea impactului.

| Ordine | Criteriu / owner | Prioritate /100 | Dovada rămasă |
|---:|---|---:|---|
| 1 | [Validation comună — J0](../../../atf_j0/docs/feedback/ATF_Validation_Feedback.md) | 96 | JSON/schema fără fals PASS; reconcilierea candidatului J2 |
| 2 | [Fișiere lungi / resurse](ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar) | 95 | plan adaptiv și îmbinare fără pierderi; fără plafon arbitrar |
| 3 | [Profiluri strict typed](ATF_Speech_Engine_Feedback.md#speech-config-02--un-document-o-schemă-fără-coerciții-tăcute) | 94 | un singur document și refuzul coercițiilor de schemă/bugete |
| 4 | [Corpus/oracle](ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) | 93 | holdout, voci independente, licențe și micro-WER |
| 5 | [Cost WER](ATF_Speech_Quality_Feedback.md#speech-wer-02--aliniere-integrală-cu-cost-controlat) | 93 | fast path, aliniere echivalentă și alocări măsurate |
| 6 | [Audit media fără ASR](ATF_Speech_Reporting_Feedback.md#speech-media-audit-03--conversie-reușită-cu-dovezi-complete) | 92 | observație de pregătire, receipt și toleranțe numerice |
| 7 | [Distribuție și publicare](ATF_Speech_Usability_Feedback.md#speech-ux-02--distribuție-publicare-și-operare-reproductibilă) | 92 | launcher preconstruit, eșec parțial, PTS și retenție |
| 8 | [Speech presence](ATF_Speech_Engine_Feedback.md#speech-silence-02--robustețe-dincolo-de-smoke) | 91 | muzică, zgomote și false negative pe voci distincte |
| 9 | [Performanță repetabilă](ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile) | 90 | separarea costurilor și comparație sesiune/worker/proces |
| 10 | [Hardening engine](ATF_Speech_Engine_Feedback.md#speech-engine-01--integrarea-rămasă-după-pcm-canonic) | 88 | containment, egress blocat, loguri parțiale și concurență |
| 11 | [Model/engine benchmark](ATF_Speech_Engine_Feedback.md#speech-engine-choice-02--default-pe-holdout) | 86 | comparație controlată pe același holdout și host |
| 12 | [Audit erori/timing](ATF_Speech_Reporting_Feedback.md#speech-audit-01--robustețe-și-măsurare-dincolo-de-smoke) | 85 | publicare/flush și erori simultane |
| 13 | [Guvernanță](ATF_Speech_Engineering_Feedback.md#speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis) | 84 | ancore, tabele, metadata și probe negative de audit |
| 14 | [Responsabilități OOP](ATF_Speech_Engineering_Feedback.md#speech-oop-02--separați-noile-motive-de-schimbare-înainte-de-chunking) | 82 | pregătire independentă de ASR și receipt/proiecție separate |

Prioritatea = impact /40 + lacună /30 + lucrabil /20 + documentare /10.
Aceste valori nu sunt note de calitate sau acuratețe și nu trebuie crescute
artificial spre 93. Catalogul cerut de opt module nu este penalizat.

## Increment ulterior și opțiune condiționată

- [Microfonul](ATF_Speech_Live_Audio_Feedback.md) păstrează prioritatea 78 pentru
  device și integrarea live. Portul/replay-ul/bufferul există; captura fizică
  nu este o cerință neîndeplinită a fluxului actual pe fișiere.
- [Python](ATF_Speech_Engine_Feedback.md#speech-python-01--opțiune-condiționată-de-benchmark)
  este alternativă numai după avantaj demonstrat. Absența lui nu scade nota J3.

## Reconciliere

SILENCE-01, EVIDENCE-02 și comanda cerută în UX-01 au contractele la owner;
nu mai apar ca defecte active. Restanțele au ID-uri distincte, fără a redeschide
API-ul J7 pentru o lipsă a adaptorului media. Niciun fișier de feedback nu este
eliminat cât timp păstrează criterii reale neînchise. Linkul spre J0 cere
workspace-ul sursă alăturat, fără dependență J0 la execuția transcrierii.

[Jurnal](../ATF_Speech_Implementation_Journal.md) ·
[testare](../ATF_Speech_Testing.md) · [folosire](../ATF_Speech_Usage.md) ·
[performanță](../ATF_Speech_Performance.md).
