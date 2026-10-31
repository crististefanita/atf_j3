# ATF Speech — audit și matricea rămasă

## Pe scurt

J7 publică observații typed pentru câmpuri, corpuri și referințe, în Extent și
fallback. Assertions folosesc evaluarea unică a textului complet; preview 240
nu schimbă verdictul. Contractele sunt în [acceptanță](../../atf-test-speech/README.md)
și [ghidul operațional](../ATF_Speech_Usage.md).

## SPEECH-AUDIT-01 — robustețe și măsurare dincolo de smoke

**Prioritate:** 85/100 = impact 37 + lacună 22 + lucrabil 19 + documentare 7.
**Owner:** compoziție în main-ul consumerului; renderer/regresii generice la J0.

- [ ] Măsurați publicarea artifactelor și flush-ul fără a le aduna peste intervale care deja le conțin. Load/decoder sunt deținute de [SPEECH-PERFORMANCE-02](ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile).
- [ ] Extindeți receipt-ul versionat 2 la intervale numerice și stdout/stderr parțiale pentru timeout/output limit; succesul și refuzurile terminale sunt auditabile, dar nu toate întreruperile au loguri complete.
- [ ] Probați setup incomplet/container failure, crash și cleanup eșuat simultan. Abortul simplu și receipt persistence failure păstrează acum metadatele/cauza originală; acestea nu certifică toate combinațiile.
- [ ] Completați matricea individual/suită și renderere pentru erori de publicare, disk-full și teardown real. Nu fabricați o fază TEARDOWN goală.
- [ ] Probați un transcript nativ lung, cu acces la final și raw complet; regresia textuală de 240/scroll nu substituie un clip acustic lung.
- [ ] Definiți retenția/redacția operațională și accesul portabil la referințe. Un browser HTTP poate bloca file links; URI-ul complet rămâne inspectabil.
- [ ] Extindeți probele la metadatele transformărilor temporale; PTS-ul original al unui video nu este mapat din WAV.

**Închidere:** fiecare verdict și măsurătoare se urmăresc până la input,
configurație și expected independent, pe ramurile declarate. Un HTML existent
nu certifică singur randarea ori execuția.

[Matrice observată](../ATF_Speech_Testing.md#matricea-observată) ·
[jurnal](../ATF_Speech_Implementation_Journal.md).

## SPEECH-MEDIA-AUDIT-03 — conversie reușită cu dovezi complete

**Prioritate:** 92/100 = impact 38 + lacună 26 + lucrabil 20 + documentare 8.
**Owner:** compoziția observației în `atf-test-speech/src/main`; teste în test.

La `MediaFileComponentTest`, cele trei conversii reușite au assertions cu
hash-uri, dar observația publică doar categoria/sursa și „not recorded by
this invocation”. `recordPreparation` cere un rezultat ASR anterior, deci
nu poate exprima pregătirea independentă. Verificarea duratei publică
`true/true`, fără frame-uri, delta sau toleranța numerică 2048. Receipt-ul
există pe disc, dar nu este corelat din observația acestor scenarii.

- [ ] Permiteți o observație typed de pregătire fără ASR: source/canonical,
  SHA-uri, format, frame-uri, durată, FFmpeg pin, timpi și URI receipt.
- [ ] Publicați valorile numerice ale frame-urilor și toleranței, plus verdictul
  deja calculat. Nu fabricați un Transcript ori PASS pentru a afișa metadate.
- [ ] Probați individual/suită, două invocări distincte, Extent/fallback și
  eșec de receipt; păstrați preview 240, colapsarea standard și cauza originală.

**Închidere:** raportul permite urmărirea conversiei reușite până la sursă,
politică și output complet. API-ul J7 este suficient; nu cereți un JAR nou
sau mutarea logicii speech în renderer pentru această corecție de adaptor.
