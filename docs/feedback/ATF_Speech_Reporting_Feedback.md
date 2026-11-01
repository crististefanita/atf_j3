# ATF Speech — audit și matricea rămasă

## Pe scurt

J10 păstrează observațiile typed introduse în J7 pentru câmpuri, corpuri și referințe, în Extent și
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
portabil de mai sus și System metadata la J0 rămân criterii separate.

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

Acceptanța istorică J8 din J3 a verificat un component și un E2E MP4 per renderer, cu
assertions colapsabile și raw inspectabil. Disclosure-ul API fallback este
verificat separat, inițial închis și comutabil cu Enter/Space; nu mai este
restanță. Contrastul navigării și overflow-ul badge-ului Warning rămân
observate pe artifact nou, la J0; nu se repară prin CSS local Speech.

## Transcript nativ peste preview — probă livrată

EdAcc V1 a produs un transcript nativ de 527 de caractere din circa 42 s
de audio integral, cu raw și final păstrate. Extent/fallback pe J9 au
preview exact 240 și disclosure până la ultimul caracter; gate-ul WER
rămâne FAIL. Proba închide existența acestui caz, fără a certifica ore de
audio sau alinierea referinței. J10 este livrat de owner pentru
[independența disclosure-urilor](../ATF_Reporting_J10_Verification.md);
contrastul, geometria și matricea erorilor rămân criterii separate.

## SPEECH-REPORT-METADATA-05 — common System metadata across renderers

**Priority:** 83/100 = impact 31 + gap 24 + actionable 20 + documentation 8.
**Owner:** common defaults and renderer regressions at J0; J3 owns the
reproduction against its physical delivered JAR pair, without copying Reporting.

The fresh C2/J9 `LiveCaptureSuite` reports contain the same eight categories:
two fixture PASS and six physical source failures. Browser inspection found
six System rows in Extent (Environment, Runtime, OS, Client, Reporting and
Assertion preview), but only Assertion preview in fallback. Both correctly
show the effective 240 characters. The comparison uses the combined suite
on both sides, not a file report versus a device report. Verdicts and source
evidence remain correct; this is an observed metadata asymmetry, not ASR loss.

J10 reacceptance reproduces the same six-versus-one System difference on the
identical two-case fixture class in each renderer. Its four-case source
selection per renderer keeps actual physical failures separate. J10's local
scenario-disclosure correction does not close this metadata criterion.

- [ ] Establish the renderer-neutral default System contract at the common
  bootstrap/factory boundary; distinguish required host facts from optional
  operator fields, and preserve explicit configuration overrides.
- [ ] Retain truthful effective renderer names. Do not copy Extent's label
  or insert placeholders as if a measurement existed in fallback.
- [ ] Add a permanent two-renderer regression at J0, then reaccept the
  delivered physical pair in J3 with a fresh fixture report and keyboard/
  assertion checks. A local Speech CSS or renderer override is not the fix.

**Closure:** declared common environment/configuration fields survive both
renderers with the same meanings, effective overrides and auditable values.

Reproducerea independentă J10 a holdout consumerului confirmă șase-versus-unul
pe aceeași selecție replay. Criteriul comun este înregistrat la owner ca
`REPORT-SYSTEM-METADATA-117`, în `atf_j0/docs/feedback/ATF_Reporting_Feedback.md`.
Calea ownerului este context de handoff; linkurile locale J3 rămân în workspace.
