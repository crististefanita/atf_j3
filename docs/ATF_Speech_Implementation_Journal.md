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

## Regula de actualizare

La fiecare increment: recitește codul live, capturează baseline-ul, fixează
expected/pragurile înaintea inferenței, rulează proba minimă, inspectează raportul
nou, actualizează ownerul și apoi elimină numai criteriile de feedback demonstrate.
Un raport verde parțial nu închide un criteriu cu familii rămase roșii.

[Build și promovare](ATF_Build_And_Execution_Safety.md) ·
[sincronizare](ATF_Workspace_Synchronization.md) ·
[testare](ATF_Speech_Testing.md).
