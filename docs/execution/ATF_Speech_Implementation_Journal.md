# ATF Speech — jurnal de implementare și reconciliere

## Pe scurt

Jurnalul păstrează deciziile și probele incrementelor. Contractele stabile
aparțin README-urilor ownerilor; lacunele active aparțin
[feedback-ului](../feedback/README.md). Niciun PASS de fixture nu închide ASR-ul real.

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

[Decizia pentru timp real](../assessment/ATF_Speech_Streaming_Decision.md) recomandă sherpa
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

[Evaluarea](../assessment/ATF_Speech_Assessment.md) fixează 86/100 pentru fluxul implementat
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
[feedback-ul engineering](../feedback/ATF_Speech_Engineering_Feedback.md). Scorul
nu declară întregul ATF verde: feedback-urile concurente J0 Core/Mock și
Reporting sunt păstrate. Nu există modificare nouă de renderer ori JAR.

Commit-uri concurente au avansat HEAD-urile după primele rulări, fără drift
suplimentar al fișierelor. Bazele istorice sunt păstrate; controalele MIME-LIVE
și guvernanța pe HEAD-ul reconciliat au dovadă separată în git-reconciliation.json
și logurile live-reconciled. Nu s-a rescris Git-ul workspace-urilor live.

## Increment 2026-11-01 — inventar fără bypass și reacceptanță J8

Politica J3 de inventar este în main-ul modulului Governance și reutilizează
Core AtfFileTree, fără modificarea primitivei. Binarele și README-urile sunt
selectate relativ; numai output-urile modulelor declarate și rădăcinile
generate/metadata sunt excluse. Catalogul rămâne la opt module.

| Probă | Rezultat și limită |
|---|---|
| reactor implicit | 774 cazuri: 768 PASS, 6 SKIP opt-in, zero FAIL/ERROR |
| guvernanță | 7 gates existente + 15 regresii ale inventarului; sursă cu target în nume, nominale generate, POM invalid și DTD |
| mutații | substring absolut și orice segment target sunt fiecare refuzate pentru binare și Markdown; patru assertions negative |
| Speech J8 | 1 component canonic + 1 E2E MP4 per renderer: 4 PASS, 4 HTML-uri; WER 0,10 / prag 0,15 |
| API J8 | 40 HTML-uri sintetice, oracles și mutații; fără HTTP real sau ASR atribuit fixture-ului |
| browser | toate cele 4 Speech, Enter/Space, evidence și ultimul rând; API fallback colapsat inițial și verdicturi independente |
| raw | 29 referințe distincte există după close |

Prima rulare focalizată a refuzat două linkuri J8 care cereau checkout-ul J0.
Referințele consumerului sunt acum locale, cu owner J0 păstrat în text. Nu s-a
relaxat guard-ul pentru a permite ținte absente. Binarele J8 sunt aceleași
ca în live; implementarea Reporting și cea Speech nu au fost modificate.

[Evaluarea](../assessment/ATF_Speech_Assessment.md) păstrează nota globală 86, cu 86,30
ponderat; Governance crește 77 → 83 prin dovadă. Auditul crește la 92 și
documentația la 91. Rămân ancore/tabele, auditul metodelor, holdout, fișiere
lungi și publicare/flush; nu declarăm pragul 93 atins prin numărul testelor.

Dovezi și build-uri externe:
`C:/Users/Cristi/AppData/Local/Temp/atf-j3-governance-0cfcc97c0dd24ca19f9335218e474e6a`.
SPEECH-INVENTORY-J3 este VERIFIED în baseline; controalele istorice nu sunt
rebazate. Sync-ul și promovarea selectivă păstrează lucrul paralel.

## Regula de actualizare

La fiecare increment: recitește codul live, capturează baseline-ul, fixează
expected/pragurile înaintea inferenței, rulează proba minimă, inspectează raportul
nou, actualizează ownerul și apoi elimină numai criteriile de feedback demonstrate.
Un raport verde parțial nu închide un criteriu cu familii rămase roșii.

[Build și promovare](ATF_Build_And_Execution_Safety.md) ·
[sincronizare](ATF_Workspace_Synchronization.md) ·
[testare](ATF_Speech_Testing.md).

## 2026-10-31 — SHERPA-J3-PROTOTYPE-01

Implemented in an owned TMP stage, then reconciled with 57 concurrent live
file changes before validation. The shared strict profile reader, bounded WER,
typed media preparation, Kit numeric audit and schema-3 observation store
were preserved. Four source overlaps were merged by responsibility; no
Reporting source, binary, module catalog or fixture/oracle was changed.

The new Speech session port and persistent child JVM own native ASR/EN
punctuation, replaceable partial snapshots, explicit finish/cancel, sample
continuity, bounded JSONL, deadlines, diagnostics and terminal evidence.
Java 21 Windows pipes use dedicated platform daemon threads; virtual-thread
pipe reads produced startup stalls in the test fixture before that correction.
The final unit run includes those negative exchanges without timeout growth
of the prepared native profile or acoustic thresholds.

Preparation is explicit, external and SHA-pinned. The cache-only preparation
passed; checkout destination, existing destination and a deliberately invalid
cached SDK were rejected without writing an invalid profile. Native models
are not Maven lifecycle downloads. The JVM API dependency is pinned to
1.13.5; the model manifest declares the ATF-observed punctuation archive digest.

Validation on the reconciled stage:

| Selection | Result | Meaning |
|---|---|---|
| default Maven reactor | 739 discovered / 730 PASS / 9 opt-in SKIP (intermediate snapshot) / zero FAIL or ERROR | deterministic contracts and default lifecycle; no acoustic claim from SKIP |
| native sherpa, Extent | 10 cases / 7 PASS / 3 quality FAIL / zero ERROR or SKIP | four lifecycle cases pass; strict acoustic gate remains red |
| native sherpa, fallback | same counts and verdicts | independent new reports preserve the same failures |
| paced sessions in the two native runs | six / EOF tail 145.9–523.6 ms | fixed 1000 ms smoke budget, not p95/SLA |

The three synthetic variants have WER 0.30 at maximum 0.15: `today → to day`
and comma versus sentence boundary remain visible. JFK has WER 4/22 under
maximum 0.20; silence/noise remain empty. Raw text and original complete
assessment precede display truncation. EN formatting is pinned and cannot
merge words, change numbers or insert speech on silence. No expected-driven
orthography, hidden second recognizer or replay was introduced.

External diagnostic comparisons also tried left-128, FP32/small and larger
Zipformer, LSTM and Conformer profiles. They did not close the original
synthetic gate; modified beam search added non-speech text. These probes are
not counted as JUnit acceptance or a reason to replace the greedy profile.

Browser QA on new Extent/fallback reports verified individual nested
disclosures, original verdicts, complete raw/formatted bodies, public hash
values, artifact references and keyboard collapse. Overview retains the
effective 240-character assertion preview. The known fallback navigation
contrast issue remains J0-owned; no consumer CSS override was added.

Evidence, staged builds, models and reports remain under
`C:/Users/Cristi/AppData/Local/Temp/j3-sherpa-impl-062f654bb0bb`.
`audit/default-final.log`, `audit/native-final-extent.log`,
`audit/native-final-fallback.log`, `audit/native-observations-summary.json`
and `audit/prepare-negative-controls.json` delimit the measured claims.
The [prototype atlas](../assessment/ATF_Speech_Sherpa_Prototype.md) owns implementation and
operating contracts; STREAM-02 retains quality, endpointing, long-stream
continuity and joint representative acceptance as active criteria.

## 2026-11-01 — local incremental media and current J8 reconciliation

The user selected local MP3/MP4/WAV as the first source. The decoder additionally
verified FLAC, OGG, M4A, AAC and WebM using external generated fixtures pinned
to the original synthetic WAV and FFmpeg. No full intermediate canonical WAV
is produced. PCM counts/hash match the ASR receipt exactly; codec padding is
reported with the original 2048-sample tolerance, never trimmed silently.

The final source snapshot also consumes the delivered J8 pair and the later
15 inventory regressions from live. Reporting implementation/binary was not
changed by this task. Historical J6/J7 proof remains historical. New source,
profile and decoder-request evidence persists before decoding, including
failed sources; stderr and terminal receipts are linked in both renderers.

| Final J8 selection | Result |
|---|---|
| default reactor | 820 discovered / 807 PASS / 13 explicit opt-in SKIP / zero FAIL or ERROR |
| persistent sherpa + media suites, each renderer | 23 / 18 PASS / five strict quality FAIL / zero ERROR or SKIP |
| media component subset | 11 PASS: eight formats, two rejections, one paced incremental check |
| Whisper baseline, each renderer | eight PASS / zero FAIL, ERROR or SKIP |
| final focused individual decoder methods | three PASS per renderer; failures retain input/runtime pins, stderr and receipt |

The paced WAV adapter now measures after OPEN through return of finish,
including the ASR receipt. Six final J8 sessions measured 75.8–187.1 ms from
original last-sample availability. The separate paced decoder EOF-to-ASR-final
interval was 58.1–63.8 ms in its two suite runs. Earlier session-minus-audio
ranges above were intermediate and are not the final replay metric. Neither
range is a p95, microphone latency, network live-edge latency or general SLA.

All five synthetic/codec quality gates retain WER 0.30 against maximum 0.15;
JFK/silence/noise pass. Context `to day` and comma/sentence boundary remain
visible, with raw retained and no expected-driven rewriting. Beam-profile
hallucinations from external diagnostics were not hidden by filtering.

The source is finite and local. HTTPS/HLS/YouTube Live is a separate conditional
acquisition increment, with no download, resolver or capture in default tests.
The [assessment](../assessment/ATF_Speech_Assessment.md#incremental-prototype--separate-readiness-scores)
separates code/documentation scores from the still-rejected model readiness.

Final evidence is in the owned TMP root already recorded above:
`audit/final-default-2.log`, `audit/j8-native-EXTENT.log`,
`audit/j8-native-FALLBACK.log`, `audit/j8-whisper-EXTENT.log`,
`audit/j8-whisper-FALLBACK.log`, `audit/final-audit-*.log` and
`audit/final-evidence.json`. Source manifests and Core promotion receipts
delimit selective delivery; runtime, captures, reports and build output stay external.

## 2026-11-01 — post-promotion verification

The Core guard promoted 74 approved source/documentation files and verified
their SHA-256. Twelve critical context files (J8 pair/provenance/root POM and
the audio corpus) remained byte-identical. The current declared binary
inventory is clean. A separate harmless ONNX-extension probe exposed an
uncovered model-artifact suffix; its `.bin` control was rejected. That finding
is now retained in Governance feedback without reopening the resolved
relative-target bypass or importing a runtime model into the project.

`audit/live-delivery-verification.json`, the two promotion manifests and
promotion result receipts delimit delivery and this documentation follow-up.

## 2026-11-01 — ancore Markdown, tabele și audit TEST BODY

Inventarul live reconciliat păstrează incrementul Sherpa/media și controalele
sale originale. Un fragment rămas după redenumirea heading-ului comparației
streaming a fost detectat de noul guard și corectat; nu am slăbit regula.

`atf-tests/src/main` deține AST CommonMark/GFM, indexul de ancore locale,
validarea cardinalității sursă a tabelelor și details/summary. UTF-8 strict,
case exact, referințe/imagini, exemple opace și linia fizică au probe negative.
Guvernanța source folosește lexerul Core neschimbat pentru import/FQ/references
JUnit și Java assert, fără a trata comentariile/literalii ca dependențe.

Kit/J0 deține politica neutră opt-in TEST_BODY, adoptată byte-identic și testată
separat în J1/J2/J3. Implicitul ANY_PHASE rămâne compatibil. Adaptorul Speech
cere audit de corp pentru component/E2E, inclusiv Sherpa. Rândul structural
expected minimum o comparație, actual zero, FAIL refuză succesul gol; cauza
originală, erorile consumate/prinse și SKIP rămân corecte. Nu se modifică J8.

| Probă nouă | Rezultat și limită |
|---|---|
| reactor J3 | 876 descoperite: 863 PASS, 13 SKIP opt-in, zero FAIL/ERROR; opt module |
| Kit owner J0 și consum separat J1/J2/J3 | 133 PASS per deployment, inclusiv zece cazuri noi; fără Reporting în Kit |
| guvernanță documente/control J0/J1/J2 | 14 PASS per workspace; controalele noi au bazele originale |
| Markdown/source/corpus/workspace selectat | 51 PASS; împreună cu inventarul, 66 regresii de guvernanță |
| component canonic + E2E MP4, ambele renderere | patru PASS și patru HTML-uri noi; pragurile originale, WER 0,10 / 0,15 |
| cancel/reset Sherpa, selecție individuală, ambele renderere | două PASS native, cu assertions TEST BODY; nu închide cele cinci quality FAIL din suita separată |
| lipsă assertion, Whisper real, ambele renderere | două FAIL așteptate, zero ERROR/SKIP, exit non-zero; quality PASS separat de coverage FAIL |
| adaptor JUnit + J8 fizic | două teste permanente PASS; câte un HTML agregat pentru cele șase invocări matrix și două handler fixtures per renderer |
| patru mutații externe | fragment: 8 refuzuri; tabel: 4; source: 4; politică body: 1; toate compilează și sunt detectate prin assertions |

Browser: scenariul este colapsat inițial; bulk expand deschide arborele semantic,
iar disclosure-ul dovezilor rămâne local. Enter/Space deschide/închide dovada.
În tabelul canonic vizibil, Home=0 și End=72,8 px din maximum 73, până la
`Preparation must not invent recognition`. Extent și fallback păstrează
expected/actual/FAIL, proveniența nativă și legătura Fails către comparația zero.
Pregătirea fără ASR rămâne explicită, cu conversie PT0S și fără quality inventat.

Probele nu certifică proza factuală, Mermaid, orice HTML, URL-uri externe,
ancore non-Markdown, toate assertions ale unor helpers dinamici ori acuratețe
ASR generală. ONNX, benchmark-ul și cele cinci quality FAIL Sherpa din
incrementul concurent rămân deschise. Nicio referință/prag nu a fost relaxat.

Dovezi externe: `C:/Users/Cristi/AppData/Local/Temp/atf-j3-markdown-audit-e59ad4075dc3423aa6f5b0530599ad37`:
`j3-final.log`, `kit-*.log`, `governance-j*.log`, `speech-*.log`,
`missing-*.xml`, `mutation-results.json`, HTML-uri și capturi browser.
Build-urile și runtime-urile rămân în TMP. Politicile livrate sunt în README-urile
ownerilor; feedback-ul păstrează numai criterii rămase, iar notele nu confundă
guvernanța sau calitatea codului cu readiness-ul unui model nou.

## 2026-11-01 — cele cinci eșecuri de calitate Sherpa închise în smoke

Profilul vechi a fost reprodus pe codul reconciliat: cele șase WAV și cele două
codecuri au cinci FAIL de calitate, zero ERROR/SKIP, exit non-zero. Cele trei
WAV-uri sintetice și MP3/MP4 sunt cazuri corelate, nu cinci voci independente.
Un prim launcher a indicat directorul media greșit și a produs două ERROR;
numai `baseline-corrected.log` este dovada comparativă folosită.

Noul profil Kroko EN 2025-08-06 este pin-uit la revizia
`572aaf4e2e0c603c3fc2a574d096e755a178faa1`; SDK/JNI 1.13.5 rămân aceleași.
Encoder/decoder/joiner și vocabulary au URL-uri imuabile și SHA-256. Modelul
are licență community CC-BY-SA declarată de owner, separată de runtime;
proveniența rămâne în manifest, iar toate greutățile rămân în TMP/runtime extern.
Nimic nu se descarcă din testele implicite sau din lifecycle-ul Maven.

Proba inițială cu noul model a recunoscut `today`, dar formatterul vechi a
adăugat din nou punctuație: `folder..` și `today,.`. Remedierea este la
owner Speech: `SherpaTextFormatter` alege explicit text nativ sau restaurare.
Schema 2 cere mod exact și setul corespunzător de șase/opt pinuri; schema 1 și
constructorii existenți păstrează politica originală. Citirea rămâne strictă
după migrarea explicită; null, arrays, ordinale și coerciții nu devin profil valid.
`FinalTextIntegrity` nu s-a schimbat. Nu există regulă `to day → today`,
hotwords legate de expected, al doilea recognizer ascuns ori prag relaxat.

Receipt-ul și `StreamEvidence` transportă modul efectiv, proiectat în main-ul
consumerului către Extent/fallback. Evidence legacy fără mod spune explicit
UNSPECIFIED. Raw-ul și transcriptul complet sunt păstrate separat; evaluarea
precede preview-ul 240. J8 și rendererul nu sunt modificate.

| Probă | Rezultat și scope |
|---|---|
| reactor implicit reconciliat | 883 cazuri: 870 PASS, 13 SKIP opt-in, zero FAIL/ERROR; opt module |
| native Extent | 23 component/E2E PASS; plus patru regresii de adaptor fără ASR |
| native fallback | aceleași 23 component/E2E PASS; zero ERROR/SKIP |
| cele cinci cazuri originale | WER 0,00, maximum 0,15 neschimbat; expected/actual identice în ambele HTML-uri |
| JFK și non-speech | JFK 1/22 = 0,04545 sub maximum 0,20; tăcere/zgomot fără inserții |
| HTML semantic | câte opt rânduri quality în fiecare renderer, zero FAIL; profilul vechi are opt rânduri și cinci FAIL |
| configurare/formatare | șapte teste noi PASS: legacy, mod explicit, root shape, pinuri, case/punctuation/quantity și lipsa modelului pe silence |
| pregătire | șase pinuri verificate; cache corupt, overwrite și output în checkout refuzate; fără fallback de rețea |
| mutație externă | adăugarea unei a doua punctuații compilează, dar este refuzată de testul permanent; nu se livrează mutantul |

Browser: arbore semantic colapsat inițial, bulk expand, disclosures separate,
Enter/Space, expected/actual și assertions TEST BODY. Cele două codecuri arată
0/0/0 S/D/I și pragul original. Tabelele componentei media păstrează ultimul
rând `No full intermediate canonical WAV`; toate cele opt tabele au
406 px fără overflow ascuns. Noul model și RECOGNIZER_NATIVE apar în metadata.

O problemă separată din probele negative a fost izolată la fixture: workerul
fals anunța READY înainte să inițializeze mapperul, astfel încât o cerere putea
expira înainte de citire/marker stderr. `FakeSherpaWorker` inițializează acum
protocolul înainte de READY, ca workerul real. Regresia refuză TIMEOUT în locul
unei erori de protocol. Bugetele rămân neschimbate; nu este dovadă de pierdere
stderr în runtime-ul de producție. Primul log focalizat și primul default
eșuat sunt păstrate, iar `default-fixed.log` este rezultatul reconciliat.

O verificare auxiliară a combinat suita și filtrul de metodă și nu a descoperit
cazurile suitei; nu a fost numărată ca acceptanță. Selecția finală folosește
clase/suită fără acel filtru global. În IntelliJ, o metodă se selectează separat.

Dovezi externe: `C:/Users/Cristi/AppData/Local/Temp/atf-j3-sherpa-quality-d62730145bb24847a05d932118ca3966` —
`baseline-corrected.log`, `candidate-EXTENT.log`, `candidate-FALLBACK.log`,
`default-fixed.log`, `html-audit.log`, `native-quality-rows.json`,
`preparation-controls.json`, `kroko-acquisition.json`, mutație, capturi și
manifestele de sync/promovare. Live este verificat periodic; bazele istorice
și schimbările paralele se păstrează. Holdout-ul, endpointing, rotația lungă
și microfonul rămân deschise; smoke-ul trecut nu certifică ASR general.

Verificarea finală a executat încă 12 cazuri native component/quality PASS pe
codul final. Cele 11 negative de protocol au trecut de încă două ori după
reactorul implicit, cu aceleași timeout-uri; acestea sunt repetări smoke, nu
o măsurare de stabilitate pe termen lung. Cele 45 de verificări finale
Markdown/corpus/workspace au trecut; modelul, testele de acceptanță originale
și artefactele protejate sunt comparate cu manifestul înainte de promovare.

## 2026-11-01 — EdAcc V1, micro-WER și surse reale

Snapshot inițial 6436427, reconciliat live la c44d755. Migrarea concurentă la
Core C2 / Reporting J9 este păstrată integral; utilizatorul a acceptat explicit
șapte module Maven plus Core binar, opt componente logice. Nu s-au modificat
JAR/POM-urile, implementarea Reporting sau fixture-urile/pragurile originale.

Selecția EdAcc V1 a fost fixată la 08:52:24 UTC înainte de inferență: 32 de
utterance-uri, 16 voci, 12 non-English L1 și patru controale, 11 familii L1
non-English. Pool 1.600, două utterance-uri per speaker, ordonare hash fixată.
Clean și white noise 20/10 dB produc 96 de variante corelate, fără crop.
Proveniența/licența, referințele și hashes sunt în [atlas](../audio/ATF_Speech_Holdout.md).
Overlap-ul de antrenare este necunoscut; nu pretindem train-disjoint.

Speech deține noul CorpusWordErrorRate: contoare long exacte, denominator
valid, silence insertions distincte și overflow refuzat. Test Speech deține
selecția, zgomotul determinist, matricea strictă și probele native. Main-ul
consumerului proiectează contextul corpus și summary-ul derivat, fără
reevaluare în renderer sau quality PASS inventat. Preview-ul rămâne 240.

Prima rulare nativă, pe C2/J9 fizice, a executat toate cele 96 de intrări:
2 PASS, 94 quality FAIL, zero ERROR/SKIP; summary-ul FAIL este suplimentar.
Micro-WER clean 48,41%, SNR20 49,68%, SNR10 53,38%; ALL corelat 50,49%.
Rata nu este medie de procente și nu ascunde un clip FAIL. Diagnosticul
fără punctuație de margine dă 38,60% clean; eliminarea etichetelor doar
diagnostic dă 38,17%. Politica WER și gate-ul oficial nu s-au schimbat.

Două surse fixate anterior au aceleași frame-uri și texte raw/final în replay
accelerat și ritmat. La edacc-06607, 42 s și 32 de cuvinte de referință, există
text suplimentar; auditul temporal/pe vorbitor rămâne deschis. Nu eliminăm
cazul după rezultat și nu folosim un alt recognizer ca referință umană.

Revalidarea Extent a trecut componentele/proiecțiile, dar a avut 21 ERROR
după un exchange TIMEOUT; cea fallback a evaluat toate intrările și a
păstrat 95 quality/summary FAIL, plus un ERROR de close separat. Profilele
și bugetele au rămas aceleași. Prima rulare completă rămâne dovada WER;
repetările sunt regresii ale unor intrări deja văzute, nu holdout nou.

Lansatorul Invoke-SpeechHoldout.ps1 a refăcut offline, din cache read-only,
96 de fișiere și un manifest identic SHA-256; cache corupt refuzat înainte
de build, fără fallback. Bootstrap/build/cache Maven au rădăcină TMP proprie.
Transcribe-Speech.ps1 nu mai enumeră Core sursă retras. Build-ul comenzii a
reușit; prima probă Whisper a expirat în version probe, înainte de ASR.
Nu este declarată transcriere operațională reușită din această probă.

Primul reactor implicit a expus un TIMEOUT în fixture-ul protocolului
malformed/duplicate. Mapper initialization singură nu încălzea binding-ul
Request/Reply. O încălzire extinsă a fost încercată numai în TMP, dar
nu a eliminat timeout-urile de startup. Nu este promovată; fixture-ul și
timeout-urile originale rămân byte-identice cu live. Cele trei loguri
eșuate sunt păstrate; reactorul implicit nu este declarat verde.

[Ghidul surselor](ATF_Speech_Source_Workflows.md) documentează comanda locală,
YouTube finit, Teams nativ și Windows captions. Nu există captură reală
YouTube/Teams/microfon J3 în acest increment. ToDo-urile livrate au fost
mutate în contracte; CORPUS-01 păstrează auditul oracle-ului, development
disjunct și V2 orb, fără tuning pe holdout-ul văzut.

Dovezi externe: C:/Users/Cristi/AppData/Local/Temp/atf-j3-holdout-cc11614463974cb09c03acf3d0000edf.
Preregistration, frozen-selection, acquisition, first-native-context,
first-holdout-rows, first-cohort-summary, diagnostic-word-error, logs,
manifestele de sync și rapoartele delimitează incrementul. Nimic generat
nu este promovat în live. Controalele istorice rămân la bazele originale.

Verificarea focalizată a trecut 79 de cazuri: patru pure micro-WER, opt
fixture/proiecție și 67 de guvernanță, zero FAIL/ERROR/SKIP. Cache-ul Maven
final este propriu TMP. Acesta este scope tehnic, separat de reactorul
implicit instabil și de gate-ul ASR roșu. Controlul este arhivat fără rebazare.

Browserul a verificat ambele J9 renderere: assertion-step separat, tabelul
componentei cu 99 comparații, End la rândul final, Enter/Space pe disclosures
imbricate și metadatele L1/speaker/condiție/hash. În cazul lung, comparația
are preview exact 240, iar Transcript / complete are toate cele 527 de
caractere, fără pierderea cozii. Summary-ul derivat are acum categoria
DERIVED, verificată permanent în ambele renderere, fără LOCAL_INFERENCE
moștenit. Capturile browser-extent-complete.png și browser-fallback-complete.png
sunt în TMP, împreună cu logurile.

Revalidarea sursei finale păstrează aceleași 79 PASS, inclusiv noua limită
referenceWords >= speechUtterances. Cele trei controale ale runnerului
refuză corpus existent, ancestor junction și cache corupt, fără fallback.
Operația nativă nu este reluată automat după timeout; nicio limită nu a
fost relaxată. Manifestele finale păstrează C2/J9 și corpusul smoke originale.

Sincronizarea de dinaintea promovării a detectat livrarea paralelă J10.
Conflictul README a fost rezolvat aditiv, păstrând integral documentul
live și linkul de acceptanță J10, apoi secțiunea holdout. POM/proveniență,
cele două fișiere J10 și documentele ownerului au fost preluate fără
modificare. Hash JAR J10: CE527BA085FC216656B7E4DFBF11C71193FBACE2CEE17C2B40E2AEDECB0F0AC9.
Dovezile native J9 nu sunt redenumite ca J10; noua pereche se revalidează
separat. Core C2, șapte module și pragurile originale rămân neschimbate.

Pe J10 fizic, selecția tehnică are din nou 79 PASS, zero FAIL/ERROR/SKIP.
Launcher-ul JUnit a selectat exact trei iterații componente și o iterație
E2E JFK, fără schimbarea testelor sau a datelor: Extent 4 PASS; prima
rulare fallback 3 PASS și un TIMEOUT de startup înainte de audio.
Nu se adaugă un retry automat; rularea eșuată rămâne în log și HTML.

TAB J10: Enter deschide vecinul SNR20 (aria-expanded=true și corp 62,5 px);
Space îl închide (false și corp 0), iar tabelul CLEAN rămâne vizibil la
scroll 5774,4 px, cu ultimul rând accesibil. Proba este distinctă de
acceptanța generică J0 și păstrează sursa componentă fără ASR.

La proba auxiliară de replay, cwd-ul inițial era demo2 și a încărcat
limita implicită de 100 de caractere, nu profilul J3 de 12.000. Acea
execuție nu validează configurația J3. Rulările native/Maven aveau cwd
J3 corect. Sumarul nou putea depăși și limita J3 când toate cele 55 de
grupuri erau într-un singur corp. Proiecția este acum separată pe cele
patru familii, cu JSON integral păstrat; proba verifică fiecare corp
față de buget și egalitatea tuturor grupurilor cu artifactul complet.
Nu schimbă Reporting, preview 240 sau configurația J3.

Auditul ordinii recordReplay → recordCorpusContext a identificat și o
pierdere de link typed la WAV: save reconstruia lista, ștergând linkul
adăugat anterior. Adaptorul păstrează acum separat linkurile verificate
și le reatașează la fiecare persistență. Proba DTO fără ASR cere simultan
WAV, manifest și receipt; metadatele și hashes rămân originale.

Final pe J10: 81 verificări tehnice PASS — patru micro-WER, zece
fixture/proiecție și 67 guvernanță. Selecția mică are 4 PASS în Extent
și 4 PASS la rerularea explicită fallback; prima eroare de startup se
păstrează. Witness-ul nativ final a executat exact edacc-00664-CLEAN:
un FAIL WER așteptat, zero SKIP/container FAIL, exit 1. HTML-ul păstrează
simultan linkul WAV verificat și manifestul. Nu este un holdout orb nou.

TAB final pe profilul J3 corect: ambele renderere afișează toate cele
55 de grupuri, în panouri de 329/5594/5703/5698 caractere, fără marker
de trunchiere. End ajunge la coada ultimului panou (aproximativ 3947 px).
Replay-ul DTO este marcat TEST_FIXTURE/ARTIFACT_REPLAY, cu text integral
527 și preview 240; nu este numărat ca inferență. Dovezile native și
verdictul original rămân separate. Sursa este înghețată pentru promovare.

## 2026-11-01 — device prototype before concurrent live reconciliation

Owned staging: `j3-devices-adc0676a2639` under TMP, with a private Maven cache,
external runtime/model references, run directories and fresh reports. The live
baseline contained 502 source/deployment files. This initial stage used eight modules/J8. Concurrent live migrated to seven modules with Core C2, Reporting J9 and Kroko/native text; the device increment was subsequently rebased without restoring old sources, binaries or resolved quality TODOs.

The [device atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
records explicit source/role/ID, isolated JNA 5.19.1 child, shared conversion,
STA/MMCSS ownership, native zero render keepalive, bounded producer/pipe,
STOP/cancel and independent count/hash delivery. Source proof precedes ASR
finish; empty PCM, later loss, invalid protocol, cleanup or correlation failure
cannot publish a complete composite result. Raw and formatted ASR text retain
the original independent quality contract and effective preview default 240.

The capture boundary has 45 unit/controlled-process regressions. The generic
observed-child timeout test moved to the process owner with an injectable
package-private monotonic clock and a separate real-clock check. The fixture
publishes its PID atomically and uses bounded JVM resources. Shared bounded
process drains/termination now use dedicated platform threads, avoiding Java
21 Windows virtual-carrier pipe pinning. Product deadlines did not increase.

The complete default reactor passed: **927 discovered, 911 PASS, 16 opt-in
SKIP, zero FAIL/ERROR**, eight modules. Native buffer experiments used
100/250/1000 ms; a capture-only interpreter experiment did not help and was
reverted. Two ASR threads completed one finite microphone/ASR smoke; this is
technical delivery, not microphone acoustic acceptance. Other physical probes
retained their actual discontinuity verdicts and cancelled prefixes.

An independent TMP-only NAudio 2.2.1 comparator recorded five later glitches
at native 44.1 kHz/stereo float and six at canonical PCM in two-second runs.
It had no JNA/ASR and saved no audio. NuGet package/assembly provenance stays
in the owned diagnostic directory; no .NET product runtime was introduced.
This rejects a Java-only explanation, without proving a sole hardware cause.

Component fixture receipts were moved under the external report directory;
links survive invocation cleanup. Consumer projection keeps the complete typed
capture request/statistics and neutral INFO, with independent collapsed Kit
comparisons. Overview still shows the effective 240-character preview.
The old-profile synthetic failures in this historical stage do not reopen the concurrent Kroko/native-text fix.

Physical continuity and joint quality/latency remain open in
[active feedback](../feedback/ATF_Speech_Live_Audio_Feedback.md). No native loss
was hidden, no capture prefix replayed and no default/background recording
or volume/privacy-setting change introduced.

## 2026-11-01 — device delivery on the reconciled binary consumer

All builds, caches, models, process diagnostics and HTML remain in the owned
TMP increment. Two live changes were reconciled explicitly: first the
seven-module Core C2/J9 deployment and Kroko/native-text policy, then the
delivered J10 pair. Root POM, current binary bytes and historical provenance
are preserved; no Reporting/Core implementation or removed Core source returns.

### C2/J9 checkpoint before J10

| Run scope | Actual result |
|---|---|
| complete default reactor | 773 cases: 756 PASS, 17 opt-in SKIP, zero FAIL/ERROR |
| capture/process focus | 53 PASS; includes all 45 capture-boundary cases |
| independent Sherpa wire/cleanup regression | 11 PASS |
| native Extent consumer | 14 cases: four PASS, ten ERROR; plus the separate 11 protocol-unit PASS |
| native fallback source suite | eight cases: two fixture PASS, six physical ERROR |

Earlier current-stage broad checkpoints failed: 662 cases had 11 FAIL/20
ERROR, then 729 cases had four ERROR. The final default PASS follows the
JDK-only capture/Sherpa wire adversaries and bounded child JVM resources,
without increased product deadlines. Sherpa termination now uses a dedicated
daemon platform thread, matching the other Windows process boundaries.
The real legacy-charset console probe passed focused/final runs but exceeded
its gate in prior broad runs; this remains performance context, not a charset
defect or a measured startup SLA. Earlier logs are retained.

All twelve J9 physical probes reject later native discontinuities. Four file
cases exceed cold startup; the completed padded speech case retains WER 0.00
at maximum 0.15 and noise stays empty. Those are context-specific results,
not a reopening of the concurrent Kroko lexical fix or continuous acceptance.

### Current C2/J10 reconciliation and acceptance

| Run scope | Actual result |
|---|---|
| complete consumer test selection plus governance | 111 cases: 94 PASS, 17 explicit SKIP, zero FAIL/ERROR |
| capture component classes, Extent | two fixture PASS, two physical ERROR from later discontinuity |
| same capture classes, fallback | two fixture PASS, two startup-deadline ERROR before native completion receipt |

The J10 selection initially matched no cases; that empty green log is archived
as `j10-empty-selector.log` and is not acceptance. Exact class names produced
the 111-case gate. Upstream `failIfNoSpecifiedTests=false` never authorizes
an empty consumer selection. The 773-case full-reactor proof is J9; J10 has
the targeted gates above, not an attributed rerun of every unchanged module.

Sixteen rejected source directories publish neither `capture-delivery.json`
nor composite `live-speech-receipt.json`. Fourteen have native FAILED /
DISCONTINUITY receipts; the two J10 fallback startups retain parent failure,
request/command and bounded diagnostics without inventing a worker receipt.
Persistent external fixture references were checked after invocation cleanup,
including the displayed request SHA-256.

Both fresh J10 renderers were inspected in TAB. Five-row assertion tails and
complete capture JSON remain accessible. In Extent, mouse/Enter/Space on the
microphone scenario preserve the system scenario's expanded body and final
assertion; AX state and rendered geometry were checked. Native fallback
disclosures remain independent and keyboard operable. Both show effective
preview 240. The common System asymmetry remains six fields versus one,
raised historically as METADATA-05 at J0; the [display contract](../libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) defines the subsequently adopted behavior; the existing navigation-contrast gap remains separate.

The next acceptance priority is stable declared microphone/loopback operation
with independent speech, complete tail, startup and source-to-caption budgets
together. Neither a bigger buffer nor ignored flags closes this criterion.

## 2026-11-01 — reconciliere comună holdout/device pe C2/J10

Sync-ul final a detectat 52 de fișiere noi/modificate și 11 conflicte reale
în documentație și SpeechObservation. Reconcilierea este aditivă: corpus și
capture au câmpuri/proiecții distincte, aceeași persistență cu șase argumente,
linkuri reținute și refuzul a două surse PCM. Bibliotecile și pragurile sunt
păstrate. Niciun fișier capture/process al agentului paralel nu este înlocuit
cu vechea copie și Core sursă nu este restaurat.

Reactorul implicit final are 791 cazuri: **770 PASS, 21 SKIP opt-in, zero
FAIL/ERROR**; durata 5 min 50 s. Cele 11 probe wire/cleanup trec după preluarea
adversarului JDK-only și a threads dedicate din live. Nu am crescut bugetele,
nu am pornit device-uri și nu atribuim acestui PASS o nouă acceptanță ASR.
Primele loguri roșii sunt păstrate, nu redenumite sau șterse.

Ghidul surselor include acum LiveSpeechCommand și profilele explicite Windows,
cu STOP versus cancel, console partial/final și receipt extern. Captura nu
este resolver URL, mix implicit, export TXT/Extent al comenzii de fișier sau
acceptanță continuă. Probe fizice ale agentului device rămân separate de
incrementul holdout; nu declarăm că implementarea lipsește.

Browserul a confirmat independent J10 System: șase facts în Extent versus
unul în fallback, pe aceleași două scenarii replay. Preview-ul este 240 în
ambele. Feedback-ul chirurgical REPORT-SYSTEM-METADATA-117 aparține J0;
implementarea/regresiile Reporting nu sunt copiate în Speech. PNG-urile
browser-j10-system-extent/fallback sunt păstrate în directorul incrementului.

Pe sursa combinată finală, selecția exactă de trei iterații componentă și un
E2E JFK are **4/4 PASS în fiecare renderer**, zero FAIL/SKIP/container failure.
Witness-ul EdAcc este separat: un caz executat, un quality FAIL, zero SKIP sau
container failure, exit 1; linkurile WAV verificat și manifest sunt păstrate.
Nu este o nouă selecție oarbă și nu ascunde cele 94 de eșecuri originale.
Rapoartele noi sunt capture-final-EXTENT/FALLBACK și capture-final-witness;
replay-ul de prezentare este separat în capture-final-render.

În browser, CLEAN are 99 comparații și fiecare condiție cu zgomot 163.
End ajunge la rândul final CLEAN; Space pe scenariul SNR20 păstrează
scrollTop 5774,4 al tabelului CLEAN. Fallback E2E pornește colapsat, Enter
deschide comparația WER 1/22 la prag 0,20 original, iar evidence-ul păstrează
originea LOCAL_INFERENCE și timpii măsurați distinct. Testele corpus păstrează
pragul 0,15; diferența de gate JFK este preexistentă și nu este o relaxare.

Guvernanța finală a refuzat un link local nou care ieșea spre workspace-ul
J0. Referința de handoff este acum ID + cale textuală, păstrând limita
documentară J3 fără relaxarea guard-ului. Logul inițial 66/67 rămâne păstrat.
TAB pe rapoartele sursei combinate confirmă din nou toate cele 55 de grupuri
și End până la coadă în ambele renderere; preview 240 rămâne separat de
corpurile complete. Capturile finale sunt în TMP, fără inferență nouă.

Livrarea selectivă prin Core guard a promovat cele 38 de fișiere aprobate.
Verificarea live a celor 426 de fișiere din manifestul reconciliat are zero
diferențe; cele 16 intrări protejate, perechile C2/J10 și cele șapte module
sunt păstrate. După promovare, cele opt probe corpus/workspace au 8 PASS
pe live, cu clasele și output-ul numai în TMP. Guvernanța finală completă
din stage are 67/67 PASS. Feedback-ul J0 a fost promovat separat, un singur
document, cu hash verificat; nu s-a modificat implementarea Reporting.

## 2026-11-01 - VirtualBox capture publication and startup diagnostics

The requested target is the current VirtualBox Windows guest, not a proposed
physical Windows replacement. The owned stage is
`%TEMP%/j3-capture-fix-58603d01f967/stage`; source, builds, device/inference
runs, reports, diagnostic CSVs and rejected variants are separated there.
Core C2/Reporting J10 and the seven-module catalog remain unchanged.

The corrected producer no longer writes READY synchronously after native
Start. A dedicated writer owns the start gate, header and PCM pipe; blocked
publication cannot prevent native draining. Queue exhaustion still invalidates
the stream. Failed native Start emits neither READY nor PCM. The child now
uses a bounded JDK-only request/readiness/terminal wire, while the parent
retains JSON audit and both binary references. Startup failure keeps the last
observed phase and typed cause. Artifact annotation is idempotent for the same
run, preserving the cause chain without duplicated directory suffixes.

The first focused checkpoint has 55 PASS, zero FAIL/ERROR. The final capture
selection in the clean reactor has 60 PASS, including 21 real child-process
protocol cases. An independent JDK-only byte fixture verifies the exact
161-sample tail and parent JSON projection, and rejects wrong hash, truncated
receipt and trailing bytes. It does not reuse the production codec/receipt
constructors. The legacy JSON adversary prepares its real deterministic reply
before READY; STOP measures transport/cleanup without disposable warmup calls.
Production and existing negative-test budgets are unchanged.

| Fresh renderer | Fixture projection | Actual source components | Device/persistent-ASR E2E |
|---|---|---|---|
| Extent | 2 PASS | 2 TIMEOUT before timely READY; last phases READING_REQUEST / OPENING_DEVICE | 2 ERROR at Sherpa startup before device open |
| Fallback | 2 PASS | microphone TIMEOUT at OPENING_DEVICE; loopback DISCONTINUITY after packet 17, flags 1 | 2 ERROR at Sherpa startup before device open |

Each selection executes six cases, zero SKIP/container failures: two fixture
PASS and four ERROR. The ASR startup errors retain exchange TIMEOUT and
external stderr; they are not new measured WER or caption latency. These
separate source attempts do not replay a previously uncertain prefix. Across
the eight task-owned capture directories (including earlier rejected startup
experiments), zero complete capture-delivery or composite FINAL receipts exist.

Diagnostic-only two-second native probes still observed later flags and long
waits. Polling at 2 ms, Pro Audio, fixed heap and timer-resolution variants
showed no demonstrated continuity fix and are not delivered. The timer probe
overlapped a build; no causal isolation is claimed for it. Dispatcher caching
also failed to demonstrate an advantage and is not delivered. The delivered
worker retains Audio/HIGH, 50 ms event waiting and the original source gates.
No volume/privacy/driver/VM settings or unrelated workloads were changed.
Guest scheduling, Windows audio engine/driver and the host audio backend need
joint evidence; the guest identity alone does not identify the sole cause.

Fresh browser QA covered both native failure reports and both fixture reports:
collapsed assertions, all five comparison rows, mouse/Enter/Space disclosure,
independent neighboring scenario state, complete capture JSON and End through
`workerCpuNanos` plus closing brace. JSON scroll reaches 496.8/995 px in Extent
and 476/976 px in fallback. The native failed receipt reference retains its
full URI and SHA-256. Effective preview is 240 in both renderers. The existing
System metadata asymmetry remains six fields versus one, already owned by J0;
no Reporting implementation or library bytes are changed here.

Continuous microphone/loopback transcription in this guest remains unaccepted.
The producer correction and honest diagnostic containment are delivered code
improvements, not a claim that the observed endpoint or recognizer met the
unchanged acoustic/continuity/latency gates.

The clean seven-module checkpoint executes 806 cases: 784 PASS, 21 explicit
opt-in SKIP and one documentation FAIL. All code-module checks pass. Governance
correctly detects an invalid UTF-8 byte in this new journal heading; that byte
is corrected, not accepted by weakening the guard. The complete final
67-case governance selection then passes, zero FAIL/ERROR/SKIP. This is a
scoped rerun after a documentation-only correction; the original failed log
is retained. Across the reconciled per-module results, 785 PASS and 21 opt-in
SKIP remain; no default device or model inference is claimed.

## 2026-11-01 — audit original, development disjunct și V2 păstrat orb

Stage nou atf-j3-reference-audit-3cbe9813ce2a4abeb901acd51ace703e, cu cache Maven propriu. Snapshot inițial 426 fișiere, c44d755; live a avansat la 9f5cd2f fără diferențe de conținut. Indexul Git al stage-ului este reconciliat, fără modificarea sursei live. Core C2 și Reporting J10 fizice, șapte module + Core binar, rămân păstrate.

Range 0–8388607 din arhiva EdAcc originală a furnizat metadatele test fără download integral de circa 5,5 GiB. Hash-urile STM/segments/utt2spk sunt în autoritatea test-only. Toate cele 32 de referințe/speakeri/intervale V1 corespund; cele 96 de receipt-uri originale se reproduc, cu sample counts, WAV, PCM și WER. Componentele au PASS de reconciliere, fără inferență nouă sau atestare auditivă. 06607 păstrează același interval upstream de 41,92 s și rămâne semantic neconfirmat.

Metadata-only a întâlnit rate limiting după 52 pagini; logul este păstrat. Selecția nouă folosește explicit pool-ul disponibil de 5.900 rânduri, fără rezultate ASR. Development: 16 surse/8 voci/4 conversații; V2: 12 surse/12 voci/6 conversații; toate conversațiile sunt disjuncte de V1 și între partiții. Au fost înghețate 84 de variante, refs, hashes și protocolul înaintea inferenței. Amendamentul pre-inferență a corectat al treilea EOF la limita existentă de 32.000, fără schimbarea produsului. V2 nu a primit inferență.

Development EOF 0,8 s: 48 quality FAIL, micro-WER 45,64%. EOF 1,6 s: 48 quality FAIL, 45,80%. EOF 2 s: 22 quality FAIL și 26 erori după exchange deadline; summary-ul este FAIL suplimentar în fiecare caz. Rata parțială a celui de-al treilea candidat nu este eligibilă. Nu a fost adoptat un profil nou, nu s-au crescut timeout-urile și nu există retry automat. Ipoteza T=141/chunk=128 nu devine singură remediere.

Coverage typed este în main-ul consumerului: expected/evaluated/missing și COMPLETE/INCOMPLETE/UNKNOWN; sumarele V1/study trec explicit scope-ul. Evaluarea și verdictul rămân independente. Primele probe focalizate au 20 PASS: 15 unitare și cinci componente; extensia ulterioară adaugă comparația payload-ului WAV prin reader independent.

Prima probă portabilă a refăcut audio-ul, dar a refuzat hash-ul manifestului: ordinea Map per JVM schimba serializarea. Nu am schimbat autoritatea după ASR. Preparatorul compară acum toate valorile cu pinurile originale și copiază exact bytes ai resursei înghețate. Prima eroare de compilare și comanda Maven cu quoting incorect sunt de asemenea păstrate; rulările ulterioare corectate au 12/12 și apoi 20/20 PASS.

La cererea utilizatorului, cazul ambiguu nu condiționează continuarea. A fost adăugat controlul JFK pin-uit, cu prag strict 0,15 și verificarea finalului. V1 rămâne intact, iar controlul nu declară acceptanță conversațională. Pachetul de review rămâne o facilitate test-only fără autoplay/ipoteze ASR/aprobări automate.

Dovezi externe: C:/Users/Cristi/AppData/Local/Temp/atf-j3-reference-audit-3cbe9813ce2a4abeb901acd51ace703e. Planurile inițial/final, amendamentul, pinurile pre-inferență, source sync, logurile native, manifestele portabile și rapoartele delimitează fiecare afirmație.

### Checkpoint final de referințe — verificări și rezultate roșii păstrate

Sincronizarea periodică a preluat 18 fișiere ale incrementului device și a reconciliat aditiv cele trei documente comune, fără pierderea contribuției paralele. Un nou build țintit pe sursa reunită a trecut. După completarea atașamentelor auditului, final-artifact-targeted-gate.log are 93 PASS: 4 unitare WER + 22 unitare consumer + 67 guvernanță; zero FAIL/ERROR/SKIP. Aceasta este selecția declarată în REFERENCE-STUDY-J3, nu acceptanță ASR sau reactor implicit complet.

Încercarea implicită anterioară, final-default-reactor.log, execută 666 cazuri înainte de oprirea reactorului în Speech: 661 PASS, patru FAIL și un ERROR, fără SKIP. Toate cele cinci sunt în NativeProcessTest nemodificat: stdout/stderr timeout, trei repetări overflow cu TIMEOUT în loc de OUTPUT_LIMIT și lipsa PID-ului la proba de interrupt. isolated-native-process.log are ulterior 14/14 PASS pe aceeași clasă. Nu atribuim automat cauza mediului și nu creștem cele cinci secunde. ENGINE-01 păstrează diagnosticul cold/warm/readiness și fazele distincte. Rezultatul complet al agentului device este documentat separat în intrarea sa și nu înlocuiește acest log.

Prima selecție JFK strictă are 3/3 PASS per renderer. Reverificarea reconciliată Extent are două PASS și un startup ERROR la BASELINE; workerul a expirat în handshake, cu startupTimeoutMillis=30000, nu într-o comparație WER. Stderr și startup-failure.txt sunt păstrate în sherpa-engine-3826610149123272533. Nu există retry ascuns. Selecția fallback finală are 3/3 PASS, inclusiv assertion separat pentru ultimul token și toate cele 176.000 de sample-uri. Nu declarăm stabilitate repetată sau un avantaj EOF din această diferență.

artifact-proof-audit-EXTENT.log și artifact-proof-audit-FALLBACK.log au câte 5/5 PASS, zero SKIP/container failure. Au reverificat toate cele 96 de dovezi originale, inclusiv SHA payload WAV → native PCM, și cele 84 de variante study. Auditul ARTIFACT_REPLAY nu are rezultat ASR nou: comparația expected=false / actual=false păstrează verdictul original FAIL. În browser am observat lipsa inventarului integral din prima versiune a acestui nou raport; adaptorul J3 atașează acum copia exact citită și selecția/pinurile V1 prin URI/SHA. Nu s-a modificat politica de rendering J0. Cele trei refuzuri de pregătire sunt output existent, output în checkout și cache corupt; nu au pornit build/ASR/rețea sau creat output-ul refuzat.

Cele două artifact-proof-e2e au câte un witness DEVELOPMENT/edacc-00711/CLEAN/Catalan, cu WER strict 35%, S/D/I=4/3/0 și 20 de cuvinte reference: quality FAIL, exit 1, zero ERROR/SKIP/container failure, toate cele 105.760 de sample-uri livrate. Referința și ipoteza integrale sunt aceleași în Extent/fallback. Acest witness nu consumă V2. Niciunul dintre cei trei candidați EOF development nu este adoptat; cele 94 eșecuri V1 rămân intacte.

Browser QA pe rapoartele finale: mouse/Enter/Space, comparații colapsate inițial, vecin independent și End până la ultima comparație în ambele renderere. Tabelul CLEAN are 354 comparații și 355 rânduri cu header; viewport-ul bounded are 500 px. Ultimul rând edacc-09037 păstrează false/false. Extent ajunge la circa 31.367 px, fallback la 23.703 px. Atașamentele arhivate sunt referințe locale cu URI și SHA vizibile; nu pretindem că întregul lor JSON este inline. Cazul E2E are separat Reference / complete și Transcript / complete inline. Replay-ul derivat al celor trei sumare arată explicit INCOMPLETE și 48 / 22 / 26 în ambele renderere; rata parțială nu primește acceptanță completă. Preview-ul efectiv rămâne 240.

Dovezile includ final-extent-audit.png, extent-coverage-browser.png, preparation-negative-proof.json, portable-study-proof-corrected.log și logurile numite mai sus, sub rădăcina TMP a acestui increment. Pregătirea portabilă pozitivă a refăcut toate cele 84 de variante și manifestul exact 254e7e95ecc9e72bc4fb415f51acf1c5e8ef627624a868e5d9abb19ac19574ec, înainte de completarea metadatelor finale de audit. Nota tehnică rămâne 87/100; dezvoltarea următorului candidat și review-ul independent V2 au criterii active, fără ToDo duplicat pentru mecanismele deja livrate.

Promovarea selectivă prin AtfPromotionGuard a livrat 42 de fișiere, păstrând contribuțiile paralele. post-promotion-integrity.json verifică toate cele 431 de intrări baseline și cele 42 de rezultate aprobate: zero diferențe. post-live-governance.log are 67/67 PASS, zero FAIL/SKIP/container failure, cu clase compilate în TMP și citire efectivă din live; nu s-a compilat în checkout. Core C2, Reporting J10, cele șapte module și fixture-urile audio protejate sunt nemodificate. Manifestul aprobat, backup-urile și promotion.log rămân în rădăcina TMP a acestui increment.

## 2026-11-01 - Explicit native family and canonical JSON startup

Owned source stage: %TEMP%/j3-runtime-2c47fd9403bd/stage. Live starts from
431 source/deployment files. Core C2, Reporting J10, root catalog and historical
provenance remain protected. No Recording/ASR/model preparation is enabled in
default tests. English README/atlas changes preserve the separate holdout work.

The pinned SDK autodetection constructs an additional ONNX session. Four
native no-audio ABBA probes use the same artifacts, two threads and 30000 ms
budget: AUTO 13066.6 / 18526.1 ms; explicit ZIPFORMER2 8629.0 / 7852.2 ms.
This motivates schema 3 with exact modelType and compatible schema-1/2 AUTO
migration, without inferring from modelName. The preparation manifest/script
now generate that explicit two-thread profile. All six hashes, corpus
references, text policy, padding and resource/time limits are unchanged.
Both independent pin-verification passes remain.

The first real explicit-family matrix still contains one 30000 ms startup
TIMEOUT; last phase CREATING_RECOGNIZER follows about 11 s of YAML profile
loading and another 7 s before native construction. Extent has 11 PASS / seven
ERROR; fallback 12 PASS / six ERROR, eighteen cases each. All six file quality
cases pass in each renderer. Those failures are retained, not relabeled.
The final child reads only canonical bounded JSON and no longer loads YAML
or SnakeYAML; strict binding, full pins and actual native construction still
precede READY. Codecs prepare their real readers/writers before readiness.

Startup and request operations use one monotonic budget including preparation,
write and reply parsing rather than restarting the wait after those costs.
Timeout context identifies startup or command/sequence. Speech-owned bounded
phase markers are shared with capture; incomplete markers cannot replace the
last complete record. CLOSE preserves diagnostic overflow and unconfirmed
cleanup. Native uncertainty poisons the owner without resend/replay.

The first targeted selection passes 95 Speech and four consumer tests; three
native opt-ins skip. After canonical JSON, the focused selection passes 61
Speech and four consumer tests; three native opt-ins skip. The 14 connection
regressions require malformed cases to execute rather than accept TIMEOUT,
prove one failed OPEN was not resent, preserve startup phase/cause, contain a
missing runtime and retain late CLOSE diagnostic overflow. Schema/type and
owned JSON negatives reject null/coerced/unknown/missing/oversized/truncated
input. No gate is increased.

Final real matrix uses the generated profile in prepared-guest-runtime,
with every effective thread/frame/resource/deadline setting compared with the
original two-thread run profile before execution. Both renderers execute
18 cases, zero SKIP or container failures. Twelve independently started native
workers publish READY; no startup TIMEOUT remains in that finite matrix.
Six original WAV quality cases and all four paced/cancel session cases PASS
in each renderer, preserving the 1000 ms tail and original WER gates.
Extent has 13 PASS / five ERROR: the two projection fixtures and one finite
microphone capture/ASR lifecycle pass; five source attempts reject a later
native discontinuity. Fallback has 12 PASS / six ERROR: all six source
attempts reject later discontinuity. No failed source becomes a complete
transcript. One finite microphone technical result is not stable continuity
or independent acoustic acceptance.

The initial source matrix has twelve discontinuity receipts: eight maximum
observed Java ingress gaps below the 100 ms buffer, four above. This statistic
does not measure start-to-first-packet, host backend or driver service. A
separate two-source diagnostic keeps real zero output active after a one-second
initial preroll; both still reject a later flag. No guessed capture silence,
VM/timer/volume/privacy/driver change or duplex workaround is delivered.
The operator confirms Windows 11 Home 10.0.26300 host, WASAPI/HostAudioWas,
Realtek output, Intel Smart Sound input and HDA/STAC9221. Guest/host version
7.2.22 is observed separately. Host rates/buffers/ISR timing remain unmeasured;
no whole-host audio acquisition or upstream physical continuity is claimed.

A separate audit-chain gap is documented: a rejected source and cancelled ASR
session retain raw files separately, but have no OPEN identity/reference link
before first partial. This does not weaken the existing failure/no-final rule.
Continuous guest capture, correlated host timing, broader pressure and
independent source quality remain acceptance work, not claims of this fix.

The original affected-module clean reactor passes 468 cases: 447 PASS and
21 explicit opt-in SKIP, zero FAIL/ERROR; governance is 67/67. No task capture
directory was added by the default run. A final live drift audit then observes
42 concurrent changes (455 files), including the independent reference-study
increment. The four shared paths are reconciled in a fresh owned
reconciled-stage: the consumer adds only native model-selection metadata on
top of the new coverage/supporting-artifact code; three document EOF additions
retain both increments. Speech production Java initially matches the final
real matrix. A last invalid-input hardening then rejects a canonical JSON null
root explicitly rather than exposing a later NullPointerException; valid
profile parsing is unchanged. The original stage and logs are kept.

The reconciled affected-module reactor is BUILD SUCCESS: 491 cases, 465 PASS,
26 explicit opt-in SKIP and zero FAIL/ERROR; governance is 67/67. Default tests
add no capture directory. The final null-root/missing-modelType negatives and
connection/projection selection pass 24/24 without native opt-ins. The merged
consumer separately repeats six original native WAV quality cases and two
projection fixtures: 8/8 PASS per renderer, zero SKIP or container failures.
No V2 holdout inference is consumed by this increment.

Browser QA covers both final native matrices and the merged six-file quality
reports. Expected/actual model selection is ZIPFORMER2; the original WER limits
and final comparison row remain visible. Assertion groups start collapsed,
open through mouse/Enter, close through Space and preserve neighbor state.
Worker profile/settings/command/stderr references remain available. The finite
microphone receipt scrolls through its final workerCpuNanos field and closing
brace; source discontinuity retains ERROR and no complete-result claim. System
still displays effective preview 240. The existing Extent/fallback System-row
parity gap belongs to J0; Reporting implementation and binaries are untouched.

Delivery uses the reconciled 455-file live manifest, an explicit 33-path
approval list, recoverable backups and Core AtfPromotionGuard. Task-local
promotion/integrity logs and the separate live-reading governance result are
the delivery evidence; builds, models, captures and reports remain in TMP.
Continuous guest capture, pre-partial source/ASR identity correlation and
independent physical-source quality remain active feedback with no PASS claim.

## 2026-11-01 - Guest packet timing and timeout diagnostic retention

Owned stage: %TEMP%/j3-continuity-1bbeb962e79b/stage; baseline 459 files.
All builds, runtime, audio diagnostics and reports stay in this task's TMP.
Core C2, Reporting J10, seven modules, provenance and audio fixtures remain
unchanged. No startup/stop/wall/native-loss/ASR-tail/WER gate is increased.

CapturePacketTrace retains a fixed 32-row raw packet timing tail. Native
Start entry/return, first observed packet, event/clock-service calls,
read/ingress and the rejected original flags/position/QPC remain distinct.
Only terminal persistence touches disk; no waveform is added. Consumer main
projects a bounded complete text body and SHA reference in both renderers.
The [atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md#bounded-packet-timing-diagnostics)
defines UNKNOWN, omitted diagnostic rows, UTC bracket and per-packet ACCEPTED.
The source completion protocol and PCM queue policy are unchanged.

The first aggregate trace matrices execute fourteen cases per renderer:
eight PASS (six original WAV quality and two projection fixtures), six source
ERROR each. Seven of twelve observed maximum packet gaps are below 100 ms.
Two separate bounded GC/safepoint probes yield finite microphone delivery
and a loopback discontinuity after 230.02 ms, with no recorded loopback GC or
safepoint. The later split trace separates a 279.27 ms event-wait call from
clock service below 0.97 ms in that same source attempt. These are observed
call durations, not isolated OS/VM causation or a latency SLA.

The clock-start-order ABBA diagnostic yields A1 reject, B1/B2 reject and A2
finite delivery. The variant remains TMP-only. A finite technical microphone
or loopback result does not certify sustained continuity or acoustic quality.
All four attempted owned guest ETW session starts are denied (2147942405);
none is created. The operator supplies the host VBox.log locator and confirms
it is outside the sole X: mapping. No host log was read, no unrelated session
stopped and no OS/VM/driver/privilege/volume/privacy change made.

The split standalone matrices again pass all six WAV quality and both
projection fixtures per renderer. One source shows primary transport TIMEOUT
while its failed native receipt remains only as wire. The final parent now
retains that receipt after bounded termination as secondary diagnostic and
JSON. FAILED, STOPPED, truncated and foreign late-receipt negatives retain
TIMEOUT, deny evidence/final, retain primary cause and release artifacts.
No uncertain prefix/control is replayed. The original failed checkpoint is
preserved; its wire is not retrospectively rewritten as a successful case.

The full seven-module clean reactor before the final parent hardening passes
848 cases: 822 PASS, 26 explicit opt-in SKIP, zero FAIL/ERROR. Default capture
directory count remains twelve. The final affected-module reactor passes
503 cases: 477 PASS, 26 opt-in SKIP, zero FAIL/ERROR; governance is 67/67.
Logs: default.log, final-default.log, pre-split, native-*, order-probe.json
and gc-probe-* under the owned task root. No V2 holdout inference is consumed.

Fresh combined LiveCaptureSuite results on the final source, eight cases per
renderer, including two fixture cases and six actual source attempts:

| Renderer | PASS | FAIL | ERROR | SKIP |
|---|---:|---:|---:|---:|
| EXTENT | 2 | 0 | 6 | 0 |
| FALLBACK | 2 | 0 | 6 | 0 |

These physical failures remain failed acceptance. Browser QA, the selective
promotion manifest/backups, final live SHA inventory and live-reading
governance are retained as separate delivery evidence. Host/guest scheduling
correlation, continuous native continuity, pre-partial source/ASR identity
correlation and independent physical-source quality remain active feedback.

## 2026-11-01 - Portable host ETW and VBox collection preparation

Owned staging: %TEMP%/j3-hostdiag-9dc894059327/stage, baseline 462 files.
The increment changes operational tools, test-only script contracts and
documentation. Core C2, Reporting J10, seven modules, speech implementation,
audio fixtures, native profiles and all existing acceptance gates are intact.

The [diagnostic atlas](../../tools/speech/diagnostics/README.md) owns the portable
collector, WPR profile, interruption recovery and explicit guest metadata
export. Host commands always include their ID-derived named instance. A
controller lease refuses concurrent recovery; manifest/profile tampering,
existing/checkout/VM output, invalid ownership, zero-without-ETL, denied start
and failed cleanup remain explicit failures. No default/global WPR cancel,
VM command, elevation, execution-policy change or transfer service is added.

Snapshots retain exact initial-length prefixes from shared read-only handles,
hashes and clock brackets. Native stdout/stderr retain original bytes, unique
names and hashes. WPR observes audio and scheduling/DPC/ISR through bounded
memory buffers, without sampled-profile interval changes. Host markers carry
the shared ID; guest export keeps missing files explicit and excludes PCM,
transcripts and models. Export does not infer an ASR identity or source PASS.

governance.log and final-governance.log are BUILD SUCCESS: 133 Kit plus 69
governance cases, zero FAIL/ERROR/SKIP with the explicit allowed PowerShell.
The final source focus final-contracts.log passes 40 cases, including 60
controlled PowerShell contract checks. They exercise actual files, leases,
hashes, literal arguments, nonzero stderr and owned-helper timeout; ETW and
host boundaries are controlled fixtures. default-opt-in.log independently
has parser PASS and functional SKIP without the explicit executable property.
These tests never open audio or create an ETW session.

Windows PowerShell 5.1 parses all four scripts. Its local -File policy blocks
execution; no policy is changed. Functional checks execute the already
permitted PowerShell 7 runtime. Read-only WPR enumeration accepts the generated
profile on this guest. A ZIP containing the six portable source/docs files
and a bundle manifest is CRC/SHA verified, extracted outside the checkout and
successfully exercised in PLAN_ONLY; profile enumeration passes there too.
bundle-proof.json retains the archive SHA and per-file manifest verification.

Actual elevated host acquisition, ETL coverage/loss review, measured clock
offset/drift, causal attribution and continuous physical acceptance remain
open. The host VBox.log locator remains operator-provided and was not read
from this guest. Current X: mapping, VM/audio settings, privileges and source
quality/latency policies remain unchanged. Tracing overhead and independent
clock domains are explicit review limits. Script preparation is documented
as delivered rather than duplicated as an active implementation ToDo.

Selective Core promotion uses the explicit live manifest, backups and full
SHA inventory. Live-reading governance is run separately with the same
explicit permitted PowerShell. The portable ZIP and all test/build artifacts
remain in this task's TMP; only source and documentation are synchronized.

## 2026-11-01 — host trace stop timeout și handoff către VM

J3 `test-compile` a trecut în stage-ul propriu TMP înaintea capturii; testele
nu au fost executate. Prima lansare WPR a refuzat selectorul
`HostAudio.wprp!ATFJ3Host.Light.Memory`; `wpr -profiledetails` a validat
`HostAudio.wprp!ATFJ3Host.Light`. Corecția punctuală este în
`tools/speech/diagnostics/SpeechDiagnostics.psm1` și rămâne necomisă.

Captura host cu ID
`ef31daa9-6ee1-4e3b-9fd8-f8d2df9d425a` a pornit la 19:22:11 UTC și a încheiat
fereastra la 19:25:12 UTC. Statusul WPR: 0 evenimente pierdute. `wpr -stop` a
depășit deadline-ul nativ de 60 s; anularea scoped a reușit, WPR nu mai
înregistrează, iar receipt-ul rămâne `FAILED / CANCELLED`, fără a pretinde un
ETL complet.

Salvarea offline din fișierele WPR temporare a produs
`%TEMP%/ATF-J3-host-028f00f3f43d41b482f74b9248363217/host-recovered-partial.etl`
(80.740.352 bytes, SHA-256
`947f43e7181bf627e53b9d27320404d184cb884501e3a39e7a1128ca1a3275c6`).
`tracerpt` a procesat 1.810.819 evenimente cu 0 pierdute pe 190 s. Acest ETL
este recuperat/partial, nu schimbă verdictul WPR și nu certifică acoperirea
markerelor ori a audio-ului.

Nu a fost confirmată probă guest în fereastra respectivă; exportul guest și
corelarea pe același ID lipsesc. Handoff-ul rămâne deschis până când ownerul VM
rulează o probă device precompilată după `ATF_HOST_TRACE_READY`, exportă exact
artefactul pe același ID și WPR finalizează `-stop` în termenul bounded declarat.
Receipt-ul host original și fișierele de salvare rămân în directorul TMP de mai
sus; nu s-a rescris receipt-ul ca succes.

## Reconcilierea probelor de diagnostic și raportare

Revizia din 2026-11-01 a păstrat trei rezultate distincte pentru scripturile de diagnostic. Selecția din reactor a depășit bugetul wrapperului de 60 s. O selecție izolată a eșuat ulterior în copilul controlat, la bugetul său de 10 s.

După corectarea selectorului WPR la .Light, selecția izolată a trecut 2/2 în 15,266 s cu 60 de controale. Verificarea read-only a profilului nu a pornit o captură. Execuția host înregistrată separat a rămas FAILED/CANCELLED, cu ETL parțial și fără probă guest corelată.

Componentele WAV au publicat șapte invocări cu aserțiuni în fiecare renderer. Verificarea de atunci a urmărit disclosure-ul și ultima comparație negativă. Domeniul a fost raportarea de componentă, fără inferență sau dispozitiv.

Retenția dovezii la eșec este urmărită în [DIAGNOSTICS-03](../feedback/ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence). Corelarea fizică rămâne la [MICROPHONE-01](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-microphone-01--captură-și-transcript-final-fără-pierderi-ascunse).

## 2026-11-08 — YouTube direct preview, device PCM identity and J0 build facts

The [source workflow](ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental) adds an explicit YouTube watch URL with pinned extractor and FFmpeg. The extractor selects active HLS; FFmpeg publishes PCM directly to the existing streaming session. The initial MPEG-TS remux failed on duplicate DTS with strict error handling in the local probe; direct PCM passed without relaxing that handling. Input loss and unconfirmed EOF retain the latest partial and cannot authorize a complete transcript. The Windows path checks ordered PCM and its digest at the ASR boundary against the capture receipt before calling `finish()`.

The factual documentation check adapts the secure direct-child POM reader and independent negative cases from J0's `DocumentedBuildContracts` at commit `6c6cdc94e6a09951054d12afe403d932df9ecabb`. The donor file SHA-256 is `e56632ae711d103d6083383fa2b2631e7fee5c192084ae3764a27152e9b651ec`. J3 checks the declared source module count and Test Speech's direct Test Kit scope. No J0 code, JAR, or Maven structure changes were needed.

The isolated TMP reactor passed 13 transport/capture tests, four audited component invocations with Extent J24, and 80 governance/library checks. The same four component invocations passed with fallback. A real pinned FFmpeg process decoded a local 4,097-sample WAV and retained its last partial frame. With synthetic metadata on loopback, yt-dlp 2026.10.26 blocked non-live before the first HTTP request and returned 2,048 PCM samples before release of the HLS tail. The total was 193,536 samples. This exercises transport with real binaries and bypasses the YouTube resolver.

HTML structure retained the collapsed assertion groups and expected/actual values for no FINAL, cancellation and no replay. The checks used no broadcast, model inference or physical device. The real-source proof remains in [live audio feedback](../feedback/ATF_Speech_Live_Audio_Feedback.md).

## 2026-11-08 — public YouTube EN and microphone evidence

The older FRANCE 24 URL `Ap-UM1O9RBU` was unavailable. The resolver confirmed
that [FRANCE 24 English](https://www.youtube.com/watch?v=HvZt-nh9sGg) was
live and selected HLS format 234 with yt-dlp 2026.10.26, Deno 2.9.8 and
FFmpeg 8.1.2. The actual J3 command used the pinned Kroko ZIPFORMER2 profile.
Schema 2 requires the Deno pin and disables implicit JS runtime selection.
Operator stop kept both runs partial-only.

| Run | First PCM from acquisition | First text from acquisition | PCM to first text | PCM acknowledged / read |
|---|---|---|---|---|
| YouTube window 1 | 7.727 s | 7.991 s | 263 ms | 478,720 / 478,720 |
| YouTube window 2 | 6.340 s | unavailable | unavailable | 798,720 / 798,720 |

Window 1's external process-start-to-text was 24.056 s. Window 2's worker
startup was 2.881 s; its 49.92 s PCM prefix was nonzero (peak -15.7 dBFS)
and no nonblank text was emitted before the operator stop. Neither run
measured the broadcaster's clock, missing upstream samples or acoustic WER.
The available English captions were automatic. Both local counts were
reconciled against the Sherpa cancellation receipt and retained PCM length.

The guest exposed `Microphone (High Definition Audio Device)`. The explicit
speaker-to-microphone fixture could not complete native continuity. With a
100 ms buffer WASAPI rejected packet 6 after 5 accepted packets, with 780
samples captured and none published. With a 250 ms diagnostic buffer it
rejected packet 36 after 35 accepted packets, with 5,656 captured and
5,120 published and processed. The largest observed ingress gap was
167.635 ms in the second run. Both receipts record zero queue drops; native
loss size, physical host routing and microphone WER are unproven. No
discontinuity rule or default buffer changed. The worker diagnostic now
matches the trace's one-based packet sequence and distinguishes its cause.

The separate file control passed all six original gates with the same
runtime/model, including WER 0/10 (S/D/I 0/0/0, maximum 0.15) on the pinned
playback phrase. This does not certify microphone or YouTube quality.
Both microphone Extent reports retain the actual failures. The YouTube
reports carry local transport comparisons as observations, without an
acoustic verdict. All audio, profiles and reports remain in owned TMP.

## 2026-11-08 — referenced YouTube window and guest trace

The operator-selected [QA Teams video](https://www.youtube.com/watch?v=efFkyPJzO8w)
provided automatic captions only. J3 replayed its first 35 s as a separate
timing observation. The 16 s [NASA Video window](https://www.youtube.com/watch?v=xSdHina-fTk)
used the publisher's original English caption track `en-Jyun0WSqg2k`. The
first four cues and the audio window were hashed before inference. Only
speaker labels were removed from the reference. Both windows were VOD.

| Window | First text from replay start | Delay after the triggering frame was due | PCM read and acknowledged | WER |
|---|---|---|---|---|
| QA Teams, 0–35 s | 1,037.411 ms | 77.411 ms | 560,000, matching SHA-256 | unavailable |
| NASA, 0–16 s | 2,313.796 ms | 73.796 ms | 256,000, matching SHA-256 | 45.45%, 10/5/0 S/D/I, 33 words |

The first text and EOF tail are now measured on the same post-OPEN replay
clock. The local tails were 157.028 and 92.573 ms, respectively. Both retained
WebM files had a maximum observed packet timestamp gap of 1 ms and no
overlap. These observations cover local files and replay. The upstream
loss and broadcaster-to-text delay are still unmeasured. A separate
punctuation-insensitive NASA diagnostic gave 40.63% over 32 words. The
existing WER normalization remains the authority for the 45.45% result.
Extent and fallback classify both WER observations as informational.

The guest microphone E2E probe `b6107ccf-c2c6-4ea0-90c8-f1dd28920a02`
rejected packet 20 after 19 accepted packets. The worker captured 3,056
samples, published 2,560 and recorded zero queue drops. The largest
observed ingress gap was 49.864 ms. The packet carried the native
discontinuity flag. The probe produced a failure report and a
metadata-only export of that exact capture. The Windows host and its
VBox.log were inaccessible from this guest. The collector bundle and
prebuilt guest launch were prepared, with no matching host ETL available
for this invocation. Host attribution, native loss size, microphone WER
and microphone-to-text latency remain unresolved.

The worker lifecycle verification exposed a race in the STOP fixture. Its
synthetic producer could continue after the intended fourth packet until the
controller consumed STOP and could overflow its queue. The fixture now sends
exactly four packets in that scenario. The explicit overflow and deadline
fixtures still produce continuously.

## 2026-11-08 — correlate microphone failures to the exact ASR session

The stream port now exposes a diagnostic reference after OPEN. The live
capture failure artifact links the ASR terminal receipt with the session ID,
acknowledged sample count and SHA-256 when available. The guest export and
report use the existing failure artifact. The primary capture error remains
the thrown error.

The VM microphone rejected packet 33 after 32 accepted packets. The largest
observed guest ingress gap was 26.090 ms. The worker captured 5,169 samples,
published 5,120 and recorded zero queue drops. The linked Sherpa receipt was
CANCELLED and confirmed 5,120 samples. The ID and hash reconciled with the
receipt on disk. The exported failure artifact matched the original bytes.
Native loss size, microphone WER and host attribution remain unresolved.

Controlled checks cover failure before the first frame and after an accepted
partial. Both cases verify the exact receipt reference and original error,
one cancellation and zero finalizations.


## 2026-11-17 — Speech Lab Web și Android

Chess Lab din J7, observat la baza `09ad5fb`, a furnizat modelul de
adaptoare, gruparea acțiunilor și reperele vizuale. J3 păstrează
validarea audio și inferența în Java. Lansarea din CLI și HTTP
folosește aceeași operație de fișier. Browserul și APK-ul deschid
aceeași pagină în română. Gradle rămâne separat de reactorul Maven.
Vezi [fluxul și instrucțiunile](../architecture/ATF_Speech_Interfaces.md).

Buildurile au rulat în TMP. APK-ul de debug a fost verificat cu
apksigner și a pornit în emulator. La transcrierea reală, serviciul
a primit WAV-ul și motorul a confirmat versiunea 1.9.5, dar nu a
produs transcript. Timeout-ul clientului a fost de 75 s; profilul
motorului a rămas nemodificat. Invocarea nativă separată a blocat
și cu unul, și cu patru fire. Nu există WER sau TXT real pentru
această rulare. Acoperirea rămasă este în
[feedback](../feedback/ATF_Speech_Interface_Feedback.md).

Probele de componentă verifică originea, autentificarea, dimensiunea,
textul integral, accesul exclusiv și curățarea. Prima probă negativă a
prins o cursă între răspuns și curățare. Răspunsul se scrie acum după
eliberarea motorului. Raportul componentei are câte un grup colapsabil
și limita 240 pentru previzualizarea fiecărui caz.


În Chromium, proba cu motor controlat a verificat la 360 și 1120 px
alegerea datelor, SHA-256, revenirea după un fișier invalid, focusul
și descărcarea intactă a textului UTF-8, inclusiv finalurile de linie.
`SpeechWebComponentTest` a trecut individual și prin
`SpeechWebComponentSuite`. Au trecut 58 de verificări de guvernanță.
Fluxul complet prin selectorul Android rămâne de calificat.


## 2026-11-17 — Microfon și text live în browser

Speech Lab folosește meniul compact Chess Lab drept reper pentru panourile
de captură și transcriere. AudioWorklet trimite PCM16 mono la 16 kHz la
adaptorul HTTP. Sesiunea Sherpa confirmă eșantioanele și publică revizii
care înlocuiesc doar coada textului. Oprirea închide captura, trimite
ultimul fragment și așteaptă rezultatul final înainte să ofere TXT.

Chromium a primit WAV-ul JFK prin dispozitivul de microfon pentru test.
Motorul Sherpa real a procesat 179 072 de eșantioane prin 70 de fragmente
HTTP continue. Pe această rulare, primul text a apărut la 4,04 s după
„Se ascultă”, iar rezultatul final la 0,56 s după oprire. Comparația cu
referința independentă a dat 0 erori din 22 de cuvinte. TXT-ul descărcat
coincide octet cu octet cu textul final. Prima pornire a expirat în etapa
de încărcare nativă. Rerularea a păstrat limitele profilului.

La 360 și 1120 px am verificat panourile și zona de transcriere. Cu 70
de rânduri și patru actualizări consecutive, citirea într-o zonă mai
veche a păstrat poziția. Butonul de revenire la final a funcționat de la
tastatură. Testul de componentă acoperă și ordinea PCM, anularea,
separarea textului parțial de rezultat și revizia la o limită Unicode.

[Instrucțiunile Web](../architecture/ATF_Speech_Interfaces.md#pornire-web) pornesc
serviciul local. [Feedback-ul](../feedback/ATF_Speech_Interface_Feedback.md)
urmărește microfonul fizic, pornirea la rece și calificarea APK-ului.


Prima probă pe portul implicit a pierdut începutul mostrei când browserul
a deschis dispozitivul în timpul pornirii motorului. Pagina așteaptă acum
confirmarea Sherpa înainte să ceară microfonul. În proba de regresie am
întârziat cererea HTTP cu 4,2 s și am verificat că browserul încă nu
ceruse dispozitivul. Cu un worker pornit la rece, au sosit 180 480
de eșantioane prin 71 de fragmente. Primul text a apărut la 3,20 s după
„Se ascultă”, iar finalul la 0,58 s după oprire. Textul final a coincis
cu referința de 22 de cuvinte și cu cei 107 octeți din TXT. Verificarea
folosește un dispozitiv audio de test Chromium.


## 2026-11-17 — Sanity Web și regresii de componentă

Revizia Web a reprodus pierderea transcrierii anterioare după refuzul
permisiunii la o a doua pornire și pierderea focusului la schimbarea stării.
Pagina păstrează acum rezultatul final și exportul până când captura
următoare începe. Comenzile de pornire, oprire și export primesc focusul
atunci când acțiunea a venit de la tastatură. Comanda activă folosește
accentul din meniul Chess Lab.

Au trecut șapte cazuri HTTP prin suita SpeechWebComponentSuite, opt
regresii Sherpa, trei probe AudioWorklet și 58 de verificări de guvernanță.
Sanity-ul browserului verifică trei porniri, refuzul permisiunii, păstrarea
TXT, focusul și scroll-ul cu text nou. Lățimile verificate sunt 320, 390
și 1180 px. Toate cele șapte cazuri Extent s-au expandat și au afișat
ultima aserțiune cu limita 240 pentru previzualizare.

În proba acustică scurtă, dispozitivul audio Chromium a livrat WAV-ul JFK
motorului Sherpa real. Au fost confirmate 177 664 de eșantioane prin
70 de fragmente. Primul text a apărut la 3,47 s după începerea capturii,
iar finalizarea a durat 0,42 s. Comparația independentă a dat zero erori
din 22 de cuvinte. TXT-ul a coincis cu rezultatul final. Au existat și
porniri expirate înainte de READY și o rerulare fără text parțial în
termenul probei. Stabilitatea fizică și pornirea la rece rămân deschise.

Checkoutul de publicare a expus conversia CRLF a unor POM-uri livrate.
Regula Git pentru lib păstrează octeții publicați. POM-urile au fost
verificate față de exemplarele incluse în JAR-urile existente înainte
de repetarea guvernanței. Toate output-urile rulărilor rămân în TMP.


## 2026-11-17 — Probă Web live și nivelul microfonului

Pagina deschisă din adresa Web a README-ului afișează acum nivelul PCM
capturat. Indicatorul se resetează după oprire. Sanity-ul de browser
verifică și variația sa, păstrarea rezultatului la refuzul permisiunii,
focusul și scroll-ul. În captura video cu dispozitivul audio de test
Chromium și Sherpa real au apărut nouă revizii înainte de oprire.
Cu referința JFK și o coadă scurtă de liniște, au fost confirmate 211 072
de eșantioane prin 83 de fragmente. Primul text a apărut în 3,54 s,
finalizarea a durat 0,38 s, iar comparația a dat zero erori din
22 de cuvinte. TXT-ul coincide cu textul final.

Captura fizică prin Edge a livrat PCM și a încheiat sesiunea, dar nu a
produs text din redarea la volum 1%. Proba B a activat reglajul automat
de nivel și reducerea zgomotului. Rezultatul a rămas gol, inclusiv la
reprocesarea acelei intrări cu amplificare fără clipping. Acceptanța
fizică rămâne în feedback. Variantele A/B nu au schimbat profilul sau
pragurile modelului, iar setările de captură ale produsului sunt păstrate.

## 2026-11-17 — Web găzduit și inferență în browser

Linkul Web din README se mută la GitHub Pages, după linkul APK ToDo.
Adaptorul static reutilizează interfața existentă și decoderul oficial
Sherpa 1.13.5 WebAssembly, cu modelul EN 2023-06-21. Microfonul rămâne o
comandă explicită. AudioWorklet transmite PCM workerului local; nu există
încărcare audio pe un server și nu este necesar un proces Java pornit pe VM.
Build-ul verifică arhiva oficială prin SHA-256, extrage numai patru fișiere
runtime și produce un manifest cu adrese runtime/<SHA-256>. Modelele și
compilarea rămân în TMP. Cele patru module Maven sunt păstrate.

Componentele JS verifică pozițiile PCM, conversia, textul Unicode complet,
padding-ul exclus din durată, eliberarea sesiunii și termenul de 5 s.
Proba de browser execută inferență reală pe fixture-ul verificat prin SHA,
cu referința și pragul independente din corpus. Auditul recepției se face
în Java și publică assertions Extent, cu preview de 240 de caractere.
Această probă nu este acceptanță pentru microfonul fizic.

A/B-ul Chromium a separat eroarea de harness: fără opțiunea dedicată
fake UI, getUserMedia refuză captura cu NotSupportedError; cu ea, atât
fixture-ul original cât și varianta cu header simplificat se deschid.
Nu s-au modificat pragurile ASR și nici permisiunile produsului.

Corecție de evaluare: zero erori din nota exploratorie precedentă a
însemnat comparare fără punctuație. WER contractual folosește NFC, litere
mici și spații, păstrând punctuația. Nu folosim acea valoare exploratorie
pentru a închide calitatea. Proba WASM inițială a dat 3/22 = 13,64%, sub
pragul existent de 20%, 21 de revizii, primul text la 921 ms și STOP la
519 ms. Rezultatele finale și limitele rămân în feedback-ul interfeței.
Proba A/B de resampling a păstrat explicit eșecul 16 kHz, WER 6/22.
Web-ul găzduit folosește acum rata nativă AudioContext, cu conversia
oficială Sherpa la rata modelului. Padding-ul și pozițiile folosesc aceeași
rată. Cele 11 componente JS includ 44,1/48 kHz. Două probe native 44,1 kHz
au păstrat fraza JFK completă și WER 3/22; cea pe pachetul a272df97 a dat
21 de revizii, primul text la 1757 ms și STOP la 567 ms. Aceasta nu
certifică microfonul fizic și nu elimină necesitatea probelor lungi.
Pe pachetul nativ a272df97, proba de tăcere a dat zero cuvinte și STOP
481 ms. Sanity-ul HTTP izolat a trecut cele trei sesiuni, refuzul
permisiunii, păstrarea textului anterior, tastatura și scroll-ul la 70 de
rânduri. O rulare concurentă cu build-ul nu ajunsese la final după STOP;
nu o declarăm reparată prin simpla repetare. Feedback-ul cere trasare
AudioContext/worklet sub încărcare și recuperare după timeout.
## 2026-11-17 — subtitrări independente, litere și endpoint Web

Corpusul development Sintel folosește video-ul MDN de 120 s, WebVTT EN public
și trei ferestre selectate înainte de inferență. Source commit/SHA, FFmpeg și
WAV-urile sunt fixate în manifest. Media rămâne în colecția externă
C:/work/atf-j3-audio-collections; pregătirea explicită s-a reprodus cu aceleași
hash-uri. Transcriptul public al filmului YouTube a fost accesat și exportat
în Browser MCP. Timpii lui nu sunt cei ai excerptului; nu îi interschimbăm.

Workerul de producție prezintă majusculele uniforme cu litere naturale,
păstrează textul brut și integrează endpoint-ul oficial Sherpa cu reset care
reține segmentele precedente. Nu deduce semantic toate întrebările sau
virgulele. Prefixul, flush-ul, rata, decoderul și pragurile sunt neschimbate.

| Probă locală | Baseline public | Candidat | Stare candidat |
|---|---:|---:|---|
| Sintel A · 8,8 s | WER 2/12 = 16,67% | 0/12 = 0%; STOP 416 ms | PASS |
| Sintel B · 9 s | 5/17 = 29,41% | 3/17 = 17,65%; STOP 283 ms | PASS |
| Sintel C · 23,85 s | 13/29 = 44,83% | 12/29 = 41,38%; STOP 309 ms | FAIL păstrat |

Acestea sunt inferențe WASM reale, accelerate, prin workerul construit și
verificat prin manifest, fără browser sau microfon. WER este recalculat de
Java, cu punctuație și diacritice. Nu echivalăm recunoașterea lexicală cu
îmbunătățirea punctelor adăugate de prezentare. Ultima omisiune din C cere
audit audio–referință înainte de a fi atribuită unei pierderi PCM ori decoderului.

16 componente Node și suita Java cu 12 cazuri au trecut. Cele cinci probe
noi de referință verifică hash-uri, timeline, cue-uri tăiate/suprapuse,
origin automat/tradus, text complet peste 240 și WER strict. Auditul explicit
al celor trei recepții a produs două PASS, un FAIL, zero ERROR/SKIP și exit
Maven non-zero. Extent păstrează aceeași stare, referința completă, S/D/I,
TXT, assertions colapsabile și ultimul rând FAIL; a fost inspectat în Browser MCP.

În proba fizică anterioară, URL-ul public a produs 22 revizii, TXT de 181 bytes
și STOP de 454 ms pe microfon real HDA, fără referință independentă. Nu există
WER fizic. Driverul extern vechi a eșuat la închiderea browserului; nu numim
acea rulare test E2E complet reușit. Captura confirmată de 55,77 s pe o fereastră
mai lungă cere în continuare trasare de ceas. TXT-ul sesiunii MCP a fost salvat
local pe Windows; transcripturile private nu sunt publicate în repository.

RO rămâne cerință activă, fără model RO calificat în pagina publică. Formatarea
RO din componente nu dovedește recunoaștere RO. Ghidul nou de corpus deține
pașii de rulare; feedback-ul interfeței păstrează calitatea C, punctuația
semantică, profilul RO și acceptanța fizică deschise. Cele patru module și
ownership-ul Reporting J0 se păstrează; sursele paralele și J25 nu intră în acest increment.

Verificarea candidatului de publicare, izolat de schimbările paralele, a trecut
79 de verificări de guvernanță, cu un SKIP de platformă, plus 12 componente
Java și 16 teste Node. Pe snapshot-ul dirty live, guvernanța are separat un
FAIL pentru importul `assertAll` al testului lung paralel; este păstrat în
feedback-ul de engineering. J24 din main și J25 din live au păstrat aceleași
verdicturi pentru recepțiile Sintel; upgrade-ul binar paralel nu a fost publicat.
Fixture-ul VTT este marcat `-text` pentru a păstra SHA-ul exact și pe Windows.

## 2026-11-17 — pauze, punctuație și replay EN cu subtitrări

Recunoașterea Web rămâne EN-only. Formatterul păstrează `...`, `…`, virgula,
punctul și virgula, două puncte și liniuța de continuare la endpoint; nu mai
adaugă un punct contradictoriu. Cele 18 teste Node verifică atât formatul,
cât și commit-ul segmentelor. Cuvintele, numerele și evaluarea WER rămân
neschimbate.

Am legat opt gap-uri VTT Sintel de timeline-ul PCM: 1300 ms în A, 300/450 ms
în B și 400/1200/500/1200/2850 ms în C. RMS median pe ferestre de 10 ms a
variat între 0,00071 și 0,00290. Acestea sunt observații de energie, nu
clasificare de tăcere; cue-urile nu marchează exact fonemele. Fiecare revizie
WASM nouă păstrează indexul de eșantion al blocului PCM confirmat când apare,
separat de timpul de procesare; nu este timestamp de aliniere a cuvântului.

Comparația strictă rămâne A 0/12, B 3/17 și C 12/29, cu pragul 0,20.
Experimentul de punctuație a redus un singur edit pe B, fără câștig pe A/C;
nu integrăm runtime-ul suplimentar. Componenta Web/caption a trecut 13/13.
Poarta pe recepțiile reale a dat două PASS și un FAIL păstrat pentru C
(WER 41,38%); verdictul și pragul nu au fost relaxate.

HTML-urile Extent și XML-urile Surefire au fost verificate structural; Browser
MCP a refuzat URL-ul `file:` al raportului, deci randarea vizuală nu este
confirmată în această rundă. Replay-ul curent folosește WAV-ul MDN cu VTT
public, nu captură live din playerul YouTube și nici offset-ul filmului
integral. Gate-ul următor fixează aceeași fereastră YouTube/VOD și subtitrarea
EN originală înainte de orice calibrare live; Tears of Steel rămâne candidat.

## 2026-11-18 — sesiuni Web cumulative și schimbarea vocii

WEB-01 și SPEAKER-01 au fost adăugate în cerințe și feedback-ul activ. La un
Start ulterior, textul final anterior se păstrează; partial-urile rescriu doar
segmentul activ, iar STOP îl concatenează exact o dată. Pauză/Continuă și
Curăță textul au contracte distincte, inclusiv protecția împotriva callback-urilor
întârziate. TXT-urile deja salvate nu se șterg la curățarea câmpului.

Schimbarea vocii este un posibil început de segment de vorbitor, nu dovadă de
identitate și nu semn de punctuație. Rămân separate probele component mocked
și acceptanța acustică EN pe holdout cu adnotări independente; WER, metricile de
limite, latența și resursele nu au praguri relaxate. Nu s-a antrenat un model
și nu s-a adăugat cod sau un runtime; se compară numai candidați pretrained
locali, conform regulii workspace-ului.

Actualizarea documentației a trecut 20 verificări de ancore și 18 de structură
Markdown într-un stage TMP. Nu s-au rulat probe de componentă/E2E pentru aceste
cerințe, fiindcă implementarea rămâne deschisă. Ownerii sunt Web/lifecycle în
Speech și compoziție/oracole în test; Reporting generic rămâne la J0.