# ATF Speech — jurnal de implementare și reconciliere

## Pe scurt

Jurnalul păstrează deciziile și probele incrementelor. Contractele stabile
aparțin README-urilor ownerilor; lacunele active aparțin
[feedback-ului](../feedback/README.md). Niciun PASS de fixture nu închide ASR-ul real.

<a id="diagnostic-startup-and-wpr"></a>
## 2026-12-26 — Calificarea diagnosticelor Windows

Pe Windows 10.0.26300 (patru procesoare logice, PowerShell 7.7.0), fiecare
probă a lansat un proces nou cu argumentul literal controlat. Toate probele
sub sarcină s-au suprapus cu reactorul selectat `mvn -pl atf-tests -am`.
Duratele sintetizează probele finalizate, pe același ceas monoton.

| Condiție | Probe finalizate / încercate | Pornire, mediană și interval (s) | Scriere, mediană și interval (ms) |
| --- | ---: | --- | --- |
| Referință | 7 / 8 | 2,533 (1,179–4,895) | 28,847 (17,373–61,132) |
| Reactor Maven | 8 / 8 | 1,763 (0,969–4,837) | 10,218 (5,666–41,258) |

O serie anterioară, suprapusă cu Maven și un build Android, a finalizat
patru din cinci probe înainte de atingerea limitei de 10 secunde. Pornirea
a ajuns la 9,066 s în probele finalizate. Și seria de referință ulterioară
a atins o dată limita, fără fișierul copilului sau timpii acestuia. În probele
finalizate a dominat pornirea. Ordinea seriilor și activitatea variabilă de
fundal limitează concluziile despre efectul sarcinii.

WPR 10.0.26100.9818 a întors 0 pentru `ATFJ3Host.Light` și
`0xc5600611` pentru `ATFJ3Host.Light.Memory`. Răspunsul acceptat identifică
profilul XML `ATFJ3Host.Light.Memory`. Ambele apeluri au folosit
`-profiledetails`, iar planul a generat profilul fără să pornească ETW.
Reactorul selectat a trecut 92 de teste. Proba Windows a trecut 64 de
verificări, inclusiv selectorul comenzii de pornire. Windows PowerShell 5.1
a validat și sintaxa celor două scripturi explicite.
[Reproducere](ATF_Speech_Testing.md#explicit-windows-qualification)

Dovezile brute și fluxurile sunt în afara Git, în staging
`qualification-retention-83090b0`. Tabelul păstrează hashurile SHA-256.

| Dovadă | SHA-256 |
| --- | --- |
| `controlled/baseline/startup.json` | `0b73630234e623ab22bc63400b192a8ed656385b3471c1bad370862abc7fc219` |
| `controlled/loaded/startup.json` | `3f500ca360a5422165f2ff3381c3e23f542b199dcf4c075431229253ac572961` |
| `controlled/reactor.log` | `23aeb2ac0d8e229564a246f65097942ad9a2bc74cf85666e14ff70fcb274b8a2` |
| `startup-reactor-live/startup.json` | `1549b0b82f7bc4710520e6072271163e8db60008084c067998b7f82886c54ad3` |
| `wpr-read-only/wpr-profile.json` | `716c425811bcd54234f618ff0fad3fcaf00f92bb5bc3f6bb9c1cb5c3bf91ecf1` |

<a id="qualification-and-retention"></a>
### Retenție și versiunea Android preview

Arborele curent păstrează politica pentru rapoarte și fixture-urile sursă.
[Proveniența bibliotecilor](../../library-provenance.json) indică dovada istorică Reporting j34.

`artifacts/` conține README-ul cu politica de retenție, de 291 de octeți.
Cele două fișiere Reporting j34 retrase din arborele curent însumau 1.931
de octeți. Istoricul publicat păstrează dovada originală.

Revizia RAG a selectat [traseul Android](../architecture/ATF_Speech_Interfaces.md#impact-android-install)
pentru manifest și activitate, cu ambele căi acoperite. Gradle 9.6.1 și SDK 36
au reconstruit `app-debug.apk` (883.664 de octeți). `apksigner` a verificat
candidatul debug semnat local și versiunea preview publicată. Ambele declară
`ro.atf.speech.android`. [Versiunea Android preview](https://github.com/crististefanita/atf_j3/releases/tag/android-v0.1.0)
conține APK-ul semnat și fișierul său SHA-256. APK-ul descărcat, de 656.701
de octeți, corespunde sumei publicate și valorii fixate în CI
`dc66494f0a1790bc2ae26ed7c4042f8e6234656a3e0c9d46fcd9d1b0ecca7bad`.
Proba locală acoperă buildul, semnătura și identitatea pachetului. Pornirea
în emulator și acceptanța interfeței găzduite aparțin
[fluxului Android](../../.github/workflows/speech-android.yml). Rezultatul
RAG, APK-ul debug și jurnalele de semnare sunt în
`qualification-retention-83090b0`, în staging. Hashul SHA-256 al
`android-preview/qualification.json` este
`cff258295dac33a66aad6d5711ea307eb3b14e100dd187a099ce8958cb75bf94`.

<a id="diagnostic-failures-and-report-categories"></a>
## 2026-12-26 — Dovezile eșecurilor și categoriile din raport

Selecția Windows a trecut patru teste JUnit, inclusiv contractul PowerShell
activat explicit, cu 63 de verificări controlate. Un proces copil cu eșec
intenționat a lăsat o dovadă ale cărei copii limitate și hashuri SHA-256 au
fost verificate după eliminarea directorului său de lucru. O probă separată
cu timeout la nivelul părintelui a confirmat terminarea copilului observat
și consemnarea PID-ului său.

PowerShell consemnează faza copilului înainte de apel și rezultatul înainte
de următoarea aserțiune. Ieșirea nativă cu codul 7 și timeout-ul nativ au
rezultate distincte. [Calificarea ulterioară](#diagnostic-startup-and-wpr)
acoperă pornirea sub sarcină Maven și selectorul WPR instalat.
[Feedback pentru diagnostic](../feedback/ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence)

La o rerulare cu Windows PowerShell 5.1, un jurnal al procesului părinte era
încă deschis când JUnit a curățat directorul temporar. Procesul părinte
colectează acum stdout și stderr în buffere limitate și scrie și închide
el însuși fișierele jurnal.

Au trecut cinci teste pentru raport. În browser, Extent și fallback au
afișat `Component assertions` și `E2E assertions` pe probele respective.
Extinderea pasului E2E a afișat aceeași valoare așteptată, aceeași valoare
observată și același verdict de eșec în ambele rapoarte. Probele verifică
alcătuirea raportului.

Rularea izolată din `diagnostics-33b4a3b7` păstrează rezultatele JUnit
și rapoartele HTML. Fișierul `focused-tests.log` are SHA-256
`6dba6e5f52b9608a06decaf11da423ada9f1d79d0801d093391b431e2132fb38`.

<a id="process-and-report-checks"></a>
## 2026-12-20 — Ieșirea procesului și raportul pentru WAV canonic

Cele cinci teste acoperă apariția și creșterea fișierului la ieșire, un
rezultat de exact 64 de octeți cu codurile de ieșire 0 și 7, precum și o
eroare de scriere a diagnosticului. Depășirea păstrează `OUTPUT_LIMIT` ca
eroare principală, iar eroarea de diagnostic rămâne atașată. Dimensiunea
este verificată periodic și după închiderea procesului și golirea fluxurilor.
[Feedback pentru motor](../feedback/ATF_Speech_Engine_Feedback.md#speech-process-boundary-03--terminal-structured-output-budget)

Raportul pentru WAV canonic afișează verdictul comparației căilor complete
sub o etichetă stabilă. Ambele rapoarte HTML afișează valori booleene concise
și marchează copia cu același nume din alt director ca nepotrivită. Cazul
pozitiv păstrează contextul complet în secțiunea despre pregătirea fișierului.
Au trecut patru verificări ale consumatorului, inclusiv regresia pentru
previzualizarea de 240 de caractere.
[Feedback pentru rapoarte](../feedback/ATF_Speech_Usability_Feedback.md#speech-report-tmp-context-17--stable-reader-context-in-component-comparisons)

Rularea locală din `target/feedback-triage-a416b90d` păstrează rezultatele
Surefire, rapoartele HTML Extent și fallback, și `focused-tests.log` cu SHA-256
`5c55b5b4866860926eaab8f5d3738baad05a970c7aa0519270d3541745f4de93`.

<a id="native-file-corpus-evidence"></a>
## Dovezi din corpus pentru transcrierea și publicarea fișierelor

Ruta pentru fișiere pe Windows a fost verificată cu pachetul oficial de compatibilitate Whisper 1.8.6 x64, base.en și Silero VAD 6.2.0. Runtime-ul b5454 a ajuns la VAD pe fișierul JFK și nu a terminat în fereastra de observație. Blocajul a fost reprodus direct în executabilul nativ. Profilul de compatibilitate identifică versiunea prin hashurile executabilului și ale DLL-urilor și verifică funcțiile CLI. [Pregătirea runtime-ului](ATF_Speech_Usage.md)

Toate cele șase intrări au produs TXT, JSON schema 2 și HTML Extent. TXT-ul a coincis cu transcriptul din JSON. Auditul a comparat hashurile sursei și ale PCM-ului canonic, a verificat limitele timpilor segmentelor și a confirmat starea INFO, linkurile și hashurile artefactelor, inclusiv fluxurile originale ale probei native și ale inferenței. Launcherul a produs același set de artefacte pentru fișierul WAV JFK cu spații, diacritice și caractere CJK în nume. [Verificările de publicare](ATF_Speech_Testing.md#operational-corpus-proof)

| Intrare din corpus | WER / prag declarat | Rezultat |
| --- | ---: | --- |
| WAV JFK | 9,09% / 20% | În prag |
| LibriSpeech 2277-149896-0000 | 9,09% / 15% | În prag |
| Elephants Dream **ed-eyes-command** | 44,44% / 20% | Peste prag |
| MP4 derivat din **synthetic-en** | 10,00% / 15% | În prag |
| WAV cu tăcere | 0 inserții | TXT și transcript JSON goale |
| WAV cu zgomot | 0 inserții | TXT și transcript JSON goale |

Transcriptul nativ al fragmentului de film omite cuvinte. WER calculat față de referința independentă consemnează aceste omisiuni, deși publicarea artefactelor a reușit. O probă de regresie pentru procesul cu termen limită a confirmat și păstrarea fluxurilor capturate stdout și stderr, împreună cu eroarea originală.

<a id="native-dialogue-replay"></a>
### 2026-12-19 — Reluarea nativă a dialogurilor

Profilul opțional `Dialogue` a folosit Whisper 1.8.6 pentru Windows x64,
același model `base.en` verificat prin hash ca profilul de bază și Silero 6.2.0
cu pragul de detecție de 0,30, durata minimă de vorbire de 80 ms, durata minimă
de tăcere de 4.000 ms și marginea audio de 1.000 ms. Reluarea a folosit două
fire de execuție pe CPU și un termen de 300 s pentru fiecare fragment. Scriptul
de pregătire generează un profil cu patru fire. Referințele publicate și
pragul WER strict de 20% au rămas fixe. [Verificarea dialogurilor](ATF_Speech_Testing.md#dialogue-replay)

| Dialog fixat | Audit TXT, JSON și Extent | WER strict | S/D/I |
| --- | --- | ---: | ---: |
| `ed-clockwork-warning` | Trecut | 50,00% | 17/2/3 |
| `ed-eyes-command` | Trecut | 33,33% | 2/1/0 |
| `ed-left-right-dialogue` | Trecut | 44,74% | 11/1/5 |
| `ed-safety-interruption` | Parserul a respins pozițiile native | — | — |
| `ami-short-handoff` | Parserul a respins pozițiile native | — | — |
| `ami-complete-handoff` | Trecut | 16,67% | 0/2/0 |

Transcriptul `ed-eyes-command` a recuperat ambele replici finale. WER strict
a scăzut de la 44,44% în rularea anterioară cu profilul de bază la 33,33%.
Parserul a respins un segment de la 6.010 la 7.810 ms în fișierul WAV de
7.789 ms al cazului `ed-safety-interruption` și un segment de la 1.000 la
3.740 ms în fișierul WAV de 3.720 ms al cazului `ami-short-handoff`. Cazurile
au rămas fără rezultat publicat și fără WER. JSON-ul nativ și stderr
păstrează dovezile originale. Unul dintre cele șase fragmente de dialog s-a
încadrat în prag. Probele cu tăcere și zgomot au publicat fiecare un transcript
gol, cu zero inserții.

Directorul temporar `target/feedback-6317a16b` conține scriptul de reluare,
înregistrările originale pe caz și fișierul `dialogue-replay-index.json` cu
SHA-256 `cecfcefa29bc0b0d1972447807011c69fb596f097166b505e9a0b7e9bb202a96`.
Indexul leagă fișierele WAV și referințele fixate de profilele folosite,
artefactele publicate și jurnalele native. A doua rulare a încheiat cazul AMI
rămas și probele de control cu aceleași setări și aceleași hashuri ale claselor
aplicației.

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

| Candidat artefact | Pin verificat |
|---|---|
| NeMo-Speech.cpp Windows CPU | 0.2.0; arhivă SHA-256 `82c80451086e86194aba9af19f800da77cd66d1c28d993d0efceffd6cdb49bb8` |
| Nemotron EN Q8_0 | revision `ebe59e5a817142986528bbbee5dba8db7b38ed50`; SHA-256 `d9a01898d2a611c8764e23a1c2f45e70bbd5a425dc4de93692ac951dd603812d` |
| Sherpa Windows Lansare | 1.13.5; arhivă SHA-256 `4687600d9c5fbedd400db31a61424e0c2821a949f424e4a3b1a0d847daae8e7c` |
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
| Validare / J0 | document JSON complet, duplicate refuzate, missing/null/invalid distincte; preflight de schemă în toate ramurile; const nesuportat produce refuz explicit |
| Scalar comun / J0 | corecția concurentă J2 a fost adoptată cu helper comun pentru ambele reguli; containerele nu devin șir gol, iar JSON-ul lor rămâne diagnostic vizibil |
| Configurație / Speech | un singur snapshot bounded 65.536 bytes, fără document suplimentar, coerciții, duplicate, unknown ori null/missing obligatoriu; ambele profiluri probate fără runtime |
| Media / Discurs | PreparationEvidence și conversion.json schema 2, inclusiv WAV canonic fără tool/ASR; frame-uri/bytes numerice, hash-uri și timing înaintea receipt-ului |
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
| Validare / J0 | candidatul MIME J2 este reconciliat la owner și J1/J3; cele cinci contracte folosesc tipul/subtipul Core, fără parser duplicat |
| Validare nativă | 31 cazuri semantice pe fiecare deployment, JSON valid cu header fals, sufix JSON, missing/wildcard/listă, strict/warning, identitate distinctă și 240 după evaluare |
| Nativ Core / J0 | clock-ul existent forțează expirare înainte/după dispatch la 10 ms; diagnosticul verifică calls/cancel/history/cauza în 20 repetări |
| Sonda negativă | trei mutații externe refuzate de assertion; 50 execuții directe pozitive per probă, separat de numărul testelor JUnit |
| J3 Discurs | un component fără ASR și un E2E MP4 cu inferență reală per renderer; fixture-uri existente și output proaspăt în TMP |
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
| Vorbire J8 | 1 component canonic + 1 E2E MP4 per redare: 4 PASS, 4 HTML-uri; WER 0,10 / prag 0,15 |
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

Implementat într-o etapă TMP deținută, apoi reconciliat cu 57 de modificări simultane de fișiere live
înainte de validare. S-au păstrat cititorul de profil strict partajat, WER mărginit, pregătirea
materialelor dactilografiate, auditul numeric Kit și magazinul de observare schema-3. Patru suprapuneri de
surse au fost comasate prin responsabilitate; nicio sursă Reporting, binar, catalog de module sau
fixture/oracle nu a fost modificată.

Noul port de sesiune Speech și JVM copil persistentă dețin punctuația nativă ASR/EN, instantanee parțiale
înlocuibile, finish/cancel explicit, continuitate eșantion, JSONL limitat, termene limită, diagnosticare
și dovezi terminale. Țevile Java 21 Windows folosesc fire de demon platforme dedicate; Țeava
virtual-thread citește blocaje produse de pornire în dispozitivul de testare înainte de acea corecție.
Runda finală a unității include acele schimburi negative fără creșterea timeout a profilului nativ
pregătit sau a pragurilor acustice.

Pregătirea este explicită, externă și SHA-pinned. Pregătirea cache-only a trecut; destinația de plată,
destinația existentă și un SDK memorat în cache în mod deliberat nevalid au fost respinse fără a scrie un
profil nevalid. Modelele native nu sunt descărcări ale ciclului de viață Maven. Dependența API-ului JVM
este fixată la 1.13.5; manifestul model declară rezumatul arhivei de punctuație ATF-observed.

Validarea în etapa de reconciliere:

| Selection | Result | Meaning |
|---|---|---|
| default Maven reactor | 739 descoperit / 730 PASS / 9 opt-in SKIP (instantaneu intermediar) / zero FAIL sau EROARE | contracte deterministe și ciclu de viață implicit; nicio pretenție acustică de la SKIP |
| nativ sherpa, Extent | 10 cazuri / 7 PASS / 3 calitate FAIL / zero EROARE sau SKIP | patru cazuri de ciclu de viață trec; poarta acustică strictă rămâne roșie |
| nativ sherpa, alternativă | aceleași capturi și verdicte | rapoarte noi independente păstrează aceleași eșecuri |
| sesiuni ritmate în cele două curse native | șase / EOF coadă 145,9–523,6 ms | buget de fum fix de 1000 ms, nu p95/SLA |

Cele trei variante sintetice au WER 0,30 la maximum 0,15: `today → to day` și granița virgulă versus
propoziție rămân vizibile. JFK are WER 4/22 sub maxim 0,20; silence/noise rămâne gol. Textul brut și
evaluarea completă originală preced trunchierea afișajului. Formatarea EN este fixată și nu poate îmbina
cuvinte, nu poate schimba numere sau nu poate introduce vorbire în tăcere. Nu a fost introdusă nicio
ortografie expected-driven, un al doilea dispozitiv de recunoaștere ascuns sau reluare.

Comparațiile de diagnostic extern au încercat, de asemenea, left-128, FP32/small și profile mai mari
Zipformer, LSTM și Conformer. Nu au închis poarta sintetică originală; Căutarea fasciculului modificat a
adăugat text non-speech. Aceste sonde nu sunt considerate ca acceptare JUnit sau un motiv pentru a înlocui
profilul lacom.

Calitatea browserului pentru noile rapoarte Extent/fallback a verificat dezvăluiri individuale imbricate,
verdicte originale, corpuri complete raw/formatted, valori hash publice, referințe la artefacte și colaps
al tastaturii. Prezentare generală păstrează previzualizarea efectivă a afirmației de 240 de caractere.
Problema cunoscută a contrastului navigației de rezervă rămâne J0-owned; nu a fost adăugată nicio
modificare CSS pentru consumatori.

Dovezile, versiunile în etape, modelele și rapoartele rămân sub
`C:/Users/Cristi/AppData/Local/Temp/j3-sherpa-impl-062f654bb0bb`. `audit/default-final.log`,
`audit/native-final-extent.log`, `audit/native-final-fallback.log`,
`audit/native-observations-summary.json` și `audit/prepare-negative-controls.json` delimitează creanțele
măsurate. [Atlas prototip](../assessment/ATF_Speech_Sherpa_Prototype.md) deține contracte de implementare
și operare; STREAM-02 păstrează calitatea, endpointingul, continuitatea long-stream și acceptarea
reprezentativă comună ca criterii active.

<a id="2026-11-01--local-incremental-media-and-current-j8-reconciliation"></a>
## 2026-11-01 — media locală incrementală și reconcilierea actuală J8

Utilizatorul a selectat local MP3/MP4/WAV ca primă sursă. Decodorul a verificat în plus FLAC, OGG, M4A,
AAC și WebM folosind dispozitive externe generate fixate pe WAV sintetic original și FFmpeg. Nu este
produs niciun WAV canonic intermediar complet. PCM counts/hash se potrivește exact cu chitanța ASR;
Umplutura de codec este raportată cu toleranța originală de 2048 de eșantion, niciodată tăiată în tăcere.

Instantaneul final al sursei consumă și perechea J8 livrată și ultimele 15 regresii de inventar din live.
Reporting implementation/binary nu a fost modificat de această sarcină. Dovada istorică J6/J7 rămâne
istorică. Noua sursă, profil și dovezi decoder-request persistă înainte de decodare, inclusiv sursele
eșuate; Stderr și chitanțele terminale sunt legate în ambele randare.

| Selecția finală J8 | Result |
|---|---|
| default reactor | 820 descoperit / 807 PASS / 13 explicit opt-in SKIP / zero FAIL sau EROARE |
| sherpa persistente + suite media, fiecare randare | 23 / 18 PASS / cinci calitate strictă FAIL / zero EROARE sau SKIP |
| media component subset | 11 PASS: opt formate, două respingeri, o verificare incrementală ritmată |
| Whisper linie de bază, fiecare randament | opt PASS / zero FAIL, EROARE sau SKIP |
| metode de decodor individual focalizate final | trei PASS pe redare; defecțiunile rețin pinii input/runtime, stderr și chitanța |

Adaptorul WAV ritmic măsoară acum după DESCHIS până la returnarea finisajului, inclusiv chitanța ASR. Șase
sesiuni finale J8 au măsurat 75,8–187,1 ms față de disponibilitatea originală last-sample. Intervalul
separat al decodorului EOF-to-ASR-final a fost de 58,1–63,8 ms în cele două rulări ale sale. Intervalele
session-minus-audio anterioare de mai sus au fost intermediare și nu reprezintă valoarea finală a
reluării. Niciun interval nu este p95, latența microfonului, latența rețelei live-edge sau SLA general.

Toate cele cinci porți de calitate synthetic/codec păstrează WER 0,30 față de maximum 0,15;
JFK/silence/noise trece. Limita contextului `to day` și comma/sentence rămân vizibile, cu reținerea brută
și fără rescriere expected-driven. Halucinațiile Beam-profile din diagnostice externe nu au fost ascunse
prin filtrare.

Sursa este finită și locală. HTTPS/HLS/YouTube Live este o creștere condiționată separată de achiziție,
fără descărcare, rezolvare sau capturare în testele implicite.
[evaluare](../assessment/ATF_Speech_Assessment.md#incremental-prototype--separate-readiness-scores) separă
scorurile code/documentation de pregătirea modelului still-rejected.

Dovezile finale se află în rădăcina TMP deținută deja înregistrată mai sus: `audit/final-default-2.log`,
`audit/j8-native-EXTENT.log`, `audit/j8-native-FALLBACK.log`, `audit/j8-whisper-EXTENT.log`,
`audit/j8-whisper-FALLBACK.log`, `audit/final-audit-*.log` și `audit/final-evidence.json`. Manifestele
sursa si bonurile de promovare Core delimiteaza livrarea selectiva; timpul de execuție, capturile,
rapoartele și rezultatul de compilare rămân externe.

<a id="2026-11-01--post-promotion-verification"></a>
## 2026-11-01 — Verificare post-promotion

Paznicul Core a promovat 74 de fișiere source/documentation aprobate și le-a verificat SHA-256.
Douăsprezece fișiere de context critic (J8 pair/provenance/root POM ​​și corpus audio) au rămas
byte-identical. Inventarul binar declarat curent este curat. O sondă separată inofensivă ONNX-extension a
expus un sufix model-artifact neacoperit; controlul său `.bin` a fost respins. Această constatare este
acum reținută în feedback-ul guvernanței fără a redeschide ocolirea relative-target rezolvată sau a
importa un model de rulare în proiect.

`audit/live-delivery-verification.json`, cele două manifeste de promovare și bonuri de rezultat
promoțional delimitează livrarea și această documentație follow-up.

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
| reactorul J3 | 876 descoperite: 863 PASS, 13 SKIP opt-in, zero FAIL/ERROR; opt module |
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
| alternativă nativă | aceleași 23 component/E2E PASS; zero ERROR/SKIP |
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
`first-holdout-rows`, `first-cohort-summary`, `diagnostic-word-error`, loguri,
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

<a id="2026-11-01--device-prototype-before-concurrent-live-reconciliation"></a>
## 2026-11-01 — prototipul dispozitivului înainte de reconcilierea în direct simultană

Staging deținut: `j3-devices-adc0676a2639` sub TMP, cu un cache privat Maven, referințe externe
runtime/model, directoare de rulare și rapoarte noi. Linia de bază live conținea 502 fișiere
source/deployment. Această etapă inițială a folosit opt ​​modules/J8. Live concomitent a migrat la șapte
module cu text Core C2, Reporting J9 și Kroko/native; incrementul dispozitivului a fost ulterior rebazat
fără a restaura sursele vechi, binare sau calitatea rezolvată TODOs.

[atlasul dispozitivului](../../atf-speech/src/main/java/atf/speech/capture/live/README.md) înregistrează
source/role/ID explicit, copil izolat JNA 5.19.1, conversie partajată, proprietatea STA/MMCSS, menținerea
în viață a redării native zero, producer/pipe delimitat, STOP/cancel și livrare independentă count/hash.
Dovada sursei precede finisajul ASR; PCM gol, pierdere ulterioară, protocol nevalid, curățare sau eșec de
corelare nu pot publica un rezultat compozit complet. Textul brut și formatat ASR păstrează contractul
original de calitate independent și previzualizarea efectivă implicită 240.

Limita de captare are 45 de regresii unit/controlled-process. Testul de expirare generic observed-child a
fost mutat proprietarului procesului cu un ceas monoton package-private injectabil și o verificare
separată real-clock. Dispozitivul își publică PID-ul atomic și utilizează resurse JVM limitate. Procesul
delimitat partajat drains/termination utilizează acum fire de execuție a platformei dedicate, evitând Java
21 Windows virtual-carrier fixarea conductelor. Termenele limită pentru produse nu au crescut.

Reactorul complet implicit a trecut: **927 descoperit, 911 PASS, 16 opt-in SKIP, zero FAIL/ERROR**, opt
module. Experimentele tampon native utilizate 100/250/1000 ms; un experiment de interpret capture-only nu
a ajutat și a fost anulat. Două fire ASR au completat un fum finit microphone/ASR; aceasta este livrarea
tehnică, nu acceptarea acustică a microfonului. Alte sonde fizice și-au păstrat verdictele actuale de
discontinuitate și au anulat prefixele.

Un comparator independent TMP-only NAudio 2.2.1 a înregistrat cinci erori ulterioare la 44.1 kHz/stereo
float nativ și șase la PCM canonic în rulările two-second. Nu avea JNA/ASR și nu a salvat audio. NuGet
package/assembly proveniența rămâne în directorul de diagnostic deținut; nu a fost introdus niciun produs
.NET runtime. Acest lucru respinge o explicație Java-only, fără a dovedi o singură cauză hardware.

Încasările pentru dispozitivele componente au fost mutate în directorul de rapoarte externe; legăturile
supraviețuiesc curățării invocării. Proiecția consumatorilor păstrează captura completă tip
request/statistics și INFO neutru, cu comparații independente de kit restrânse. Prezentare generală arată
în continuare previzualizarea efectivă de 240 de caractere. Eșecurile sintetice old-profile din această
etapă istorică nu redeschid corecția concomitentă Kroko/native-text.

Continuitatea fizică și articulația quality/latency rămân deschise în [feedback
activ](../feedback/ATF_Speech_Live_Audio_Feedback.md). Nicio pierdere nativă nu a fost ascunsă, nici un
prefix de captură nu a fost reluat și nicio înregistrare default/background sau modificare
volume/privacy-setting nu a fost introdusă.

<a id="2026-11-01--device-delivery-on-the-reconciled-binary-consumer"></a>
## 2026-11-01 — livrarea dispozitivului pe consumatorul binar reconciliat

Toate versiunile, cache-urile, modelele, diagnosticarea proceselor și HTML rămân în incrementul TMP
deținut. Două modificări live au fost reconciliate în mod explicit: mai întâi implementarea seven-module
Core C2/J9 și politica Kroko/native-text, apoi perechea J10 livrată. POM rădăcină, octeții binari actuali
și proveniența istorică sunt păstrate; nicio implementare Reporting/Core sau sursă Core eliminată.

<a id="c2j9-checkpoint-before-j10"></a>
### Punct de control C2/J9 înainte de J10

| Run scope | Actual result |
|---|---|
| complete default reactor | 773 cazuri: 756 PASS, 17 opt-in SKIP, zero FAIL/ERROR |
| capture/process focus | 53 PASS; include toate cele 45 de carcase capture-boundary |
| regresie independentă Sherpa wire/cleanup | 11 PASS |
| consumator nativ Extent | 14 cazuri: patru PASS, zece EROARE; plus 11 protocol-unit PASS separat |
| suită nativă de sursă alternativă | opt cazuri: două PASS, șase EROARE fizică |

Punctele de control ample current-stage anterioare au eșuat: 662 de cazuri au avut 11 ERORE FAIL/20, apoi
729 de cazuri au avut patru ERORE. PASS final implicit urmează adversarii de cablu JDK-only capture/Sherpa
și resursele JVM secundare limitate, fără termene limită crescute ale produsului. Terminarea Sherpa
utilizează acum un fir dedicat platformei demon, care se potrivește cu celelalte granițe ale procesului
Windows. Sonda reală a consolei legacy-charset a depășit rulările focused/final, dar și-a depășit poarta
în rulările anterioare; acesta rămâne contextul de performanță, nu un defect de set de caractere sau un
SLA de pornire măsurat. Jurnalele anterioare sunt păstrate.

Toate cele douăsprezece sonde fizice J9 resping discontinuitățile native ulterioare. Patru cazuri de
fișiere depășesc pornirea la rece; carcasa de vorbire completată păstrează WER 0,00 la maximum 0,15 și
zgomotul rămâne gol. Acestea sunt rezultatele context-specific, nu o redeschidere a corecției lexicale
Kroko concomitente sau o acceptare continuă.

<a id="current-c2j10-reconciliation-and-acceptance"></a>
### Reconciliere și acceptare curentă C2/J10

| Run scope | Actual result |
|---|---|
| selecție completă de testare a consumatorilor plus guvernare | 111 cases: 94 PASS, 17 explicit SKIP, zero FAIL/ERROR |
| capture component classes, Extent | două PASS de fixare, două ERORE fizice de la discontinuitate ulterioară |
| aceleași clase de captură, alternativă | două PASS, două startup-deadline EROARE înainte de primirea finalizării native |

Selecția J10 nu s-a potrivit inițial cu niciun caz; acel jurnal verde gol este arhivat ca
`j10-empty-selector.log` și nu este acceptare. Numele exacte ale clasei au produs poarta cu 111 cazuri.
`failIfNoSpecifiedTests=false` în amonte nu autorizează niciodată o selecție goală de consumator. Dovada
full-reactor 773-case este J9; J10 are porțile vizate de mai sus, nu o reluare atribuită fiecărui modul
neschimbat.

Șaisprezece directoare sursă respinse nu publică nici `capture-delivery.json`, nici
`live-speech-receipt.json` compozit. Paisprezece au chitanțe native FAILED / DISCONTINUITY; cele două
startup-uri J10 de rezervă păstrează eșecul părintelui, request/command și diagnosticarea limitată, fără a
inventa o chitanță a lucrătorului. Referințele persistente ale dispozitivelor externe au fost verificate
după curățarea invocării, inclusiv solicitarea afișată SHA-256.

Ambele dispozitive de redare J10 proaspete au fost inspectate în TAB. Cozile de afirmare Five-row și
captura completă JSON rămân accesibile. În Extent, mouse/Enter/Space în scenariul microfon păstrează
corpul extins și afirmația finală a scenariului de sistem; S-au verificat starea AX și geometria redată.
Dezvăluirile native de rezervă rămân independente și operabile de la tastatură. Ambele arată
previzualizarea efectivă 240. Asimetria comună a sistemului rămâne șase câmpuri față de unul, ridicată
istoric ca METADATA-05 la J0; [contract de
afișare](../governance/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) definește comportamentul
adoptat ulterior; decalajul existent navigation-contrast rămâne separat.

Următoarea prioritate de acceptare este funcționarea stabilă declarată microphone/loopback cu vorbire
independentă, coadă completă, pornire și bugete source-to-caption împreună. Nici un buffer mai mare, nici
steaguri ignorate nu închide acest criteriu.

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

Ținta solicitată este oaspetele actual VirtualBox Windows, nu un înlocuitor fizic propus de Windows. Scena
deținută este `%TEMP%/j3-capture-fix-58603d01f967/stage`; sursa, versiunile, rulările device/inference,
rapoartele, diagnosticul CSVs și variantele respinse sunt separate acolo. Core C2/Reporting J10 și
catalogul seven-module rămân neschimbate.

Producătorul corectat nu mai scrie READY sincron după Start nativ. Un scriitor dedicat deține poarta de
pornire, antetul și conducta PCM; publicarea blocată nu poate împiedica scurgerea nativă. Epuizarea cozii
încă invalidează fluxul. Start nativ eșuat nu emite nici READY, nici PCM. Copilul folosește acum un fir
delimitat JDK-only request/readiness/terminal, în timp ce părintele păstrează auditul JSON și ambele
referințe binare. Eșecul de pornire păstrează ultima fază observată și cauza introdusă. Adnotarea
artefactului este idempotent pentru aceeași rulare, păstrând lanțul cauzelor fără sufixe de director
duplicate.

Primul punct de control focalizat are 55 PASS, zero FAIL/ERROR. Selecția finală de captură în reactorul
curat are 60 PASS, inclusiv 21 de cazuri reale de protocol child-process. Un dispozitiv independent de
octeți JDK-only verifică exact 161 de eșantioane de proiecție JSON părinte și de coadă și respinge hash
greșit, primirea trunchiată și octeții de urmă. Nu reutiliza constructorii de producție codec/receipt.
Adversarul moștenit JSON își pregătește răspunsul determinist real înainte de READY; STOP măsoară
transport/cleanup fără apeluri de încălzire de unică folosință. Bugetele de producție și negative-test
existente sunt neschimbate.

| Redare proaspăt | Proiectie fix | Componentele sursei reale | Device/persistent-ASR E2E |
|---|---|---|---|
| Extent | 2 PASS | 2 TIMEOUT înainte de READY în timp util; ultimele faze READING_REQUEST / OPENING_DEVICE | 2 ERROR at Sherpa startup before device open |
| Fallback | 2 PASS | TIMEOUT microfon la OPENING_DEVICE; Loopback DISCONTINUITY după pachetul 17, steagurile 1 | 2 ERROR at Sherpa startup before device open |

Fiecare selecție execută șase cazuri, zero eșecuri SKIP/container: două PASS de fixare și patru ERORE.
Erorile de pornire ASR rețin TIMEOUT de schimb și stderr extern; nu sunt noi măsurate WER sau latența
subtitrării. Aceste încercări de sursă separate nu redă un prefix anterior incert. În cele opt directoare
de captură task-owned (inclusiv experimente de pornire respinse anterior), nu există chitanțe
capture-delivery complete sau FINALE compuse.

Diagnostic-only Sondele native two-second au observat încă semnale ulterioare și așteptări lungi. Sondajul
la 2 ms, variantele Pro Audio, heap fix și timer-resolution nu au arătat nicio remediere de continuitate
demonstrată și nu sunt livrate. Sonda temporizatorului a suprapus o construcție; nu se pretinde o izolare
cauzală pentru aceasta. De asemenea, stocarea în cache a dispecerului nu a reușit să demonstreze un
avantaj și nu este furnizată. Lucrătorul livrat păstrează Audio/HIGH, 50 ms de așteptare a evenimentului
și porțile sursei originale. Nu au fost modificate setări volume/privacy/driver/VM sau încărcături de
lucru fără legătură. Programarea invitaților, Windows audio engine/driver și backend-ul audio gazdă au
nevoie de dovezi comune; numai identitatea oaspetelui nu identifică singura cauză.

Calitatea actuală a browserului a acoperit atât rapoartele native de eșec, cât și ambele rapoarte:
afirmații restrânse, toate cele cinci rânduri de comparație, dezvăluire mouse/Enter/Space, stare
independentă a scenariului vecin, captura completă JSON și sfârșit prin `workerCpuNanos` plus bretele de
închidere. Derularea JSON atinge 496,8/995 px în Extent și 476/976 px în rezervă. Referința nativă de
primire eșuată își păstrează URI-ul complet și SHA-256. Previzualizarea efectivă este 240 în ambele
randare. Asimetria existentă a metadatelor Sistemului rămâne șase câmpuri față de unul, deja deținut de
J0; nicio implementare Reporting sau octeți de bibliotecă nu sunt modificați aici.

Transcrierea continuă microphone/loopback în acest invitat rămâne neacceptată. Corecția producătorului și
limitarea diagnosticului onest sunt îmbunătățiri ale codului furnizate, nu o afirmație că punctul final
observat sau dispozitivul de recunoaștere a îndeplinit porțile acoustic/continuity/latency neschimbate.

Punctul de control curat seven-module execută 806 cazuri: 784 PASS, 21 explicit opt-in SKIP și o
documentație FAIL. Toate controalele code-module trec. Guvernanța detectează corect un octet UTF-8 nevalid
în acest nou titlu de jurnal; acel octet este corectat, nu este acceptat prin slăbirea gărzii. Selecția
finală completă de guvernare a 67 de cazuri trece apoi, zero FAIL/ERROR/SKIP. Aceasta este o reluare cu
scop după o corecție documentation-only; jurnalul inițial eșuat este păstrat. În rezultatele reconciliate
per-module, rămân 785 PASS și 21 opt-in SKIP; nu se revendică niciun dispozitiv implicit sau inferență de
model.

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

<a id="2026-11-01---explicit-native-family-and-canonical-json-startup"></a>
## 2026-11-01 - Familie nativă explicită și pornire canonică JSON

Etapă sursă deținută: %TEMP%/j3-runtime-2c47fd9403bd/etapă. Live începe de la 431 de fișiere
source/deployment. Core C2, Reporting J10, catalogul rădăcină și proveniența istorică rămân protejate.
Nicio pregătire Recording/ASR/model nu este activată în testele implicite. Schimbările în limba engleză
README/atlas păstrează munca de reținere separată.

Autodetecția SDK fixată construiește o sesiune ONNX suplimentară. Patru sonde native no-audio ABBA
folosesc aceleași artefacte, două fire și un buget de 30000 ms: AUTO 13066,6 / 18526,1 ms; explicit
ZIPFORMER2 8629.0 / 7852.2 ms. Aceasta motivează schema 3 cu migrarea modelType exactă și schema-1/2
compatibilă, fără a deduce din modelName. Pregătirea manifest/script generează acum acel profil explicit
two-thread. Toate cele șase hashuri, referințele la corpus, politica de text, padding și limitele
resource/time sunt neschimbate. Ambele permise independente pin-verification rămân.

Prima matrice explicit-family reală conține încă un TIMEOUT de pornire de 30000 ms; ultima fază
CREATING_RECOGNIZER urmează aproximativ 11 s de încărcare a profilului YAML și alte 7 s înainte de
construcția nativă. Extent are 11 PASS / șapte ERORE; fallback 12 PASS / șase EROARE, câte optsprezece
cazuri. Toate cele șase cazuri de calitate a fișierelor trec în fiecare redare. Aceste eșecuri sunt
păstrate, nu reetichetate. Copilul final citește doar JSON delimitat canonic și nu mai încarcă YAML sau
SnakeYAML; legarea strictă, pini plini și construcția nativă reală preced încă READY. Codecurile își
pregătesc adevăratul readers/writers înainte de a fi pregătiți.

Operațiunile de pornire și de solicitare utilizează un buget monoton, inclusiv pregătirea, scrierea și
analizarea răspunsurilor, mai degrabă decât repornirea așteptării după aceste costuri. Contextul timeout
identifică pornirea sau command/sequence. Markerii de fază mărginită Speech-owned sunt partajați cu
captura; markerii incompleti nu pot înlocui ultima înregistrare completă. CLOSE păstrează depășirea de
diagnosticare și curățarea neconfirmată. Incertitudinea nativă otrăvește proprietarul fără resend/replay.

Prima selecție vizată trece de 95 de teste de vorbire și patru teste de consum; trei sari native opt-ins.
După JSON canonic, selecția focalizată trece 61 de teste de vorbire și patru teste de consum; trei sari
native opt-ins. Cele 14 regresii de conexiune necesită ca cazurile malformate să fie executate în loc să
accepte TIMEOUT, să demonstreze că un OPEN eșuat nu a fost retrimis, să păstreze pornirea phase/cause, să
conțină un timp de execuție lipsă și să păstreze depășirea de diagnosticare CLOSE tardivă. Schema/type și
negativele JSON deținute resping intrarea null/coerced/unknown/missing/oversized/truncated. Nicio poartă
nu este mărită.

Matricea reală finală utilizează profilul generat în prepared-guest-runtime, cu fiecare setare efectivă
thread/frame/resource/deadline în comparație cu profilul de rulare original two-thread înainte de
execuție. Ambele redare execută 18 cazuri, zero SKIP sau eșecuri ale containerului. Doisprezece lucrători
nativi care au început în mod independent publică READY; nici un TIMEOUT de pornire nu rămâne în acea
matrice finită. Șase cazuri originale de calitate WAV și toate cele patru cazuri de sesiune paced/cancel
TREC în fiecare randament, păstrând coada de 1000 ms și porțile originale WER. Extent are 13 PASS / 5
ERORI: cele două dispozitive de proiecție și un microfon finit capture/ASR trece de ciclul de viață; cinci
încercări de sursă resping o discontinuitate nativă ulterioară. Fallback are 12 PASS / șase ERORI: toate
cele șase încercări de sursă resping discontinuitatea ulterioară. Nicio sursă eșuată nu devine o
transcriere completă. Un rezultat tehnic finit al microfonului nu este continuitatea stabilă sau
acceptarea acustică independentă.

Matricea sursă inițială are douăsprezece chitanțe de discontinuitate: opt intervale maxime de intrare Java
observate sub tamponul de 100 ms, patru deasupra. Această statistică nu măsoară start-to-first-packet,
backend gazdă sau serviciul de driver. Un diagnostic separat two-source menține ieșirea zero reală activă
după un preroll inițial one-second; amândoi încă resping un steag ulterior. Nu se livrează nicio tăcere de
captură ghicită, schimbarea VM/timer/volume/privacy/driver sau soluția duplex. Operatorul confirmă gazda
Windows 11 Home 10.0.26300, WASAPI/HostAudioWas, ieșire Realtek, intrare Intel Smart Sound și
HDA/STAC9221. Guest/host versiunea 7.2.22 este respectată separat. Timpul gazdei rates/buffers/ISR rămâne
nemăsurat; nu se revendică nicio achiziție audio whole-host sau continuitate fizică în amonte.

Este documentat un decalaj separat audit-chain: o sursă respinsă și o sesiune ASR anulată păstrează
fișierele brute separat, dar nu au o legătură OPEN identity/reference înainte de prima parțială. Acest
lucru nu slăbește regula existentă failure/no-final. Captarea continuă a oaspeților, sincronizarea
corelată a gazdei, presiunea mai largă și calitatea sursei independente rămân munca de acceptare, nu
revendicările acestei remedieri.

Reactorul curat affected-module original trece 468 de cazuri: 447 PASS și 21 explicit opt-in SKIP, zero
FAIL/ERROR; guvernanța este 67/67. Nu a fost adăugat niciun director de captură de activități prin
executarea implicită. Un audit final de deriva în direct observă apoi 42 de modificări concurente (455 de
fișiere), inclusiv incrementul independent reference-study. Cele patru căi partajate sunt reconciliate
într-un nou reconciled-stage deținut: consumatorul adaugă numai metadate native model-selection peste noul
cod coverage/supporting-artifact; trei adăugiri EOF document păstrează ambele incremente. Producerea
vorbirii Java se potrivește inițial cu matricea reală finală. O ultimă întărire invalid-input respinge
apoi o rădăcină nulă canonică JSON în mod explicit, mai degrabă decât să expună o NullPointerException
ulterioară; analiza profilului validă este neschimbată. Se păstrează stadiul inițial și jurnalele.

Reactorul affected-module reconciliat este CONSTRUIRE SUCCES: 491 cazuri, 465 PASS, 26 explicit opt-in
SKIP și zero FAIL/ERROR; guvernanța este 67/67. Testele implicite nu adaugă nici un director de captură.
Negativele finale null-root/missing-modelType și selecția connection/projection trec 24/24 fără opt-ins
nativ. Consumatorul fuzionat repetă separat șase cutii originale de calitate WAV nativă și două
dispozitive de proiecție: 8/8 PASS per renderer, zero SKIP sau defecțiuni ale containerului. Nu este
consumată nicio inferență de reținere V2 de această creștere.

Browser QA acoperă atât matricele native finale, cât și rapoartele de calitate six-file îmbinate.
Selectarea modelului Expected/actual este ZIPFORMER2; limitele originale WER și rândul final de comparație
rămân vizibile. Grupurile de afirmații încep prăbușite, se deschid prin mouse/Enter, se închid prin Space
și păstrează starea vecină. Referințele lucrătorului profile/settings/command/stderr rămân disponibile.
Chitanța finită a microfonului defilează prin câmpul final workerCpuNanos și prin bretele de închidere;
discontinuitatea sursei păstrează EROARE și nicio revendicare complete-result. Sistemul afișează în
continuare previzualizarea efectivă 240. Decalajul de paritate existent Extent/fallback System-row
aparține lui J0; Implementarea Reporting și binarele sunt neatinse.

Livrarea folosește manifestul live reconciliat de 455 de fișiere, o listă explicită de aprobare cu 33 de
căi, copii de siguranță recuperabile și Core AtfPromotionGuard. Jurnalele Task-local promotion/integrity
și rezultatul separat al guvernării live-reading sunt dovezile de livrare; versiunile, modelele, capturile
și rapoartele rămân în TMP. Captarea continuă a oaspeților, corelarea identității pre-partial source/ASR
și calitatea independentă physical-source rămân feedback activ fără nicio revendicare PASS.

<a id="2026-11-01---guest-packet-timing-and-timeout-diagnostic-retention"></a>
## 2026-11-01 - Timpul pachetului de invitat și reținerea diagnosticului de expirare

Etapă deținută: %TEMP%/j3-continuity-1bbeb962e79b/etapă; 459 de fișiere de bază. Toate versiunile, timpul
de execuție, diagnosticele audio și rapoartele rămân în TMP-ul acestei sarcini. Core C2, Reporting J10,
șapte module, proveniența și dispozitivele audio rămân neschimbate. Nicio poartă
startup/stop/wall/native-loss/ASR-tail/WER nu este mărită.

CapturePacketTrace păstrează o coadă fixă de sincronizare a pachetului brut pe 32 de rânduri. Native Start
entry/return, primul pachet observat, apelurile event/clock-service, read/ingress și originalul respins
flags/position/QPC rămân distincte. Numai persistența terminalului atinge discul; nu se adaugă nicio formă
de undă. Consumerul principal proiectează un corp de text complet mărginit și o referință SHA în ambele
randare.
[atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md#bounded-packet-timing-diagnostics)
definește NECUNOSCUT, rândurile de diagnostic omise, paranteza UTC și per-packet ACCEPTAT. Protocolul de
finalizare a sursei și politica de coadă PCM sunt neschimbate.

Primele matrice de urmărire agregate execută paisprezece cazuri per randament: opt PASS (șase WAV de
calitate originală și două dispozitive de proiecție), șase surse ERORI fiecare. Șapte dintre cele
douăsprezece intervale maxime de pachete observate sunt sub 100 ms. Două sonde GC/safepoint delimitate
separate produc o livrare finită a microfonului și o discontinuitate de loopback după 230,02 ms, fără GC
sau punct de siguranță înregistrat. Urmărirea divizată ulterioară separă un apel event-wait de 279,27 ms
de serviciul de ceas sub 0,97 ms în aceeași încercare sursă. Acestea sunt duratele de apel observate, nu
cauzalitatea izolată OS/VM sau un SLA de latență.

Diagnosticul clock-start-order ABBA produce respingere A1, respingere B1/B2 și livrare finită A2. Varianta
rămâne TMP-only. Un microfon tehnic finit sau un rezultat de loopback nu certifică continuitatea susținută
sau calitatea acustică. Toate cele patru încercări de pornire a sesiunii ETW deținute de oaspeți sunt
refuzate (2147942405); niciunul nu este creat. Operatorul furnizează locatorul gazdă VBox.log și confirmă
că se află în afara unicului X: mapare. Niciun jurnal de gazdă nu a fost citit, nicio sesiune fără
legătură nu a fost oprită și nicio modificare OS/VM/driver/privilege/volume/privacy nu a fost efectuată.

Matricele autonome împărțite trec din nou toate cele șase calitate WAV și ambele dispozitive de proiecție
per randament. O sursă arată TIMEOUT transport primar, în timp ce primirea sa nativă eșuată rămâne doar ca
fir. Părintele final păstrează acum acea chitanță după terminarea limitată ca diagnostic secundar și JSON.
Negativele late-receipt FAILED, OPRIT, trunchiate și străine păstrează TIMEOUT, resping evidence/final,
păstrează cauza principală și eliberează artefacte. Nu se reda prefix/control nesigur. Punctul de control
inițial eșuat este păstrat; firul său nu este rescris retroactiv ca un caz de succes.

Reactorul complet seven-module curăță înainte de întărirea parentală finală trece de 848 de cazuri: 822
PASS, 26 explicit opt-in SKIP, zero FAIL/ERROR. Numărul implicit de director de captură rămâne
douăsprezece. Reactorul final affected-module trece 503 cazuri: 477 PASS, 26 opt-in SKIP, zero FAIL/ERROR;
guvernanța este 67/67. Jurnale: default.log, final-default.log, pre-split, native-*, order-probe.json și
gc-probe-* sub rădăcina de activitate deținută. Nu se consumă nicio inferență de reținere V2.

Rezultate LiveCaptureSuite proaspete combinate la sursa finală, opt cazuri per redare, inclusiv două case
de fixare și șase încercări reale de sursă:

| Renderer | PASS | FAIL | ERROR | SKIP |
|---|---:|---:|---:|---:|
| EXTENT | 2 | 0 | 6 | 0 |
| FALLBACK | 2 | 0 | 6 | 0 |

Aceste eșecuri fizice rămân acceptarea eșuată. Calitatea browserului, promovarea selectivă
manifest/backups, inventarul SHA final live și guvernarea live-reading sunt păstrate ca dovezi separate de
livrare. Corelația de planificare Host/guest, continuitatea nativă continuă, corelarea identității
pre-partial source/ASR și calitatea independentă physical-source rămân feedback activ.

<a id="2026-11-01---portable-host-etw-and-vbox-collection-preparation"></a>
## 2026-11-01 - Gazdă portabilă ETW și VBox pregătirea colectării

Montare deținută: %TEMP%/j3-hostdiag-9dc894059327/etapă, 462 de fișiere de bază. Incrementul modifică
instrumentele operaționale, contractele de script test-only și documentația. Core C2, Reporting J10, șapte
module, implementarea vorbirii, dispozitivele audio, profilele native și toate porțile de acceptare
existente sunt intacte.

[diagnostic atlas](../../tools/speech/diagnostics/README.md) deține colectorul portabil, profilul WPR,
recuperarea întreruperii și exportul explicit de metadate ale invitaților. Comenzile gazdă includ
întotdeauna instanța lor numită ID-derived. Un contract de închiriere de controlor refuză recuperarea
concomitentă; Falsificarea manifest/profile, ieșirea existing/checkout/VM, proprietatea nevalidă,
zero-without-ETL, pornirea refuzată și curățarea eșuată rămân eșecuri explicite. Nu este adăugat niciun
serviciu de anulare WPR default/global, comanda VM, elevație, modificare sau transfer execution-policy.

Instantaneele păstrează prefixele exacte initial-length din mânerele, hash-urile și parantezele de ceas
partajate read-only. stdout/stderr nativ păstrează octeții originali, nume unice și hash-uri. WPR observă
sunetul și scheduling/DPC/ISR prin intermediul bufferelor de memorie limitate, fără modificări ale
intervalului sampled-profile. Markerii gazdă poartă ID-ul partajat; Exportul pentru oaspeți păstrează în
mod explicit fișierele lipsă și exclude PCM, transcrierile și modelele. Exportul nu deduce o identitate
ASR sau un PASS sursă.

governance.log și final-governance.log sunt CONSTRUIRE SUCCES: 133 Kit plus 69 cazuri de guvernare, zero
FAIL/ERROR/SKIP cu PowerShell explicit permis. Focalizarea finală a sursei final-contracts.log trece 40 de
cazuri, inclusiv 60 de verificări ale contractelor PowerShell controlate. Ei exercită fișiere reale,
leasing, hashe-uri, argumente literale, stderr nonzero și timeout owned-helper; ETW și limitele gazdei
sunt dispozitive controlate. default-opt-in.log are în mod independent PASS parser și SKIP funcțional fără
proprietatea executabilă explicită. Aceste teste nu deschid niciodată audio și nu creează o sesiune ETW.

Windows PowerShell 5.1 analizează toate cele patru scripturi. Politica locală -File blochează execuția;
nicio politică nu este schimbată. Verificările funcționale execută timpul de execuție deja permis
PowerShell 7. Enumerarea Read-only WPR acceptă profilul generat pentru acest invitat. Un ZIP care conține
cele șase fișiere portabile source/docs și un manifest de pachet este verificat CRC/SHA, extras în afara
plății și exercitat cu succes în PLAN_ONLY; enumerarea profilului trece si acolo. bundle-proof.json
păstrează arhiva SHA și verificarea manifestului per-file.

Achiziția efectivă a gazdei, revizuirea ETL coverage/loss, ceasul măsurat offset/drift, atribuirea cauzală
și acceptarea fizică continuă rămân deschise. Localizatorul gazdă VBox.log rămâne operator-provided și nu
a fost citit de la acest oaspete. X actual: cartografierea, setările VM/audio, privilegiile și politicile
quality/latency sursă rămân neschimbate. Urmărirea overhead și domeniile de ceas independente sunt limite
explicite de revizuire. Pregătirea scriptului este documentată ca livrat, mai degrabă decât duplicat ca
implementare activă ToDo.

Promovarea selectivă Core utilizează manifestul live explicit, copiile de rezervă și inventarul SHA
complet. Guvernarea Live-reading se desfășoară separat cu același PowerShell permis explicit. ZIP portabil
și toate artefactele test/build rămân în TMP-ul acestei sarcini; numai sursa și documentația sunt
sincronizate.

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

<a id="2026-11-08--youtube-direct-preview-device-pcm-identity-and-j0-build-facts"></a>
## 08.11.2026 — previzualizare directă YouTube, identitatea dispozitivului PCM și informații despre construcția J0

[fluxul de lucru sursă](ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental) adaugă o adresă URL de ceas YouTube explicită cu extractor fixat și FFmpeg. Extractorul selectează HLS activ; FFmpeg publică PCM direct în sesiunea de streaming existentă. Remixul inițial MPEG-TS a eșuat la DTS duplicat cu gestionarea strictă a erorilor în sonda locală; direct PCM a trecut fără a relaxa această manevrare. Pierderea intrării și EOF neconfirmat păstrează cel mai recent parțial și nu pot autoriza o transcriere completă. Verificările căii Windows au comandat PCM și rezumatul acestuia la limita ASR față de chitanța de capturare înainte de a apela `finish()`.

Verificarea documentației faptice adaptează cititorul POM securizat direct-child și cazurile negative independente de la `DocumentedBuildContracts` J0 la commit `6c6cdc94e6a09951054d12afe403d932df9ecabb`. Fișierul donator SHA-256 este `e56632ae711d103d6083383fa2b2631e7fee5c192084ae3764a27152e9b651ec`. J3 verifică numărul de module sursă declarat și domeniul de aplicare direct al Test Speech Test Kit. Nu au fost necesare modificări ale structurii codului J0, JAR sau Maven.

Reactorul izolat TMP a trecut 13 teste transport/capture, patru invocări ale componentelor auditate cu Extent J24 și 80 de verificări governance/library. Aceleași patru invocări ale componentelor au trecut cu fallback. Un proces real FFmpeg fixat a decodificat un WAV local de 4.097 de mostre și și-a păstrat ultimul cadru parțial. Cu metadate sintetice pe loopback, yt-dlp 2026.10.26 a blocat non-live înainte de prima solicitare HTTP și a returnat 2.048 de mostre PCM înainte de lansarea cozii HLS. Totalul a fost de 193.536 de mostre. Acest lucru exersează transportul cu binare reale și ocolește rezolutorul YouTube.

Structura HTML a păstrat grupurile de afirmații restrânse și valorile expected/actual fără FINAL, anulare și reluare. Verificările nu au folosit nicio transmisie, inferență de model sau dispozitiv fizic. Dovada real-source rămâne în [feedback audio live](../feedback/ATF_Speech_Live_Audio_Feedback.md).

<a id="2026-11-08--public-youtube-en-and-microphone-evidence"></a>
## 2026-11-08 — public YouTube EN și dovezi cu microfon

Adresa URL mai veche FRANCE 24 `Ap-UM1O9RBU` nu era disponibilă. Soluția a confirmat că [FRANCE 24
engleză](https://www.youtube.com/watch?v=HvZt-nh9sGg) a fost live și a selectat formatul HLS 234 cu yt-dlp
2026.10.26, Deno 2.9.8 și FFmpeg 8.1.2. Comanda J3 reală a folosit profilul Kroko ZIPFORMER2 fixat. Schema
2 necesită pinul Deno și dezactivează selecția implicită de rulare JS. Oprirea operatorului a păstrat
ambele curse partial-only.

| Run | Primul PCM de la achiziție | Primul text de la achiziție | PCM la primul text | PCM confirmat / citit |
|---|---|---|---|---|
| YouTube window 1 | 7.727 s | 7.991 s | 263 ms | 478,720 / 478,720 |
| YouTube window 2 | 6.340 s | unavailable | unavailable | 798,720 / 798,720 |

process-start-to-text extern al ferestrei 1 a fost de 24.056 s. Pornirea lucrătorului ferestrei 2 a fost
de 2.881 s; prefixul său PCM de 49,92 s a fost diferit de zero (vârf -15,7 dBFS) și nu a fost emis niciun
text neblank înainte de oprirea operatorului. Nicio rulare nu a măsurat ceasul radiodifuzorului, lipsesc
mostre din amonte sau WER acustic. Subtitrările în engleză disponibile erau automate. Ambele contorizări
locale au fost reconciliate cu chitanța de anulare Sherpa și au păstrat lungimea PCM.

Invitatul a expus `Microphone (High Definition Audio Device)`. Dispozitivul explicit speaker-to-microphone
nu a putut finaliza continuitatea nativă. Cu un buffer de 100 ms WASAPI a respins pachetul 6 după 5
pachete acceptate, cu 780 de mostre capturate și niciuna publicată. Cu un buffer de diagnostic de 250 ms,
a respins pachetul 36 după 35 de pachete acceptate, cu 5.656 capturate și 5.120 publicate și procesate.
Cel mai mare decalaj de intrare observat a fost de 167,635 ms în a doua rundă. Ambele chitanțe
înregistrează zero pierderi de coadă; Dimensiunea pierderii native, rutarea gazdei fizice și microfonul
WER nu sunt dovedite. Nu s-a schimbat nicio regulă de discontinuitate sau tampon implicit. Diagnosticarea
lucrătorului se potrivește acum cu secvența de pachete one-based a urmei și îi distinge cauza.

Controlul separat al fișierului a trecut toate cele șase porți originale cu același runtime/model,
inclusiv WER 0/10 (S/D/I 0/0/0, maxim 0,15) pe fraza de redare fixată. Acest lucru nu certifică calitatea
microfonului sau YouTube. Ambele rapoarte ale microfonului Extent rețin defecțiunile reale. Rapoartele
YouTube prezintă comparații de transport local sub formă de observații, fără un verdict acustic. Toate
sunetul, profilurile și rapoartele rămân în TMP deținut.

<a id="2026-11-08--referenced-youtube-window-and-guest-trace"></a>
## 2026-11-08 — fereastră de referință YouTube și urmărirea invitaților

operator-selected [Video cu echipe QA](https://www.youtube.com/watch?v=efFkyPJzO8w) a oferit doar
subtitrări automate. J3 și-a reluat primele 35 de secunde ca o observație separată de sincronizare.
[Fereastra video NASA](https://www.youtube.com/watch?v=xSdHina-fTk) din anii 16 a folosit piesa de
subtitrare în limba engleză originală a editorului, `en-Jyun0WSqg2k`. Primele patru indicii și fereastra
audio au fost hashing înainte de inferență. Numai etichetele difuzoarelor au fost eliminate din referință.
Ambele ferestre au fost VOD.

| Window | Primul text de la începutul reluării | Întârziere după scadența cadrului de declanșare | PCM citit și confirmat | WER |
|---|---|---|---|---|
| Echipe QA, 0–35 s | 1.037,411 ms | 77.411 ms | 560.000, potrivit SHA-256 | unavailable |
| NASA, 0–16 s | 2.313,796 ms | 73.796 ms | 256.000, potrivit SHA-256 | 45,45%, 10/5/0 S/D/I, 33 de cuvinte |

Primul text și coada EOF sunt acum măsurate pe același ceas de redare post-OPEN. Cozile locale au fost de
157,028, respectiv 92,573 ms. Ambele fișiere WebM reținute au avut un interval maxim observat de marcaj
temporal al pachetelor de 1 ms și nicio suprapunere. Aceste observații acoperă fișierele locale și
reluarea. Pierderea din amonte și întârzierea broadcaster-to-text sunt încă nemăsurate. Un diagnostic
separat punctuation-insensitive NASA a dat 40,63% peste 32 de cuvinte. Normalizarea existentă WER rămâne
autoritatea pentru rezultatul de 45,45%. Extent și alternativa clasifică ambele observații WER ca fiind
informaționale.

Microfonul invitat E2E sonda `b6107ccf-c2c6-4ea0-90c8-f1dd28920a02` a respins pachetul 20 după 19 pachete
acceptate. Muncitorul a capturat 3.056 de mostre, a publicat 2.560 și a înregistrat zero scăderi la coadă.
Cel mai mare decalaj de intrare observat a fost de 49,864 ms. Pachetul a purtat indicatorul de
discontinuitate nativ. Sonda a produs un raport de eșec și un export metadata-only al acelei capturi
exacte. Gazda Windows și VBox.log ale acestuia au fost inaccesibile de la acest oaspete. Pachetul de
colectare și lansarea pentru invitați preconstruită au fost pregătite, fără ETL gazdă potrivită
disponibilă pentru această invocare. Atribuirea gazdei, dimensiunea pierderii native, latența microfonului
WER și microphone-to-text rămân nerezolvate.

Verificarea ciclului de viață al lucrătorului a scos la iveală o cursă în fixarea STOP. Producătorul său
sintetic ar putea continua după al patrulea pachet intenționat până când controlerul a consumat STOP și
și-ar putea depăși coada. Dispozitivul trimite acum exact patru pachete în acel scenariu. Programele
explicite de depășire și termen limită produc în continuare continuu.

<a id="2026-11-08--correlate-microphone-failures-to-the-exact-asr-session"></a>
## 2026-11-08 — corelați eșecurile microfonului cu sesiunea exactă ASR

Portul de flux expune acum o referință de diagnosticare după OPEN. Artefactul de eșec al capturii în
direct leagă chitanța terminalului ASR cu ID-ul sesiunii, numărul de mostre confirmat și SHA-256 atunci
când este disponibil. Exportul și raportul invitat utilizează artefactul de eșec existent. Eroarea de
captare principală rămâne eroarea aruncată.

Microfonul VM a respins pachetul 33 după 32 de pachete acceptate. Cel mai mare decalaj observat de intrare
a oaspeților a fost de 26,090 ms. Muncitorul a capturat 5.169 de mostre, a publicat 5.120 și a înregistrat
zero scăderi la coadă. Chitanța Sherpa conectată a fost ANULAtă și a confirmat 5.120 de mostre. ID-ul și
hashul au fost reconciliate cu chitanța de pe disc. Artefactul de eroare exportat corespundea octeților
inițiali. Dimensiunea pierderii native, microfonul WER și atribuirea gazdei rămân nerezolvate.

Verificările controlate acoperă eșecul înainte de primul cadru și după un parțial acceptat. Ambele cazuri
verifică referința exactă a chitanței și eroarea originală, o anulare și zero finalizări.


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

| Probă locală | Public de referință | Candidat | Stare candidat |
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

## Incrementul de captură, corpus și guvernanță

Selecțiile de componentă acoperă captură simulată, dialoguri de film, AMI și LibriSpeech. Clasele sunt grupate după captură, corpus și dovezi, cu maximum opt fișiere în fiecare pachet Java. Registrul executabil leagă modificările de baza Git și de dovada nativă. [Controale de guvernanță](../governance/ATF_Workspace_Test_Controls.md) · [Jurnalul detaliat în ediția EN](https://github.com/crististefanita/atf_j3/blob/main/docs/execution/ATF_Speech_Implementation_Journal.md)
