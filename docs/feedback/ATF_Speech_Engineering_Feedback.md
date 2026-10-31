# ATF Speech — guvernanță și responsabilități

## Pe scurt

Catalogul și ownership-ul sunt sănătoase; nu propunem module suplimentare.
Acest feedback deține lipsurile de guvernanță și compoziție. Bug-urile de
configurație, WER și metadate au ownerii lor, nu sunt duplicate aici.

## SPEECH-GOVERNANCE-02 — un guard verde trebuie să aibă un scope precis

**Prioritate:** 84/100 = impact 34 + lacună 24 + lucrabil 18 + documentare 8.
**Owner:** `atf-tests`; regulile neutre refolosibile se evaluează la J0.

`SpeechWorkspaceGovernanceTest` verifică existența fișierelor legate, nu
fragmentele Markdown, structura tabelelor sau fidelitatea afirmațiilor. Un
tabel media despărțit printr-o linie goală a trecut. Guard-ul de assertions
caută importul JUnit, fără să dovedească existența unor comparații auditabile
pentru fiecare metodă. Cele șapte verificări actuale rămân valabile în scope-ul lor.

- [ ] Adăugați probe negative pentru ancoră inexistentă, tabel desprins,
  `<details>` neînchis și metadate declarate disponibile dar nepublicate.
- [ ] Protejați auditul metodelor component/E2E prin cazuri executate și API-uri
  publice; evitarea unui import nu constituie singură dovada auditului.
- [ ] Legați contractele profilului, limitele și selecțiile la teste de
  comportament. Nu transformați fiecare propoziție în regex care o copiază.
- [ ] Documentați domeniul fiecărui guard și refuzați falsul PASS; păstrați
  unit-urile obișnuite și cele opt module. Nu importați harness-ul Reporting în J3.

**Închidere:** probele negative eșuează din cauza regulii vizate, documentele
corecte trec, iar contractele de audit sunt protejate prin comportament.

## SPEECH-OOP-02 — separați noile motive de schimbare înainte de chunking

**Prioritate:** 82/100 = impact 32 + lacună 24 + lucrabil 18 + documentare 8.
**Owner:** pipeline/receipt în `atf-speech/src/main`; proiecție în main-ul consumerului.

`SpeechTranscriptionCommand.execute` compune parsing, configurare, media,
recognizer, receipt, publicare și consolă. `SpeechObservation` compune starea,
serializarea receipt-ului, hashing-ul și modelul Reporting. Ordinea este încă
vizibilă, dar adăugarea segmentării în aceleași metode ar reuni motive distincte
de schimbare. `recordPreparation` cere acum un rezultat ASR, deși conversia
fără ASR este un boundary legitim.

- [ ] Introduceți un rezultat/receipt typed pentru pregătire și unul pentru
  recunoaștere, plus proiecții independente; evitați o clasă universală de context.
- [ ] Extrageți execuția și publicarea numai pe responsabilități demonstrate,
  cu dependențe injectabile la test. Main rămâne compoziție; JUnit rămâne în test.
- [ ] Reevaluați muchia compile Core din POM-ul consumerului: source-ul său nu
  folosește direct Core. Eliminați dependența numai după build și comandă
  verificate; catalogul de opt module rămâne neschimbat.
- [ ] Păstrați evaluarea unică, cauza primară, preview 240, refuzul overwrite
  și INFO operațional. Folosiți aceleași rezultate pentru comandă și audit.

**Închidere:** pregătirea se auditează independent, etapa poate fi testată la
boundary-ul ei, iar extensia pentru fișiere lungi nu adaugă stare de renderer
în produs. Nu extrageți clase doar pentru a crește numărul lor.

[Audit media](ATF_Speech_Reporting_Feedback.md#speech-media-audit-03--conversie-reușită-cu-dovezi-complete) ·
[performanță](../ATF_Speech_Performance.md) · [index](README.md).
