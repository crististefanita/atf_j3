# ATF J3 — feedback activ pentru transcriere audio

## Pe scurt

Scope: **EN → EN, local, fișiere înaintea microfonului**.
Adaptorul și corpusul smoke există. Două fișiere cu vorbire trec; tăcerea
rămâne ERROR/FAIL. Restanțele de mai jos au criterii observabile, nu ToDo-uri
care cer din nou codul deja livrat.

| Ordine | Criteriu / owner | Prioritate /100 | Închidere |
|---:|---|---:|---|
| 1 | [SPEECH-SILENCE-01 — motor/protocol](ATF_Speech_Engine_Feedback.md#speech-silence-01--output-invalid-pe-tăcere-reală) | 96 | tăcere corectă, fără text ori intervale inventate |
| 2 | [SPEECH-CORPUS-01 — corpus/oracle](ATF_Speech_Quality_Feedback.md) | 93 | holdout reprezentativ, licențe, praguri și metrici independente |
| 3 | [SPEECH-EVIDENCE-02 — API/renderer J0](ATF_Speech_Reporting_Feedback.md#speech-evidence-02--observații-vizibile-fără-transport) | 90 | observații publice typed, fără HTTP sau assertions fabricate |
| 4 | [SPEECH-ENGINE-01 — hardening](ATF_Speech_Engine_Feedback.md#speech-engine-01--integrarea-rămasă-după-pcm-canonic) | 88 | formate/lifecycle/containment/receipts demonstrate |
| 5 | [SPEECH-ENGINE-CHOICE-02 — benchmark](ATF_Speech_Engine_Feedback.md#speech-engine-choice-02--default-pe-holdout) | 86 | default justificat pe holdout și host țintă |
| 6 | [SPEECH-AUDIT-01 — raportare](ATF_Speech_Reporting_Feedback.md) | 85 | timing și matrice negative/cleanup completate |
| 7 | [SPEECH-MICROPHONE-01 — captură](ATF_Speech_Live_Audio_Feedback.md) | 78 | replay, buffer, VAD/chunks și smoke device explicit |
| 8 | [SPEECH-PYTHON-01 — competitor](ATF_Speech_Engine_Feedback.md#speech-python-01--numai-după-avantaj-demonstrat) | 72 | avantaj repetabil care justifică runtime-ul suplimentar |

Prioritatea = impact /40 + lacună /30 + lucrabil /20 + documentare /10.
Nu este notă de acuratețe sau procent implementat.

## Reconciliere

Contractele demonstrate au fost mutate în README-urile ownerilor; criteriile
de existență a portului, adaptorului, corpusului smoke și probei FAIL au fost
eliminate. Fișierele de feedback rămân, deoarece fiecare conține lacune reale.

[Jurnal](../ATF_Speech_Implementation_Journal.md) ·
[Testare și matrice observată](../ATF_Speech_Testing.md) ·
[Decizia Java/Python](../ATF_Speech_Engine_Decision.md).
