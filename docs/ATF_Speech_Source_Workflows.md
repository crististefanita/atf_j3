# ATF Speech — utilizare din fișiere, YouTube și Teams

## Pe scurt

J3 convertește local fișiere EN în text EN. Comanda operațională folosește Whisper; Sherpa are API Java incremental și replay de acceptanță. Prototipul Windows oferă microfon și loopback explicit prin LiveSpeechCommand; probele fizice au încă discontinuități/startup respinse, deci nu constituie acceptanță de utilizare continuă. Ghidul distinge implementarea de readiness și resolverul URL de sunetul efectiv redat.

| Necesitate | Variantă disponibilă | Ce dovedește J3 |
|---|---|---|
| WAV / MP3 / MP4 local → TXT | Transcribe-Speech.ps1, Whisper local | comanda, media, metadata și raportul INFO |
| PCM / media locală incrementală | API Sherpa și teste opt-in | partial/final, replay și frame-uri; calitatea are gate separat |
| YouTube finit → fișier → TXT | achiziție explicită cu yt-dlp, apoi comanda J3 | numai etapa locală; achiziția YouTube nu a fost executată în acceptanță |
| Teams în timpul ședinței | transcrierea nativă Teams | serviciu Microsoft separat de J3 |
| Sunet redat acum → subtitrări | Windows 11 Live captions | facilitate Windows separată; fără export TXT J3 |
| Browser / Teams redat pe un output Windows → J3 | LiveSpeechCommand, SYSTEM_LOOPBACK explicit | prototip WASAPI; continuitatea și calitatea fizică rămân neacceptate |
| Microfon → J3 | LiveSpeechCommand, MICROPHONE explicit | sursă separată; fără mix/echo cancellation sau calitate certificată |
| YouTube URL / rețea live → J3 | backlog SOURCE-LIVE-03 | fără resolver, reconnect sau acceptanță live-edge |

## Fișier local

Folosește Java 21, Maven și PowerShell 7 existente. Pregătește runtime/model/FFmpeg în afara checkout-ului, numai explicit, conform [tools](../tools/speech/README.md). Nu se descarcă modele la lansarea testelor implicite.

```powershell
.\tools\speech\Transcribe-Speech.ps1 -Input C:\Audio\clip.mp4 `
  -Configuration C:\ATF-runtime\runtime.yaml `
  -MediaConfiguration C:\ATF-runtime\media.yaml -Metadata -Report
```

Rezultatele sunt `clip.txt`, `clip.speech.json` și `clip.extent.html` lângă sursă. Alege `-Output` pentru o altă destinație existentă. Nu se suprascrie output existent. Build-ul are TMP și cache Maven proprii. Raportul operațional este INFO: fără referință umană nu se inventează WER sau PASS acustic. Vezi [contractul comenzii](ATF_Speech_Usage.md).

Bugetele actuale de fișier/sesiune sunt protecții explicite, nu o politică de trunchiere. Dacă un fișier lung depășește resursele configurate, comanda refuză; rotația adaptivă care păstrează tot audio-ul este încă [LONGFILE-01](feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar). Nu promitem suport nelimitat prin creșterea oarbă a timeout-ului.

## YouTube finit

Pentru conținut propriu sau pe care îl poți prelucra, instalează separat o versiune aleasă de `yt-dlp` și dependențele documentate de [proiectul oficial](https://github.com/yt-dlp/yt-dlp#installation). J3 nu îl instalează și nu trimite cookies. Exemplu pentru un URL finit ales explicit, cu FFmpeg disponibil în PATH:

```powershell
yt-dlp --no-playlist --no-overwrites -f bestaudio `
  -x --audio-format wav -o 'C:\Audio\youtube.%(ext)s' 'URL_VIDEO_FINIT'

.\tools\speech\Transcribe-Speech.ps1 -Input C:\Audio\youtube.wav `
  -Configuration C:\ATF-runtime\runtime.yaml -Metadata -Report
```

Acesta este un flux de fișier după download, fără afișare J3 în timp real. Opțiunile upstream pentru live nu implementează reconnect, live edge, EOF sau auditul pierderilor în J3. Nu le ascundem într-un script prezentat ca live. URL-ul mutabil și subtitrarea automată nu sunt oracle independent pentru testele de calitate. Achiziția din acest exemplu nu a fost probată pe un video real în incrementul curent.

## Teams și subtitrări live disponibile acum

În Teams desktop, pornește transcrierea din controalele întâlnirii: More actions → Record and transcribe → Start transcription. Alege limba vorbită English; disponibilitatea și descărcarea depind de rol și politica organizației. După întâlnire, transcriptul este accesibil din recap/chat; înregistrarea descărcabilă poate fi trecută ca MP4 prin comanda locală de mai sus. Aceasta este [funcționalitatea Teams](https://support.microsoft.com/en-us/teams/meetings/start-stop-and-download-live-transcripts-in-microsoft-teams-meetings), separată de procesarea locală J3. Nu a fost pornită nicio captură de ședință pentru aceste probe.

Pentru a citi imediat sunetul redat în Windows 11, `Win+Ctrl+L` deschide Live captions. Prima utilizare cere fișierele de limbă; după pregătire, Microsoft documentează procesare pe device și lipsa stocării subtitrărilor. Alege English și verifică opțiunea de microfon separat. Este o facilitate de afișare, fără pipeline-ul de export/audit J3. [Pașii Microsoft](https://support.microsoft.com/en-us/accessibility/windows/use-live-captions-to-better-understand-audio).

## Prototipul J3 live — lansare explicită

Nu porni captura din testele implicite. Pregătește separat profilul Sherpa pin-uit și un profil capture extern, după [atlasul device](../atf-speech/src/main/java/atf/speech/capture/live/README.md#explicit-profile-and-operation). În IntelliJ selectează main class `atf.speech.capture.live.LiveSpeechCommand`, classpath-ul modulului Speech cu dependențele sale și argumentele `C:/ATF-runtime/capture.yaml C:/ATF-runtime/sherpa.yaml`. Build-ul agentului rămâne în TMP. Echivalentul pe un classpath deja rezolvat este:

```powershell
java -cp $SpeechRuntimeClasspath atf.speech.capture.live.LiveSpeechCommand `
  C:/ATF-runtime/capture.yaml C:/ATF-runtime/sherpa.yaml
```

`$SpeechRuntimeClasspath` trebuie să conțină clasele compilate în stage și dependențele rezolvate; nu este numele unui JAR livrat. Un launcher preconstruit rămâne UX-02. Pentru browser/Teams alege `SYSTEM_LOOPBACK` pe endpoint-ul unde se aude playback-ul; pentru vocea proprie alege separat `MICROPHONE`. Nu sunt capturate automat toate ieșirile sau ambele părți ale unui apel. Schimbarea device-ului nu produce un fallback ascuns.

Enter cere STOP și drain; EOF/Ctrl+C/deadline anulează, fără transcript final din prefix. Consola publică `PARTIAL replace`, apoi `FINAL` numai după dovada completării sursei. Profilele capture/ASR trebuie să aibă bugete compatibile. Nu există în această comandă un export TXT/Extent automat ca în comanda de fișier; receipt-urile și inputul ASR rămân în directorul extern explicit, cu retenție la operator. [Probe, limite și opt-in-uri](ATF_Speech_Device_Capture.md).

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Device["Microfon / render mix explicit"] -->|WASAPI izolat| PCM["PCM + index original"]
    PCM -->|buffer bounded| Session["Sesiune Sherpa"]
    Session -->|partial revizuibil| Display["Afișare operator"]
    PCM -->|STOP + count + SHA| Proof["Completare sursă verificată"]
    Proof -->|autorizează finish| Output["FINAL + receipt extern"]
    Session --> Output
    Output -->|adaptorul de acceptanță| Reporting["Extent / fallback în teste"]
```

<details>
<summary><strong>Legendă — implementat și încă de demonstrat</strong></summary>

- Sursa are start/stop/cancel explicit. EOF valid, conexiune pierdută și cancel rămân rezultate distincte.
- Captura refuză discontinuitățile și anulează ASR. Reconnect-ul de rețea și rotația continuă sunt încă deschise; nu repetăm inferența după o acceptare incertă.
- Bufferul bounded refuză overflow; rotația pe ore de audio rămâne de implementat, fără pierderea frame-urilor sau reviziilor.
- Recunoașterea rămâne în Speech; afișarea și raportarea nu dețin device-ul și nu generează referințe.
- Testele încep cu sursă controlată, apoi replay real, apoi device/network ales explicit.

</details>

Prioritățile executabile sunt continuitatea fizică, apoi [STREAM-02 / SOURCE-LIVE-03](feedback/ATF_Speech_Live_Audio_Feedback.md) și [holdout-ul](ATF_Speech_Holdout.md). Calitatea conversațională a profilului actual nu este acceptată; implementarea unei noi surse nu corectează singură WER-ul.
