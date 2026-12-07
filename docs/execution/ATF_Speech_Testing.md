# ATF Speech — niveluri de dovadă și lansare

## Pe scurt

Unit-urile păstrează JUnit obișnuit. Componentele și E2E-ul folosesc assertions
auditabile, colapsabile, cu preview 240; textul complet precede evaluarea și
preview-ul. Reporting are regresiile sale la J0, ca bibliotecă distinctă.
Adaptorul component/E2E cere o comparație Kit evaluată în `TEST BODY` pentru
fiecare invocare altfel reușită. Setup-ul, JUnit direct și observația WER
nu îndeplinesc singure cerința. Failure/abort păstrează cauza și starea originală.

| Nivel | Selecție | Dovadă și limită |
|---|---|---|
| unit | WER, PCM, config, pinning, proces, JSON, replay, output plan și UTF-8 | fără ASR/device; procesele Java auxiliare probează lifecycle/CLI |
| component fără model | `SpeechFileComponentSuite` | 11 cazuri, 3 clase, 6 WAV-uri și refuzuri; un singur HTML |
| component nativ | `SpeechSilenceGuardComponentTest` | 2 cazuri: tăcere/zgomot, zero inserții și zero segmente |
| component media | `MediaFileComponentTest` | 6 cazuri: MP4, MP3, WAV stereo, no-audio, corupție și profil lipsă; fără ASR |
| E2E audio | `SpeechFileE2eTest` / `SpeechFileE2eSuite` | 6 fișiere reale; include voce atenuată și pauze, cu pragurile originale |
| E2E media | `MediaTranscriptionE2eTest` | MP4 → PCM → text, referință independentă și proveniență |
| audit lipsă, control nativ | `SpeechMissingAssertionProbe` | 1 FAIL structural, zero ERROR/SKIP și exit non-zero; ASR real, nu fixture |
| control FAIL | `SpeechWrongReferenceProbe` | un FAIL, fără ERROR, exit Maven non-zero obligatoriu |
| control SKIP | `SpeechAbortProbe` | un SKIP și Abort reason; metadate inclusiv fără TEST BODY |
| operațional | scriptul `Transcribe-Speech.ps1` | TXT/JSON și Extent INFO; nu este test de acuratețe fără oracle |
| device capture | explicit WASAPI child and opt-in physical smoke | delivery proof does not certify acoustic quality, reliable QPC or sustained real-time use |

## Componente și lansare individuală

Dintr-un staging TMP cu JDK 21 și Maven:

```powershell
mvn -B "-Dtest=SpeechFileComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.report.directory=C:/TEMP/j3-component" test
```

Pentru clasă individuală selectează `PcmFileComponentTest`,
`SpeechBootstrapComponentTest` sau `CanonicalPreparationComponentTest`; pentru un singur caz adaugă `#numeleMetodei`.
Suitele folosesc `atf.test.run.scope=suite` și execuție serială. Ownerul este
partajat între clase, iar observația rămâne izolată per invocare parametrizată.

## Dialoguri de film și recepții WASM

Referințele independente și pragurile sunt definite în
[corpusul de dialoguri](../audio/ATF_Speech_Caption_Corpus.md).
Testul CaptionReferenceComponentTest verifică legarea la sursa de subtitrări.

## Dialog live ritmat și întreruperi Web

### Verificarea pentru Stop și Clear text

| Nivel | Probă | Dovadă |
|---|---|---|
| Componentă Node | `microphone-clear.test.mjs` | PARTIAL protejat, STOP cu text final, revocarea URL-ului TXT și următoarea sesiune fără textul șters. |
| Componentă HTTP | `SpeechWebComponentTest#placesClearTextBelowTheLiveTranscript` | Ordinea textarea–toolbar, butonul nativ și identități distincte Stop/Clear. |
| UI headless | `browser-clear-sanity.cjs` | Poziție la 320/390/1180 px, tastatură, TXT identic și fișierul salvat păstrat. |
| RAG | `speech-review.mjs --changed` pe controllerul Web | Citarea secțiunii și selecția probei de browser, cu SHA-256 și linii. |

Proba UI folosește un motor simulat sau o intrare audio controlată, conform
recepției. Acceptarea microfonului fizic și WER au probe separate.


Sanity-ul de UI verifică textul incremental, STOP și TXT într-un browser
headless cu intrare controlată. Calitatea acustică rămâne o probă distinctă.
[Selecție și audit RAG](../ATF_Speech_Rag_Review.md#matrice-de-verificare)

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
| component nativ individual | 2 | PASS |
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

Rularea curentă păstrează JAR/POM J8 livrate de J0, fără surse Reporting.
Un component canonic și un E2E MP4 sunt executate per renderer: patru PASS
în patru HTML-uri, cu WER 0,10 și prag 0,15 neschimbat.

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

Accept a selected run only after checking the expected nonzero case count,
FAIL/ERROR/SKIP totals and actual report scope. `surefire.failIfNoSpecifiedTests=false`
allows upstream reactor modules without those classes; it must not turn an
empty consumer selection into acceptance. Prefer exact class names for a
focused handoff and retain the log when correcting a selector.

[Device capture](../audio/ATF_Speech_Device_Capture.md) defines microphone/system profiles,
separate capture/sherpa gates, controlled-playback opt-in and `LiveCaptureSuite`.
Default runs never touch devices. Unit tests use an injected worker boundary or
controlled child only; their PASS is not native capture. Component/E2E keeps
the standard collapsed Kit assertions and original outcome in both renderers.

## Audit sursă și control independent

[Atlasul study](../assessment/ATF_Speech_Reference_Study.md) deține opt-in-urile și limitele. SpeechStudyAuditSuite agregă trei audituri V1 și două contracte de partiție, fără inferență. SpeechReferenceControlComponentTest execută separat trei variante EOF pe JFK, cu prag 0,15; nu înlocuiește cele 94 de FAIL-uri V1.

SpeechStudyE2eTest păstrează referințele și pragurile originale. V2 cere release-ul candidatului și referințelor înaintea engine-ului. Binding-ul unui DTO fixture nu atestă ascultare reală. Eșecul înainte de engine și corpusul incomplet nu autorizează verdict PASS; summary-ul publică expected/evaluated/missing.
