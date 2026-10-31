# ATF Speech — jurnal de implementare și reconciliere

## Pe scurt

Jurnalul păstrează deciziile și probele incrementelor. Contractele stabile
aparțin README-urilor ownerilor; lacunele active aparțin
[feedback-ului](feedback/README.md). Niciun PASS de fixture nu închide ASR-ul real.

## 2026-10-31 — fișier real, proces nativ și colecție component

| Boundary | Schimbare / dovadă | Stare |
|---|---|---|
| surse | staging TMP propriu, baseline live și sync hash pentru cele 296 de fișiere comune | verificat înainte de promovare |
| runtime | pachet oficial b5454 / 1.9.5 și base.en fixate prin SHA-256; scriptul a fost executat într-o cale cu spații | pregătire verificată |
| fișier | WAV strict, limite, snapshot mărginit și hash | unit/component |
| engine | argumente fără shell, configurație strictă, version probe, proces, parser JSON și evidence | implementat |
| lifecycle | stdout/stderr concurente, output limit, timeout și interrupt cu un proces copil real | unit |
| corpus | JFK 11 s, SAPI 4,47 s și tăcere 2 s; expected și praguri fixate înainte de inferență | smoke, fără holdout |
| calitate | cele două fișiere cu vorbire au fost transcrise exact | WER 0 pe fiecare |
| tăcere | motorul produce [BLANK_AUDIO], 0–10000 ms pentru un input de 2000 ms; parserul refuză | E2E ERROR/FAIL; SPEECH-SILENCE-01 deschis |
| audit negativ | referință deliberat greșită produce FAIL; refuzul JSON invalid are componentă separată | fără transformarea bug-ului acustic în PASS |
| abort controlat | diagnosticul SKIP folosește EXECUTION_ABORTED; controlul nu devine FAIL sau PASS | probă individuală Extent/fallback |
| Reporting | component/E2E, individual/suite, Extent/fallback, câte un HTML per owner | matrice explicită în ghidul de testare |
| audit TAB | comparație de transcript vizibilă, expand/collapse cu tastatura, scroll până la ultimul rând, două celule de exact 240 și corelare Fails → diagnostic | verificate pe artifacte noi Extent/fallback |

Cele 77 de execuții deterministe ale incrementului au trecut, inclusiv zece repetări ale regresiei de cleanup.
Cazurile native se raportează separat: E2E-ul complet are două PASS și un
ERROR/FAIL; proba de referință greșită trebuie să fie FAIL.
Modelul, executabilele, logurile și rapoartele rămân în TMP.

<details>
<summary><strong>Decizii și limite care nu trebuie pierdute</strong></summary>

- `base.en` a fost ales ca profil de integrare CPU înaintea rulării; nu înlocuiește benchmark-ul `small.en` / Distil / alte motoare.
- Tăcerea nu este ascunsă prin filtrarea textului sau ajustarea timestamp-urilor.
- Guard-ul de refuz verde demonstrează contractul parserului, nu un transcript corect pentru tăcere.
- Auditul TAB a arătat că `Phase.detail` este context intern J6, nu evidence public. Comparația transcrierii folosește acum assertion-step, cu verdictul `TranscriptAssessment` calculat o singură dată; observațiile complete sunt în `acceptance-observation.json` extern.
- Cerința unui canal public non-transport a fost ridicată și la owner, în `atf_j0/docs/feedback/ATF_Reporting_Feedback.md`, sub REPORT-PUBLIC-API-43. Nu se modifică J6 și nu se fabrică request-uri HTTP.
- Cleanup-ul copiilor observați este probat; containment-ul copiilor detașați foarte rapid rămâne deschis.
- O repetare a surprins o cursă Windows la cleanup după output overflow: procesul era raportat mort, dar CWD rămânea blocat. Se așteaptă explicit terminarea și drain-urile; regresia repetă de zece ori și verifică eliberarea directorului înainte de return.
- Timed waitFor din JDK-ul Windows poate întoarce la publicarea exit-code-ului; verificarea sursei JDK locale și regresia au cerut un wait nativ netemporizat, executat pe virtual thread cu așteptare bounded a callerului. Prima încercare cu timed wait nu a închis cursa.
- Sync-ul periodic a reconciliat trei fișiere Core din J0: POM independent și două clase de teste cu deadline determinist. Cele 15 cazuri Core afectate au trecut; sursa production Core este neschimbată.
- Numărul modulelor rămâne opt, iar Reporting J6 și proveniența sa istorică rămân neschimbate.
- O eroare de cale a staging-ului a creat opt fișiere într-un director nou din demo2; au fost mutate în TMP și directoarele eliminate numai după verificarea că erau goale.
- Audio-ul de test este inclus în source; capturile și transcripturile operaționale rămân externe.
- Guvernanța verifică folosirea API-urilor de assertion auditat în component/E2E/probe; assertion-urile JUnit simple rămân permise în unit tests. Refuzurile WAV folosesc și ele assertThrows auditat.

</details>

## Increment 2026-10-31 — VAD, observations J7 și comandă operațională

Acest increment înlocuiește starea roșie descrisă mai sus; secțiunea anterioară
rămâne istorică. Scope-ul este EN/local, exact opt module, preview 240 și build
în TMP. Nu au fost pornite microfonul ori un SUT web/broker.

| Zonă | Schimbare și probă |
|---|---|
| lipsa vorbirii | Silero VAD 6.2.0 pin-uit; tăcere/zgomot fără cuvinte ori segmente; voce / 8 și pauze păstrează pragurile originale |
| protocol | schema Whisper 2, VAD obligatoriu; cuantizare nativă 10 ms, upper bound ceil; JSON invalid rămâne refuzat, fără clamp/regex |
| corpus | 6 WAV-uri fixate înaintea inferenței; JFK S/D/I 2/0/0, promptul sintetic 1/0/0; fără normalizarea punctuației ca să producem WER zero |
| Reporting | observations INFO la J0; publicare typed de câmpuri/corp/artifact, redacție/escaping, glyph propriu și handler de scroll pentru corp |
| metadate consumer | origine, hash-uri, VAD, segmente, timpi, run ID și URI complete; receipt v2; setup-only abort și cauza originală păstrată la receipt IO failure |
| media | FFmpeg 8.1.2 pin-uit, primul track audio, downmix/resampling explicit; originalul și PCM-ul au identități distincte; fără clipping ascuns |
| operațional | comandă în Speech, port neutru pentru report; adaptorul opțional în main-ul consumerului; TXT lângă sursă, JSON/Extent INFO opționale |
| Unicode Windows | proba reală a găsit pierdere în argv și apoi în stdout; cererea este JSON UTF-8, iar stdout/stderr sunt UTF-8 explicite; regresie cu charset legacy |
| captură viitoare | frame-uri imutabile, port, replay bounded și buffer cu gap/duplicate/overflow explicite; fără device ori ASR streaming implementat |

### Dovezi executate

- 52 native Reporting, 11 regresii de compoziție/browser și gate fizic Extent/fallback.
- Două JAR-uri curate identice; simboluri 4193 → 4267, zero eliminări.
- J1 și J2 au acceptanțe distincte pe J7; Source/harness nu intră în consumerii live.
- J3: 25 PASS nominale în Extent și 25 în fallback; separat 1 FAIL deliberat și 1 SKIP per renderer, fără ERROR neașteptat.
- Comanda reală procesează MP4 derivat din corpus, cu spații/diacritice/CJK; produce TXT implicit și explicit, JSON și Extent operațional. Console paths rămân Unicode.
- Unit-urile noi verifică replay fără pierderi, output collisions, config și consola UTF-8; probele de guvernanță păstrează opt module și separarea ownerilor.

`tes1.mp4` este contextul furnizat de utilizator. Nu pretindem că acel fișier
privat a fost rerulat; expected-ul probelor este textul proiectului, fixat înaintea ASR.
Timpii reprezintă profilul cold local, fără un SLA ori o măsurare generală a acurateții.
PTS/edit lists/delays din video nu sunt mapate înapoi din timeline-ul WAV.

### Ownership și sincronizare

J0 deține API/renderer/regresii; Speech deține conversia, procesul, VAD/ASR,
calitatea și comanda; consumerul păstrează adaptorul Reporting și JUnit separat.
Nu s-au adăugat module. J3 păstrează Core sursă în catalogul cerut; adoptarea
Core C1 în J1/J2 nu mută automat acest deployment.

Baseline-urile și hash-urile se revalidează înaintea promovării selective prin
AtfPromotionGuard. Modificările Setup concurente din J2 sunt în afara planului.
Vechile perechi J6 sunt păstrate ca backup extern, iar proveniența lor rămâne
obiect istoric. Rapoartele, nativele, modelele, cache-urile și capturile nu se promovează.

Root-ul dovezilor acestui increment: `C:/Users/Cristi/AppData/Local/Temp/atf-j3-vad-evidence-6884be5629984187bd11bdd73d390213`.
Logurile finale `review-extent.log` / `review-fallback.log` și controalele
`review-negative-extent.log` / `review-negative-fallback.log` sunt separate.
`binary-gate-final-proof.log` și `operation-delivery-proof.log` păstrează probele
pe hash-ul final J7. Screenshot-urile `final-extent-audit.png` și
`final-fallback-audit.png` sunt în același TMP.

Auditul manual a găsit un selector Extent care ascundea observația interioară
la inițializare; Expand all o făcea din nou vizibilă și masca defectul.
Selectorul clasifică acum numai card-urile de navigare. Regresia deschide
individual scenariu → fază → node → evidence, verifică glyph-ul local,
tastatura și scroll-ul până la capăt. Cele 11 cazuri trec în
`manual-disclosure-proof.log`.

Cerința nouă LONGFILE-01 / SPEECH-LONGFILE-01 a fost adăugată din feedback-ul
utilizatorului: fără plafon arbitrar al duratei, cu plan adaptiv pe resurse,
segmentare fără pierderi și comparație măsurată a strategiilor. Limitele actuale
1800 s / 64 MB și timeout-urile sunt documentate ca lacune deschise, fără a
pretinde că streaming-ul ori segmentarea sunt deja implementate.


### Închiderea promovării J7

Promovarea selectivă a livrat 121 de fișiere aprobate în J0/J1/J2/J3 prin
guard-ul Core, cu backup extern și verificare de hash. J1/J2 păstrează Core C1;
J3 păstrează catalogul de opt module și Core sursă. Cele trei perechi J6 au
fost retrase în backup, fără schimbarea obiectelor lor istorice de proveniență.

Guard-ul a oprit J2 când registrul live s-a modificat după preflight. Controlul
J7 a fost reaplicat peste registrul nou, păstrând VALIDATION-STRICT-93 și
EVT-IDENTITY-94. Alte 30 de fișiere concurente au fost recitite în staging;
cele 3 componente și 14 verificări J2 au trecut pe acest snapshot în
`j2-reconciled-final-adoption.log`. Nu au fost copiate sursele Reporting ori
harness-ul în consumeri și nu a fost modificat Git-ul live.

`verified-controls-j0.log` / `verified-controls-j1.log` și proba J2 verifică
controalele VERIFIED și linkurile. `j3-final-documentation-governance.log`
verifică catalogul, integritatea J7, corpusul și linkurile J3. Cele 376 de
intrări J3 de cod, configurare și distribuție corespund copiei executate;
artefactele de build și rapoartele rămân în TMP.

LONGFILE-01 rămâne deschis: profilul generat are încă 120 s audio / 8.000.000
bytes / timeout 120 s, iar constructorul are plafoane maxime 1800 s / 64 MB.
Nu a fost implementată segmentarea adaptivă ori captura fizică a microfonului.

## Revizie 2026-10-31 — fidelitate, performanță și feedback

Revizia a inventariat 407 fișiere J3 și a comparat sursa celor cinci module
comune cu J0: codul/testele coincid; README-ul intern Security există numai
la owner și nu este copiat cu linkuri de atlas străine. Catalogul rămâne opt.

Rularea implicită nouă are 559 cazuri raportate: 553 PASS și 6 SKIP opt-in,
fără FAIL/ERROR. Separat, 6 componente media și 6 E2E audio trec. Probe externe
au reprodus coerciții/documente suplimentare în profiluri, fals PASS în
Validation și refuz WER pentru texte identice de 2001 cuvinte. Profilarea WER
măsoară alocări cumulative, nu peak RSS sau un benchmark p95.

Raportul media nou a fost inspectat manual: assertions se expandează, dar
observația conversiei reușite nu publică receipt/frame-uri. MEDIA-AUDIT-03
rămâne la adaptorul J3, nu cere alt JAR. VALIDATION-STRICT-93 are owner J0 și
candidat J2 de reconciliat; în această revizie nu este declarat reparat.

Contractele livrate SILENCE-01, EVIDENCE-02, UX-01 și replay-ul PCM sunt în
README-urile ownerilor. Detaliile închise au fost scoase din feedback-ul
activ, UX-02 păstrează numai distribuția/publicarea, iar criteriile viitoare
mic/Python sunt distincte de defectele fluxului pe fișiere. Niciun fișier cu
lacune rămase nu a fost eliminat și niciun test-gate nu a fost relaxat.

Metodologia de performanță este documentație stabilă; notele comparative și
măsurătorile acestei revizii rămân artifacte externe. Dovezi: `default-tests.log`,
`native-media-review.log`, `reassessment-probes.json`, `validation-probes.json`,
`common-owner-comparison.json` și `media-observation-gap.png` în
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-reassessment-e7807149a301410383bd44f6fdb03a5c`.

## Revizie 2026-10-31 — comparație externă pentru audio în timp real

Snapshot-ul nou este `cc70d07`; concluziile din prima secțiune despre tăcerea
roșie nu au fost redeschise. Profilul VAD actual a fost rerulat. Schimbările
livrate de această revizie sunt numai documentație și feedback; harness-urile
de explorare, modelele, binarele, corpusul extern și output-urile rămân în TMP.

### Dovezi și numărătoare

- Selecția deterministă finală: 59 unit, 10 componente și 7 verificări de
  guvernanță, toate PASS. Prima execuție izolată găsise dependența linkului
  de un fișier J0 alăturat; indexul păstrează acum calea/ID-ul ownerului ca
  referință de context, fără dependență fizică pentru build J3.
- Native J3 actual: 6 E2E audio și 2 componente non-speech în fiecare renderer,
  toate PASS; 16 execuții, fără relaxarea pragurilor.
- Controale native explicite în fiecare renderer: 1 FAIL de referință
  deliberat greșită, 1 SKIP controlat, zero ERROR și exit Maven 1. Selecția
  inițială fără flag-ul native a produs două SKIP, exit 0; nu a fost numărată
  ca probă negativă ASR. Comanda completă este acum în ghidul de testare.
- LibriSpeech: 12 înregistrări, patru vorbitori, 85,125 s, 210 cuvinte;
  câte trei rânduri de la offset 0 și 500 din test clean/other. Manifestul,
  referințele și hash-urile au fost fixate înaintea ASR. Este development
  diagnostic, nu holdout de antrenare sau corpus reprezentativ.
- Baza J3: 12 inferențe reale, 38 erori sub politica originală și 13 sub
  politica lexicală diagnostică separată. JiWER 4.0.0 a confirmat distanța
  integrală J3; nicio politică de producție nu a fost modificată.
- Nemotron: 54 sesiuni accelerate (18 intrări × 3 repetări) și 7 replay-uri
  ritmate, prin server local persistent. Cele 12 clipuri externe au 8 erori
  lexicale în fiecare repetare; textul greșit `Concord → common cord` rămâne vizibil.
- sherpa: 54 decodări CLI în batch, apoi 54 sesiuni Java/JNI seriale și 7
  replay-uri ritmate. Cele 12 clipuri externe au 10 erori lexicale în fiecare
  repetare; `today → to day` rămâne eroare în probele sintetice.

Rezultatele de calitate nu sunt numărate drept PASS JUnit ori acceptanță ASR
generală. Timpii CLI sherpa se suprapun din cauza batch-ului; nu au fost
însumați ca timpi seriali. Controlul NeMo `batching=false` a eșuat fără final,
prin timeout keepalive; cauza runtime/protocol nu este izolată. Două încercări
de harness au avut erori proprii de cale, păstrate separat, fără a fi numărate
ca defecte ale motorului sau execuții finalizate.

### Compromisul observat

Modelul sherpa încărcat o dată a avut RTF agregat 0,102–0,118 pentru cele
85,125 s externe. În cele șapte replay-uri ritmate, finalul a venit la
0,082–0,150 s după momentul disponibilității ultimului sample; primul partial
non-empty pentru clipurile publice a apărut la 1,040–1,395 s de la început.
Aceste intervale includ politicile declarate de padding; nu sunt un SLA/p95.

La NeMo, finalul a întârziat 1,12–6,50 s față de audio în aceleași șapte
tipuri de replay. Numai timpul după commit, 0,719–4,578 s, ar fi subestimat
întârzierea deja acumulată la trimitere. RSS-ul arborelui serverului a avut
un maxim eșantionat de 994.648.064 bytes; intervalul de sampling a fost 20 ms,
deci nu este un peak garantat sau memoria JVM a comparatorului.

Host: Windows VM, patru procesoare logice vizibile, aproximativ 8 GiB RAM;
CPU/patru fire, o sesiune serială. Activitatea hostului nu a fost izolată.
Referințele sunt aceleași, dar modelele, cuantizarea, VAD-ul, protocolul,
padding-ul și costul load/integritate diferă și sunt declarate. Nu este o
comparație izolată între două runtime-uri ale aceluiași checkpoint.

### Proveniență și continuitate

| Artifact candidat | Pin verificat |
|---|---|
| NeMo-Speech.cpp Windows CPU | 0.2.0; arhivă SHA-256 `82c80451086e86194aba9af19f800da77cd66d1c28d993d0efceffd6cdb49bb8` |
| Nemotron EN Q8_0 | revision `ebe59e5a817142986528bbbee5dba8db7b38ed50`; SHA-256 `d9a01898d2a611c8764e23a1c2f45e70bbd5a425dc4de93692ac951dd603812d` |
| sherpa Windows Release | 1.13.5; arhivă SHA-256 `4687600d9c5fbedd400db31a61424e0c2821a949f424e4a3b1a0d847daae8e7c` |
| Zipformer EN INT8 left-64 | revision `672fbf1b30579d6585301139bb363f42a0ad4a24`; SHA-uri distincte pentru encoder/decoder/joiner și tokens |
| LibriSpeech ASR mirror | revision `71cacbfb7e2354c4226d01e70d77d5fca3d04ba1`; CC BY 4.0; original FLAC și PCM au SHA-uri distincte |

Java/JNI sherpa a folosit perechea oficială JVM/native 1.13.5, cu ambele
hash-uri verificate înainte de lansare. Python a fost folosit numai în
harness-uri externe și pentru JiWER/WebSocket/măsurare, cu pachete într-un
director TMP propriu; nu a fost adăugat runtime Python în J3.

Root-ul dovezilor este
`C:/Users/Cristi/AppData/Local/Temp/j3-realtime-5645ac678046`.
`corpus/manifest.json`, `audit/*acquisition.json`, comenzile, versiunile și
hash-urile pachetelor păstrează intrările. `whisper-development.json`,
`nemotron-development.json`, `sherpa-jni-development.json`, rezumatele și
evenimentele brute păstrează fiecare rezultat; lipsa unui artifact nu se
interpretează ca succes. `nemo-no-batch-control-v2.log` păstrează refuzul.

Browserul a deschis manual scenariu → TEST BODY → evidence → disclosure
interior în Extent, fără Expand all, apoi comparația WER. În fallback,
Enter a expandat tabelul cu expected/actual/verdict; preview 240 este vizibil
în Overview/System. A fost observat contrastul slab al linkurilor PASS,
înregistrat la ownerul J0 prin STYLE-04, fără modificarea JAR-ului J7.
Componenta PCM are TEST BODY și assertions inițial colapsate; expandarea
manuală arată și ultimul rând de proveniență. Controlul nativ negativ fallback
afișează 0 PASS / 1 FAIL în Overview și ambele cauze în Fails, cu transcriptul real.

Guvernanța a refuzat un `foreign.bin` inofensiv sub `diagnostic-audio`, dar
l-a acceptat sub `diagnostic-target-audio`: aceeași probă, exit 1 versus 0.
Fișierele de probă au fost eliminate numai din stage-ul propriu. Defectul
filtrului substring rămâne explicit în GOVERNANCE-02; testul nominal verde
nu îl închide. Nu a fost activat microfonul și nu a fost transcris un video YouTube.

[Decizia pentru timp real](ATF_Speech_Streaming_Decision.md) recomandă sherpa
ca următorul prototip CPU, condiționat de sesiune, formatare și acceptanță.
Niciun default, expected sau prag nu a fost schimbat. STREAM-02, corpusul
reprezentativ și device-ul fizic rămân deschise, cu responsabilități distincte.

## Increment 2026-10-31 — Validation, profiluri stricte, audit media și WER

Corecțiile au fost implementate în TMP și reconciliate cu modificările live.
Catalogul J3 rămâne de opt module; Core C1 și Reporting J7 ale consumerilor
binari păstrează exact bytes existenți. Nu a fost activat microfonul.

| Owner | Comportament livrat și probă |
|---|---|
| Validation / J0 | document JSON complet, duplicate refuzate, missing/null/invalid distincte; preflight de schemă în toate ramurile; const nesuportat produce refuz explicit |
| Scalar comun / J0 | corecția concurentă J2 a fost adoptată cu helper comun pentru ambele reguli; containerele nu devin șir gol, iar JSON-ul lor rămâne diagnostic vizibil |
| Configurație / Speech | un singur snapshot bounded 65.536 bytes, fără document suplimentar, coerciții, duplicate, unknown ori null/missing obligatoriu; ambele profiluri probate fără runtime |
| Media / Speech | PreparationEvidence și conversion.json schema 2, inclusiv WAV canonic fără tool/ASR; frame-uri/bytes numerice, hash-uri și timing înaintea receipt-ului |
| Audit / consumer main | observație independentă de ASR, proiecție și store separate, receipt schema 3, fără Transcript/quality PASS fictiv; referințele persistă după închiderea testului |
| Kit / J0 | toleranța double cu mesaj păstrează expected ± delta și actual numeric; JUnit se execută o dată, cu verdictul/cauza originală și preview 240 |
| WER / Speech | fast paths exacte, două rânduri primitive, AlignmentBudget explicit; 3969 perechi comparate cu matrice/backtracking independent, fără schimbarea normalizării ori tie-break-ului |

Subsetul comun final are **134 cazuri per deployment** J0/J1/J2/J3:
18 de prezență, 73 de schemă și 43 de egalitate scalară. Acceptanța publică
produce **28 HTML-uri per deployment**, Extent/fallback, cu verificarea
rândurilor/verdicturilor și mutații de artifact; total 112 HTML-uri API sintetice.

Matricea Speech are **26 PASS per renderer**, în cinci HTML-uri: componentă
deterministă în trei clase, media reală fără ASR, două controale silence,
șase E2E audio și un E2E media. Separat, fiecare renderer păstrează exact
**1 FAIL + 1 SKIP, zero ERROR**, cu exit Maven non-zero deliberat.

Rularea implicită dinaintea ultimei reconcilieri scalare are 666 cazuri,
660 PASS și șase SKIP opt-in. După reconciliere au fost reexecutate contractele
Validation în toate deployment-urile și guvernanța aferentă; matricea Speech
nu este confundată cu aceste probe sintetice API.

Browserul a verificat scenariu → TEST BODY → evidence → disclosure interior,
assertions numerice, Space/Enter și End până la ultimul rând. WAV-ul canonic
arată PT0S pentru conversie și preparation only, cu aceeași identitate;
MP4 arată 71680 frame-uri față de 71520 ± 2048; cele 231 de referințe raw
distincte ale matricei nominale există după close, inclusiv fixture-ul persistent.

Comanda MP4 cu spații/diacritice/CJK a produs TXT lângă input, JSON schema 2
și Extent INFO, fără WER inventat. Cererea UTF-8 folosește protocolul real al
launcherului; lansarea directă cu argumente Unicode prin code page Windows
a fost refuzată și este păstrată ca diagnostic separat, fără a modifica inputul.

La 2000 × 2000 cuvinte modificate, proba cu trei repetări a măsurat
333048–333104 bytes alocați pe thread, față de aproximativ 112,4 MB în proba
anterioară. Acestea sunt alocări cumulative, nu peak RSS sau p95/SLA;
nu extrapolăm latența ASR din această optimizare a evaluatorului.

Sincronizarea a păstrat documentația streaming, contrastul fallback și defectul
inventarului bazat pe substring target. J2 păstrează controalele istorice la
baza lor; reconcilierea HEAD-ului actual are control separat, fără rebazare
automată. Patru pin-uri curente de source J2 sunt actualizate cu SHA-urile
anterioare păstrate într-o nouă înregistrare de reconciliere.

Prima rulare generală a observat un FAIL la anularea future-ului în proba
Core cu deadline 10 ms; întreaga rulare Core a trecut apoi fără schimbare.
CORE-DEADLINE-PROBE-01 rămâne la J0, cu cerința separării deterministe a
expirării înainte/după dispatch. Nu atribuim acest rezultat codului Speech.

Validation strictă, CONFIG-02, MEDIA-AUDIT-03 și WER-02 nu mai sunt backlog
activ; contractele și controalele verificate sunt în documentația ownerilor.
LONGFILE-01, STREAM-02, holdout/micro-WER, containment/loguri parțiale,
publicare/flush, contrastul fallback și disclosure-ul API fallback rămân deschise.

Guvernanța completă a identificat și defecte Reporting existente în baseline.
Inventarul finit J7 este reconciliat în J0/J1; rămân patru eșecuri J0 de
coeziune/lizibilitate, urmărite prin REPORT-J7-GOVERNANCE-100. Cele 30 de fișiere verificate, inclusiv
subpachetele, sunt byte-identice cu baseline-ul inițial; nu declarăm
întregul framework verde numai din acceptanța celor patru corecții.

Un increment concurent J2 a adăugat și candidatul MIME semantic. El este
păstrat în acel deployment și are proba sa distinctă; VALIDATION-MEDIA-92
rămâne la owner J0, fără propagare implicită spre J0/J1/J3. Afirmația de
sincronizare a acestui increment privește subsetul JSON/scalar livrat,
nu identitatea tuturor fișierelor unui consumer care are un candidat suplimentar.
Ultima acceptanță J2 are 165 cazuri Validation (134 comune + 31 MIME) și
nouă verificări de integrare, zero FAIL/ERROR/SKIP.

Dovezile și backup-urile sunt în
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-contracts-a0345d2a7f9640438b6d0c988ff8bfa1`.
`verified-deliverables.json`, `live-reconciliation.json`, manifestele de
promovare, logurile *reconciled-final*, native-extent/fallback și validation-final
delimitează exact scope-ul executat. Rapoartele/build-urile nu sunt livrate în live.

## Increment 2026-10-31 — MIME semantic și proba Core la owner

J3 păstrează opt module, preview 240 și binarele existente. Reporting rămâne
la agentul J0; acest increment nu modifică implementarea, regresiile generice
ori distribuția rendererului.

| Owner | Livrare și dovadă |
|---|---|
| Validation / J0 | candidatul MIME J2 este reconciliat la owner și J1/J3; cele cinci contracte folosesc tipul/subtipul Core, fără parser duplicat |
| Native Validation | 31 cazuri semantice pe fiecare deployment, JSON valid cu header fals, sufix JSON, missing/wildcard/listă, strict/warning, identitate distinctă și 240 după evaluare |
| Native Core / J0 | clock-ul existent forțează expirare înainte/după dispatch la 10 ms; diagnosticul verifică calls/cancel/history/cauza în 20 repetări |
| Probe negative | trei mutații externe refuzate de assertion; 50 execuții directe pozitive per probă, separat de numărul testelor JUnit |
| J3 Speech | un component fără ASR și un E2E MP4 cu inferență reală per renderer; fixture-uri existente și output proaspăt în TMP |
| Audit API | fixture-uri sintetice prin portul public și JAR-ul fizic; nu sunt inferență speech sau transport HTTP real |

Implementarea Core nu s-a schimbat și nu cere un Core nou. Failsafe-ul JUnit
de 5 s protejează o probă blocată; bugetul executorului rămâne 10 ms, fără
relaxarea anulării ori a cauzei. Future-ul nepreluat rămâne al callerului.

VALIDATION-MEDIA-92 și CORE-DEADLINE-PROBE-01 au contractele stabile la owner.
Guvernanța Reporting, disclosure-ul API fallback și contrastul rămân la J0,
pentru agentul care va construi JAR-ul actualizat. Nu sunt declarate rezolvate aici.

Dovezi, manifest, backup și loguri:
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-mime-core-0c7dcea2be1c4d5e9c2b9d097ced8554`.
Snapshot-ul și sync-urile live includ documentația; promovarea este selectivă,
cu verificare de hash, fără output de build copiat în checkout.

## Revizie 2026-11-01 — note, documentație și backlog actual

[Evaluarea](ATF_Speech_Assessment.md) fixează 86/100 pentru fluxul implementat
pe fișiere: 85,85 ponderat. Opt module și Java fără Python nu scad nota;
streaming-ul și microfonul au readiness separat, fără certificare implicită.

- Rularea implicită J3: 759 cazuri, 753 PASS și 6 SKIP opt-in; zero FAIL/ERROR.
- Owner J0: Core 239 și Validation 217; J1/J2: 165 acceptanțe Validation fiecare, pe C1/J7 fizice.
- 160 HTML-uri API sintetice: 40 per deployment, două renderere, oracles de artifact și mutații; separat de testele JUnit.
- Speech: 1 component fără ASR + 1 E2E MP4 per renderer, 4 PASS în 4 HTML-uri; WER MP4 0,10 cu prag 0,15 neschimbat.
- Browser: evidence imbricat, Enter/Space, comparații și ultimul rând; PT0S la conversia canonică și origine locală numai la ASR real.

README-ul principal nu mai declară configurația și auditul pregătirii drept
lacune. Matricea suitei este reconciliată la 11 cazuri / 3 clase, iar schema
operațională 2 este distinctă de receipt-ul de acceptanță 3. Contractele deja
livrate au fost retrase din checklist-ul OOP; criteriile reale rămân deschise.

Probele externe Core/Mock și cele două bypass-uri ale guvernanței sunt în
[feedback-ul engineering](feedback/ATF_Speech_Engineering_Feedback.md). Scorul
nu declară întregul ATF verde: feedback-urile concurente J0 Core/Mock și
Reporting sunt păstrate. Nu există modificare nouă de renderer ori JAR.

Commit-uri concurente au avansat HEAD-urile după primele rulări, fără drift
suplimentar al fișierelor. Bazele istorice sunt păstrate; controalele MIME-LIVE
și guvernanța pe HEAD-ul reconciliat au dovadă separată în git-reconciliation.json
și logurile live-reconciled. Nu s-a rescris Git-ul workspace-urilor live.

## Regula de actualizare

La fiecare increment: recitește codul live, capturează baseline-ul, fixează
expected/pragurile înaintea inferenței, rulează proba minimă, inspectează raportul
nou, actualizează ownerul și apoi elimină numai criteriile de feedback demonstrate.
Un raport verde parțial nu închide un criteriu cu familii rămase roșii.

[Build și promovare](ATF_Build_And_Execution_Safety.md) ·
[sincronizare](ATF_Workspace_Synchronization.md) ·
[testare](ATF_Speech_Testing.md).
