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

- [ ] Introduceți puncte de injecție pentru pregătire, recognizer și publicare; probați orchestrarea fără proces nativ înainte de chunking.
- [ ] Extrageți execuția și publicarea numai pe responsabilități demonstrate,
  cu dependențe injectabile la test. Main rămâne compoziție; JUnit rămâne în test.
- [ ] Reevaluați muchia compile Core din POM-ul consumerului: source-ul său nu
  folosește direct Core. Eliminați dependența numai după build și comandă
  verificate; catalogul de opt module rămâne neschimbat.

Evaluarea unică, cauza primară, preview 240, refuzul overwrite și INFO
operațional sunt contracte livrate de păstrat, nu TODO-uri de implementare.
Rezultatul typed, receipt-ul și proiecțiile sunt deja separate.

**Închidere:** orchestrarea poate fi testată prin dependențe injectabile,
muchia compile este justificată sau retrasă prin probă, iar extensia pentru
fișiere lungi păstrează rezultatele/proiecțiile separate. Nu extrageți clase doar pentru a crește numărul lor.

[Audit media livrat](../../atf-test-speech/README.md#contractul-raportului) ·
[performanță](../ATF_Speech_Performance.md) · [index](README.md).

## Platforma comună — limite confirmate în J3

Probele publice J3 reconfirmă Core JSON cu trailing content și două documente
acceptate, respectiv Mock POST cu response invalid și expected gol transformat
în constrângere absentă. Acestea nu trec prin pipeline-ul Speech; profilurile
strict typed și parserul nativ au contracte proprii.

| Owner / criteriu | Prioritate /100 | Închidere necesară |
|---|---:|---|
| J0 Core / CORE-JSON-DOCUMENT-103 | 92 | document complet, politică duplicate/null, refuz înainte de dispatch și acceptanță J3 după reconciliere |
| J0 Mock / MOCK-STRICT-FIXTURE-85 | 85 | expected/response/catalog stricte și nominale; candidatul J2 nu certifică J3 |
| J0 Mock / MOCK-NUMERIC-MATCH-104 | 86 | egalitate fără narrowing, probă distinctă pe valori vecine mari |

Feedback-ul canonic este în J0: `docs/feedback/ATF_Core_Feedback.md` și
`docs/feedback/ATF_Mock_Feedback.md`. J3 urmărește consumul și acceptanța; nu
introduce parser shadow, nu schimbă C1 și nu copiază automat candidatul J2.
Observația numerică J2 nu a fost rerulată aici; primele două limite au probe
J3 proaspete în live-contract-review.log din directorul incrementului.

GOVERNANCE-02 are și două reprobe izolate: același fișier inofensiv este
refuzat în source-checkout, dar acceptat în checkout-with-target; un link
către un fișier existent cu fragment inexistent este acceptat. Niciun guard
nu a fost relaxat și niciun astfel de fișier nu este promovat.
