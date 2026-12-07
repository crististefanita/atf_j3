# Operarea Speech Lab

Alege punctul de intrare potrivit sursei, apoi verifică starea terminală și ieșirea promisă.

<a id="file"></a>

## Transcrierea unui fișier local

Pe Windows x64 folosește PowerShell, JDK 21 și Maven. Pregătește explicit runtime-ul nativ și profilul media într-un director nou din afara checkout-ului sau refolosește profiluri deja pregătite. [Contractul runtime-ului și al CLI-ului](../ATF_Speech_Usage.md)

<details>
<summary><strong>Comenzi — pregătirea profilurilor și transcrierea unui fișier</strong></summary>

```powershell
.\tools\speech\Prepare-SpeechRuntime.ps1 -Destination 'C:\ATF-runtime\speech' -WithMedia
.\tools\speech\Transcribe-Speech.ps1 -Input 'C:\Audio\sample.mp4' -Configuration 'C:\ATF-runtime\speech\runtime.yaml' -MediaConfiguration 'C:\ATF-runtime\speech\media.yaml' -Metadata -Report
```

</details>

| Opțiune | Ce verifici |
| --- | --- |
| `-Input` | WAV, MP3 sau MP4. Profilul media selectează conversia când este necesară. |
| Ieșirea implicită sau `-Output` | TXT UTF-8 implicit lângă sursă. O ieșire explicită cere un director părinte existent și o destinație nouă. |
| `-Metadata` | JSON operațional cu schema 2, identitatea sursei și a PCM-ului, motorul, timpii și segmentele. |
| `-Report` | Raport Extent opțional. `ATF_REPORT_PATH` apare după închiderea reușită. |

Comanda verifică destinațiile cerute înaintea inferenței. Dacă publicarea raportului eșuează după scrierea TXT-ului, citește diagnosticul și recuperează TXT-ul existent înainte de a reîncerca în destinații noi. [Responsabilitățile pentru ieșiri](Architecture.md#file-contract)

<a id="browser"></a>

## Dictare cu microfonul Web

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Start["Start microphone"] -->|permisiune și pornire| Listen["Listening"]
    Listen -->|procesează audio acceptat| Paused["Pause"]
    Paused -->|aceeași sesiune ASR| Listen
    Listen -->|Stop| Final["FINAL"]
    Paused -->|Stop| Final
    Final -->|exportă sesiunile finalizate| Save["Save TXT"]
```

<details>
<summary><strong>Legendă — comenzile capturii și exportul</strong></summary>

- Start păstrează textul existent. Pause procesează audio deja acceptat, iar Resume reia captura în aceeași sesiune de recunoaștere.
- După FINAL, Save TXT exportă sesiunile finalizate. Clear text golește transcriptul și exportul curent după oprirea capturii.
- O întrerupere poate lăsa text intermediar vizibil. Verifică starea terminală înainte să consideri sesiunea finalizată.

</details>

<details>
<summary><strong>Referințe — implementare și contracte</strong></summary>

- [Contractul interfeței Web](../ATF_Speech_Interfaces.md)
- [Controllerul microfonului](../../atf-speech/src/main/resources/speech-web/microphone.mjs)
- [Build-ul pentru browser](../../tools/speech/Build-SpeechBrowser.mjs)

</details>

Traseul Web găzduit folosește un AudioWorklet și inferență Sherpa WASM locală. Încarcă modelul EN în browser. Profilul găzduit permite 160 ms per fragment audio și 30 min per sesiune. [Speech Lab găzduit](https://crististefanita.github.io/atf_j3/)

<a id="android"></a>

## Clientul Android

Versiunea preliminară semnată vizează Android 8.0 sau ulterior. Activity deschide Speech Lab prin HTTPS într-un WebView, mediază permisiunea microfonului și folosește selectorul de documente Android pentru TXT. Așteaptă încărcarea modelului englez înaintea capturii.

Instalarea, încărcarea paginii, permisiunea, textul live, STOP și TXT-ul salvat sunt probe distincte. O afirmație despre acuratețe pe un dispozitiv fizic cere și audio asociat cu o referință independentă. [APK și calificare](../ATF_Speech_Interfaces.md) · [Feedback pentru interfață](../feedback/ATF_Speech_Interface_Feedback.md)

<a id="http"></a>

## Serviciul HTTP în Java

Lansatorul local opțional afișează `SPEECH_WEB_URL`. Adresa implicită este `http://127.0.0.1:8765/`. Folosește Sherpa pentru PCM live și un profil Whisper/media pentru fișiere finite. Accesul la distanță folosește contractul HTTPS.

| Rută | Contract |
| --- | --- |
| `GET /api/v1/capabilities` | Format, limbă, limită de încărcare și cerința de autentificare. |
| `POST /api/v1/transcriptions` | Încărcare binară cu antetele cerute. Întoarce textul complet, durata și SHA-256 al intrării. |
| `POST /api/v1/microphone` | Deschide o sesiune mono PCM16 la 16 kHz. |
| `POST /api/v1/microphone/{id}/audio` | Verifică poziția în eșantioane și întoarce confirmarea și revizia parțială. |
| `POST /api/v1/microphone/{id}/finish` | Verifică poziția confirmată înainte să întoarcă rezultatul final. |
| `DELETE /api/v1/microphone/{id}` | Abandonează sesiunea. Sesiunile inactive sunt și ele eliberate. |

[Lansatorul serviciului](../../tools/speech/Start-SpeechWeb.ps1) · [Implementarea serverului](../../atf-speech/src/main/java/atf/speech/web/SpeechWebServer.java) · [Antete HTTP și configurare](../ATF_Speech_Interfaces.md)

<a id="live"></a>

## Surse live explicite

| Sursă | Traseu | Dovadă terminală |
| --- | --- | --- |
| Microfon Windows | `MICROPHONE` | Așteaptă pornirea capturii, apoi cere STOP și verifică dovada capturii și TXT-ul final. |
| Sunet redat în Windows | `SYSTEM_LOOPBACK` | Selectează endpoint-ul pe care se aude redarea. Verifică pozițiile, numărul de eșantioane și SHA-256 la STOP. |
| YouTube live direct | Previzualizare incrementală explicită. | Citește textul final și dovada asociată sursei în limitele prototipului. |
| Subtitrări Teams sau Windows Live Captions | Subtitrări externe pentru citire imediată. | Acceptanța unui traseu J3 cere dovezi din traseul respectiv. |

Fluxul Windows păstrează responsabilități distincte pentru captură și recunoaștere. STOP cere golirea fluxului și validarea. EOF, închiderea sau overflow-ul duc la anulare ori eșec. O livrare verificată poate avea în continuare starea `ASR_UNVERIFIED`. [Traseele surselor](../ATF_Speech_Source_Workflows.md) · [Atlasul capturii](../ATF_Speech_Device_Capture.md)

[Manual](../README.md) · [Prezentarea proiectului](../../README.md)
