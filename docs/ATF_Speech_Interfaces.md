# Speech Lab — Web și Android

Speech Lab transcrie vorbire din engleză în engleză. În browser pornești
microfonul, urmărești transcrierea în timp real și salvezi TXT după oprire.
Motorul rulează local pe calculator, cu profilul Sherpa pregătit în afara
checkoutului. Un profil Whisper separat activează și transcrierea fișierelor.

## Ce preluăm din Chess Lab

Am verificat sursa locală J7 la baza Git `09ad5fb`, inclusiv adaptorul Web
și fișierul Android de build existente în workspace la momentul analizei.

| Reper din J7 | Aplicare în Speech Lab |
|---|---|
| Nucleul Java primește intenții de la adaptoarele Web și Android. | Comanda de fișier și HTTP apelează aceeași pregătire, inferență și verificare de identitate PCM. |
| Meniul compact grupează comenzile în panouri și evidențiază acțiunea principală. | Panourile de microfon și transcriere folosesc paleta, gruparea și comenzile de 48 px ale meniului Chess. |
| J7 publică starea prin contracte versionate și probează separat transportul și ecranul. | HTTP are schema 1. Proba de componentă injectează un motor. Calificarea separă rezultatul controlat în client de inferența nativă, verificată cu un WAV de referință. |
| Clientul Android și browserul au contracte echivalente. | Viitorul APK poate apela același contract HTTP și poate adăuga selectorul de documente și permisiunile sistemului. |
| TeaVM permite regulilor Chess să ruleze în browser. | Speech folosește procese native, modele și profiluri locale. HTTP le păstrează în motorul JVM; browserul și APK-ul trimit fișierul către serviciul ales. |

```mermaid
flowchart LR
    Browser["Browser"] --> Page["Interfață română"]
    Apk["Viitorul client Android"] -. contract HTTP .-> Http
    Page --> Http["HTTP v1"]
    Browser --> Capture["Microfon și AudioWorklet"]
    Capture --> Http
    Http --> Sherpa["Sesiune Sherpa"]
    Sherpa --> LiveText["Revizii de text și TXT final"]
    Cli["Comandă PowerShell"] --> File["Transcriere de fișier Java"]
    Http --> File
    File --> Motor["Whisper + pregătire PCM"]
    Motor --> Text["Text complet"]
```

<details>
<summary><strong>Legendă — responsabilități</strong></summary>

- Java deține validarea fișierului, verificarea binarelor și inferența.
- Web deține afișarea stării, a textului și exportul în browser.
- Viitorul client Android va media accesul la documente și microfon.
- Testele de contract publică aserțiunile în Extent. Textul exportat păstrează toate caracterele.

</details>

## Pornire Web

Ai nevoie de JDK 21, Maven și un profil Sherpa. Poți folosi un profil
pregătit anterior sau poți crea unul nou într-un director extern.

```powershell
$profil = Join-Path $env:TEMP "speech-lab-sherpa-$([guid]::NewGuid().ToString('N'))"
./tools/speech/Prepare-SherpaRuntime.ps1 -Destination $profil
./tools/speech/Start-SpeechWeb.ps1 -SherpaConfiguration "$profil/sherpa.yaml"
```

1. Deschide adresa din `SPEECH_WEB_URL`. Implicit este `http://127.0.0.1:8765/`.
2. Apasă **Pornește microfonul** și permite accesul în browser.
3. Vorbește în engleză când apare **Se ascultă**. Indicatorul de nivel urmărește semnalul capturat. Textul intermediar se
   actualizează în același câmp. Dacă derulezi în sus, pagina păstrează
   poziția. Butonul **La finalul textului** reia urmărirea.
4. Apasă **Oprește**. După confirmarea textului final, folosește **Salvează TXT**.
   Dacă următoarea captură nu poate porni, textul final anterior rămâne disponibil.

Pentru acces din alt dispozitiv folosește HTTPS. Browserul cere permisiunea
la prima captură. Audio-ul ajunge la serviciul selectat, iar motorul păstrează
PCM-ul și jurnalul sesiunii în directorul `runs` declarat în profil. O
întrerupere poate lăsa textul intermediar în câmp cu starea aferentă.

### Opțiunea de fișier

Instalează JDK 21 și Maven. Dacă ai deja profilurile, folosește-le direct.
Altfel creează un director nou din afara checkoutului și pregătește explicit
modelele și executabilele fixate.

```powershell
$runtime = Join-Path $env:TEMP 'speech-lab-runtime'
./tools/speech/Prepare-SpeechRuntime.ps1 -Destination $runtime -WithMedia
./tools/speech/Start-SpeechWeb.ps1 -Configuration "$runtime/runtime.yaml" -MediaConfiguration "$runtime/media.yaml"
```

Deschide adresa afișată în `SPEECH_WEB_URL`. Implicit este
`http://127.0.0.1:8765/`. Cu profilul media sunt acceptate WAV, MP3 și MP4.
Cu profilul Whisper singur alege WAV PCM16 mono la 16 kHz. Interfața afișează
limita profilului. Un fișier mai mare sau o cerere în timp ce motorul este
ocupat primește o eroare explicită. Prima pornire poate avea nevoie de
dependințele Maven. Folosește `-Offline` când depozitul Maven local este complet.
Oprește serviciul cu Ctrl+C în terminalul lui.

## APK ToDo

Viitorul client Android va putea apela același contract HTTP. Mai trebuie
verificate permisiunea de microfon, selectorul de fișiere, exportul TXT,
TalkBack și conectarea prin HTTPS cu certificat valid. Detaliile de
calificare sunt în [feedback](feedback/ATF_Speech_Interface_Feedback.md).

## Contractul operațional

| Cerere | Răspuns |
|---|---|
| `GET /api/v1/capabilities` | Versiune, formate, limbă `en`, limită de încărcare și cerința cheii. |
| `POST /api/v1/transcriptions` | Corp binar, același origin, `X-Speech-Lab: 1`, `X-Audio-Format` și, pe HTTPS, cheie Bearer. Răspunsul include textul complet, durata audio în milisecunde și SHA-256 al fișierului încărcat. |
| `POST /api/v1/microphone` | Deschide o sesiune și comunică formatul PCM16 mono la 16 kHz. |
| `POST /api/v1/microphone/{id}/audio` | Așteaptă `X-Audio-Offset` în eșantioane, confirmă poziția și întoarce revizia parțială. |
| `POST /api/v1/microphone/{id}/finish` | Verifică poziția confirmată și obține rezultatul final. |
| `DELETE /api/v1/microphone/{id}` | Abandonează sesiunea. O sesiune fără transfer se eliberează și după 45 s. |
| Eșec | Cod HTTP și cod de eroare stabil, tradus în pagină. Diagnosticul intern se scrie la serviciu. |

Fișierele unei cereri stau într-un dosar temporar și sunt șterse după
procesare. Textul afișat rămâne în pagină până la ștergere sau reîncărcare.
Salvează TXT înainte să închizi pagina. Cheia de acces rămâne în formular.
Închiderea paginii poate întrerupe răspunsul clientului; procesul început
poate continua până la terminare sau până la termenul profilului.

## Verificare și limite

`SpeechWebComponentTest` și `SpeechWebComponentSuite` verifică HTTP,
păstrarea textului complet, limitele și respingerea comenzilor concurente.
Cu un motor controlat verificăm contractul independent de model. Pentru
calificarea în utilizare, repetă același fișier pe Web și pe Android,
compară textul exportat cu referința și verifică SHA-256 afișat.

Pentru componentele browserului, rulează cu Node.js

~~~powershell
node --test atf-test-speech/src/test/js/pcm-worklet.test.mjs
~~~


Pentru sanity-ul de interfață, folosește o instalare Playwright existentă
și un Chromium compatibil într-un director extern. Deschide serviciul
Web cu profilul Sherpa. Proba verifică permisiunea refuzată la a doua
pornire, textul anterior, exportul, focusul și lățimi de 320, 390 și 1180 px.

~~~powershell
$env:ATF_PW = 'C:/cale/catre/playwright/index.js'
node atf-test-speech/src/test/js/browser-microphone-sanity.cjs http://127.0.0.1:8765 C:/cale/catre/chromium.exe atf-test-speech/src/test/resources/audio/jfk-en.wav C:/cale/externa/probe-web
~~~
Pe VM-ul de verificare, Whisper 1.9.5 a răspuns la proba de versiune, dar
nu a terminat inferența WAV. Blocarea s-a reprodus și în comanda nativă
separată, cu unul și cu patru fire. Nu trata pornirea serverului sau
instalarea APK-ului ca probă de transcriere reală.

Fluxul Web de microfon folosește Sherpa independent de profilul de
fișier. [Feedback pentru interfețe](feedback/ATF_Speech_Interface_Feedback.md)
păstrează probele deschise pentru microfonul fizic și APK.
