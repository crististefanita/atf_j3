# ATF Speech — audit și matricea rămasă

## Pe scurt

J8 consumă observațiile typed introduse în J7 pentru câmpuri, corpuri și referințe, în Extent și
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
- [ ] Probați un transcript nativ lung, cu acces la final și raw complet; regresia textuală de 240/scroll nu substituie un clip acustic lung.
- [ ] Definiți retenția/redacția operațională și accesul portabil la referințe. Un browser HTTP poate bloca file links; URI-ul complet rămâne inspectabil.
- [ ] Extindeți probele la metadatele transformărilor temporale; PTS-ul original al unui video nu este mapat din WAV.

**Închidere:** fiecare verdict și măsurătoare se urmăresc până la input,
configurație și expected independent, pe ramurile declarate. Un HTML existent
nu certifică singur randarea ori execuția.

[Matrice observată](../ATF_Speech_Testing.md#matricea-observată) ·
[jurnal](../ATF_Speech_Implementation_Journal.md).

## SPEECH-REPORT-STYLE-04 — contrastul navigării fallback

**Prioritate:** 81/100 = impact 30 + lacună 24 + lucrabil 20 + documentare 7.
**Owner:** stil și regresie generică la J0 Reporting; J3 păstrează dovada consumerului.

Raportul fallback nativ nou are linkuri PASS cu fundal `rgb(156, 204, 101)`,
text alb și subtitlu `rgb(145, 163, 191)`. Browserul confirmă contrastul vizual
slab al navigării, deși valorile, verdictul și expandarea tabelului sunt corecte.
Nu este un defect ASR și nu se repară printr-un override speech peste renderer.

- [ ] Separați starea PASS de fundalul întregului link; verificați contrastul
  pentru nume, clasă, durată, selecție și focus, în ambele teme disponibile.
- [ ] Păstrați statusul identificabil și fără culoare; proba permanentă și
  corecția CSS aparțin J0, fără copierea harness-ului în J3.
- [ ] Revalidați perechea binară la consumer după livrare, pe raport nou,
  inclusiv tastatura și assertions colapsabile. Nu declarați toate rapoartele
  validate numai din existența HTML-ului.

**Închidere:** textul navigării este lizibil în stările declarate, cu dovadă
vizuală și regresie la owner; J3 nu cere o versiune nouă doar pentru acest feedback.

J8 este reacceptat în J3: un component și un E2E MP4 per renderer, cu
assertions colapsabile și raw inspectabil. Disclosure-ul API fallback este
verificat separat, inițial închis și comutabil cu Enter/Space; nu mai este
restanță. Contrastul navigării și overflow-ul badge-ului Warning rămân
observate pe artifact nou, la J0; nu se repară prin CSS local Speech.
