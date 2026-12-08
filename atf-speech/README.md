# ATF Speech · audio, inferență și evaluare

Speech implementează în Java traseul de producție audio în engleză către text în engleză. Comanda implicită pentru fișiere rulează whisper.cpp într-un proces nativ extern. Streamingul și captura Windows folosesc adaptoare explicite.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    File["Media locală"] -->|pregătește| Pcm["PCM canonic"]
    Pcm -->|alimentează| Engine["Motor ASR"]
    Profile["Profil fixat"] -->|verifică| Engine
    Engine -->|validează| Transcript["Text complet"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Pregătirea și inferența măsoară lucrări distincte. Verifică identitatea instrumentului și a modelului înaintea execuției.
- Consumatorul evaluează calitatea folosind transcriptul integral și o referință independentă.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Profiluri stricte](src/main/java/atf/speech/configuration/StrictProfileReader.java)
- [Pregătire media](src/main/java/atf/speech/media/LocalMediaPreparation.java)
- [Rata erorilor pe cuvinte](src/main/java/atf/speech/quality/WordErrorRate.java)

</details>

## Adaptorul pentru fișiere și responsabilități

| Contract | Comportament |
| --- | --- |
| `SpeechTranscriber` · `Transcript` | Text integral, origine și dovadă opțională. Constructorul pentru fixture rămâne disponibil. |
| `PcmWaveFile` | Verifică RIFF, PCM16 mono la 16 kHz, octeți, durată, cadre și SHA-256. |
| `WhisperSettings` · `RuntimeIntegrity` | Schema 2 cu Silero VAD obligatoriu, căi absolute și transcribe/en. Verifică executabilul, DLL-urile adiacente și ambele modele înainte de lansare. |
| `NativeProcess` · `WhisperJson` | Comandă fără shell, stdout/stderr concurente și limitate, termen și eliberare. Validează limba, task-ul, modelul și coordonatele segmentelor. |
| `TranscriptAssessment` | O singură evaluare a textului integral cu un prag declarat. Consumatorul publică rezultatul evaluat. |

<details>
<summary><strong>Exemplu — transcrierea unui WAV canonic</strong></summary>

```java
var settings = WhisperSettings.load(externalConfiguration);
SpeechTranscriber engine = new WhisperCppTranscriber(settings);
Transcript transcript = engine.transcribe(new AudioFile(inputWave));
```

</details>

- StrictProfileReader acceptă un singur document de cel mult 65536 de octeți. Câmpurile duplicate sau necunoscute, câmpurile obligatorii lipsă ori null și coerciția scalară produc CONFIGURATION înainte de lansare.
- LocalMediaPreparation convertește WAV necanonic, MP3 și MP4 prin FFmpeg fixat, cu prima pistă explicită, downmix și resampling. WAV-ul canonic își păstrează identitatea, cu timp de conversie exact zero.
- conversion.json schema 2 consemnează pregătirea tipizată, cadrele/octeții ca numere și argumentele procesului. preparationBeforeReceiptWall include conversia și exclude scrierea dovezii. Păstrează snapshot-urile, JSON-ul brut și logurile în afara repo-ului.
- Validarea segmentelor păstrează cuantizarea nativă de 10 ms. Capătul maxim rotunjește durata în sus la următorul tick. Ieșirea invalidă păstrează cauza și calea artefactelor în SpeechFailure.
- Timpul procesului include încărcarea la rece a modelului. Raportarea și flush-ul au ceasuri separate. Eliberarea admite până la 2 secunde pentru proces și 1 secundă pentru închiderea cititoarelor.

<a id="refuzuri-și-evidence"></a>

<a id="micro-wer-pe-corpus"></a>

## Evaluare și adaptoare live

- WER V1 păstrează punctuația, folosește NFC și normalizare cu Locale.ROOT, separă după spații ASCII și preferă la egalitate diagonala, omisiunea, apoi inserția. NBSP este distinct de spațiul ASCII.
- Implicit, fiecare latură este limitată la 10000 de cuvinte, iar alinierea netrivială la 4000000 de celule. Laturile egale sau goale au trasee rapide exacte. AlignmentBudget controlează resursele fără tăiere ori schimbarea pragului.
- CorpusWordErrorRate însumează S/D/I și cuvintele de referință cu contoare long verificate. Referințele goale au WER nedefinit și inserții pe tăcere separate. Fiecare clip își păstrează pragul.
- Sherpa deține JNI izolat, sesiuni persistente și finish explicit. Smoke-ul Kroko EN cu text nativ a trecut pragurile inițiale. Rezultatele conversaționale EdAcc lasă acceptanța generală deschisă.
- FFmpeg incremental trimite cadre mărginite înaintea EOF-ului decodorului. Captura Windows cere continuitate și potrivirea numărului de eșantioane și a hash-ului înainte de finish. FINAL compus este publicat după eliberarea resurselor.

[API streaming](src/main/java/atf/speech/streaming/README.md) · [Worker Sherpa](src/main/java/atf/speech/sherpa/README.md) · [Flux media](src/main/java/atf/speech/media/streaming/README.md) · [Captură Windows](src/main/java/atf/speech/capture/live/README.md)

[Oracol WER](src/test/java/atf/speech/quality/WordErrorRateOracleTest.java) · [Testare](../docs/execution/ATF_Speech_Testing.md) · [Instrumente](../tools/speech/README.md)
