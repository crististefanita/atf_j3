# ATF J3 — transcriere audio în engleză

## Pe scurt

J3 implementează și testează local **audio EN → text EN**, fără UI de produs.
Java 21 controlează whisper.cpp; nu există Python la execuție.
Fișierele reproductibile preced microfonul, care rămâne neimplementat.

- **Implementat:** WAV PCM16 mono 16 kHz, adaptor nativ, configurație typed, pinning SHA-256, WER și audit Extent/fallback.
- **Verificat:** două clipuri cu vorbire, unul uman și unul sintetic, transcrise exact pe profilul CPU `base.en`.
- **Lacună deschisă:** tăcerea produce output nativ invalid; suita E2E completă rămâne roșie. Nu există certificare generală ASR.

## Fluxul implementat

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Audio["WAV EN"] -->|validează| Snapshot["Copie + hash"]
    Snapshot -->|procesează| Engine["whisper.cpp"]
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

</details>

## Harta ownerilor

| Zonă | Owner |
|---|---|
| platformă comună | Kit, Core, Mock, Validation și Console, preluate selectiv din J0 |
| audio, motor și evaluare | [atf-speech](atf-speech/README.md) |
| acceptanță și corpus mic | [atf-test-speech](atf-test-speech/README.md) |
| guvernanță J3 | [atf-tests](atf-tests/README.md) |
| Reporting | JAR/POM J6 în `lib`; implementarea și regresiile generice rămân în J0 |

Catalogul rămâne la **opt module**. Modelele, binarele native și output-urile
operaționale sunt externe; doar fixture-urile mici de test sunt versionate.

## Cum verifici

[Selecțiile Maven/IntelliJ](docs/ATF_Speech_Testing.md) separă componentele
fără model de E2E-ul explicit. [Pregătirea runtime-ului](tools/speech/README.md)
descarcă și verifică dependențele numai la lansarea manuală a scriptului.

[Decizia Java / Python](docs/ATF_Speech_Engine_Decision.md) păstrează comparația
de calitate deschisă. `base.en` este profilul smoke, iar `small.en`, Distil și
ceilalți candidați necesită benchmark comparabil.

## Documentație și continuitate

[Index](docs/README.md) · [arhitectură](docs/ATF_Speech_Architecture.md) ·
[jurnal](docs/ATF_Speech_Implementation_Journal.md) · [feedback](docs/feedback/README.md) ·
[proces TMP](docs/ATF_Build_And_Execution_Safety.md) · [sync](docs/ATF_Workspace_Synchronization.md).

`bootstrap-provenance.json` descrie preluarea surselor comune, nu readiness-ul
curent ASR. `library-provenance.json` păstrează byte-for-byte istoricul J6.
