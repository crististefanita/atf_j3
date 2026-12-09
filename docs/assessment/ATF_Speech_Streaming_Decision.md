# ATF Speech — alegerea transcrierii în timp real

## Pe scurt

Ținta solicitată este **audio EN → text EN incremental, local**, pe Windows.
Fluxul pe fișiere rămâne baza verificată. Există replay PCM și buffer bounded;
[prototipul sherpa](ATF_Speech_Sherpa_Prototype.md) are acum sesiune persistentă,
partial/final, EOF/cancel și formatare EN. Captura fizică rămâne deschisă.
Acest document păstrează comparația inițială și protocolul reutilizabil;
contractul adaptorului livrat este în atlasul prototipului.

**Prototipul CPU implementat: sherpa-onnx/Zipformer EN,
prin port de sesiune și worker JVM separat.** Nemotron/NeMo-Speech.cpp a avut mai puține
erori lexicale, dar latență locală mai mare. Moonshine Streaming EN rămâne
alternativă nemăsurată. Niciun candidat nu este încă înlocuitor acceptat al
profilului pe fișiere: contractele smoke de formatare nu trec integral.
[Decizia pe fișiere](ATF_Speech_Engine_Decision.md) rămâne separată.

## Boundary-uri și adaptorul incremental

| Limită în direct | Dovadă implementată | Distanța până la streaming |
|---|---|---|
| `SpeechTranscriber` | apel blocant pe `AudioFile`, un `Transcript` complet | nu are sesiune, acceptare de frame-uri, partial/final sau flush |
| `WhisperCppTranscriber` | hash, snapshot, version probe, proces proaspăt și model încărcat per apel | repetarea lui per fereastră repetă I/O/load și nu împacă automat textele |
| `PcmFrame` / `ReplayPcmSource` | imutabilitate, index de eșantion, ultim fragment păstrat | replay-ul în memorie nu este captură sau replay ritmat în wall-clock |
| `BoundedPcmBuffer` | ofertă neblocantă, refuz explicit gap/duplicate/overflow | lipsesc o sesiune terminală și relația dintre EOF, buffer gol și rezultat final |
| `TranscriptionEvidence` | audio, model, VAD, segmente și timpi pe fișier | nu măsoară momentul emiterii textului ori backlog-ul audio continuu |
| `SpeechStreamEngine` / sherpa | worker persistent, sesiuni seriale, revizii, finish/cancel și formatare | calitatea integrală, endpointing și captură fizică rămân deschise |
| acceptanță / J7 | assertions și observații typed în Extent/fallback, probe native sherpa | un PASS de lifecycle nu închide pragurile de calitate |

Acestea sunt contracte sănătoase pentru scope-ul lor. Nu trebuie extins
`Transcript`, definit ca rezultat complet, pentru a publica un prefix drept
rezultat final. Portul de sesiune poate fi separat, cu adapter către rezultatul
complet numai după finalizare reușită.

## Candidații verificați în surse primare

Surse consultate la **2026-10-31**. Versiunile și hash-urile se fixează înaintea
oricărei rulări; `main`, `latest` și numele comercial nu sunt profiluri runtime.

| Candidat | Potrivire pentru J3 | Condiția de alegere |
|---|---|---|
| [Nemotron EN](https://huggingface.co/nvidia/nemotron-speech-streaming-en-0.6b) + [NeMo-Speech.cpp v0.2.0](https://github.com/NVIDIA/NeMo-Speech.cpp/releases/tag/v0.2.0) | model cache-aware, C++ local, distribuție Windows, protocol incremental documentat; fără Python obligatoriu | WER, non-speech, retenție de context, latență și resurse măsurate pe hostul țintă; API-ul este încă timpuriu |
| [sherpa-onnx Java](https://k2-fsa.github.io/sherpa/onnx/java-api/non-android-java.html) + [Zipformer RO online](https://k2-fsa.github.io/sherpa/onnx/pretrained_models/online-transducer/zipformer-transducer-models.html) | integrare Java/Windows și modele online explicite | pinning JVM/JNI/ONNX/model, acuratețe și endpointing; suportul unui model offline nu îl face streaming |
| [Moonshine Streaming EN](https://moonshine-voice.readthedocs.io/en/latest/models/available-models/) | modele streaming cu dimensiuni distincte; [exemplu Windows](https://moonshine-voice.readthedocs.io/en/latest/quickstart/) | runtime/model și licență pe artifact; API-ul Java Android nu certifică JVM Windows; comparator dacă primul candidat depășește bugetul |
| whisper.cpp existent + ferestre | reutilizează baza J3 și poate produce un comparator buffered | sesiune persistentă, reconciliere și flush demonstrate; exemplul upstream `whisper-stream` nu este un protocol J3 gata de consum |
| [faster-whisper](https://github.com/SYSTRAN/faster-whisper) / [SimulStreaming](https://github.com/ufal/SimulStreaming) | opțiuni de throughput / politică streaming Whisper | avantaj local demonstrat care justifică Python; SimulStreaming recomandă GPU pentru profilul său puternic |
| [Qwen3-ASR](https://huggingface.co/Qwen/Qwen3-ASR-0.6B) | candidat ulterior pentru scope multilingv sau hardware diferit | runtime/deployment și cerințe noi demonstrate; nu introducem acum o a doua platformă doar pentru un scor public |

Catalogul de opțiuni nu este o competiție executată integral. Parakeet TDT
offline, Parakeet Realtime EOU și Nemotron sunt modele diferite. Nu transferăm
suportul sau scorul între ele și nu schimbăm scope-ul EN prin simpla existență
a unui model multilingv.

NVIDIA publică un [benchmark separat](https://github.com/NVIDIA/NeMo-Speech.cpp/blob/v0.2.0/BENCHMARK.md):
CPU i7-11700K, opt fire și subset de 100 de enunțuri; calculul per chunk și
throughput-ul nu reprezintă latența până la text stabil pe acest Windows.
Normalizarea lor este diferită de politica conservatoare J3. Valorile nu
devin SLA-ul proiectului.

[Exemplul whisper-stream](https://github.com/ggml-org/whisper.cpp/blob/v1.9.5/examples/stream/README.md)
folosește SDL2, ferestre și un output dependent de mod; ieșirea rolling cu ANSI
nu este JSON-ul strict al adaptorului actual. Silero din profilul de fișier
nu este automat detectorul folosit de acel exemplu. Nu parsăm consola drept
un protocol stabil și nu trimitem microfonul în teste implicite.

## Sesiunea propusă și ownership-ul

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Source["Replay / device explicit"] -->|PCM indexat| Buffer["Buffer limitat"]
    Buffer -->|frame-uri ordonate| Session["Sesiune ASR locală"]
    Session -->|revizuiri| Partial["Text parțial"]
    Session -->|final + coordonate| Final["Transcript complet"]
    Session -->|evenimente + timpi| Receipt["Receipt extern"]
    Final -->|referință independentă| Oracle["Evaluare unică"]
    Receipt -->|proiecție| Report["Extent / fallback"]
    Oracle -->|assertions| Report
```

<details>
<summary><strong>Legendă — protocoale și finalizare</strong></summary>

- Speech deține captura, sesiunea, procesul, mapping-ul temporal și evaluarea;
  main-ul consumerului proiectează rezultatele în J7. JUnit și corpusul rămân în test.
- Sesiunea are identitate, secvență/revizie, index de eșantion și terminal unic.
  Audio-ul lipsă, răspunsul străin ori vechi nu devin continuitate inventată.
- `finish` finalizează audio-ul rezidual; `cancel`, overflow și crash păstrează
  un rezultat incomplet explicit. Prefixul confirmat nu certifică restul capturii.
- Captura nu așteaptă inferența. Buffer gol, EOF și anulare trebuie distinse;
  `Optional.empty()` fără un contract de lifecycle nu este suficient la device.
- VAD/endpointing sunt politici versionate. Vorbirea neîntreruptă are și ea
  limite bounded; nu se așteaptă o pauză la nesfârșit și nu se elimină cuvinte.
- Reporting nu primește fiecare frame ca node. Receipt-ul integral păstrează
  evenimentele; raportul arată politica, rezumatul, refuzurile și assertions colapsabile.

</details>

Experimentele au folosit WebSocket pentru NeMo și API Java/JNI pentru sherpa,
în procese externe deținute de harness. Adaptorul livrat alege acum un copil
JVM persistent cu protocol, readiness, deadline și shutdown verificate.
Beneficiul JNI din experiment nu certifică automat latența workerului;
probele native ale prototipului măsoară separat această cale.
Nu se creează un modul nou ori un decoder ATF.

Protocolul [NeMo v0.2.0](https://github.com/NVIDIA/NeMo-Speech.cpp/blob/v0.2.0/docs/api.md)
are endpoint dedicat transcrierii, configurare înaintea audio-ului, fragmente
PCM și eveniment de commit. Nu este API-ul OpenAI Realtime. Adaptorul J3 trebuie
să valideze evenimentele efective, inclusiv erori, final lipsă, duplicat, cancel
și reset; asemănarea numelor nu înlocuiește un contract testat.

## Comparația externă inițială și condiția de adoptare

Au fost măsurate 12 clipuri LibriSpeech, patru vorbitori, 85,125 s și 210
cuvinte de referință, plus cele șase fixture-uri existente. Hostul observat:
Windows/VirtualBox, patru procesoare logice vizibile și aproximativ 8 GiB RAM;
ambele candidate au folosit CPU/patru fire. Este un set de development mic,
nu holdout de generalizare, test de semnificație sau host de performanță izolat.

| Configurație | Erori lexicale / 210 | Micro-WER lexical | Dovada de timp |
|---|---:|---:|---|
| J3 whisper.cpp 1.9.5 / base.en + VAD | 13 | 6,19% | fișier complet, proces nou per apel; fără emitere incrementală |
| NeMo-Speech.cpp 0.2.0 / Nemotron EN Q8_0 | 8 | 3,81% | text stabil în trei repetări accelerate; coadă la EOS de 1,12–6,50 s în șapte replay-uri ritmate |
| sherpa-onnx 1.13.5 / Zipformer EN 2023-06-26 INT8, left-64 | 10 | 4,76% | trei repetări seriale prin Java/JNI; RTF agregat 0,102–0,118; coadă la EOS 0,082–0,150 s în șapte replay-uri ritmate |

Scorul lexical diagnostic elimină punctuația, păstrează apostroful ASCII și
nu rescrie numerele. Sub politica J3 nemodificată, baza are 38/210 erori
(18,10%); diferența față de 13/210 este în principal de punctuație. Nu am
înlocuit politica din produs cu această normalizare. JiWER a confirmat distanța
integrală a celor 12 rezultate J3.

Coada la EOS este `emitere finală − momentul disponibilității ultimului sample`,
nu doar timpul după apelul de commit: un `send` blocat poate întârzia deja
ingress-ul. La NeMo, coada după commit a fost 0,719–4,578 s; aceste valori nu
trebuie confundate cu întârzierea totală față de audio. Primul partial include
eventuala tăcere de la început; nu este latență lexicală față de un onset validat.

Modelul sherpa a primit explicit 0,5 s context zero la început și 0,8 s padding
la flush, separat de samples originale. Nu există încă mapping temporal de
produs pentru acest profil. Rularea CLI multi-file decodează în batch; timpii
săi pe fișier se suprapun și nu sunt benchmark-ul unei singure sesiuni.
Comparația de latență folosește numai harness-ul serial Java/JNI.

**Rezultat istoric al comparației inițiale:** sub politica/pragurile originale, profilul Nemotron
cu punctuație dezactivată are WER 0,20 pe cele trei variante sintetice
(maximum 0,15). sherpa are 0,30 pe acestea și 0,227 pe JFK (maximum 0,20),
inclusiv `today → to day`. Un scor lexical mai bun pe LibriSpeech nu închide
aceste eșecuri. O eventuală punctuație/capitalizare finală trebuie să fie o
etapă explicită, fixată și evaluată, cu raw păstrat și fără a corecta prin
expected erorile lexicale. Nu adăugăm automat un al doilea recognizer pentru a le ascunde.

Controlul NeMo cu batching dezactivat nu a emis finalul și a încheiat prin
timeout de keepalive. Este un refuz al acelei configurații experimentale;
cauza exactă în runtime/protocol nu este izolată. Nu îl declarăm defect J3
și nu eliminăm timeout-ul ca să obținem succes. [Jurnalul](../execution/ATF_Speech_Implementation_Journal.md)
păstrează profilurile fixate, probele și artifactele externe.

## Protocol de comparație reutilizabil

1. Fixați înaintea ASR-ului manifestul, referințele, hash-urile, cohortele,
   punctuația, regulile de numere și câmpurile critice. Separați development
   de holdout; un dataset public poate fi prezent în antrenarea modelului.
2. Comparați calitatea pe același audio. Schimbarea modelului, a cuantizării,
   a VAD-ului și a motorului se declară separat; nu este o comparație izolată
   de runtime când checkpoint-urile sunt diferite.
3. Măsurați integritatea/download/build separat de startup, readiness, procesare
   și publicare. Proces nou și sesiune încălzită sunt categorii distincte.
4. Replay-ul accelerat măsoară throughput și continuitate. Replay-ul ritmat
   trimite un chunk numai când ultimul său eșantion ar fi devenit disponibil;
   timpul continuă în timpul inferenței. Fără această regulă, latența live este falsă.
5. Înregistrați primul partial non-empty, fiecare revizie, finalul după EOF,
   coada după ultimul sample, backlog maxim, overflow/drop, anulări și RSS
   pentru întregul arbore. Timestamp-ul recunoscut al unui cuvânt nu este
   momentul emiterii și nici referință independentă pentru latență lexicală.
6. Repetați separat sesiuni și modele/hosturi. Raportați toate rezultatele,
   numărul de clipuri/voci și repetiții; repetițiile aceleiași voci nu extind
   diversitatea. Cu puține cazuri, păstrați valori/range, fără p95 reprezentativ.
7. Un câștigător trebuie să satisfacă împreună calitatea, cuvintele critice,
   non-speech, continuitatea, resursele și bugetele de latență configurate de
   operator. Un RTF sub 1 cu drop sau un final greșit nu trece acceptanța.

Pentru J3, S/D/I integral sub `EN_CASE_WHITESPACE_NFC_V1` rămâne canalul de
audit. Un scor lexical de benchmark poate fi publicat **separat**, cu politică
fixată și ambii timpi de evaluare; nu schimbă expected-ul, pragurile smoke ori
textul brut. [JiWER](https://jitsi.github.io/jiwer/) oferă un oracle independent;
pentru empty-reference comparăm inserțiile, nu forțăm convenția sa numerică
peste rata absentă J3. Egalitățile pot avea alinieri S/D/I diferite la aceeași distanță.

## Corpus public și YouTube

[LibriSpeech](https://www.openslr.org/12/) oferă audio EN și referințe aliniate,
cu CC BY 4.0; clean/other sunt utile pentru o primă comparație. Pentru
diversitate, [FLEURS en_us](https://huggingface.co/datasets/google/fleurs) are
referințe normalizate și raw distincte. Niciunul nu înlocuiește vocabularul și
condițiile noastre reale ori un holdout separat de tuning.

Un link YouTube este o sursă de selecție, nu expected verificat. Pentru un clip
aprobat: fixați video ID, owner, drepturile de utilizare, bytes/hash, intervalul
exact, track-ul și referința revizuită înaintea ASR. Subtitrarea automată a
aceluiași recognizer nu este oracle independent. Rețeaua/linkul mutabil nu
intră în testul implicit; clipurile operaționale rămân externe. Preferăm
arhiva ownerului când oferă audio și transcript verificabile.

## Livrare în ordine

Mai întâi comparație externă reproductibilă și protocol de sesiune/replay,
apoi adaptor persistent cu negative de lifecycle, apoi device explicit.
Același replay probează ambele motoare și ultimul fragment înaintea microfonului.
Un smoke real pe device închide numai integrarea de captură, nu acuratețea
generală sau latența pe alte calculatoare.

[Restanțe streaming](../feedback/ATF_Speech_Live_Audio_Feedback.md) ·
[calitate](../feedback/ATF_Speech_Quality_Feedback.md) ·
[performanță](ATF_Speech_Performance.md) · [jurnalul probelor](../execution/ATF_Speech_Implementation_Journal.md).

## Profilul Sherpa remediat ulterior

Profilul Kroko EN și politica `RECOGNIZER_NATIVE` trec acum cele opt cazuri
de calitate originale, inclusiv cele cinci eșecuri anterioare. Comparația de
mai sus rămâne legată de modelele/configurațiile sale, fără rescrierea valorilor.
[Atlasul curent](ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy)
păstrează modelul, licența separată, migrarea strictă și limitele smoke-ului.
