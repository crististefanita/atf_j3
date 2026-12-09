# ATF Speech — un fișier către text

## Pe scurt

Comanda PowerShell primește WAV, MP3 sau MP4 și pornește aplicația Java din
Speech, fără runner JUnit. TXT-ul UTF-8 este salvat implicit lângă sursă;
JSON-ul și Extent sunt opționale. Inputurile operaționale rămân în afara ATF.

## Pregătire explicită

Sunt necesare Windows x64, PowerShell, JDK 21 și Maven. Modelele și executabilele
nu sunt instalate prin build ori prin testele implicite.

```powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination "$env:LOCALAPPDATA\ATF\speech" -WithMedia
```

Destinația trebuie să fie nouă și externă checkout-ului. Profilul fixează
whisper.cpp 1.9.5, `base.en`, Silero VAD 6.2.0 și, cu `-WithMedia`, FFmpeg 8.1.2.
Arhivele, executabilele și modelele sunt verificate prin SHA-256.

## Transcriere

După pregătirea profilului implicit, exemplul utilizatorului devine:

```powershell
.\tools\speech\Transcribe-Speech.ps1 -Input "C:\Users\Cristi\Videos\tes1.mp4" -Output "C:\Users\Cristi\Videos\tes1.txt"
```

Acesta este un exemplu de lansare. Verificarea acestui increment folosește
MP4 generat din corpusul proiectului; nu pretinde rerularea acelui fișier privat.

Pentru o configurație externă existentă și toate sidecar-urile:

```powershell
.\tools\speech\Transcribe-Speech.ps1 -Input "C:\audio\sample.mp4" -Configuration "C:\ATF-runtime\runtime.yaml" -MediaConfiguration "C:\ATF-runtime\media.yaml" -Metadata -Report
```

- Fără `-Output`, rezultatul este `sample.txt`, lângă `sample.mp4`.
- `-Metadata` produce `sample.speech.json`; `-Report` produce `sample.extent.html`.
- `ATF_SPEECH_CONFIG` și `ATF_SPEECH_MEDIA_CONFIG` pot selecta profilele existente.
- `-PrepareRuntime -RuntimeDestination <director-nou>` pregătește explicit profilul înaintea transcrierii.
- Un rezultat existent este refuzat înainte de build/inferență; nu există overwrite implicit.
- Build-ul și classpath-ul sunt într-un TMP nou. Prima lansare descarcă dependențele Maven și compilează aplicația; nu este încă un launcher preconstruit.
- Cererea launcherului este JSON UTF-8 versionat; stdin/argumentele cu code page Windows nu sunt folosite pentru valorile căilor. Consola aplicației emite UTF-8.

## Traseu și audit

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Source["Fișier EN"] -->|copiere + hash| Media["PCM canonic"]
    Media -->|Silero VAD| Engine["whisper.cpp"]
    Engine -->|text complet| Txt["TXT lângă sursă"]
    Engine -->|opțional| Audit["JSON + Extent INFO"]
```

<details>
<summary><strong>Legendă — rezultat operațional și limite</strong></summary>

- Speech deține pregătirea, inferența și TXT/JSON. Portul opțional `SpeechReportPublisher` nu depinde de Reporting.
- Adaptorul Extent din main-ul consumerului furnizează prezentarea; lipsa unui provider când este cerut `-Report` produce refuz explicit.
- Originalul și WAV-ul normalizat au identități distincte. Este selectat primul track audio, fără `-t` ori clipping ascuns.
- Segmentele sunt relative la WAV-ul primit de ASR. PTS-ul, edit lists și întârzierea track-ului din video nu sunt mapate înapoi la timeline-ul video original.
- Un raport operațional este INFO: fără referință independentă nu există verdict WER ori PASS de calitate.
- Tabelele și corpurile au scroll bounded; `End`, `Home`, PageUp/PageDown și săgețile permit accesul până la final. Disclosure-urile rămân independente și colapsate implicit.

</details>

Consola separă `RESULT_TEXT`, `OBSERVED_PROBLEMS`, `UX_TECHNICAL` și `PRIORITY`.
`TRANSCRIPT_PATH`, `METADATA_PATH` și `ATF_REPORT_PATH` sunt căi absolute;
ultima apare numai după închiderea reușită a raportului.

JSON-ul operațional schema 2 păstrează originalul, pregătirea typed, conversia,
motorul, VAD-ul, segmentele și timpii. `conversion.json` schema 2 păstrează
frame-uri și bytes numerice; timpul pregătirii este etichetat înaintea
receipt-ului. Acceptanța JUnit are separat receipt schema 3.
Procesul ASR include încărcarea rece a modelului. Timpul de pregătire/inferență
exclude publicarea TXT/JSON și flush-ul raportului; nu reprezintă confidence.
TXT/JSON sunt publicate fără replace, per fișier. Un eșec ulterior de raport
nu anulează TXT-ul deja salvat; păstrarea diagnosticului este explicită.

## Ce urmează

Bugetele profilului limitează durata și dimensiunea; fișierele lungi nu sunt
tăiate pentru a produce un rezultat aparent complet. Limba rămâne EN.
Sesiunea Sherpa persistentă, partial/final și replay-ul sunt implementate separat
în [atlas](../assessment/ATF_Speech_Sherpa_Prototype.md). Sursele Windows explicite sunt implementate separat; acceptanța lor fizică, rotația continuă
și sursele de rețea rămân deschise. [Ghidul surselor](ATF_Speech_Source_Workflows.md)
distinge funcțiile J3 de subtitrările Teams/Windows disponibile extern.

[Cerințe](../architecture/ATF_Speech_Requirements.md) · [testare](ATF_Speech_Testing.md) ·
[feedback UX](../feedback/ATF_Speech_Usability_Feedback.md) ·
[microfon](../feedback/ATF_Speech_Live_Audio_Feedback.md).

<a id="explicit-live-windows-sources"></a>
## Surse explicite live Windows

Folosiți `LiveSpeechCommand <capture.yaml> <sherpa.yaml>` cu calea de clasă de rulare Java rezolvată și
directoarele de lucru externe. [atlasul
dispozitivului](../../atf-speech/src/main/java/atf/speech/capture/live/README.md) conține profilul complet
și controalele. Introdu opriri; EOF/shutdown se anulează. Comanda existentă a fișierului PowerShell își
păstrează propriul comportament. Sursele sunt separate: nu este activată amestecarea implicită,
revendicarea all-output, soluția URL, înregistrarea în fundal sau pregătirea modelului.
