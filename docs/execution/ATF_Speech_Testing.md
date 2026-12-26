# Ghid de testare Speech Lab

## Pe scurt

Folosește [strategia](ATF_Speech_Testing_Strategy.md) pentru a alege nivelul,
apoi [matricea](#detailed-module--test-level-matrix) pentru a găsi modulul
și [selecțiile](#selecții-după-sursa-dovezii) pentru a rula proba.
[Jurnalul](ATF_Speech_Implementation_Journal.md) păstrează rezultatele datate.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Fixture["Fixture / referință"] --> Case["Clasă, suită sau script"]
    Case --> Native["Verdict JUnit / TAP / script"]
    Case -->|componentă și E2E JUnit| Audit["Aserțiuni Kit"]
    Audit --> Report["Extent HTML"]
    Case -->|când proba o produce| Receipt["Recepție brută"]
    Native --> Review["Corelare pentru aceeași rulare"]
    Report --> Review
    Receipt --> Review
```

<details>
<summary><strong>Legendă — de la selecție la dovadă</strong></summary>

- Verdictul de execuție vine din runnerul care a lansat proba.
- Pentru componentele și E2E-urile Speech auditate, Extent proiectează comparațiile din `TEST BODY`.
- Recepția brută păstrează câmpurile disponibile, de exemplu identitatea PCM, textul complet și referința. Leag-o de verdictul aceleiași rulări.

</details>

<details>
<summary><strong>Referințe — selecție și audit</strong></summary>

- [Contractul de audit](../../atf-test-speech/README.md#contractul-raportului)
- [Reguli J3](../../atf-tests/README.md)
- [Probele de captură fizică](../audio/ATF_Speech_Device_Capture.md)

</details>

<a id="diagnostic-script-evidence"></a>
## Rularea probelor Windows pentru diagnostic

Rulează selecția dintr-o copie Windows izolată. Proprietatea PowerShell
activează explicit probele controlate pentru gazdă și invitat, cu date
sintetice. Parserul Windows PowerShell 5.1 verifică separat sintaxa.

```powershell
$diagnosticShell = (Get-Process -Id $PID).Path
mvn -B -ntp -pl atf-tests -am `
    '-Dtest=DiagnosticScriptInvocationTest,SpeechDiagnosticScriptsTest' `
    "-Datf.speech.diagnostics.powershell=$diagnosticShell" `
    '-Dsurefire.failIfNoSpecifiedTests=false' test
```

La eșec, aserțiunea indică fișierul `failure.json`. Setează
`atf.speech.diagnostics.evidenceDirectory` la un director extern sau
folosește implicit `atf-tests/target/speech-diagnostic-evidence`. Dovada
consemnează bugetele, timpul, rezultatul procesului, descendenții observați
și hashurile jurnalelor păstrate. Fiecare copie are cel mult 64 KiB, cu
trunchiere marcată explicit. [Feedback pentru diagnostic](../feedback/ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence)

<a id="explicit-windows-qualification"></a>
### Calificare explicită pe Windows

Folosește un PowerShell pe 64 de biți deja permis. Proba selectorului interoghează WPR instalat și păstrează cele două rezultate native și hashurile fluxurilor. Pentru măsurarea sub sarcină, folosește PID-ul lansatorului reactorului Maven selectat, începe măsurarea când Maven construiește proiectul și verifică suprapunerea tuturor probelor. Păstrează comanda Maven și jurnalul lângă dovezi. Folosește directoare externe noi.

```powershell
$evidenceRoot = Join-Path $env:TEMP ("j3-qualification-" + [guid]::NewGuid().ToString("N"))
./atf-tests/src/test/powershell/Test-SpeechWprProfile.ps1 -Destination (Join-Path $evidenceRoot 'wpr')
./atf-tests/src/test/powershell/Measure-SpeechDiagnosticStartup.ps1 -Destination (Join-Path $evidenceRoot 'baseline') -Samples 8
$reactorProcessId = Read-Host 'PID-ul lansatorului Maven activ'
./atf-tests/src/test/powershell/Measure-SpeechDiagnosticStartup.ps1 -Destination (Join-Path $evidenceRoot 'loaded') -Samples 8 -ReactorProcessId $reactorProcessId
```

Măsurarea pornește procese copil noi prin același executor ca proba controlată. Recepțiile păstrează timpi monotoni de pe aceeași mașină pentru intrarea în executor, intrarea în copil, finalul scrierii și revenirea executorului. Cache-ul sistemului de fișiere este partajat. Proba controlată rămâne la nivel unitar și nu publică HTML de componentă. [Rezultatul calificării](ATF_Speech_Implementation_Journal.md#diagnostic-startup-and-wpr)

<a id="detailed-module--test-level-matrix"></a>
## Matrice detaliată modul × nivel de testare

Bifa indică un nivel declarat în surse executabile. Linia indică lipsa declarației de nivel. [POM-ul reactorului](../../pom.xml) stabilește modulele, iar rapoartele native arată ce a rulat efectiv.

| Modul Maven | Unitar | Componentă | Integrare | E2E | Limită principală de verificare |
|---|:---:|:---:|:---:|:---:|---|
| [`atf-validation`](../../atf-validation/pom.xml) | ✅ | ✅ | — | — | Reguli de validare și așteptări independente. |
| [`atf-speech`](../../atf-speech/pom.xml) | ✅ | — | — | — | Contracte audio, evaluare și adaptoare ASR izolate. |
| [`atf-test-speech`](../../atf-test-speech/pom.xml) | ✅ | ✅ | ✅ | ✅ | Acceptanță pentru fișiere audio, corpusuri, adaptoare și procese native. |
| [`atf-tests`](../../atf-tests/pom.xml) | ✅ | ✅ | — | — | Guvernanța surselor, configurației și provenienței bibliotecilor. |

Pentru clasele fără nivel declarat, folosește clasificarea raportată de
inventar. Selecția explicită și nivelul declarat sunt informații separate.

[Profilul probelor native](../../config/atf-native-test-matrix.json) indică un caz executabil pentru fiecare celulă bifată. Pentru suita de integrare, proba este un membru selectat în [SpeechFileComponentSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileComponentSuite.java).

## Selecții după sursa dovezii

| Obiectiv | Selecție | Intrare și dovadă |
|---|---|---|
| Pregătire PCM și refuzuri | [SpeechFileComponentSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileComponentSuite.java) | WAV și controale locale, fără model. Audit JUnit/Extent. |
| HTTP Web | [SpeechWebComponentSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechWebComponentSuite.java) | Server local și motor injectat. Răspunsuri HTTP și stări ale sesiunii. |
| Textul și controllerul Web | [Testele Node](../../atf-test-speech/src/test/js/) | Evenimente controlate pentru punctuație, PARTIAL, întreruperi și Stop/Clear. Verdict TAP. |
| Interfață în browser | [Sondă fără cap](#dialog-live-ritmat-și-întreruperi-web) | Mock pentru regresia UI. WAV fixat și Sherpa WASM pentru proba audio ritmată. |
| Corpus cu referințe | [CaptionReferenceComponentTest](#dialoguri-de-film-și-recepții-wasm) | Sursa, fereastra și PCM-ul local. Inferența folosește selecții explicite. |
| Fișier prin motorul real | [SpeechFileE2eSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileE2eSuite.java) | Profil Whisper pregătit, transcript complet și WER cu referință independentă. |
| Captură Windows | [LiveCaptureSuite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/capture/LiveCaptureSuite.java) | Opt-in pentru dispozitiv. Rezultatul transportului PCM și calitatea acustică se citesc separat. |
| Android | [Proba APK](../architecture/ATF_Speech_Interfaces.md#aplicația-android) | Identitatea artifactului, permisiuni, captură și salvare locală pe Android. |
| Reguli de proiect și review | [Guvernanță](../../atf-tests/README.md), [RAG](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare) | Structură, proveniență și citări. Verdictul testului selectat vine din propria execuție. |

## Componente și lansare individuală

Pregătește [un staging TMP](ATF_Build_And_Execution_Safety.md) cu JDK 21
și Maven. Rulează din rădăcina copiei, cu un director nou pentru raport.

<details>
<summary><strong>Rețete — componentă, suită și guvernanță Markdown</strong></summary>

```powershell
$run = Join-Path $env:TEMP ("j3-speech-" + [guid]::NewGuid().ToString("N"))
$mavenCache = Join-Path $run 'maven'
$report = Join-Path $run 'extent'
mvn -B -ntp -pl atf-test-speech -am "-Dmaven.repo.local=$mavenCache" `
    '-Dtest=SpeechFileComponentSuite' '-Dsurefire.failIfNoSpecifiedTests=false' `
    "-Datf.speech.report.directory=$report" test
```

```powershell
mvn -B -ntp -pl atf-tests -am "-Dmaven.repo.local=$mavenCache" `
    '-Dtest=SpeechWorkspaceGovernanceTest#localDocumentationLinksResolve,MarkdownAnchorRulesTest,MarkdownStructureRulesTest,SpeechBuildFactsTest,ProjectReferenceGovernanceTest' `
    '-Dsurefire.failIfNoSpecifiedTests=false' test
```

Pentru clasă individuală selectează `PcmFileComponentTest`,
`SpeechBootstrapComponentTest` sau `CanonicalPreparationComponentTest`; pentru un singur caz adaugă `#numeleMetodei`.
Suitele folosesc `atf.test.run.scope=suite` și execuție serială. Ownerul este
partajat între clase, iar observația rămâne izolată per invocare parametrizată.

</details>

## Selecție și raport pentru RAG

Pentru o schimbare la interfață, teste sau contracte, pornește din
[matricea RAG](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare). CLI-ul
alege secțiunea și proba aferentă. Componenta JUnit recalculează hash-ul
și liniile citării, iar Extent afișează comparațiile. Proba Web sau Android
produce propriul verdict de platformă.

<a id="impact-caption-corpus"></a>
## Dialoguri de film și recepții WASM

Referințele independente și pragurile sunt definite în
[corpusul de dialoguri](../audio/ATF_Speech_Caption_Corpus.md).
Testul CaptionReferenceComponentTest verifică legarea la sursa de subtitrări.

<a id="impact-web-interruptions"></a>
## Dialog live ritmat și întreruperi Web

<a id="impact-stop-and-clear"></a>
### Verificarea pentru Stop și Clear text

| Nivel | Probă | Dovadă |
|---|---|---|
| Componentă Node | `microphone-clear.test.mjs` | PARTIAL protejat, STOP cu text final, revocarea URL-ului TXT și următoarea sesiune fără textul șters. |
| Componentă HTTP | `SpeechWebComponentTest#placesClearTextBelowTheLiveTranscript` | Ordinea textarea–toolbar, butonul nativ și identități distincte Stop/Clear. |
| UI fără cap | `browser-clear-sanity.cjs` | Poziție la 320/390/1180 px, tastatură, TXT identic și fișierul salvat păstrat. |
| RAG | `speech-review.mjs --changed` pe controllerul Web | Citarea secțiunii și selecția probei de browser, cu SHA-256 și linii. |

Regresia generală `browser-microphone-sanity.cjs` folosește backend simulat.
`browser-clear-sanity.cjs` alimentează Chromium cu un WAV controlat.
Microfonul fizic și evaluarea WER au probe separate.
[Selecție și audit RAG](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare)

### Corpusuri locale și captură simulată

| Selecție | Verificare |
|---|---|
| `FilmDialogueComponentSuite` | Urmărește sursa subtitrărilor și verifică ferestrele, replicile și PCM-ul pregătit pentru dialogurile de film. |
| `LibriSpeechComponentSuite` | Verifică șase WAV-uri fixate și referințele publice independente din setul de dezvoltare. |
| `LiveMicrophoneFlowComponentTest` | Exercită START, STOP, confirmarea cadrelor și erorile cu sursă PCM și recognizer simulate. |
| `LongLiveCaptureComponentTest` | Verifică sesiuni lungi, invarianta numărului de cadre și separarea cazurilor de întrerupere. |

```powershell
mvn -B -pl atf-test-speech -am "-Dtest=FilmDialogueComponentSuite,LibriSpeechComponentSuite,LiveMicrophoneFlowComponentTest,LongLiveCaptureComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Auditurile `FilmDialogueInferenceEvidenceComponentTest`, `LibriSpeechInferenceEvidenceComponentTest` și `WhisperCppDialogueInferenceEvidenceComponentTest` citesc recepții externe explicite. Păstrează manifestul, cadrele confirmate și transcrierea completă înaintea verdictului WER.

<a id="impact-real-inference"></a>
## Inferență reală, explicită

[Pregătește profilul](ATF_Speech_Usage.md) extern, apoi selectează motorul:

```powershell
mvn -B "-Dtest=SpeechFileE2eSuite,SpeechSilenceGuardComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.native=true" "-Datf.speech.config=C:/ATF-runtime/runtime.yaml" "-Datf.speech.report.directory=C:/TEMP/j3-native" test
```

Pentru media, adaugă `atf.speech.media=true`, `atf.speech.media.config` și
`atf.speech.media.inputs`. Directorul de input este un corpus de probe extern:
MP4/MP3/stereo derivate din promptul sintetic, video fără audio și MP4 corupt.
Nu folosi fișiere private ca expected ori generator de referințe automate.

Aceleași clase pot fi selectate în IntelliJ. VM options folosesc aceleași
proprietăți; JDK 21, classpath-ul Maven și directorul de lucru al modulului
trebuie păstrate. Niciun test implicit nu pregătește modele ori microfonul.

## Matricea observată

Pentru controlul FAIL, selecția clasei nu este suficientă. Din TMP, cu profilul
extern pregătit, activați explicit execuția nativă:

```powershell
mvn -B "-Dtest=SpeechWrongReferenceProbe,SpeechAbortProbe" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.native=true" "-Datf.speech.config=C:/ATF-runtime/runtime.yaml" "-Datf.speech.report.directory=C:/TEMP/j3-controls" test
```

Rezultatul cerut este **1 FAIL, 1 SKIP, zero ERROR și exit Maven non-zero**.
Fără `atf.speech.native=true`, proba de referință este SKIP, iar build-ul poate
fi verde fără să fi verificat conservarea FAIL. Pentru fallback adăugați
`-Datf.speech.report.renderer=FALLBACK`. Nu numărați skip-ul opt-in ca probă ASR.

Matricea Validation/profiluri/media/WER pe J7 a verificat separat Extent și fallback:

| Lansare | Cazuri / renderer | Rezultat |
|---|---:|---|
| component determinist, suită cu 3 clase | 11 | PASS; 1 HTML agregat |
| componenta nativ individual | 2 | PASS |
| component media individual | 6 | PASS |
| E2E audio, suită | 6 | PASS |
| E2E media individual | 1 | PASS |
| referință deliberat greșită | 1 | FAIL; cauza și transcrierea rămân vizibile |
| abort controlat | 1 | SKIP; fără ASR inventat |

Nominal: **26 PASS per renderer**, în cinci HTML-uri. Cele două controale negative sunt raportate
separat; nu sunt transformate în PASS pentru un build verde. Numele reportului
este nou la fiecare owner; `ATF_REPORT_PATH=` se tipărește după close reușit.

Proba operațională folosește un MP4 generat din corpus, nume cu spații,
diacritice și CJK, TXT implicit lângă sursă și output explicit. Cererea JSON și
consola UTF-8 sunt verificate separat; un rezultat existent este refuzat.

<a id="operational-corpus-proof"></a>
### Verificarea publicării pe corpus

Folosește o copie externă a fișierului WAV fixat prin hash și un director de ieșire nou. Rulează launcherul cu `-Metadata -Report` și un runtime pregătit. Compară hashurile intrării și ale PCM-ului canonic, octeții TXT UTF-8 și transcriptul din JSON schema 2. În Extent, verifică textul complet, starea INFO și hashurile logurilor native legate. Pentru un MP4 derivat dintr-un WAV al corpusului, compară separat identitatea media originală și identitatea PCM-ului canonic.

Evaluează WER față de referința existentă folosind normalizarea proiectului. Pentru o referință goală, inspectează inserțiile, deoarece WER nu are numitor. Consemnează în dovada rulării atât publicarea ieșirilor, cât și acuratețea cuvintelor. [Rezultatele observate pe corpus](ATF_Speech_Implementation_Journal.md#native-file-corpus-evidence) · [Comanda pentru fișiere](ATF_Speech_Usage.md)

<a id="dialogue-replay"></a>
### Verificarea dialogurilor și reluarea nativă

Rulează testele de componentă cu depozitul Maven și directorul de rapoarte
din spațiul de lucru izolat. Testele de configurare și parsare verifică
argumentele comenzii native și păstrarea unei replici după o pauză. Componenta
Elephants Dream corelează fiecare WAV fixat prin hash cu subtitrarea publicată.
Cazul controlat verifică textul complet și pozițiile raportate la începutul
fișierului în JSON. Verifică și că rezultatul depășește pragul WER strict,
chiar cu toate replicile târzii păstrate. Testele rulează fără model Whisper
și fără dispozitiv audio. [Pregătirea spațiului de lucru](#componente-și-lansare-individuală)

```powershell
mvn -B -ntp -pl atf-test-speech -am "-Dmaven.repo.local=$mavenCache" `
    '-Dtest=WhisperSettingsTest,WhisperJsonTest,ElephantsDreamDialogueCorpusComponentTest' `
    '-Dsurefire.failIfNoSpecifiedTests=false' "-Datf.speech.report.directory=$report" test
```

Pentru reluarea nativă, transmite explicit `-Configuration` și verifică
publicarea pentru cele patru fișiere WAV Elephants Dream, cele două fragmente
AMI cu replici fără suprapunere, tăcere și zgomot. Păstrează pentru fiecare caz
hashurile sursei și profilului, fișierul TXT, JSON-ul operațional, raportul
Extent, JSON-ul nativ și logurile. Urmărește replicile omise prin intervalele
VAD din stderr și pozițiile din JSON-ul nativ. Consemnează rezultatul publicării
și calculează substituțiile, ștergerile și inserțiile față de referințele fixate,
la pragul WER de 20%. Pentru controalele cu referință goală verifică inserțiile.
[Pregătirea profilului](ATF_Speech_Usage.md#pregătire-explicită) ·
[Verificarea publicării](#operational-corpus-proof) ·
[Manifestul Elephants Dream](../../atf-test-speech/src/test/resources/captions/elephants-dream-dialogue.json) ·
[Manifestul AMI](../../atf-test-speech/src/test/resources/captions/ami/es2002a-development.json)

## Randare și limite

La J0, regresia permanentă verifică două invocări distincte, escaping,
redacție, 240, stări neutre și conservarea FAIL. Browserul verifică disclosure
imbricat, Enter/Space, End până la ultimul rând și separarea alpha/beta.
Fixul glyph-ului este limitat la summary-ul propriului disclosure; bulk expand
deschide arborele semantic și păstrează starea locală a dovezilor.

J3 verifică artifacte Extent/fallback noi, compoziția, metadata reale și
legăturile la raw. Corpurile folosesc bugetul J3 12000; câmpurile/assertions
rămân 240. Referințele complete și raw-ul nu sunt trunchiate la evaluare.

Smoke-ul nu certifică acuratețe generală, stabilitate pe multe repetări,
muzică, voci independente slabe, fișiere lungi sau microfon. Timpii cold
nu devin timp pur de inferență. PTS-ul video nu este mapat înapoi din WAV.

## Comparații pentru timp real

[Protocolul streaming](../assessment/ATF_Speech_Streaming_Decision.md#protocol-de-comparație-reutilizabil)
separă replay-ul accelerat de cel ritmat. Corpusul și referințele se fixează
înaintea inferenței; primirea unui rezultat final după trimiterea întregului
fișier nu certifică latența live. Măsurăm emiterea, backlog-ul și flush-ul,
fără mostre din viitor sau oprirea ceasului în timpul inferenței.

Harness-urile externe de comparație rămân în TMP până când motorul și portul
sunt selectate. Ele nu sunt teste JUnit/Extent integrate în produs și nu
închid STREAM-02. [Jurnalul](ATF_Speech_Implementation_Journal.md) păstrează
numărul de clipuri, repetițiile, rezultatele negative și calea dovezilor.

[Corpus](../../atf-test-speech/src/test/resources/audio/README.md) ·
[jurnal](ATF_Speech_Implementation_Journal.md) · [feedback](../feedback/README.md).

## Reacceptanță focalizată pe J8

Checkpoint-ul istoric pentru Reporting J8 a folosit perechea JAR/POM livrată
de J0. Un component canonic și un E2E MP4 au rulat per renderer, cu patru
PASS în patru HTML-uri, WER 0,10 și prag 0,15.

- Browser: toate cele patru rapoarte Speech, comparații până la ultimul rând și evidence imbricat.
- API sintetic: 40 HTML-uri; verificări de coloane, valori, verdicturi și preview 240, cu mutații.
- Fallback API: disclosure închis inițial, Enter/Space, patru comparații și WARNING pe rândul MIME, independent de cele trei PASS.
- Guvernanță: 22 verificări, dintre care 15 regresii de inventar; nu închid ancorele sau auditul comportamental al fiecărei metode.

Matricea J7 de mai sus rămâne istorică. Acest subset J8 nu certifică automat
întreaga matrice nativă sau toate familiile de erori. [Jurnalul](ATF_Speech_Implementation_Journal.md)
păstrează logurile, hash-urile și retenția raw.

## Prototip sherpa explicit

[Profilul și comenzile Maven/IntelliJ](../assessment/ATF_Speech_Sherpa_Prototype.md#run-quality-and-latency-separately)
separă `atf.speech.sherpa=true` / `atf.speech.sherpa.config` de opt-in-ul Whisper.
`SherpaSessionComponentTest` are patru cazuri native de lifecycle/latență;
`SherpaFileE2eSuite` aplică aceleași șase referințe și praguri.
Testele implicite verifică protocolul/configurația fără JNI sau modele.

Calitatea celor trei variante sintetice rămâne FAIL. Maven trebuie să întoarcă
non-zero pentru selecția completă, cu aceleași FAIL în Extent/fallback; un
build verde obținut prin omiterea lor nu este acceptanță streaming.
Replay-ul ritmat măsoară coada de la disponibilitatea ultimului sample;
bugetul smoke de 1000 ms este fixat înaintea rulării și nu devine SLA.

## Streaming media locală

`StreamingMediaSuite` are 11 cazuri tehnice și două quality gates: opt formate,
un partial real înaintea ieșirii decodorului, două refuzuri și MP3/MP4 cu
referința/pragul originale. Opt-in-ul este `atf.speech.media.streaming=true`,
cu profil sherpa, profil FFmpeg și manifest extern. [Atlasul](../assessment/ATF_Speech_Sherpa_Prototype.md#incremental-conversion-of-local-media)
păstrează comenzile Maven/IntelliJ. Clasele se pot selecta și individual.

ASR quality FAIL rămâne FAIL în ambele renderere, chiar când integritatea PCM
și decodarea trec. Unit-urile cu proces Java fals verifică numai protocolul/
cleanup-ul; nu sunt inferență ori conversie audio reală.

## Control negativ pentru auditul corpului

Din staging, cu același profil Whisper pin-uit folosit pentru acceptanță:

```powershell
mvn -B -ntp "-Dtest=SpeechMissingAssertionProbe" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.native=true" "-Datf.speech.config=C:/ATF-runtime/runtime.yaml" "-Datf.speech.report.directory=C:/TEMP/j3-missing" test
```

Rezultatul corect este **un FAIL, zero ERROR/SKIP și exit non-zero**. Raportul
arată transcrierea și evaluarea reală separat de comparația structurală:
expected minimum o comparație evaluată, actual zero, FAIL. În fallback se
repetă cu `-Datf.speech.report.renderer=FALLBACK`. Proba nu intră în implicit.
Regresia fără model `SpeechAssertionRequirementTest` verifică și handlers,
templates și preview-ul 240 în HTML-ul ambelor renderere.

## Regresia de calitate Sherpa

Rulați `SherpaSessionComponentTest,SherpaFileE2eSuite,StreamingMediaSuite` cu
profilul nou produs explicit de `Prepare-SherpaRuntime.ps1`. Repetați în
Extent/fallback: 23 de cazuri native PASS per renderer. Niciun SKIP nu este
acceptanță acustică. Profilul vechi schema 1 rămâne încărcabil și reproduce
cinci FAIL din cele opt quality cases; acesta este control negativ istoric,
fără ERROR sau prag relaxat. Raw-ul și modul de formatare trebuie să fie
vizibile separat de WER și assertions TEST BODY.

## Holdout EdAcc V1

[Atlasul holdout](../audio/ATF_Speech_Holdout.md) deține selecția preregistrată, licența, referințele, condițiile și rezultatele. `SpeechHoldoutSuite` are 102 scenarii: cinci componente/cadență, 96 cazuri audio și un summary derivat. Opt-in-urile și responsabilitățile sunt în [consumer](../../atf-test-speech/README.md#holdout-en-explicit).

Lansatorul `Invoke-SpeechHoldout.ps1` se rulează explicit, cu reactorul declarat în POM, bibliotecile din `lib` și cache/build TMP proprii. El încearcă ambele renderere și păstrează exit non-zero pentru calitate FAIL. Prima rulare nativă și orice timeout ulterior rămân în jurnalul execuției.

Proba de transcript lung verifică preview-ul de 240 și accesul până la ultimul caracter din corpul publicat. Rezultatul WER folosește referința independentă și transcriptul integral. [Martorul EdAcc V1](ATF_Speech_Implementation_Journal.md#2026-11-01--edacc-v1-micro-wer-și-surse-reale) păstrează transcriptul nativ și verdictul de calitate.

## Explicit device matrix

Acceptați o execuție selectată numai după verificarea numărului de cazuri așteptat diferit de zero, a
totalurilor FAIL/ERROR/SKIP și a domeniului real al raportului. `surefire.failIfNoSpecifiedTests=false`
permite module de reactoare din amonte fără aceste clase; nu trebuie să transforme o selecție goală de
consumator în acceptare. Preferați numele exacte de clasă pentru un transfer concentrat și păstrați
jurnalul atunci când corectați un selector.

[Device capture](../audio/ATF_Speech_Device_Capture.md) definește profile microphone/system, porți
separate capture/sherpa, controlled-playback opt-in și `LiveCaptureSuite`. Rulările implicite nu atingeți
niciodată dispozitivele. Testele unitare folosesc numai un lucrător injectat la limită sau un copil
controlat; PASS lor nu este captura nativă. Component/E2E păstrează afirmațiile standard restrânse ale
Kitului și rezultatul original în ambele randare.

## Audit sursă și control independent

[Atlasul study](../assessment/ATF_Speech_Reference_Study.md) deține opt-in-urile și limitele. SpeechStudyAuditSuite agregă trei audituri V1 și două contracte de partiție, fără inferență. SpeechReferenceControlComponentTest execută separat trei variante EOF pe JFK, cu prag 0,15; nu înlocuiește cele 94 de FAIL-uri V1.

SpeechStudyE2eTest păstrează referințele și pragurile originale. V2 cere release-ul candidatului și referințelor înaintea engine-ului. Binding-ul unui DTO fixture nu atestă ascultare reală. Eșecul înainte de engine și corpusul incomplet nu autorizează verdict PASS; summary-ul publică expected/evaluated/missing.
