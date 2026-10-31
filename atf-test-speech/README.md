# ATF Speech — acceptanță auditată

## Pe scurt

Main deține compoziția Reporting, observațiile speech și adaptorul opțional al raportului operațional. Comanda și publicarea TXT/JSON sunt în Speech.
Test deține JUnit, colecția mică de WAV-uri, referințele și scenariile.
Execuția motorului este explicită; testele implicite nu descarcă modele și nu deschid microfonul.

| Selecție | Dovadă |
|---|---|
| `SpeechBootstrapComponentTest` | fixture, WER, halucinații controlate și diferență după preview |
| `PcmFileComponentTest` | cele șase WAV-uri corespund manifestului; refuzuri missing/corrupt |
| `SpeechFileComponentSuite` | zece cazuri deterministe, un owner de raport |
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

Conversiile media reușite au assertions colapsabile, însă observația lor
nu publică încă receipt-ul, căile, frame-urile și toleranța numerică.
[SPEECH-MEDIA-AUDIT-03](../docs/feedback/ATF_Speech_Reporting_Feedback.md#speech-media-audit-03--conversie-reușită-cu-dovezi-complete)
ține această lacună la adaptor, fără să redeschidă API-ul J7 livrat.

[Feedback-ul Reporting](../docs/feedback/ATF_Speech_Reporting_Feedback.md)
păstrează matricea de erori simultane/teardown și timing-ul de load/inference
încă nedemonstrate. Rendererul și regresiile generice rămân în J0.
