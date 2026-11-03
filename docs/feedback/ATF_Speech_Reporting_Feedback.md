# ATF Speech — audit și matricea rămasă

## Pe scurt

Biblioteca păstrează observațiile typed introduse în J7 pentru câmpuri, corpuri și referințe, în Extent și
fallback. Assertions folosesc evaluarea unică a textului complet; preview 240
nu schimbă verdictul. Contractele sunt în [acceptanță](../../atf-test-speech/README.md)
și [ghidul operațional](../ATF_Speech_Usage.md).

## SPEECH-AUDIT-01 — robustețe și măsurare dincolo de smoke

**Prioritate:** 85/100 = impact 37 + lacună 22 + lucrabil 19 + documentare 7.
**Owner:** compoziție în main-ul consumerului; renderer/regresii generice la J0.

- [ ] Măsurați publicarea artifactelor și flush-ul fără a le aduna peste intervale care deja le conțin. Load/decoder sunt deținute de [SPEECH-PERFORMANCE-02](ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile).
- [ ] Extindeți acoperirea numerică/logurile parțiale Whisper la toate întreruperile. Sherpa și decodorul incremental au receipt-uri terminale schema 1 cu sample-uri/timpi numerici; observația consumerului rămâne schema 3, iar receipt-ul operațional schema 2. Nu confundați schemele sau probele lor.
- [ ] Probați setup incomplet/container failure, crash și cleanup eșuat simultan. Abortul simplu și receipt persistence failure păstrează acum metadatele/cauza originală; acestea nu certifică toate combinațiile.
- [ ] Completați matricea individual/suită și renderere pentru erori de publicare, disk-full și teardown real. Nu fabricați o fază TEARDOWN goală.
- [ ] Definiți retenția/redacția operațională și accesul portabil la referințe. Un browser HTTP poate bloca file links; URI-ul complet rămâne inspectabil.
- [ ] Extindeți probele la metadatele transformărilor temporale; PTS-ul original al unui video nu este mapat din WAV.
- [ ] În `SpeechReportRun`, alegeți eticheta assertion-step după categoria
  scenariului: witness-ul E2E afișează încă „Component assertions”. Este
  compoziție J3, fără defect de verdict sau renderer J0; păstrați numele și
  structura standard pentru componentă și probați ambele categorii.

Completitudinea sumarului și inventarul auditului au acum contracte în
[atlasul de referințe](../ATF_Speech_Reference_Study.md#coverage-și-rapoarte).
Nu mai sunt ToDo-uri: 48 / 22 / 26 rămâne INCOMPLETE, iar textele integrale
arhivate au o referință locală URI/SHA, distinctă de preview-ul 240. Accesul
portabil de mai sus rămâne un criteriu separat.

**Închidere:** fiecare verdict și măsurătoare se urmăresc până la input,
configurație și expected independent, pe ramurile declarate. Un HTML existent
nu certifică singur randarea ori execuția.

[Matrice observată](../ATF_Speech_Testing.md#matricea-observată) ·
[jurnal](../ATF_Speech_Implementation_Journal.md).

## Transcript nativ peste preview — probă livrată

- EdAcc V1 a produs un transcript nativ de 527 de caractere din circa 42 s de audio integral, cu raw și final păstrate.
- Extent/fallback pe J9 au preview exact 240 și disclosure până la ultimul caracter; gate-ul WER rămâne FAIL.
- Proba închide existența acestui caz, fără a certifica ore de audio sau alinierea referinței.
- J10 este livrat de owner pentru [independența disclosure-urilor](../ATF_Reporting_J10_Verification.md); geometria și matricea erorilor rămân criterii separate.

AUDIT-01's E2E label criterion remains a source-confirmed consumer issue:
SpeechReportRun unconditionally publishes Component assertions. No real E2E
or host/device run is claimed by this audit. Preserve the existing owner and
prove category-specific labeling when implementation work resumes.

[System și index J11](../ATF_Reporting_J11_Verification.md) dețin contractele adoptate; metadata și contrastul indexului nu mai sunt ToDo-uri. Geometria Warning și matricea erorilor rămân distincte.

## Current library adoption — J18

[The J18 verification](../ATF_Reporting_J18_Verification.md) records the current
flat pair and PCM/canonical report rendering separately from acoustic ASR.
Cold-readiness and table-layout regressions remain at the J0 owner; the speech
acceptance criteria above remain independent.
