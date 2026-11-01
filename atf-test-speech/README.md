# ATF Speech — acceptanță auditată

## Pe scurt

Main deține compoziția Reporting, observațiile speech și adaptorul opțional al raportului operațional. Comanda și publicarea TXT/JSON sunt în Speech.
Test deține JUnit, colecția mică de WAV-uri, referințele și scenariile.
Execuția motorului este explicită; testele implicite nu descarcă modele și nu deschid microfonul.

[Comparația streaming](../docs/ATF_Speech_Streaming_Decision.md) definește
replay-ul accelerat/ritmat, referințele și metricile de emitere. Experimentele
comparative rămân distincte de testele adaptorului livrat.
`SherpaSessionComponentTest` verifică nativ lifecycle/latență, iar
`SherpaFileE2eSuite` aplică aceleași șase oracole și praguri: profilul Kroko
EN cu text nativ le trece, inclusiv cele trei variante sintetice. [Prototipul](../docs/ATF_Speech_Sherpa_Prototype.md) explică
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

[Instrucțiunile Maven/IntelliJ](../docs/ATF_Speech_Testing.md) fixează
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
- `Transcript quality` afișează reference și actual cu verdictul evaluării unice; `acceptance-observation.json` păstrează toate observațiile și intervalele. J8 publică metadatele neutre prin `Phase.observation`; `Phase.detail` rămâne context intern.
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
and [prototype instructions](../docs/ATF_Speech_Sherpa_Prototype.md) define the
finite-file scope. The default command and microphone behavior are unchanged.

### Proba adaptorului de assertions

[SpeechAssertionRequirementTest](src/test/java/atf/speech/acceptance/reporting/SpeechAssertionRequirementTest.java)
lansează fixture-uri component prin JUnit real și verifică HTML-ul produs de
J8 fizic în ambele renderere: corp gol, JUnit direct, mismatch după caracterul
240, abort și handler consumator. Sunt probe contractuale fără ASR, nu E2E.
Publicarea de metadate/WER nu dovedește singură execuția unui assertion de corp.
`SpeechMissingAssertionProbe` este proba negativă nativă explicită: chiar
recunoașterea și WER acceptat nu pot transforma absența auditului în PASS.
