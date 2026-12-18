# Transcrie un fișier local cu ATF Speech

## Pe scurt

Pe Windows x64, rulează launcherul PowerShell cu JDK 21, Maven și un profil Whisper extern. Acceptă fișiere WAV, MP3 și MP4 în engleză, scrie transcriptul UTF-8 și poate scrie opțional JSON operațional și un raport Extent. MP3 și MP4 cer un profil media.

## Pregătire explicită

Pregătește un director nou în afara checkout-ului sau refolosește profiluri existente. Comanda verifică whisper.cpp 1.9.5, modelul base.en și Silero VAD 6.2.0. Cu `-WithMedia`, pregătește și FFmpeg 8.1.2.

~~~powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination "$env:LOCALAPPDATA\ATF\speech" -WithMedia
~~~

Dacă procesarea nativă se blochează cu pachetul implicit pe Windows, pregătește versiunea de compatibilitate Windows x64 într-un director nou. Aceasta folosește aceleași fișiere pentru base.en și Silero VAD. Transmite explicit noul `runtime.yaml` launcherului.

~~~powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination 'C:\ATF-runtime\speech-compat' -WhisperVersion 1.8.6 -WithMedia
~~~

Folosește profilul opțional `Dialogue` pentru a compara ferestre VAD mai largi
pe fragmente cu replici scurte despărțite de pauze. Ambele profiluri folosesc
același model `base.en`, verificat prin hash. Profilul de dialog folosește
Silero 6.2.0 cu un prag de detecție de 0,30, o durată minimă de vorbire de
80 ms, o durată minimă de tăcere de 4.000 ms și o margine audio de 1.000 ms.
Selectează fișierul `runtime.yaml` generat prin `-Configuration`.

~~~powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination 'C:\ATF-runtime\speech-dialogue' -WhisperVersion 1.8.6 -Profile Dialogue
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\Audio\dialogue.wav' -Configuration 'C:\ATF-runtime\speech-dialogue\runtime.yaml' -Metadata -Report
~~~

Configurația generată consemnează hashul modelului și setările VAD. Compară
profilurile pe aceleași fișiere. [Verificarea dialogurilor](ATF_Speech_Testing.md#dialogue-replay)

## Transcriere

~~~powershell
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\Audio\sample.mp4'
~~~

<details>
<summary><strong>Folosește profiluri explicite și cere metadatele și raportul</strong></summary>

~~~powershell
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\Audio\sample.mp4' -Configuration 'C:\ATF-runtime\speech\runtime.yaml' -MediaConfiguration 'C:\ATF-runtime\speech\media.yaml' -Metadata -Report
~~~

</details>

| Alegere | Rezultat |
| --- | --- |
| Implicit sau `-Output` | Implicit, `sample.txt` lângă fișierul de intrare. O cale explicită cere un director părinte existent și o destinație nouă. |
| `-Metadata` / `-Report` | `sample.speech.json` și `sample.extent.html` lângă TXT-ul ales, cu același nume de bază. |
| `ATF_SPEECH_CONFIG` / `ATF_SPEECH_MEDIA_CONFIG` | Selectează profiluri existente. Parametrii expliciți au prioritate. |
| `-PrepareRuntime -RuntimeDestination` | Pregătește profilurile native și media în directorul extern nou specificat, înainte de transcriere. |

Launcherul verifică destinațiile înainte de build sau inferență. Copiază reactorul declarat de POM-ul rădăcină și intrările de build într-un director temporar nou. Maven construiește acolo aplicația și dependențele ei de rulare. Launcherul transmite comenzii Java o cerere JSON UTF-8 versionată, astfel încât căile Unicode să fie păstrate indiferent de pagina de cod a consolei Windows. [Launcherul](../../tools/speech/Transcribe-Speech.ps1) · [Pregătirea buildului izolat](../../tools/speech/SpeechBuildWorkspace.ps1)

<a id="traseu-și-audit"></a>
## Citirea rezultatelor

| Câmp din consolă sau artefact | Ce confirmă |
| --- | --- |
| `TRANSCRIPT_PATH` | TXT-ul UTF-8 este gata la această cale absolută. |
| `METADATA_PATH` | JSON-ul operațional cerut este gata. Schema 2 păstrează sursa, PCM-ul canonic, motorul, VAD-ul, segmentele și timpii. |
| `ATF_REPORT_PATH` | Raportul Extent opțional s-a închis cu succes. Descrie rularea la nivel INFO. |
| `RESULT_TEXT` și `OBSERVED_PROBLEMS` | Textul complet și interpretarea lui, după publicarea tuturor ieșirilor cerute. |
| **TRANSCRIPTION_FAILED** | O etapă cerută a eșuat. Căile deja afișate indică în continuare ieșirile finalizate. Păstrează directorul de diagnostic și alege destinații noi dacă reîncerci. |

Extent include probele originale ale verificării runtime-ului și fluxurile stdout și stderr ale inferenței, cu hashurile fișierelor. Dacă procesul nativ eșuează sau își depășește termenul, consultă logurile cu dimensiune limitată din directorul de diagnostic indicat de eroare. O rulare reușită fără vorbire scrie un TXT de zero octeți, un transcript gol în JSON și un raport operațional INFO. [Verificarea publicării pe corpus](ATF_Speech_Testing.md#operational-corpus-proof)

Sursa și WAV-ul canonic au hashuri distincte. Cu FFmpeg, conversia selectează prima pistă audio fără s-o scurteze pentru a intra în buget. Timpii segmentelor se raportează la WAV-ul canonic. Timpul de pregătire și recunoaștere include încărcarea modelului și exclude scrierea ieșirilor. Recepția independentă de acceptanță are schema 3 și evaluează transcriptul complet față de o referință. [Dovezile media](../../atf-speech/src/main/java/atf/speech/media/LocalMediaPreparation.java) · [Timpi și WER](../handbook/Quality.md)

<a id="ce-urmează"></a>
## Limite și rute conexe

Profilul limitează dimensiunea intrării, durata audio și timpul de execuție. Pentru text parțial și STOP verificat, folosește ruta live separată. [Surse live](ATF_Speech_Source_Workflows.md) · [Testare](ATF_Speech_Testing.md) · [Feedback operațional](../feedback/ATF_Speech_Usability_Feedback.md)

<a id="explicit-live-windows-sources"></a>
## Surse live Windows explicite

Folosește `LiveSpeechCommand <capture.yaml> <sherpa.yaml>` cu classpath-ul Java rezolvat și directoare de lucru externe. Alege **MICROPHONE** sau un profil separat **SYSTEM_LOOPBACK**. Așteaptă **Capturing** înainte să vorbești. Enter cere STOP și golirea cozii. EOF și oprirea aplicației anulează sesiunea. Un stop verificat afișează calea TXT și marchează rezultatul **ASR_UNVERIFIED**. [Profiluri și controale pentru dispozitive](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
