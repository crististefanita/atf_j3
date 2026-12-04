# ATF Speech — acceptanță auditată

## Pe scurt

Main deține compoziția Reporting, observațiile speech și adaptorul opțional al raportului operațional. Comanda și publicarea TXT/JSON sunt în Speech.
Test deține JUnit, colecția mică de WAV-uri, referințele și scenariile.
Execuția motorului este explicită; testele implicite nu descarcă modele și nu deschid microfonul.

[Clipurile scurte cu subtitrări](../docs/audio/ATF_Speech_Caption_Corpus.md) adaugă
referințe independente, ferestre pin-uite și replay offline al workerului Web
real. `SpeechWebComponentSuite` combină cele șapte cazuri HTTP cu cinci probe
pentru referințe. `CaptionInferenceEvidenceComponentTest` auditează explicit
recepțiile locale și păstrează FAIL când WER depășește 0,20.

[Comparația streaming](../docs/assessment/ATF_Speech_Streaming_Decision.md) definește
replay-ul accelerat/ritmat, referințele și metricile de emitere. Experimentele
comparative rămân distincte de testele adaptorului livrat.
`SherpaSessionComponentTest` verifică nativ lifecycle/latență, iar
`SherpaFileE2eSuite` aplică aceleași șase oracole și praguri: profilul Kroko
EN cu text nativ le trece, inclusiv cele trei variante sintetice. [Prototipul](../docs/assessment/ATF_Speech_Sherpa_Prototype.md) explică
opt-in-ul și artifactele; nu este acceptanță de device. Compoziția auditului
rămâne în main, cu [atlas propriu](src/main/java/atf/speech/acceptance/reporting/README.md).

| Selecție | Dovadă |
|---|---|
| `SpeechBootstrapComponentTest` | fixture, WER, halucinații controlate și diferență după preview |
| `PcmFileComponentTest` | cele șase WAV-uri corespund manifestului; refuzuri missing/corrupt |
| `SpeechFileComponentSuite` | 11 cazuri deterministe în trei clase, un owner de raport |
| `SpeechFileE2eTest` / `SpeechFileE2eSuite` | șase fișiere ajung la motorul real; VAD, tăcere, zgomot, voce slabă și pauze |
| `SpeechSilenceGuardComponentTest` | opt-in: tăcere și zgomot fără inserții ori segmente inventate |
| `SherpaSessionComponentTest` | opt-in: 3 replay-uri ritmate și cancel/reset pe același owner; fără quality PASS inventat |
| `SherpaFileE2eTest` / `SherpaFileE2eSuite` | opt-in: partial/final și formatare cu pragurile originale; orice eșec rămâne FAIL |
| `SpeechMissingAssertionProbe` | inferență Whisper reală, fără comparație de corp: exact un FAIL structural, fără ERROR/SKIP |
| `SpeechWrongReferenceProbe` | selecție negativă explicită: JUnit și raportul trebuie să fie FAIL |
| `SpeechAbortProbe` | control explicit: SKIP și Abort reason în Extent/fallback, fără recunoaștere audio |
| `MediaFileComponentTest` | conversie reală MP4/MP3/stereo, video fără audio, corupție și profil lipsă; fără ASR |
| `MediaTranscriptionE2eTest` | MP4 → PCM → motor, cu referința sintetică independentă |

## Corpus și lansare

[Corpusul](src/test/resources/audio/README.md) conține referințe fixate înaintea
inferenței. Clipul SAPI nu este voce umană ori holdout de generalizare.

[Instrucțiunile Maven/IntelliJ](../docs/execution/ATF_Speech_Testing.md) fixează
`atf.speech.native=true`, configurația externă și output-ul propriu.
Extensia Kit păstrează scope class/suite și verdicturile și este reutilizată
și pentru E2E-ul pe fișiere; nu introduce un lifecycle de browser.

[Comanda operațională](../tools/speech/README.md) nu folosește runnerul JUnit:
TXT lângă sursă, JSON/Extent opționale și stare INFO fără oracle de calitate.

## Contractul raportului

- `SpeechReportRun` publică scenariu per invocare și sursa de recunoaștere declarată.
- `SpeechObservation` separă reference/transcript/timing de assertion-urile evaluate; nu inventează PASS pentru un câmp afișat.
- Comparațiile Kit sunt evaluate o dată și publicate colapsabil, cu preview 240.
- Adaptorul component/E2E, inclusiv Sherpa, cere `TEST_BODY`: setup-ul și observația nu înlocuiesc o comparație evaluată.
- Un corp altfel PASS fără comparație devine FAIL cu expected/actual structural; eroarea originală și SKIP rămân primare.
- Raportul streaming publică modul real de formatare; metadata veche fără mod spune explicit `UNSPECIFIED`, fără presupuneri.
- Textul brut și segmentele rămân în artifactele externe; rendererul nu execută ASR și nu reevaluează WER.
- `Transcript quality` afișează reference și actual cu verdictul evaluării unice; `acceptance-observation.json` păstrează toate observațiile și intervalele. J10 publică metadatele neutre prin `Phase.observation`; `Phase.detail` rămâne context intern.
- Calea absolută `ATF_REPORT_PATH=` apare după închiderea reușită a raportului.

Pregătirea se observă independent de rezultatul ASR, înainte sau după el.
`MediaObservationProjection` deține câmpurile/corpul, iar
`ObservationReceiptStore` deține persistența și referințele SHA/URI;
`SpeechObservation` păstrează starea. Fără recognizer, raportul spune
`not executed / preparation only`, fără Transcript ori quality PASS fictiv.
Receipt-ul `acceptance-observation.json` este schema 3, cu preparation typed
și valori numerice. Receipt persistence failure păstrează cauza primară.

Comparația frame-urilor arată numeric expected ± 2048 și actual, cu mesaj
descriptiv și verdictul JUnit original. Fișierele componentei canonice rămân
sub directorul extern al raportului, după închiderea testului; linkurile nu
depind de un `@TempDir` șters. [Regresia adaptorului](src/test/java/atf/speech/acceptance/reporting/PreparationReportTest.java)
verifică două invocări în ambele renderere, separat de inferența nativă.

[Feedback-ul Reporting](../docs/feedback/ATF_Speech_Reporting_Feedback.md)
păstrează matricea de erori simultane/teardown și timing-ul de load/inference
încă nedemonstrate. Rendererul și regresiile generice rămân în J0.

## Incremental codec acceptance

`StreamingMediaComponentTest` runs eight local formats, a paced partial-before-
decoder-exit scenario and two invalid/no-audio sources. `StreamingMediaE2eTest`
assesses MP3/MP4 with the independent original synthetic reference and maximum
WER 0.15. `StreamingMediaSuite` aggregates both classes. Codec integrity PASS
does not override a quality FAIL. External generated fixtures have a manifest
pinned to the original test WAV and tool; no recognizer produces the oracle.

The reporting projection retains source/PCM/tool hashes, decoder exit and
distinct clocks. [Media atlas](../atf-speech/src/main/java/atf/speech/media/streaming/README.md)
and [prototype instructions](../docs/assessment/ATF_Speech_Sherpa_Prototype.md) define the
finite-file scope. The default command and microphone behavior are unchanged.

### Proba adaptorului de assertions

[SpeechAssertionRequirementTest](src/test/java/atf/speech/acceptance/reporting/SpeechAssertionRequirementTest.java)
lansează fixture-uri component prin JUnit real și verifică HTML-ul produs de
J8 fizic în ambele renderere în incrementul istoric; J10 este perechea curentă: corp gol, JUnit direct, mismatch după caracterul
240, abort și handler consumator. Sunt probe contractuale fără ASR, nu E2E.
Publicarea de metadate/WER nu dovedește singură execuția unui assertion de corp.
`SpeechMissingAssertionProbe` este proba negativă nativă explicită: chiar
recunoașterea și WER acceptat nu pot transforma absența auditului în PASS.

## Holdout EN explicit

`SpeechHoldoutSuite` compune trei componente de corpus, două probe native de cadență și 96 de evaluări Sherpa plus un summary derivat: 102 scenarii. `SpeechHoldoutComponentTest` verifică hashes/frame-uri/SNR fără ASR. `SpeechHoldoutPacingComponentTest` execută numai cele două surse fixate pentru cadență; PASS-ul nu certifică WER.

Opt-in-uri IntelliJ/Maven: `atf.speech.holdout=true`, `atf.speech.holdout.directory`, `atf.speech.sherpa=true`, `atf.speech.sherpa.config`, opțional `atf.speech.report.directory` și `atf.speech.report.renderer=EXTENT|FALLBACK`. Selecția de clasă/suită rămâne explicită. Implicitul nu descarcă audio/model și nu deschide device-ul.

Referințele, selecția și pinurile JSON rămân în test resources, iar corpusul audio extern. Fixture-urile/adaptorii JUnit rămân în test; main-ul consumerului deține `SpeechCorpusContext` și proiecția de summary. Metadata per caz păstrează L1, speaker, condiție, source ID și SHA manifest. Summary-ul indică dovezi derivate, cu JSON integral și fără transcript/quality PASS inventat. Assertions de corp rămân colapsabile și separate de observații.

Prima rulare are 94/96 clipuri FAIL, fără ERROR/SKIP. Repetările pentru renderere sunt regresii ale acelorași intrări, nu holdout nou. [Design, rezultate și reproducere](../docs/audio/ATF_Speech_Holdout.md) · [lansator TMP](../tools/speech/Invoke-SpeechHoldout.ps1).

Cohort summary-ul are panouri separate ALL/CLEAN/SNR20/SNR10, sub limita
J3 de 12.000 de caractere per corp. Proba permanentă verifică toate cele
55 de grupuri, fără duplicare/pierdere, față de JSON-ul integral linkuit prin
SHA. Acesta nu este un plafon al transcriptului sau audio-ului.

Persistența ulterioară a contextului corpus păstrează atât linkul WAV-ului
verificat, cât și manifestul; linkurile proprii invocării sunt separate de
lista reconstruită a receipt-urilor. Proba este un DTO fixture fără ASR.

## Device acceptance and projection

`LiveCaptureContractComponentTest` publishes both typed source fixtures without
physical capture or quality PASS. Receipts remain under the external report
directory after invocation, without links to deleted JUnit temporary files.
`DeviceCaptureComponentTest` checks actual native delivery; `LiveCaptureE2eTest`
connects each actual source to ASR. `LoopbackSpeechE2eTest` adds an explicit
playback gate and the unchanged independent synthetic reference/WER limit.
`LiveCaptureSuite` aggregates these distinct claims.

`CaptureObservationProjection` in main publishes source/endpoint, effective
formats, request budgets, clocks, queue loss and native scheduling. Rejection
keeps its typed category and external diagnostics; none becomes default PASS.
[Native setup and limits](../docs/audio/ATF_Speech_Device_Capture.md) ·
[production device atlas](../atf-speech/src/main/java/atf/speech/capture/live/README.md).

## Guest capture verification

`DeviceCaptureComponentTest` measures canonical source delivery after verified
STOP; `LiveCaptureE2eTest` composes that source with the persistent ASR owner.
Both source types remain separate and opt-in. On the requested VirtualBox
guest, retain startup TIMEOUT separately from later native DISCONTINUITY;
neither is an acoustic-quality PASS. The [device investigation](../docs/audio/ATF_Speech_Device_Capture.md#virtualbox-capture-investigation)
records the native comparison, rejected tuning and producer/writer correction.
Default runs never open an endpoint. Fresh Extent/fallback probes and their
limits belong to the implementation journal, without Reporting source changes.

## Audit de referințe și partiții independente

[Atlasul study](../docs/assessment/ATF_Speech_Reference_Study.md) separă auditul celor 96 de receipt-uri V1, development-ul disjunct și V2 încă orb. Oracolele, selecția și gate-ul blind sunt în test; pachetele de review nu afișează ipoteze ASR și nu emit aprobări.

SpeechCorpusCoverage din main proiectează expected/evaluated/missing și COMPLETE/INCOMPLETE/UNKNOWN, independent de calitate. Un sumar parțial nu devine o acceptanță completă. Preview-ul rămâne 240. SpeechStudyAuditSuite are cinci scenarii fără ASR; SpeechReferenceControlComponentTest folosește separat JFK pin-uit la prag 0,15, numai cu opt-in.

Auditul atașează inventarul arhivat integral și autoritățile V1 prin URI/SHA.
`recordSupportingArtifact` păstrează proveniența fără verdict ASR; testul citește
aceeași copie care apare în raport. Nu extindem preview-ul sau rendererul J0.

## Explicit-family native verification

SherpaSessionComponentTest, SherpaFileE2eSuite and LiveCaptureSuite verify the
schema-3 profile with independent lifecycle/timing, six original file-quality
cases and explicit device probes. Effective model selection is an auditable
comparison and observation field. Legacy evidence stays explicitly unknown;
no fixture verdict certifies native audio. Preparation uses a fresh external
destination and the same pinned cache; default tests do not prepare/download
or record. [Startup measurements and compatibility](../docs/assessment/ATF_Speech_Sherpa_Prototype.md#guest-startup-investigation).

## Native continuity diagnostics

Explicit device tests retain the worker's bounded packet timing tail in the
report, including the rejected raw flag/position/QPC. Fixtures remain labeled
separately; no diagnostic or finite technical delivery certifies acoustic
quality. The [device atlas](../docs/audio/ATF_Speech_Device_Capture.md) records the
actual guest results and the unavailable host/ETW evidence.
