<a id="atf-speech--persistent-sherpa-onnx-prototype"></a>
# Vorbire ATF — prototip persistent sherpa-onnx

<a id="at-a-glance"></a>
## Dintr-o privire

Prototipul CPU opt-in Windows x64 acceptă EN PCM local și expune instantanee parțiale înlocuibile plus o
transcriere finalizată în mod explicit. Un JVM copil deținut păstrează dispozitivul de recunoaștere și
orice formatator necesar încărcate în sesiuni independente de serie. Comanda implicită de fișier încă
folosește whisper.cpp.

Profilul pregătit curent este **Kroko EN 2025-08-06**, folosind majuscule și semne de punctuație native.
Cele șase cazuri originale de calitate WAV și două codec trec sub referințele neschimbate, politica și
pragurile WER. Cele cinci eșecuri anterioare rămân reproductibile cu profilul moștenit; dovada lor este
istorică. Aceasta este acceptarea fumului, nu o certificare acustică reprezentativă sau o modificare a
comenzii implicite de fișier Whisper.

<a id="contract-atlas"></a>
## Atlas de contracte

| Responsibility | Punct de intrare | Autoritate / hotar |
|---|---|---|
| PCM și ciclul de viață public | [pachet de streaming](../../atf-speech/src/main/java/atf/speech/streaming/README.md) | coordonate eșantion, revizuiri, finish/cancel explicit |
| Lucrător persistent și politică final-text | [pachet sherpa](../../atf-speech/src/main/java/atf/speech/sherpa/README.md) | fixat SDK/JNI/models; text nativ sau un model de punctuație separat; nicio referinta |
| Profil strict | `StrictProfileReader` / `SherpaSettings` | un document dactilografiat mărginit; fiecare fișier runtime/model fixat |
| Reluare fișier | `StreamingFileTranscriber` | instantaneu mărginit verificat, fragment final exact; accelerat sau ritmat |
| Complete-text assessment | `TranscriptAssessment` | politica WER existentă și pragurile corpus independente |
| Compoziția auditului | [pachet de raportare a consumatorilor](../../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/README.md) | observațiile și verdictele existente proiectate prin J10 |
| Teste native | `SherpaSessionComponentTest`, `SherpaFileE2eSuite` | lifecycle/latency și calitatea acustică sunt revendicări separate |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
    PCM["Instantaneu PCM deținut"] -->|cadre comandate| Session[Sesiune de discursn"]
    Session -->|JSONL mărginit| Worker[JVM copil persistentM"]
    Worker -->|revisions| Partial["Instantaneu parțial brut"]
    Worker -->|explicit EOF| Mode["Politica declarată final-text"]
    Mode -->|majuscule/punctuația native| Format["Păstrați textul nativ"]
    Mode -->|unpunctuated ASR| Restore["Model de punctuație fixat"]
    Restore -->|integritatea cuvântului| Final["Complete transcript"]
    Format -->|integritatea cuvântului| Final["Complete transcript"]
    Final -->|oracol neschimbat| Quality[Verdict de calitatet"]
    Session -->|PCM + events| Receipt["Terminal receipt"]
    Receipt --> Audit["Extent / fallback"]
    Quality --> Audit
```

<details>
<summary><strong>Legendă – ciclul de viață și dovezi</strong></summary>

- Textul parțial înlocuiește instantaneul anterior; concatenarea dublează cuvintele.
- `finish` se clătește o dată; close/cancel nu promovează niciodată un prefix la o transcriere.
- Pornirea, schimbul per-request, textul, diagnosticarea, octeții PCM/event, cadrele și eșantioanele de
  intrare totale au bugete independente explicite.
- Un răspuns învechit, malformat, lipsă, over-budget sau întrerupt, anulează întregul proprietar.
  Recuperarea necesită un nou proprietar explicit; fără reluare audio.
- Codul nativ se încarcă numai în interiorul copilului. Conducta Java I/O folosește fire de execuție
  dedicate platformei demon, deoarece blocarea conductelor poate fixa suporturile Java 21.
- `stream-receipt.json` este autoritatea terminală. Un eveniment FINAL observat nu este un rezultat
  returnat sau un verdict de calitate dacă persistența ulterioară eșuează.

</details>

## Prepare explicitly

Dintr-o etapă sursă TMP deținută cu JDK 21, Maven și Windows `tar`:

```powershell
./tools/speech/Prepare-SherpaRuntime.ps1 -Destination C:/ATF-runtime/sherpa-new
```

Destinația trebuie să fie nouă și externă. Scriptul verifică manifestul fixat și scrie `sherpa.yaml` plus
`preparation.json`. `-ArtifactCache` poate reutiliza un director read-only care conține cele șase fișiere
directe runtime/model; fiecare copie este verificată cu același rezumat. Pregătirea Native-text nu
necesită arhivă de punctuație sau executabil tar. O intrare nevalidă în cache nu reușește fără o
alternativă de rețea sau o suprascriere.

Pinii de profil sherpa-onnx 1.13.5 și [Kroko EN
2025-08-06](https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-en-kroko-2025-08-06/tree/572aaf4e2e0c603c3fc2a574d096e755a178faa1).
Codificatorul, decodorul, unitorul și vocabularul folosesc revizuirea imuabilă URLs și SHA-256.
[proprietarul modelului](https://huggingface.co/Banafo/Kroko-ASR) declară ponderile comunității CC-BY-SA,
separat de timpul de execuție Apache-2.0. Proveniența Attribution/license rămâne în manifestul de
pregătire; nici un model de octeți nu intră sursă. Acest profil nu download/load modelul de punctuație mai
vechi.

SDK-ul JVM pur este o dependență de compilare versiunea de la JitPack; octeții săi au fost comparați cu
ediția oficială. JNI și fișierele model nu sunt niciodată descărcate sau executate după ciclul de viață
implicit Maven. Pregătirea nu este certificare de calitate, iar identitatea modelului nu este un oracol
independent.

<a id="run-quality-and-latency-separately"></a>
## Calitatea și latența rulează separat

De la rădăcina scenei; utilizați o memorie cache Maven privată deținută, așa cum este cerut de procesul de
construire. Căile de mai jos sunt exemple, nu valorile implicite machine-specific.

```powershell
mvn -B "-Dtest=SherpaFileE2eSuite,SherpaSessionComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.sherpa=true" "-Datf.speech.sherpa.config=C:/ATF-runtime/sherpa-new/sherpa.yaml" "-Datf.speech.report.directory=C:/TEMP/sherpa-extent" test
```

Adăugați `-Datf.speech.report.renderer=FALLBACK` pentru al doilea randament. În IntelliJ, selectați
aceeași clasă, suită sau metodă individuală, utilizați JDK 21 și calea de clasă Maven importată și setați
aceleași proprietăți VM și director de lucru al modulului. `ATF_REPORT_PATH=` apare după închiderea
raportului. Fără proprietatea opt-in, testele native sunt SKIP și nu oferă dovezi acustice.

`SherpaSessionComponentTest` are patru cazuri native: trei reluări ritmate și anulare, urmate de două
sesiuni independente pe același proprietar încărcat. Bugetul EOF-tail măsurat implicit este **1000 ms**,
configurat înainte de rulare de către `atf.speech.sherpa.final.max.ms`; acesta este un buget de fum, nu un
SLA de producție. Poarta de calitate nativă folosește întotdeauna cele șase praguri de fixare existente.

Cadrele ritmate sunt oferite numai după ce eșantionul lor final devine disponibil. Coada măsurată este
timpul de reluare minus durata audio originală. Acest ceas începe după DESCHIS și se termină după
returnările de terminare, inclusiv înregistrările de intrare, decodificarea EOF, formatarea și scrierea
chitanței terminalului. Cronometrarea Engine/session rămâne un interval de diagnosticare separat și nu
este utilizat ca coadă de reluare. Startup/readiness este sincronizarea audio în afara ritmului. Primul
parțial non-empty include liniștea inițială și nu este o măsurare a latenței word-level.

<a id="formatting-and-refusal-policy"></a>
## Politica de formatare și refuz

Textul de recunoaștere brut este păstrat în `transcript.raw.txt`. `SherpaTextFormatter` selectează o
politică explicită de capacitate:

| Profile / mode | Finalizare și artefacte necesare |
|---|---|
| schema 2 sau 3 / RECOGNIZER_NATIVE | păstrează majusculele și semnele de punctuație native; adăugați un marcaj terminal numai dacă este absent; exact șase pini runtime/acoustic |
| schema 2 sau 3 / RESTORE_PUNCTUATION | utilizați un model EN fixat separat; exact opt pini, inclusiv punctuation/vocabulary |
| schema moștenită 1 | păstrează politica inițială de restaurare și opt știfturi; modul lipsă migrează în mod explicit înainte de legarea strictă |

Schemele 2/3 necesită numele exact de enumerare final-text. Schema 3 necesită în plus o familie de modele
native explicite; schemele 1/2 păstrează compatibilitatea AUTO. Numerele nule, ordinale, valorile
whitespace-altered, proprietățile necunoscute și seturile de artefacte mixed/missing sunt respinse înainte
de a începe un lucrător. Root null/array/scalar nu poate deveni un profil absent. Constructorii Java
existenți și profilurile schema-1 rămân compatibile.

Aplicarea unui model de punctuație textului Kroko a produs `folder..` și `today,.` în sonda de
diagnosticare. Modul nativ împiedică a doua trecere; nu dezlipește semnele de punctuație, nu rescrie
cuvintele, nu îmbină `to day` sau nu consultă un oracol. `FinalTextIntegrity` încă respinge modificările
lexical/boundary/quantity. Tăcerea rămâne goală și nu apelează la un model de formatare.

Vechiul profil din 2023 raportează încă WER 0,30 pentru cele cinci variante corelate. Noul profil
raportează WER **0,00** pentru aceleași cazuri; JFK este **1/22** (0,04545) și silence/noise rămân goale.
Pragurile rămân 0,15 / 0,20 / 0,00. Punctul de control native-text anterior trece de 23 de cazuri
component/E2E per randament, inclusiv toleranța codecului original și controalele paced/cancel. Nu a fost
introdusă nicio ajustare a politicii WER sau rescrierea expected-dependent.

<a id="evidence-and-limits"></a>
## Dovezi și limite

Fiecare motor deține fișiere profile/command/diagnostic. Fiecare sesiune păstrează originalul PCM,
revizuirile, textul raw/formatted și chitanța terminalului schema-1. Chitanțe și Extent/fallback expun
modul real final-text și selecția modelului nativ declarat, fără a deduce o familie pentru dovezile AUTO
moștenite. Numărările de eșantioane originale exclud prefixul explicit de 8000 de eșantioane și umplutura
EOF de 12800 de eșantioane în profilul pregătit. PCM, hashurile de profil și artefacte identifică
intrările reale și politica. Chitanțele Cancellation/failure păstrează mostrele oferite față de cele
confirmate și nu returnează niciodată `Transcript`.

Apelantul deține motorul și serializează utilizarea sesiunii. Este permisă o singură sesiune activă;
apelanții audio concurenți, multiplexarea, punctul final VAD, alinierea word-time și rotația long-running
limitată rămân în afara prototipului ASR. [device adapter](../audio/ATF_Speech_Device_Capture.md) separat
deține achiziția și contrapresiune explicită microphone/loopback, cu propria sa acceptare. Instantaneul
imuabil al adaptorului de fișiere este extern; nu modifică sau șterge intrarea.

transcripts/events complet rămâne extern. Corpurile de raport au bugetul de afișare existent, aserțiile
păstrează valoarea implicită efectivă de 240 de caractere, iar WER utilizează textul complet înainte de
proiectare. Redarea nu rulează niciodată ASR și nici nu modifică un verdict. Problema contrastului de
rezervă rămâne deținută de J0.

[Testing](../execution/ATF_Speech_Testing.md) · [decizie de streaming](ATF_Speech_Streaming_Decision.md) ·
[criteriile rămase](../feedback/ATF_Speech_Live_Audio_Feedback.md) · [jurnal de
implementare](../execution/ATF_Speech_Implementation_Journal.md).

<a id="incremental-conversion-of-local-media"></a>
## Conversie incrementală a mass-media locale

[media decoder atlas](../../atf-speech/src/main/java/atf/speech/media/streaming/README.md) documentează
`StreamingMediaTranscriber`: WAV, MP3, MP4, M4A, FLAC, OGG, AAC și WebM la PCM canonic printr-o conductă,
cu apeluri parțiale înainte de finalizare. Instantaneul sursă este bounded/verified; nu este generat
niciun WAV canonic complet. Eșecul decodorului anulează ASR fără a finaliza sau a reda prefixul.

Pregătiți un profil `FfmpegSettings` fixat explicit utilizând fluxul de lucru existent pentru pregătirea
suportului. Actualul prototip Java API se află în atlas; nu adaugă un al doilea CLI operațional sau nu
modifică `Transcribe-Speech.ps1`.

Pentru testele de codec, generați dispozitivele externe din WAV sintetic fixat, înregistrați hash-urile și
comenzile source/tool/output în `streaming-manifest.json` și setați `atf.speech.media.inputs` în acel
director. Testele verifică manifestul față de corpus independent original. Numele generate sunt
`synthetic` cu extensiile mp3/mp4/flac/ogg/m4a/aac/webm, `stereo.wav`, `silent-video.mp4` și
`corrupt.mp4`. Codecurile nu sunt voci independente sau o rezistență reprezentativă.

```powershell
mvn -B "-Dtest=StreamingMediaSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.sherpa=true" "-Datf.speech.media.streaming=true" "-Datf.speech.sherpa.config=C:/ATF-runtime/sherpa-new/sherpa.yaml" "-Datf.speech.media.config=C:/ATF-runtime/media.yaml" "-Datf.speech.media.inputs=C:/TEMP/stream-media-fixtures" "-Datf.speech.report.directory=C:/TEMP/stream-media-extent" test
```

Utilizați aceleași opțiuni VM cu classes/methods individual în IntelliJ; adăugați proprietatea de rezervă
pentru celălalt redator. Media EOF-to-final este măsurată din decodorul EOF verificat și nu poate fi
înlocuită cu coada original-sample-availability a adaptorului WAV ritmat. Pornirea, hashingul sursei și
întârzierea original-media PTS/live-edge rămân preocupări separate.

<a id="network-live-sources-and-youtube"></a>
## Surse live în rețea și YouTube

Prima sursă confirmată sunt fișierele locale. Achiziția HTTPS/HLS și YouTube Live nu sunt implementate sau
certificate de aceste teste de codec. O pagină de vizionare are nevoie de un solutor sursă; nu este o
intrare de demuxer. Actualul [yt-dlp EJS documentation](https://github.com/yt-dlp/yt-dlp/wiki/EJS)
necesită, de asemenea, un timp de rulare extern JavaScript acceptat pentru extragerea YouTube. Costul
respectiv de implementare aparține unui adaptor de achiziție fixat separat, nu lucrătorului ASR.

O creștere live-source autorizată ulterioară trebuie să stabilească adresa URL expiry/reconnect,
identitatea segmentului, discontinuitățile, anularea parțială, acumularea limitată și sincronizarea
source-to-caption. Nu trebuie să redea conținut media incert după reconectare sau să apeleze un dispozitiv
HLS controlat YouTube Acceptare live. [FFmpeg protocol contract](https://ffmpeg.org/ffmpeg-protocols.html)
și [format contract](https://ffmpeg.org/ffmpeg-formats.html) descriu capacitățile decodorului; nu
certifică achiziția la sursă sau calitatea ASR.

<a id="guest-startup-investigation"></a>
## Investigație la pornirea invitaților

Ținta solicitată este oaspetele actual VirtualBox Windows. Manifestul de pregătire emite acum schema 3 cu
modelType ZIPFORMER2 și politica de oaspeți two-thread deja exercitată. Acest lucru aliniază profilul
generat cu profilul de verificare efectiv two-thread; nu este o afirmație măsurată că două fire depășesc
orice altă setare. Toate cele șase pini de artefact, referințele, decodarea, limitele prefix/flush,
frame/resource, termenele limită startup/request și poarta de fum final-tail de 1000 ms rămân neschimbate.

[Inițializare Sherpa
1.13.5](https://raw.githubusercontent.com/k2-fsa/sherpa-onnx/v1.13.5/sherpa-onnx/csrc/online-transducer-model.cc)
construiește o sesiune suplimentară ONNX pentru a descoperi o familie de modele omise. [Java
configuration](https://raw.githubusercontent.com/k2-fsa/sherpa-onnx/v1.13.5/sherpa-onnx/java-api/src/main/java/com/k2fsa/sherpa/onnx/OnlineModelConfig.java)
acceptă selecția explicită. O comparație ABBA de diagnosticare a folosit aceleași șase artefacte, fire CPU
și termen limită de 30000 ms: AUTO 13066,6 / 18526,1 ms; ZIPFORMER2 8629.0 / 7852.2 ms. Aceste patru
proaspete sonde model-construction nu sunt un etalon p95, de calitate sau continuous-capture. Aceștia nu
acceptă sunet și nu pot reda un prefix.

Prima matrice explicit-family încă înregistrează o singură pornire la rece TIMEOUT: operator-profile YAML
parsing a ajuns la aproximativ 11 s și încărcarea nativă cu încă 7 s înainte de construirea recunoașterii.
Acel eșec rămâne înregistrat. Lucrătorul final consumă parent-written canonic JSON, păstrează legăturile
strict limitate, verifică din nou fiecare pin și omite dependențele YAML. Nicio validare, model de hash
sau lucrări de construcție native nu sunt reetichetate PREGATA sau mutate după pregătire. Pregătirea
cititorului Per-request aparține înainte de READY, nu mai întâi DESCHIS.

Un marcator de pornire înregistrează intrarea procesului, citirea profilului, verificarea fiecărui
artefact, încărcarea nativă, crearea recognizer/formatter și publicarea READY. Părintele reține ultimul
marker complet observat împreună cu eșecul introdus original și stderr extern. Numai READY_PUBLISHED nu
este acceptat dacă observația părinților pierde termenul limită. Captura nativă își păstrează propriile
porți independente loss/deadline. Domeniile curente ale rezultatelor aparțin jurnalului de implementare;
progresul inițializării modelului nu poate închide criteriul audio-continuity pentru oaspeți.
