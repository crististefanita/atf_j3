# ATF Speech — acceptanță auditată

## Pe scurt

Main deține compoziția Reporting, observațiile speech și adaptorul opțional al raportului operațional. Comanda și publicarea TXT/JSON sunt în Speech.
Test deține JUnit, colecția mică de WAV-uri, referințele și scenariile.
Execuția motorului este explicită; testele implicite nu descarcă modele și nu deschid microfonul.

[Comparația streaming](../docs/ATF_Speech_Streaming_Decision.md) definește
replay-ul accelerat/ritmat, referințele și metricile de emitere. Harness-urile
de explorare rămân externe până la alegerea adaptorului; nu sunt numărate ca
teste JUnit sau acceptanță de device. Viitoarele scenarii păstrează aici JUnit,
corpusul și oracolele; compoziția auditului rămâne în main.

| Selecție | Dovadă |
|---|---|
| `SpeechBootstrapComponentTest` | fixture, WER, halucinații controlate și diferență după preview |
| `PcmFileComponentTest` | cele șase WAV-uri corespund manifestului; refuzuri missing/corrupt |
| `SpeechFileComponentSuite` | 11 cazuri deterministe în trei clase, un owner de raport |
| `SpeechFileE2eTest` / `SpeechFileE2eSuite` | șase fișiere ajung la motorul real; VAD, tăcere, zgomot, voce slabă și pauze |
| `SpeechSilenceGuardComponentTest` | opt-in: tăcere și zgomot fără inserții ori segmente inventate |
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
- Textul brut și segmentele rămân în artifactele externe; rendererul nu execută ASR și nu reevaluează WER.
- `Transcript quality` afișează reference și actual cu verdictul evaluării unice; `acceptance-observation.json` păstrează toate observațiile și intervalele. J7 publică metadatele neutre prin `Phase.observation`; `Phase.detail` rămâne context intern.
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
