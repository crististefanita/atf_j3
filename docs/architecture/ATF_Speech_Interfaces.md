# Speech Lab — Web și Android

Speech Lab transcrie vorbire din engleză în engleză. În browser pornești
microfonul, urmărești transcrierea în timp real și salvezi TXT după oprire.
[Aplicația Web găzduită](https://crististefanita.github.io/atf_j3/) încarcă
Sherpa WebAssembly și modelul EN în browser. Nu cere pornirea unui server pe
VM. Pagina este disponibilă și când VM-ul este oprit; microfonul pornește
numai la comandă. Adaptorul Java HTTP rămâne disponibil separat pentru
profiluri native și transcriere de fișiere.

## Ce preluăm din Chess Lab

Am verificat sursa locală J7 la baza Git `09ad5fb`, inclusiv adaptorul Web
și fișierul Android de build existente în workspace la momentul analizei.

| Reper din J7 | Aplicare în Speech Lab |
|---|---|
| Nucleul Java primește intenții de la adaptoarele Web și Android. | Comanda de fișier și HTTP apelează aceeași pregătire, inferență și verificare de identitate PCM. |
| Meniul compact grupează comenzile în panouri și evidențiază acțiunea principală. | Panourile de microfon și transcriere folosesc paleta, gruparea și comenzile de 48 px ale meniului Chess. |
| J7 publică starea prin contracte versionate și probează separat transportul și ecranul. | HTTP are schema 1. Proba de componentă injectează un motor. Calificarea separă rezultatul controlat în client de inferența nativă, verificată cu un WAV de referință. |
| Clientul Android și browserul au contracte echivalente. | Viitorul APK poate apela același contract HTTP și poate adăuga selectorul de documente și permisiunile sistemului. |
| TeaVM permite regulilor Chess să ruleze în browser. | Adaptorul Sherpa WebAssembly permite inferența în workerul browserului. Profilurile native Java păstrează adaptorul HTTP separat. |

```mermaid
flowchart LR
    Pages["GitHub Pages · HTTPS"] --> Page["Interfață română"]
    Page --> Capture["Microfon și AudioWorklet"]
    Capture --> Wasm["Worker Sherpa WebAssembly"]
    Wasm --> LiveText["Revizii de text și TXT final"]
    Browser["Client local opțional"] --> Http
    Apk["Viitorul client Android"] -. contract HTTP .-> Http
    Http["HTTP v1"] --> Sherpa["Sesiune Sherpa nativă"]
    Sherpa --> LiveText
    Cli["Comandă PowerShell"] --> File["Transcriere de fișier Java"]
    Http --> File
    File --> Motor["Whisper + pregătire PCM"]
    Motor --> Text["Text complet"]
```

<details>
<summary><strong>Legendă — responsabilități</strong></summary>

- Java deține validarea fișierului, verificarea binarelor și inferența nativă.
- Workerul Web folosește decoderul oficial Sherpa; audio-ul microfonului nu este încărcat pe server.
- Web deține afișarea stării, a textului și exportul în browser.
- Viitorul client Android va media accesul la documente și microfon.
- Testele de contract publică aserțiunile în Extent. Textul exportat păstrează toate caracterele.

</details>

## Folosire Web

1. Deschide linkul Web din README. La prima accesare se descarcă aproximativ
   204 MB de runtime și model. Pagina arată progresul; apoi afișează **Pregătit**.
2. Apasă **Pornește microfonul**, permite accesul și vorbește în engleză după
   **Se ascultă**. Textul se actualizează în câmpul cu scroll.
3. Apasă **Oprește**, apoi **Salvează TXT** după confirmarea rezultatului final.

Inferența rulează local în worker. Închiderea paginii închide motorul și
captura. Găzduirea permanentă înseamnă că linkul nu depinde de VM; nu
înseamnă captură permanentă. Browserul păstrează fișierele descărcate după
politica sa de cache. Prima încărcare cere conexiune la găzduire.

Profilul Web este Sherpa 1.13.5 SIMD cu `zipformer-en-2023-06-21`, din
[pachetul oficial](https://github.com/k2-fsa/sherpa-onnx/releases/tag/v1.13.5).
Este un profil distinct de Kroko din JVM. Calificarea folosește aceleași
referințe și praguri din corpus. WebAssembly primește rata nativă a
AudioContext, iar resamplerul oficial Sherpa o convertește la 16 kHz.
Nu forțăm simultan conversia browserului la 16 kHz și conversia ieșirii
audio înapoi la rata dispozitivului. Prefixul de 500 ms și flush-ul de
800 ms au aceeași rată ca intrarea și nu se adaugă la durata confirmată.
Bugetele rămân 160 ms per fragment, 30 minute per sesiune, 20.000 de
fragmente, 65.536 caractere și 5 s per cerere de decodare. Coada rămâne
limitată la 5 s. Adaptorul HTTP local păstrează PCM16 la 16 kHz.
Nu există fallback cloud.

Textul uniform cu majuscule al modelului este prezentat cu inițială mare și
litere mici; textul care conține deja nume cu majuscule/minuscule se păstrează.
Pronumele EN `I`, diacriticele, cuvintele și valorile numerice sunt protejate.
Un endpoint confirmat de Sherpa încheie segmentul și păstrează textul înainte
de resetarea decoderului. STOP încheie ultimul segment. Adăugarea punctului
nu deduce semantic întrebări, virgule sau nume proprii din output uniform.
Recepția de inferență reține și textul brut. Această prezentare este specifică
adaptorului WebAssembly; nu schimbă politica nativă a adaptorului HTTP.

[Colecția cu subtitrări](../audio/ATF_Speech_Caption_Corpus.md) adaugă probe locale cu
referință independentă și assertions Extent. Recunoașterea RO și selectorul de
limbă sunt suspendate momentan la cererea utilizatorului. Interfața publică
rămâne EN-only; diacriticele păstrate nu transformă modelul EN într-un
recognizer RO.

### Cerințe viitoare: sesiuni cumulative și schimbarea vocii

Aceste comportamente sunt cerințe deschise, nu controale deja livrate:

- **Start** nu golește câmpul. Fiecare sesiune nouă adaugă textul final după
  cel existent, separat vizibil. Partial-urile rescriu numai previzualizarea
  segmentului activ; la **Oprește**, acel segment se adaugă o singură dată.
- **Pauză** suspendă preluarea audio fără să șteargă textul sau să îl finalizeze.
  **Continuă** reia captura; dacă motorul cere o sesiune ASR nouă, interfața
  marchează delimitarea fără să piardă textul anterior.
- **Curăță textul** golește câmpul și conținutul care va fi exportat ulterior.
  Fișierele TXT deja salvate nu se șterg. Dacă există callbacks întârziate,
  acestea nu pot restaura textul șters; vorbirea nouă poate produce text nou.
- La schimbarea vocii, sistemul poate începe un segment nou de vorbitor.
  Această limită nu dovedește o identitate și nu înseamnă automat punct sau
  sfârșit de propoziție; punctuația rămâne o decizie separată.

```mermaid
flowchart LR
    Start[Start · păstrează textul] --> Active[Segment activ · actualizează partial]
    Active -->|Oprește| Final[Finalizează o singură dată]
    Final --> Append[Adaugă după textul existent]
    Append --> Start
    Active --> Pause[Pauză · păstrează textul]
    Pause --> Resume[Continuă captura]
    Resume --> Active
    Clear[Curăță textul] --> Empty[Câmp și export curent goale]
    Voice[Schimbare de voce] --> Turn[Segment de vorbitor nou]
    Turn --> Boundary[Nu implică punctuație]
```

Acceptanța și ownerii sunt urmăriți separat pentru [sesiunile Web](../feedback/ATF_Speech_Interface_Feedback.md#speech-web-01--sesiuni-cumulative-și-controale-explicite)
și [segmentarea vocii](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-speaker-01--schimbarea-vocii-și-segment-nou).

<a id="pornire-web"></a>

### Stop și Clear text

**Stop** închide captura și păstrează textul în textarea pentru citire
și **Save TXT**. Dacă motorul încheie cu text gol după ce a afișat text live,
se păstrează ultima versiune afișată. Următorul **Start microphone** adaugă
textul de la o nouă captură. **Clear text**, sub textarea, golește editorul
și elimină exportul curent. Fișierele TXT deja salvate rămân pe disc.

```mermaid
stateDiagram-v2
    [*] --> Gol
    Gol --> Captura : Start microphone
    Captura --> Pastrat : Stop
    Pastrat --> Captura : Start microphone continuă textul
    Pastrat --> Pastrat : Save TXT
    Pastrat --> Gol : Clear text
```

<details>
<summary><strong>Legendă — editor și export</strong></summary>

- În captură, textul se actualizează din reviziile motorului, iar Clear text este dezactivat.
- Cu text afișat între sesiuni, Clear text devine disponibil. După ștergere, focusul revine la Start microphone.
- Save TXT exportă textul păstrat după Stop. O eroare de captură poate lăsa text parțial vizibil, fără export final.

</details>

## Pornire HTTP locală opțională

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

<a id="apk-todo"></a>

<a id="impact-android-install"></a>
## Aplicația Android

[Descarcă APK](https://github.com/crististefanita/atf_j3/releases/download/android-v0.1.0/SpeechLab-0.1.0.apk) · [SHA-256](https://github.com/crististefanita/atf_j3/releases/download/android-v0.1.0/SpeechLab-0.1.0.apk.sha256)

APK-ul semnat a fost descărcat și instalat pe emulatorul API 35. Activity
a pornit, iar pagina WebView a afișat interfața EN. În captura de audit
motorul era în încărcare. Microfonul, STOP, TXT și WER rămân în calificare.
[Recepția emulatorului](https://github.com/crististefanita/atf_j3/actions/runs/47887140151)

```mermaid
flowchart TD
    APK[APK Android] --> W[WebView HTTPS]
    W --> M[Permisiune microfon]
    M --> D[Sherpa WASM]
    D --> T[Text după STOP]
    T --> S[Selector Android pentru TXT]
```

<details>
<summary><strong>Legendă — adaptor și motor</strong></summary>

- Android gestionează permisiunea, originea WebView și salvarea prin selectorul de documente.
- Pagina HTTPS și modelul EN sunt aceleași ca în browser. Modelul se descarcă înainte de prima sesiune.
- Proba cu un emulator demonstrează instalarea și UI-ul observat. WER și microfonul fizic necesită o referință separată.

</details>


Android 8.0 sau mai nou deschide Speech Lab în WebView. Pentru prima
sesiune, folosește un WebView actualizat și lasă modelul EN să se descarce.
Apasă Start microphone, acordă permisiunea Audio, apoi folosește Stop și
Save TXT. Android alege destinația prin selectorul de documente.

Change address schimbă serviciul pentru fluxul Java HTTP, inclusiv selectorul
de fișiere. Adresa preconfigurată este site-ul HTTPS al proiectului. Proba
de acceptanță Android urmărește instalarea APK, Activity, permisiunea,
textul dinamic și exportul. Starea fiecărei probe este în feedback.
[Criterii de calificare](../feedback/ATF_Speech_Interface_Feedback.md)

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

`Build-SpeechBrowser.mjs` construiește pachetul static într-un director extern
nou. Verifică SHA-256 al arhivei oficiale înaintea extragerii. Interfața este
aceeași ca în adaptorul Java. Fișierele runtime au adrese
`runtime/<SHA-256>/`, iar `manifest.json` leagă fiecare fișier de conținut.
Workflow-ul `Speech Lab Web` verifică componentele, construiește în TMP și
publică artifactul prin GitHub Pages. Modelele și WebAssembly nu intră în Git.

~~~powershell
node --test atf-test-speech/src/test/js/*.test.mjs
node tools/speech/Build-SpeechBrowser.mjs --output C:/cale/externa/speech-site-nou
~~~

`browser-wasm-sanity.cjs` verifică explicit pachetul servit sub `/atf_j3/`,
inferența Sherpa reală, actualizările vizibile, STOP, TXT și ecranele înguste.
Dispozitivul audio de test livrează WAV-ul fixat; aceasta este acceptanță
de inferență în browser și nu certifică traseul microfonului fizic din VM.
Referința independentă și pragul provin din manifestul corpusului. WER
păstrează politica Java NFC, litere mici și spații, inclusiv punctuația.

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
fișier. [Feedback pentru interfețe](../feedback/ATF_Speech_Interface_Feedback.md)
păstrează probele deschise pentru microfonul fizic și APK.

## Verificarea întreruperilor de captură

Controlerul web urmărește cadrele livrate și păstrează textul parțial disponibil dacă pista se încheie sau coada se saturează. O sesiune ulterioară pornește cu propria stare pentru TXT. Selecția Node din [ghidul de testare](../execution/ATF_Speech_Testing.md) exercită aceste tranziții cu intrări controlate.

Scriptul [Build-SpeechApk.ps1](../../tools/speech/Build-SpeechApk.ps1) pregătește sursele Android într-un director temporar și rulează Gradle pentru APK-ul de debug. Calificarea pe dispozitiv are propriile dovezi.
