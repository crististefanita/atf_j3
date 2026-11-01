# ATF Speech — corpus EN și validare independentă

## Pe scurt

Smoke-ul original este rezolvat pe Kroko, fără schimbarea expected-urilor sau a pragurilor. Pilotul [EdAcc V1](../ATF_Speech_Holdout.md) este acum executat: 32 de surse umane, 16 vorbitori, 96 de variante corelate. Prima rulare are 94/96 de clipuri FAIL și micro-WER 48,41% / 49,68% / 53,38% pe clean / 20 dB / 10 dB. Nu există acceptanță pentru engleză conversațională generală.

## SPEECH-CORPUS-01 — de la smoke la acceptanță reprezentativă

**Prioritate:** 97/100 = impact 40 + lacună 29 + lucrabil 20 + documentare 8.
**Owner:** corpus/oracle în test-ul consumerului; evaluatorul pur în Speech.

Selecția, referințele, bytes audio și condițiile au fost fixate înaintea inferenței. Micro-WER exact, inserțiile pe empty-reference, proveniența și refuzul manifestului editat sunt contracte livrate în [Speech](../../atf-speech/README.md#micro-wer-pe-corpus) și [consumer](../../atf-test-speech/README.md#holdout-en-explicit). Nu rămân ToDo-uri de implementare. Cele două probe ritmate fixate au raw/final și PCM identice cu replay-ul accelerat.

- [ ] **Auditați independent alinierea audio–referință înainte de comparații între modele.** Cazul edacc-06607 are circa 42 s pentru 32 de cuvinte de referință, cu text suplimentar recunoscut. Verificați intervalul și scope-ul pe vorbitor față de sursa originală; marcați anomalia, fără eliminarea retrospectivă a V1 sau expected produs de ASR.
- [ ] **Deschideți development separat și apoi V2 orb.** V1 a fost văzut; nu mai este set de selecție a parametrilor. Speakeri development disjuncți, același host/audio, model/pinuri/licență și bugete declarate; apoi V2 fixat înainte de inferență, cu pragurile originale.
- [ ] **Reduceți erorile reale, fără a masca verbatim-ul.** Diagnosticul fără punctuație de margine rămâne aproximativ 38,60% clean; cu etichetele eliminate doar diagnostic, 38,17%. Nu este acceptanță și nu schimbă EN_CASE_WHITESPACE_NFC_V1. Păstrați ezitări, negații, numere și textul integral în diagnostice.
- [ ] Extindeți pilotul de apeluri adulte cu voci slabe, muzică și zgomot ne-staționar; adăugați numere apropiate, nume și negații cu criterii pe termeni critici, stabilite înainte de tuning. WER global nu poate ascunde fifteen → fifty.
- [ ] Clarificați înaintea distribuției licența fixture-ului sintetic SAPI; proveniența generatorului nu este singură drept de redistribuire. Pentru EdAcc păstrați atribuirea CC-BY-SA și hashes ale derivatelor. Overlap-ul de antrenare al modelului rămâne necunoscut.
- [ ] Repetați împreună calitatea, continuitatea și latența pe vorbitori independenți. Două perechi ritmate nu certifică toate cazurile, p95/RSS, ore de audio sau device-uri reale. Segmentele trebuie să rămână în coordonatele audio originale.
- [ ] Extindeți comparația cu oracle extern și cazurile lungi ale evaluatorului fără a depăși bugetele declarate. Folosiți [politica de performanță](../ATF_Speech_Performance.md), cu număr de cazuri/repetări și matricea pe familii explicită.

**Închidere:** referințele sunt auditate independent, candidatul trece pragurile originale per clip și corpus pe V2 orb, iar rezultatele sunt reproductibile pe familiile declarate. Smoke-ul, codul verde și o normalizare mai permisivă nu certifică recognizerul. Nu reparăm propoziții prin reguli literale.

## Diferența Sherpa observată

Cele cinci eșecuri corelate ale vechiului profil sunt închise în smoke prin Kroko și politica explicită de text nativ. Detaliile stabile sunt în [atlas](../ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy); [STREAM-02](ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil) păstrează endpointing, resurse și continuitate. Noile FAIL-uri EdAcc sunt o altă dovadă, fără a redeschide artificial vechiul defect today/to day.

Controlul tehnic verificat este arhivat în [baseline](../ATF_Test_Changes_Baseline.md). Acesta validează pilotul și auditul; nu închide gate-ul ASR roșu.
