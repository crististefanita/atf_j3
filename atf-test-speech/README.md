# ATF Speech — acceptanță auditată

## Pe scurt

Main deține compoziția Reporting și observațiile speech ale consumerului.
Test deține JUnit, colecția mică de WAV-uri, referințele și scenariile.
Execuția motorului este explicită; testele implicite nu descarcă modele și nu deschid microfonul.

| Selecție | Dovadă |
|---|---|
| `SpeechBootstrapComponentTest` | fixture, WER, halucinații controlate și diferență după preview |
| `PcmFileComponentTest` | cele trei WAV-uri corespund manifestului; refuzuri missing/corrupt |
| `SpeechFileComponentSuite` | șapte cazuri deterministe, un owner de raport |
| `SpeechFileE2eTest` / `SpeechFileE2eSuite` | cele trei fișiere ajung la motorul real; două PASS, tăcerea rămâne ERROR/FAIL |
| `SpeechSilenceGuardComponentTest` | opt-in: confirmă refuzul output-ului invalid; nu certifică tăcerea acustică |
| `SpeechWrongReferenceProbe` | selecție negativă explicită: JUnit și raportul trebuie să fie FAIL |
| `SpeechAbortProbe` | control explicit: SKIP și Abort reason în Extent/fallback, fără recunoaștere audio |

## Corpus și lansare

[Corpusul](src/test/resources/audio/README.md) conține referințe fixate înaintea
inferenței. Clipul SAPI nu este voce umană ori holdout de generalizare.

[Instrucțiunile Maven/IntelliJ](../docs/ATF_Speech_Testing.md) fixează
`atf.speech.native=true`, configurația externă și output-ul propriu.
Extensia Kit păstrează scope class/suite și verdicturile și este reutilizată
și pentru E2E-ul pe fișiere; nu introduce un lifecycle de browser.

## Contractul raportului

- `SpeechReportRun` publică scenariu per invocare și sursa de recunoaștere declarată.
- `SpeechObservation` separă reference/transcript/timing de assertion-urile evaluate; nu inventează PASS pentru un câmp afișat.
- Comparațiile Kit sunt evaluate o dată și publicate colapsabil, cu preview 240.
- Textul brut și segmentele rămân în artifactele externe; rendererul nu execută ASR și nu reevaluează WER.
- `Transcript quality` afișează reference și actual cu verdictul evaluării unice; `acceptance-observation.json` păstrează toate observațiile și intervalele. `Phase.detail` din J6 nu este un canal public de evidence.
- Calea absolută `ATF_REPORT_PATH=` apare după închiderea reușită a raportului.

[Feedback-ul Reporting](../docs/feedback/ATF_Speech_Reporting_Feedback.md)
păstrează matricea de erori simultane/teardown și timing-ul de load/inference
încă nedemonstrate. Rendererul și regresiile generice rămân în J0.
