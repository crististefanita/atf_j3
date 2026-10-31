# ATF Speech — guvernanță și responsabilități

## Pe scurt

Catalogul și ownership-ul sunt sănătoase; nu propunem module suplimentare.
Acest feedback deține lipsurile de guvernanță și compoziție. Contractele de
configurație, WER și metadate sunt în README-urile ownerilor.

## SPEECH-GOVERNANCE-02 — un guard verde trebuie să aibă un scope precis

**Prioritate:** 84/100 = impact 34 + lacună 24 + lucrabil 18 + documentare 8.
**Owner:** `atf-tests`; regulile neutre refolosibile se evaluează la J0.

`SpeechWorkspaceGovernanceTest` verifică existența fișierelor legate, nu
fragmentele Markdown, structura tabelelor sau fidelitatea afirmațiilor. Un
tabel media despărțit printr-o linie goală a trecut. Guard-ul de assertions
caută importul JUnit, fără să dovedească existența unor comparații auditabile
pentru fiecare metodă. Cele șapte verificări actuale rămân valabile în scope-ul lor.

O probă negativă suplimentară a reprodus un bypass al inventarului: același
`foreign.bin` este refuzat sub `src/main/resources/diagnostic-audio`, dar
acceptat sub `src/main/resources/diagnostic-target-audio`. Filtrul verifică
substring-ul `target` pe calea absolută, nu directorul generat al modulului.
Un checkout cu `target` în nume poate ocoli întregul control. Probele au folosit
numai bytes inofensivi în TMP, retrași după rulare; nu a fost livrat un binar.

- [ ] Adăugați probe negative pentru ancoră inexistentă, tabel desprins,
  `<details>` neînchis și metadate declarate disponibile dar nepublicate.
- [ ] Protejați auditul metodelor component/E2E prin cazuri executate și API-uri
  publice; evitarea unui import nu constituie singură dovada auditului.
- [ ] Legați contractele profilului, limitele și selecțiile la teste de
  comportament. Nu transformați fiecare propoziție în regex care o copiază.
- [ ] Documentați domeniul fiecărui guard și refuzați falsul PASS; păstrați
  unit-urile obișnuite și cele opt module. Nu importați harness-ul Reporting în J3.
- [ ] Excludeți output-ul după segmente relative și rădăcini generate declarate,
  nu substring-uri ale căii absolute. Probați un model sub `target-audio` și
  un checkout cu `target` în nume; ambele trebuie controlate, iar output-ul
  Maven legitim rămâne exclus. Aplicați aceeași regulă inventarului de README-uri.

**Închidere:** probele negative eșuează din cauza regulii vizate, documentele
corecte trec, iar contractele de audit sunt protejate prin comportament.

## SPEECH-OOP-02 — separați noile motive de schimbare înainte de chunking

**Prioritate:** 82/100 = impact 32 + lacună 24 + lucrabil 18 + documentare 8.
**Owner:** pipeline/receipt în `atf-speech/src/main`; proiecție în main-ul consumerului.

`SpeechTranscriptionCommand.execute` compune parsing, configurare, media,
recognizer, receipt, publicare și consolă. Proiecția și persistența sunt acum separate de starea `SpeechObservation`.
Pregătirea typed se observă fără ASR. Orchestrarea comenzii rămâne boundary-ul
de refactorizat înainte de segmentare, fără un context universal.

- [ ] Păstrați rezultatul/receipt-ul typed și proiecțiile separate la integrarea chunking-ului; probați dependențele injectabile pentru orchestrare.
- [ ] Extrageți execuția și publicarea numai pe responsabilități demonstrate,
  cu dependențe injectabile la test. Main rămâne compoziție; JUnit rămâne în test.
- [ ] Reevaluați muchia compile Core din POM-ul consumerului: source-ul său nu
  folosește direct Core. Eliminați dependența numai după build și comandă
  verificate; catalogul de opt module rămâne neschimbat.
- [ ] Păstrați evaluarea unică, cauza primară, preview 240, refuzul overwrite
  și INFO operațional. Folosiți aceleași rezultate pentru comandă și audit.

**Închidere:** orchestrarea poate fi testată prin dependențe injectabile,
muchia compile este justificată sau retrasă prin probă, iar extensia pentru
fișiere lungi păstrează rezultatele/proiecțiile separate. Nu extrageți clase doar pentru a crește numărul lor.

[Audit media livrat](../../atf-test-speech/README.md#contractul-raportului) ·
[performanță](../ATF_Speech_Performance.md) · [index](README.md).
