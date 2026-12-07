# ATF J3 — transcriere audio în engleză

[Bibliotecile comune](lib/README.md) au codul și feedback-ul în J0; aici păstrăm adaptoarele și acceptanța domeniului.

## Aplicație

- [Descarcă Speech Lab 0.1.0 pentru Android](https://github.com/crististefanita/atf_j3/releases/download/android-v0.1.0/SpeechLab-0.1.0.apk)
- [Deschide aplicația Web](https://crististefanita.github.io/atf_j3/)

Aplicația Web este găzduită permanent, ca Chess Lab. Motorul EN se încarcă
în browser; pornești microfonul din interfață și salvezi textul după STOP.

[Review RAG și strategie de testare](docs/ATF_Speech_Rag_Review.md)

APK-ul este o versiune preliminară semnată pentru Android 8.0+. Starea probelor este în [ghidul Android](docs/architecture/ATF_Speech_Interfaces.md#aplicația-android).

## Pe scurt

- J3 transcrie local **audio EN → text EN**. Speech Lab oferă transcriere live din microfon în browser, cu interfață în engleză.
- Java 21 controlează whisper.cpp; nu există Python la execuție.
- CLI-ul pornește de la un fișier, iar Web deschide fluxul de microfon.
- Captura fizică de microfon sau de sunet Windows are contract și acceptanță separate.

- Transcrierea în timp real are acum [decizie și protocol de comparație](docs/assessment/ATF_Speech_Streaming_Decision.md).
- Prototipul [sherpa](docs/assessment/ATF_Speech_Sherpa_Prototype.md) implementează sesiune persistentă, partial/final și formatter EN.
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
| platformă comună | Validation sursă; Core, Reporting, Console, Mock și Test Kit ca JAR-uri din J0 |
| audio, motor și evaluare | [atf-speech](atf-speech/README.md) |
| acceptanță și corpus mic | [atf-test-speech](atf-test-speech/README.md) |
| guvernanță J3 | [atf-tests](atf-tests/README.md) |
| Reporting | perechea JAR/POM declarată în POM și proveniență; implementarea și regresiile generice rămân în J0 |

Catalogul păstrează **patru module sursă și cinci biblioteci binare**. Modelele, binarele native și output-urile
operaționale sunt externe; doar fixture-urile mici de test sunt versionate.

Durata totală fără plafon arbitrar este cerința [LONGFILE-01](docs/architecture/ATF_Speech_Requirements.md).
Segmentarea adaptată resurselor rămâne deschisă; limitele curente sunt vizibile
în [feedback-ul prioritar](docs/feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar).

## Cum verifici

[Selecțiile Maven/IntelliJ](docs/execution/ATF_Speech_Testing.md) separă componentele
fără model de E2E-ul explicit. [Pregătirea runtime-ului](tools/speech/README.md)
descarcă și verifică dependențele numai la lansarea manuală a scriptului.

- [Decizia Java / Python](docs/assessment/ATF_Speech_Engine_Decision.md) păstrează comparația de calitate deschisă.
- `base.en` este profilul smoke, iar `small.en`, Distil și ceilalți candidați necesită benchmark comparabil.

Configurația strictă și auditul pregătirii fără ASR sunt livrate și probate.
[Evaluarea curentă](docs/assessment/ATF_Speech_Assessment.md) separă notele de calitate de
[feedback-ul rămas](docs/feedback/README.md). [Politica de performanță](docs/assessment/ATF_Speech_Performance.md)
separă costul comenzii de ASR și alocările de memoria rezidentă.

## Documentație și continuitate

[Index](docs/README.md) · [arhitectură](docs/architecture/ATF_Speech_Architecture.md) ·
[jurnal](docs/execution/ATF_Speech_Implementation_Journal.md) · [feedback](docs/feedback/README.md) ·
[proces TMP](docs/execution/ATF_Build_And_Execution_Safety.md) · [sync](docs/execution/ATF_Workspace_Synchronization.md).

`bootstrap-provenance.json` descrie preluarea surselor comune, nu readiness-ul
curent ASR. `library-provenance.json` descrie Core și Reporting, cu istoricul J6/J7/J8 păstrat.
[Cerințele](docs/architecture/ATF_Speech_Requirements.md) disting transcrierea operațională de acceptanța cu oracle.

[Acceptanța JSON C2/J9](docs/libraries/ATF_JSON_Binary_Verification.md) separă probele sursă/JAR de acceptanța modelelor.

## Holdout și utilizări reale

- [Pilotul EN EdAcc](docs/audio/ATF_Speech_Holdout.md) extinde smoke-ul cu 16 voci și zgomot controlat.
- Prima rulare are 94/96 clipuri FAIL; candidatul nu este acceptat pentru engleză conversațională generală.
- Pragurile și referințele rămân fixate.
- Lansatorul și sursele au build TMP explicit.

[Ghidul practic](docs/execution/ATF_Speech_Source_Workflows.md) separă fișierul local, YouTube finit, transcrierea nativă Teams și prototipul explicit de captură Windows J3. Structura acceptată este **four Maven source modules and five binary libraries**; Reporting rămâne bibliotecă externă.

## Explicit microphone and system audio

- The [device atlas](atf-speech/src/main/java/atf/speech/capture/live/README.md) connects both sources to the persistent session through an isolated WASAPI child.
- STOP requires exit/receipt/count/hash proof; loss/cancel cannot finish or replay a prefix.
- The selected shared output includes audible browser playback, without a YouTube URL resolver.
- Current native continuity and quality limitations remain explicit in [active feedback](docs/feedback/ATF_Speech_Live_Audio_Feedback.md).

## Audit EN după V1

[Auditul referințelor și study-ul disjunct](docs/assessment/ATF_Speech_Reference_Study.md) păstrează cele 94 de eșecuri V1, verifică sursele/PCM și separă development-ul de V2 încă orb. Experimentul EOF nu justifică un profil nou. Controlul JFK și oracolele corpus au scope separat; testele structurale verzi nu certifică engleza conversațională.

## Core — contract consolidat

[Verificarea Core](docs/libraries/ATF_Core_C3_Verification.md) leagă noua pereche JAR/POM de nativele sursă/JAR și de acceptanța fiecărui consumer. Acceptanța C3 a folosit Reporting; livrarea curentă Reporting este consemnată separat mai jos, cu preview 240 și oracole independente.

## Reporting library and audit contracts

[Library provenance](library-provenance.json) records the delivered Core / Reporting pair and each consumer's independent acceptance. J0 owns Reporting source and permanent mock, contract and browser regressions.

| Topic | Current owner contract |
|---|---|
| neutral ACTION/OBSERVE, failures and assertion ownership | [Reporting API](docs/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) |
| complete PNG, redacted inline evidence and preview 240 | [Inline audit](docs/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) |
| incremental navigation, cold readiness and original deadlines | [Navigation](docs/libraries/ATF_Large_Report_Navigation.md) |
| latest verification note beside the producer package | [Evidence retention](docs/execution/ATF_Workspace_Synchronization.md#release-evidence-retention) |

Library publication/rendering acceptance is separate from new business, device, broker or acoustic ASR execution. Release notes are not stored in project documentation or consumer `lib`.
