# ATF Speech · acceptanță auditată

Main compune Reporting, observațiile tipizate și adaptorul operațional opțional. Test deține JUnit, fixture-urile și referințele independente. Transcrierea de producție și publicarea TXT/JSON aparțin atf-speech. Inferența nativă și activarea dispozitivelor sunt explicite.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Input["Audio + referință"] --> Test["Invocare JUnit"]
    Test -->|compară| Body["Kit CORP DE TEST"]
    Test -->|înregistrează| Facts["Dovadă externă"]
    Body --> Report["Extent / fallback"]
    Facts --> Report
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Test deține așteptările. Main proiectează observațiile și comparațiile evaluate ale fiecărei invocări.
- Previzualizarea este limitată la 240 de caractere. Evaluarea și dovezile folosesc transcriptul integral.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Compoziția raportării](src/main/java/atf/speech/acceptance/reporting/README.md)
- [Proprietarul rulării](src/main/java/atf/speech/acceptance/reporting/SpeechReportRun.java)

</details>

## Alege granița dovezii

| Selecție | Dovadă și domeniu |
| --- | --- |
| `SpeechBootstrapComponentTest` · `PcmFileComponentTest` | Contracte independente pentru text și WAV, inclusiv diferențe după previzualizare și PCM lipsă sau corupt. |
| `CaptionReferenceComponentTest` · `CaptionInferenceEvidenceComponentTest` | Verifică selecția cue-urilor și manifestul Sintel fixat. Dovada WASM opțională furnizează ipoteza integrală pentru pragul WER independent fix. |
| `SpeechWebComponentTest` · `browser-session.test.mjs` | UI/HTTP, sesiuni cumulative, permisiuni, Pause, Resume, STOP, TXT și Clear text cu intrări controlate. |
| `SpeechFileE2eSuite` · `SpeechSilenceGuardComponentTest` | Whisper real pe 6 intrări cu vorbire, tăcere, zgomot, voce atenuată și pauze. Controlul de tăcere cere lipsa textului inventat. |
| `SherpaSessionComponentTest` · `SherpaFileE2eSuite` | Ciclu nativ ritmat, reset și dovadă terminală. E2E pe fișiere folosește referințele și pragurile originale. |
| `StreamingMediaComponentTest` · `StreamingMediaE2eTest` | 8 formate, ieșire ritmată înaintea terminării decodorului și cazuri invalide/fără audio. Calitatea MP3/MP4 se compară cu referința sintetică originală la WER 0.15. |
| `SpeechWrongReferenceProbe` · `SpeechAbortProbe` · `SpeechMissingAssertionProbe` | Păstrează FAIL nativ, SKIP cu motiv și FAIL structural pentru comparația lipsă din TEST BODY. |
| `DeviceCaptureComponentTest` · `LiveCaptureE2eTest` · `LoopbackSpeechE2eTest` | Livrare fizică, compoziție sursă–ASR și control explicit pentru redare și referință. Un fixture tipizat dovedește doar proiecția. |

[Selecție și Maven/IntelliJ](../docs/execution/ATF_Speech_Testing.md) · [Fixture-uri audio](src/test/resources/audio/README.md) · [Referințe de subtitrare](src/test/resources/captions/README.md)

<a id="contractul-raportului"></a>

## Contractul Extent și al dovezilor

- Componenta și E2E cer o comparație Kit evaluată în TEST BODY. Setup-ul și observațiile oferă context. Lipsa comparației într-un corp altfel trecut devine FAIL structural. Eșecurile originale și SKIP au prioritate.
- SpeechReportRun publică un scenariu per invocare. SpeechObservation separă referința, transcriptul și timpii de aserțiuni. ATF_REPORT_PATH= apare după închidere reușită.
- acceptance-observation.json cu schema 3 păstrează pregătirea tipizată, duratele numerice și linkurile SHA/URI. Starea doar pregătire este explicită. Eșecul secundar de persistență păstrează cauza primară.
- Transcriptul brut, segmentele și trasarea pachetelor rămân externe. Păstrează legăturile către artefacte în afara directoarelor de test șterse. J0 deține regresiile generale ale rendererului.

<a id="holdout-en-explicit"></a>

## Holdout și verificarea explicită a dispozitivului

SpeechHoldoutSuite combină 3 componente de corpus, 2 probe de cadență, 96 de evaluări Sherpa și un sumar derivat, în total 102 scenarii. Prima rulare a consemnat 94/96 clipuri eșuate. Sumarul păstrează 55 de grupuri în ALL, CLEAN, SNR20 și SNR10, sub limita de afișare de 12000 de caractere, cu JSON integral legat prin SHA.

Păstrează explicite atf.speech.holdout, atf.speech.sherpa și directoarele configurate. Proiecția capturii păstrează sursa, endpoint-ul, formatul, bugetele, ceasurile și refuzurile de continuitate. Timpii din VM și acceptanța fizică rămân distincte de proiecția fixture-urilor. [Proiectarea holdout-ului](../docs/audio/ATF_Speech_Holdout.md) · [Acceptanța capturii](../docs/audio/ATF_Speech_Device_Capture.md)
