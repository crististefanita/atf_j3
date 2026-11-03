# ATF J3 — transcriere audio în engleză

## Pe scurt

- J3 implementează și testează local **audio EN → text EN**, fără UI de produs.
- Java 21 controlează whisper.cpp; nu există Python la execuție.
- File transcription remains the default.
- Explicit microphone and selected Windows system-output capture have a separate device contract and physical acceptance.

- Transcrierea în timp real are acum [decizie și protocol de comparație](docs/ATF_Speech_Streaming_Decision.md).
- Prototipul [sherpa](docs/ATF_Speech_Sherpa_Prototype.md) implementează sesiune persistentă, partial/final și formatter EN.
- Conversia media incrementală este opt-in; profilul Kroko EN cu text nativ trece cele cinci cazuri anterior refuzate, sub pragurile originale.
- Baza Whisper rămâne default, iar captura fizică este separată.

- **Implementat:** WAV/MP3/MP4 către PCM canonic, whisper.cpp + Silero VAD, pinning SHA-256, WER și audit Extent/fallback.
- **Verificat:** șase fișiere smoke, cu vorbire, tăcere, zgomot, voce atenuată și pauze; pragurile inițiale rămân neschimbate.
- **Folosire:** [o comandă PowerShell](tools/speech/README.md) salvează TXT lângă sursă, opțional JSON/Extent. Nu există certificare generală ASR.

## Fluxul implementat

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Audio["WAV / MP3 / MP4 EN"] -->|normalizează| Snapshot["PCM + hash-uri"]
    Snapshot -->|procesează| Engine["Silero + whisper.cpp"]
    Engine -->|verifică JSON| Text["Transcript"]
    Text -->|compară| Quality["Referință + WER"]
    Quality -->|publică| Audit["Extent / fallback"]
```

<details>
<summary><strong>Legendă — dovezi și refuzuri</strong></summary>

- Fișierul original este păstrat; copia mărginită este verificată înaintea inferenței.
- Binarul, bibliotecile native adiacente și modelul au hash-uri verificate înainte de lansare.
- JSON cu limbă/model/task greșite sau intervale imposibile este refuzat.
- Fixture-urile pe text, validarea WAV și inferența reală au etichete distincte.
- Comparațiile folosesc textul complet; preview-ul assertion-urilor rămâne 240.
- Component/E2E cere o comparație Kit în TEST BODY per invocare; observația singură nu produce PASS.

</details>

## Harta ownerilor

| Zonă | Owner |
|---|---|
| platformă comună | Kit, Mock, Validation și Console preluate selectiv; Core C3 prin JAR din J0 |
| audio, motor și evaluare | [atf-speech](atf-speech/README.md) |
| acceptanță și corpus mic | [atf-test-speech](atf-test-speech/README.md) |
| guvernanță J3 | [atf-tests](atf-tests/README.md) |
| Reporting | JAR/POM J18 în `lib`; implementarea și regresiile generice rămân în J0 |

Catalogul rămâne la **șapte module**. Modelele, binarele native și output-urile
operaționale sunt externe; doar fixture-urile mici de test sunt versionate.

Durata totală fără plafon arbitrar este cerința [LONGFILE-01](docs/ATF_Speech_Requirements.md).
Segmentarea adaptată resurselor rămâne deschisă; limitele curente sunt vizibile
în [feedback-ul prioritar](docs/feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar).

## Cum verifici

[Selecțiile Maven/IntelliJ](docs/ATF_Speech_Testing.md) separă componentele
fără model de E2E-ul explicit. [Pregătirea runtime-ului](tools/speech/README.md)
descarcă și verifică dependențele numai la lansarea manuală a scriptului.

- [Decizia Java / Python](docs/ATF_Speech_Engine_Decision.md) păstrează comparația de calitate deschisă.
- `base.en` este profilul smoke, iar `small.en`, Distil și ceilalți candidați necesită benchmark comparabil.

Configurația strictă și auditul pregătirii fără ASR sunt livrate și probate.
[Evaluarea curentă](docs/ATF_Speech_Assessment.md) separă notele de calitate de
[feedback-ul rămas](docs/feedback/README.md). [Politica de performanță](docs/ATF_Speech_Performance.md)
separă costul comenzii de ASR și alocările de memoria rezidentă.

## Documentație și continuitate

[Index](docs/README.md) · [arhitectură](docs/ATF_Speech_Architecture.md) ·
[jurnal](docs/ATF_Speech_Implementation_Journal.md) · [feedback](docs/feedback/README.md) ·
[proces TMP](docs/ATF_Build_And_Execution_Safety.md) · [sync](docs/ATF_Workspace_Synchronization.md).

`bootstrap-provenance.json` descrie preluarea surselor comune, nu readiness-ul
curent ASR. `library-provenance.json` descrie Core C3 și Reporting J18, cu istoricul J6/J7/J8 păstrat.
[Cerințele](docs/ATF_Speech_Requirements.md) disting transcrierea operațională de acceptanța cu oracle.

[Acceptanța Reporting J8](docs/ATF_Reporting_J8_Verification.md) păstrează dovada și limitele incrementului.

[Acceptanța JSON C2/J9](docs/ATF_JSON_Binary_Verification.md) separă probele sursă/JAR de acceptanța modelelor.

[Reporting J10](docs/ATF_Reporting_J10_Verification.md) documentează disclosure-ul local, puntea binară și regresiile sursă/JAR.

## Holdout și utilizări reale

- [Pilotul EN EdAcc](docs/ATF_Speech_Holdout.md) extinde smoke-ul cu 16 voci și zgomot controlat.
- Prima rulare are 94/96 clipuri FAIL; candidatul nu este acceptat pentru engleză conversațională generală.
- Pragurile și referințele rămân fixate.
- Lansatorul și sursele au build TMP explicit.

[Ghidul practic](docs/ATF_Speech_Source_Workflows.md) separă fișierul local, YouTube finit, transcrierea nativă Teams și prototipul explicit de captură Windows J3. Structura acceptată este **șapte module Maven plus Core binar, opt componente**; Reporting J18 rămâne bibliotecă externă.

## Explicit microphone and system audio

- The [device atlas](atf-speech/src/main/java/atf/speech/capture/live/README.md) connects both sources to the persistent session through an isolated WASAPI child.
- STOP requires exit/receipt/count/hash proof; loss/cancel cannot finish or replay a prefix.
- The selected shared output includes audible browser playback, without a YouTube URL resolver.
- Current native continuity and quality limitations remain explicit in [active feedback](docs/feedback/ATF_Speech_Live_Audio_Feedback.md).

## Audit EN după V1

[Auditul referințelor și study-ul disjunct](docs/ATF_Speech_Reference_Study.md) păstrează cele 94 de eșecuri V1, verifică sursele/PCM și separă development-ul de V2 încă orb. Experimentul EOF nu justifică un profil nou. Controlul JFK și oracolele corpus au scope separat; testele structurale verzi nu certifică engleza conversațională.

[Reporting J12](docs/ATF_Reporting_J12_Verification.md) records explicit artifact intent, timing sources and assertion indicators; J11 evidence remains historical.

## Core C3 — contract consolidat

[Verificarea Core C3](docs/ATF_Core_C3_Verification.md) leagă noua pereche JAR/POM de nativele sursă/JAR și de acceptanța fiecărui consumer. Acceptanța C3 a folosit Reporting J12; livrarea curentă Reporting este consemnată separat mai jos, cu preview 240 și oracole independente.

[Reporting J15](docs/ATF_Reporting_J15_Verification.md) păstrează PNG-urile integrale la publicare și expected/observed ACTION/OBSERVE colapsabile, cu preview 240. Core C3 rămâne identic; acceptanțele sursă/JAR și ale fiecărui consumer sunt consemnate separat.

| Contract J15 | Comportament păstrat |
|---|---|
| rând UI comun | ACTION/OBSERVE folosesc aceeași redacție, inclusiv titlul capturii |
| dovadă integrală | expected/observed conservă whitespace-ul capturat |
| audit | preview 240 și verdict original, fără reevaluare |

J15 păstrează și CR/LF literal, inclusiv prima linie din corpurile TEXT inline.

## Screenshot viewer — introduced in J16

[Reporting J16](docs/ATF_Reporting_J16_Verification.md) fits complete PNG evidence to the browser viewport and preserves the clicked checkpoint, local caption, disclosures and focus when closing the viewer. Core C3, the 240-character preview and the existing UI/API/SQL evidence contracts remain unchanged. Producer-side setup, inputs, independent expected values and capture completeness retain their own acceptance.

## Large-report navigation — J17

[J17 acceptance](docs/ATF_Reporting_J17_Verification.md) records the retained-evidence
navigation fix, permanent source/JAR regressions and this workspace's own sanity.
The full Android artifact retains its supplied comparison rows and original PNGs;
closed tables are measured when opened, and timing/view indexes are reused only
within their aggregation pass. Preview 240, independent verdicts and the shared
UI/API/SQL table formatting remain part of the contract.

## Cold-start report readiness

[Reporting J18 verification](docs/ATF_Reporting_J18_Verification.md) records
single initialization for the requested view, truthful readiness and native
navigation-link repair. PNGs, audit comparisons and preview 240 are retained;
readiness/action and navigation deadlines remain 10 s and 45 s.
