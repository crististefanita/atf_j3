# Decodarea incrementală a fișierelor media

Traseul local explicit decodifică WAV, MP3, MP4, M4A, FLAC, OGG, AAC și WebM în PCM16 mono la 16 kHz. Sesiunea ASR persistentă primește cadre cât timp FFmpeg încă decodează.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    File["Verificare instantanee"] --> Pipe["PCM FFmpeg"]
    Pipe -->|cadre| Session["Sesiune ASR"]
    Pipe -->|EOF verificat| Finish["Terminați explicit"]
    Finish --> Final["Transcript și dovadă"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Înainte de finish sunt obligatorii un exit zero și PCM complet. O eroare de decodare sau callback anulează sesiunea.
- DECODER_COMPLETE aparține decodorului. Rezultatul compus cere și finalizarea ASR.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Granița decodorului](FfmpegPcmSource.java)
- [Compoziție](StreamingMediaTranscriber.java)

</details>

| Proprietar | Contract |
| --- | --- |
| `MediaStreamSettings` · `FfmpegSettings` | Bugete configurate și decodor fixat. |
| `MediaInputSnapshot` | Demuxer acceptat, versiune fixată și snapshot verificat în limite. |
| `FfmpegPcmSource` | Cadre exacte, stderr mărginit, termen și terminare verificată. |
| `StreamingMediaTranscriber` | Callback parțial, EOF de la decodor, finish explicit și anulare la eșec. |
| `MediaStreamEvidence` · `StreamingMediaResult` | Identitatea sursei, instrumentului și PCM-ului, cu ceasuri distincte. |

## Apelarea portului de sesiune

<details>
<summary><strong>Exemplu — streaming dintr-o intrare locală finită</strong></summary>

```java
var options = new MediaStreamSettings(externalRuns, 2560, 28_800_000, 1_048_576, true);
try (var engine = new SherpaStreamEngine(speechProfile)) {
    var pipeline = new StreamingMediaTranscriber(engine, ffmpegProfile, options);
    var result = pipeline.transcribe(localMedia,
            partial -> System.out.println("PARTIAL " + partial.text()));
    System.out.println("FINAL " + result.stream().transcript().text());
}
```

</details>

- Prima pistă audio este explicită. Lipsa pistei, PCM corupt sau impar, lipsa ieșirii, exit nenul, timeout-ul și overflow-ul blochează finalizarea. Numărul și hash-ul PCM trebuie să corespundă dovezii ASR.
- Rezultatele parțiale înlocuiesc snapshot-urile vechi. Valoarea returnată conține finalul. Cu paced=true, FFmpeg folosește -readrate 1. Apelantul păstrează motorul după erori.
- EOF-ul decodorului, primul text parțial, durata sesiunii și EOF până la final sunt distincte. Intervalul EOF–final include finish și dovada ASR. PTS original, inițializarea codecului și sosirea datelor de rețea rămân în afara intervalului.
- Pregătirea snapshot-ului și a hash-ului precede decodarea. Backpressure-ul pipe limitează memoria pentru fișiere finite. Sunt activate doar protocoalele file,pipe. Captura, rotația fișierelor lungi și achiziția din rețea au contracte separate.

[Portul sesiunii](../../streaming/README.md) · [Prototip și criteriu de calitate](../../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md)
