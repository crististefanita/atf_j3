# ATF J3 · Transcriere audio în engleză

ATF J3 transformă local **audio în engleză → text în engleză**. Comanda transcrie fișiere. Speech Lab afișează textul pe măsură ce vorbești și permite salvarea lui în format TXT.

[Deschide Speech Lab Web](https://crististefanita.github.io/atf_j3/) · [Speech Lab 0.1.0 APK](https://github.com/crististefanita/atf_j3/releases/download/android-v0.1.0/SpeechLab-0.1.0.apk) · [Manual](docs/README.md)

[Ediția în engleză](https://github.com/crististefanita/atf_j3/tree/main) · [Ediția în română](https://github.com/crististefanita/atf_j3/tree/main_RO)

## Alege traseul după sursa audio

| Necesitate | Traseu | Rezultat |
|---|---|---|
| Transcrierea unui WAV, MP3 sau MP4 | [Comanda PowerShell](docs/handbook/Operations.md#file) | TXT lângă fișier. JSON și raport Extent opționale. |
| Dictare din microfon | [Speech Lab Web](docs/handbook/Operations.md#browser) | Text revizuibil în sesiune și export TXT după oprire. |
| Folosirea aplicației Android | [Clientul Android](docs/handbook/Operations.md#android) | APK preliminar și traseu de verificare pe platformă. |
| Sunet de sistem Windows sau sursă live | [Captură explicită](docs/handbook/Operations.md#live) | Prototipuri cu contract de oprire și criterii proprii de acceptanță. |

## Fluxul transcrierii

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    File["Fișier EN"] --> Batch["Whisper + VAD"]
    Mic["Microfon Web"] --> Web["Sherpa WASM"]
    Batch -->|final| Text["Text EN"]
    Web -->|revizuiește| Text
    Text -->|salvează| Txt["TXT"]
```

<details>
<summary><strong>Legendă — trasee de transcriere</strong></summary>

- Fișierul trece prin pregătirea PCM și verificarea identității motorului înainte de inferență.
- Browserul rulează Sherpa WebAssembly într-un worker și actualizează textul pe parcursul sesiunii.
- Evaluarea acurateței cere textul complet și o referință independentă.

</details>

<details>
<summary><strong>Referințe — puncte de intrare și contracte</strong></summary>

- [Lansator PowerShell](tools/speech/Transcribe-Speech.ps1)
- [Build-ul Sherpa pentru browser](tools/speech/Build-SpeechBrowser.mjs)
- [Arhitectură și proprietari](docs/handbook/Architecture.md)

</details>

## Responsabilități

| Proprietar | Responsabilitate |
|---|---|
| [atf-validation](atf-validation/README.md) | Validare comună distribuită ca sursă. |
| [atf-speech](atf-speech/README.md) | Audio, inferență, evaluare și adaptoare. |
| [atf-test-speech](atf-test-speech/README.md) | Acceptanță Speech, raportare și corpus de test. |
| [atf-tests](atf-tests/README.md) | Guvernanța J3. |
| [J0 / lib](lib/README.md) | Core, Reporting, Console, Mock și Test Kit, livrate ca JAR/POM. |

Reactorul Maven declară patru module sursă. Identitatea celor cinci biblioteci binare este consemnată în proveniență. [POM](pom.xml) · [Proveniență](library-provenance.json)

## Verificare și mentenanță

- Alege între probe de componentă, inferență reală și captură fizică. [Testare și raportare](docs/handbook/Testing.md)
- Urmărește WER, sursele referințelor și criteriile încă deschise. [Calitatea transcriptului](docs/handbook/Quality.md)
- Urmărește căutarea cu citări și selecția probelor în graful LangGraph. [Revizie RAG](docs/handbook/Review.md)
- Verifică proveniența și promovarea unei schimbări dintr-un director izolat. [Mentenanță](docs/handbook/Maintenance.md)
