# Instrumente Speech · pregătire și operare

Scripturile pregătesc dependențele externe doar la invocare. Comanda pentru fișiere folosește un build izolat și scrie TXT lângă intrare, cu JSON și Extent opționale. Windows x64 CPU este profilul nativ documentat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Script["Script explicit"] -->|fixează| Runtime["Runtime extern"]
    Runtime -->|selectează| Command["Comandă Speech"]
    Command -->|scrie| Result["TXT și dovezi"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Pregătirea runtime-ului verifică identitatea. Execuția nativă și acceptanța acustică au dovezi distincte.
- Folosește un director extern nou. Maven și testele implicite nu pregătesc modele.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Comanda de producție](Transcribe-Speech.ps1)
- [Utilizare și ieșiri](../../docs/execution/ATF_Speech_Usage.md)

</details>

## Pregătirea profilului nativ

<details>
<summary><strong>Comenzi — Whisper sau Sherpa</strong></summary>

```powershell
./tools/speech/Prepare-SpeechRuntime.ps1 -Destination "$env:TEMP/atf-speech-runtime-nou"
```

```powershell
./tools/speech/Prepare-SherpaRuntime.ps1 -Destination "$env:TEMP/atf-sherpa-new"
```

</details>

| Pregătire | Contract fixat |
| --- | --- |
| `Prepare-SpeechRuntime.ps1` | Whisper.cpp 1.9.5 / b5454, base.en și Silero VAD 6.2.0. runtime.yaml folosește schema 2 cu VAD obligatoriu și verificare strictă a câmpurilor și duplicatelor. |
| `-WithMedia` | FFmpeg 8.1.2 și profil media.yaml separat. |
| `Prepare-SherpaRuntime.ps1` | Sherpa SDK/JNI 1.13.5, Kroko EN 2025-08-06, schema 3 ZIPFORMER2 și RECOGNIZER_NATIVE. Șase pinuri, proveniență separată a licenței și fără model suplimentar de punctuație sau tar în această ramură. |

Un cache furnizat este doar pentru citire. Pinurile lipsă sau invalide sunt refuzate fără fallback de rețea. Schemele vechi 1/2 păstrează AUTO. Kroko a trecut smoke-ul, iar EdAcc rămâne sub criteriul de acceptare neschimbat.

`-WhisperVersion 1.8.6` selectează arhiva opțională de compatibilitate Windows x64. Versiunea este identificată prin hashurile executabilului și ale tuturor bibliotecilor DLL adiacente. Launcherul verifică în ajutorul CLI prezența opțiunilor VAD și JSON necesare. [Versiunea arhivei de compatibilitate](https://github.com/ggml-org/whisper.cpp/releases/tag/v1.8.6)

[Versiunea Whisper](https://github.com/ggml-org/whisper.cpp/releases/tag/b5454) · [Modelul fixat](https://huggingface.co/ggerganov/whisper.cpp/tree/5359861c739e955e79d9a303bcbc70fb988958b1) · [Manifestul runtime Sherpa](sherpa-runtime-manifest.json)

## Alege traseul

| Traseu | Comportament și dovezi |
| --- | --- |
| `New-SyntheticTestAudio.ps1` | Windows PowerShell 5.1 și voce locală en-US deja instalată. Promptul determinist precede inferența. OS-ul sau vocea pot schimba octeții WAV, deci revizuiește hash-urile înainte de înlocuirea fixture-ului. |
| `Build-SpeechBrowser.mjs` | Verifică arhiva fixată și pregătește un pachet static extern nou, cu Sherpa WASM local. Workflow-ul dedicat publică în Pages. |
| `Invoke-SpeechHoldout.ps1` | EdAcc explicit, cu reactor și cache Maven izolate în TMP. Cache-ul WAV original este read-only. Păstrează referințele și pragurile declarate. |
| `Prepare-SpeechStudy.ps1` | Pregătește 84 de variante fixate cu FFmpeg fixat și cache sursă nemodificat. Pachetul de revizie conține surse integrale și octeții originali ai autorității. ASR, captura și aprobarea referințelor au proprietari separați. |
| `LiveSpeechCommand` | Profil explicit de microfon sau redare, cu model Sherpa pregătit. Captura păstrează setările existente de volum și confidențialitate. Lansatorul împachetat rămâne UX-02. |

[Aplicația Web găzduită](https://crististefanita.github.io/atf_j3/) · [Trasee YouTube și dispozitiv](../../docs/execution/ATF_Speech_Source_Workflows.md) · [Holdout](../../docs/audio/ATF_Speech_Holdout.md) · [Studiul referințelor](../../docs/assessment/ATF_Speech_Reference_Study.md) · [Diagnostic host/guest](diagnostics/README.md)
