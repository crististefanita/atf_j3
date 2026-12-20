# ATF Speech — arhitectură și ownership

## Pe scurt

`atf-speech` deține PCM, conversia media, procesul bounded, VAD/whisper.cpp, evaluarea pură și contractele de captură.
`atf-test-speech` compune produsul cu Kit și JAR-ul Reporting.
JUnit și fixture-urile rămân în source-set-ul de test. Bibliotecile comune sunt descrise în [lib](../../lib/README.md).

Module sursă: 4.

Domeniul dependenței Test Kit în modulul de acceptanță Speech: `test`.

Speech Lab oferă o [interfață Web și un adaptor HTTP](ATF_Speech_Interfaces.md).
HTTP și CLI folosesc cazul de utilizare comun din atf-speech. Contractul HTTP poate fi folosit și de un viitor client Android.

Varianta găzduită reutilizează ecranul și AudioWorklet din `atf-speech`,
cu un adaptor către decoderul oficial Sherpa WebAssembly într-un worker.
Acest flux nu cere JVM sau server pe VM. Java HTTP rămâne adaptorul pentru
profiluri native și fișiere. Probele browserului și auditul recepției
rămân în `atf-test-speech/src/test`; cele patru module nu se schimbă.

## Traseul contractelor

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Report["JAR Reporting"]
    File["WAV / MP3 / MP4"] -->|normalizează explicit| Media["PCM canonic"]
    Media -->|auditează fără ASR| Preparation["Pregătire tipizată"]
    Preparation -->|publică observație| Report
    Media -->|capturează| Snapshot["Intrare + SHA"]
    Pin["Runtime + model"] -->|verifică hash| Engine["Proces local"]
    Snapshot -->|argumente separate| Engine
    Engine -->|validează JSON| Result["Transcriere și dovezi"]
    Result -->|evaluează| Oracle["Referință + WER"]
    Oracle -->|publică verdictul| Report
```

<details>
<summary><strong>Legendă — responsabilități și refuzuri</strong></summary>

- Fișierul original nu se modifică; snapshot-ul mărginit previne schimbarea accidentală a intrării între validare și procesare.
- Procesul primește argumente separate, fără shell; stdout/stderr și JSON au bugete.
- Parserul refuză output incomplet, limbă/task/model străine și intervale imposibile.
- Referința nu este produsă de recognizer; rendererul primește verdicturi deja evaluate.
- `TranscriptAssessment` calculează o singură dată WER și acceptanța; JUnit și assertion-step reutilizează rezultatul.
- Kit deține politica neutră `TEST_BODY`; adaptorul JUnit Speech o activează per invocare component/E2E. Observația nu înlocuiește comparația.
- Proveniența fixture și inferența locală rămân distincte.
- Ramura pregătirii independente publică INFO și receipt; assertions de componentă rămân comparații separate.

</details>

| Owner | Implementarea contractului | Limită rămasă |
|---|---|---|
| `atf-speech` | PCM, profil pin-uit, proces, JSON, evidence și WER | calitate streaming integrală, endpointing și fișiere lungi |
| `atf-test-speech/src/main` | compoziție report, observații speech și adaptor operațional opțional | publicare/flush și scenarii de cleanup simultan |
| `atf-test-speech/src/test` | JUnit, corpus smoke, componente, E2E și probe negative | audit oracle, V2 orb și acceptanță fizică microphone/loopback |
| `atf-test-kit` | clasificare, assertion audit, scope, timing și notificare | primitive neutre numai când reutilizarea este demonstrată |
| `atf-tests` | catalog, boundaries, integritate JAR, corpus, AST Markdown și reguli source assertions | proza factuală, Mermaid, URL-uri externe și modele redenumite |
| J0 Reporting | renderer și regresii generice | orice defect comun de randare |

Adresa URL a ceasului YouTube intră prin extractorul fixat și prin Deno. Extractorul deleagă audio HLS la
FFmpeg fixat, care emite PCM la sesiunea existentă Sherpa. Chitanța separă pornirea lucrătorului,
achiziția și primul text și distinge confirmarea locală PCM de continuitatea din amonte. Un sfârșit
neconfirmat sau o anulare de către operator păstrează doar o previzualizare parțială. Calea separată a
dispozitivului necesită octeți de captură verificați înainte de finalizarea ASR.

`StrictProfileReader` deține citirea bounded și binding-ul strict al ambelor
profiluri. `PreparationEvidence` și `MediaPreparationReceipt` aparțin Speech;
proiecția Reporting și persistența observației aparțin main-ului consumerului.
Pregătirea nu depinde de un rezultat ASR. [Performanța](../assessment/ATF_Speech_Performance.md)
separă costurile existente de planificarea adaptivă propusă.

## Lifecycle și timp

Fiecare apel Whisper deține un director extern și un proces proaspăt.
Runtime-ul și modelul se verifică înainte de lansare; bibliotecile sistemului
de operare rămân dependențe ale platformei, nu hash-uri furnizate de J3.

Cleanup-ul termină procesul și descendenții observați. Testele probează un copil
real, timeout și interrupt; nu demonstrează containment Windows Job Object
pentru copii detașați foarte rapid. Runnerul verifică dimensiunea JSON
periodic și după închiderea procesului și golirea fluxurilor. Parserul își
aplică propria limită de dimensiune.

Procesul include încărcarea rece. Durata audio vine din frame-uri, iar
validarea, version probe, process și parsing au surse distincte.
Faza JUnit nu este confidence sau timp pur de inferență.

Reporting păstrează separarea assertion-step de observația neutră typed: câmpuri, corpuri și
referințe externe, vizibile în Extent/fallback. `Phase.detail` rămâne context
intern. Snapshot-ul semantic păstrează numele, fără copierea valorilor/corpurilor.
Comanda operațională publică INFO și nu pretinde WER fără referință.

## Starea acceptanței

Șase fișiere smoke trec pe profilul CPU pin-uit, inclusiv tăcerea/zgomotul.
VAD-ul poate schimba punctuația; JFK are S/D/I 2/0/0, nu WER zero.
Pragurile originale nu au fost relaxate. Parserul păstrează intervalele în
timeline-ul intrării și cuantizarea nativă de 10 ms, fără clamp ori regex.

[Cerințele](ATF_Speech_Requirements.md) separă fluxurile operațional și de
acceptanță. [Feedback-ul](../feedback/README.md) păstrează corpusul reprezentativ,
containment-ul, fișierele lungi și capturarea fizică drept limite deschise.

Pentru cererea de timp real, [harta sesiunii](../assessment/ATF_Speech_Streaming_Decision.md#sesiunea-propusă-și-ownership-ul)
separă sursa PCM, lifecycle-ul ASR și proiecția Reporting. Prototipul sherpa livrează acum sesiune incrementală izolată; captura fizică
rămâne separată, iar `Transcript` este numai rezultatul complet. Nu se adaugă stare de sesiune în renderer.

<a id="incremental-implementation"></a>
## Implementare incrementală

[Atlas prototip](../assessment/ATF_Speech_Sherpa_Prototype.md) deține copilul persistent, ciclul de viață
partial/final, formatator strict și conducta locală media-to-PCM. Decodificarea FFmpeg și finalizarea ASR
au dovezi distincte. Renderer/JUnit rămâne în afara producției Discurs; vezi [proveniența
bibliotecii](../../library-provenance.json) pentru perechea actuală Reporting. [YouTube
preview](../execution/ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental) utilizează
aceeași sesiune incrementală printr-o sursă network-specific PCM. Adoptarea calității, rotația long-stream
și acceptarea reală a difuzării rămân deschise.

## Politica finalului Sherpa

Speech deține `SherpaTextFormatter` și capabilitatea explicită a profilului:
text punctuat nativ sau restaurare prin model separat. `StreamEvidence` și
receipt-ul transportă modul efectiv; main-ul consumerului îl proiectează în
raport. Rendererul nu îl deduce din text. Profilurile schema 1 și constructorii
existenți păstrează restaurarea originală; schema 2 cere mod și pinuri exacte.
Nu se adaugă un recognizer ascuns sau o regulă lexicală dependentă de fixture.

<a id="device-boundary"></a>
## Limita dispozitivului

[capture atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md) adaugă o familie de
surse pe lângă mediile finite. Worker-internal `CaptureDevice` separă proprietatea COM de ciclul de viață
queue/control/receipt; fabrica sa nu este un selector fake-device de rulare. Părinte și copil în mod
independent livrarea hash/count, apoi corelați-o cu ASR. Redarea proiectelor numai a faptelor și a
verdictelor existente. Pierderea sursei native anulează ASR fără finală sau reluare.

<a id="device-startup-and-publication-ownership"></a>
## Pornirea dispozitivului și proprietatea publicației

[capture atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md) separă citirile STA
native, intrarea delimitată și scriitorul de blocare READY/PCM. Start nativ de succes eliberează poarta
scriitorului; nu mută citirile de pachete pe conductă sau firul ASR. Copilul izolat folosește un fir
strict JDK-only; părintele JSON este o proiecție de audit, niciodată un al doilea oracol de finalizare.
Eșecul nativ, publicarea blocată sau un termen limită rămâne terminal fără reluare. Ținta live solicitată
este oaspetele actual VirtualBox; continuitatea și acceptarea acustică a acestuia necesită propriile
dovezi.

## Coverage și oracolele study

SpeechCorpusCoverage și proiecția completitudinii aparțin main-ului Test Speech; nu modifică rendererul J0. UNKNOWN păstrează lipsa unui expected la callerii legacy. Comparările și verdicturile rămân independente de observațiile descriptive.

OriginalReferenceAuthority, PcmPayloadAudit, FrozenStudy și BlindStudyGate sunt oracole/fixture-uri în test. Pregătirea și review-ul nu sunt noi componente Maven sau un recognizer. [Atlasul](../assessment/ATF_Speech_Reference_Study.md) separă corespondența structurală de validarea semantică a sunetului.

<a id="native-model-selection-and-startup-diagnostics"></a>
## Selectarea modelului nativ și diagnosticarea la pornire

[Sherpa atlas](../../atf-speech/src/main/java/atf/speech/sherpa/README.md) deține selecția explicită a
modelului schema-3, JSON copil canonic și toți pinii de rulare. Schemele 1/2 și vechii constructori Java
păstrează AUTO; niciun tip nu este dedus dintr-un nume de model. StreamEvidence transmite politica
selectată către metadatele consumatorilor. WorkerStartupTrace aparține suportului pentru procesul de
vorbire și este partajat cu limita de captură. Se observă faze; nu autorizează niciodată pregătirea,
reluarea sau o transcriere completă. CLOSE păstrează erorile diagnostic/termination tardive.

<a id="capture-packet-diagnostic-ownership"></a>
## Capturați proprietatea de diagnosticare a pachetelor

Speech deține CapturePacketTrace și generatoarele de sincronizare worker-internal pe CaptureDevice.
WasapiDevice măsoară așteptarea evenimentului și serviciul opțional render-clock; un adaptor controlat
este implicit la necunoscut, mai degrabă decât să moștenească timpii nativi inventați. Inelul fix se scrie
doar la terminare. [capture
atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md#bounded-packet-timing-diagnostics)
definește domeniul de aplicare al rândului și protocolul de finalizare neschimbat. Proiecția
consumatorului păstrează textul complet mărginit și referințele fără a adăuga starea de redare.

<a id="host-diagnostic-tooling-boundary"></a>
## Limita instrumentelor de diagnostic gazdă

[diagnostic bundle](../../tools/speech/diagnostics/README.md) aparține instrumentelor, pe lângă pregătirea
timpului de rulare. Nu intră în Speech, Kit, JAR Reporting sau catalogul modulelor Maven. Punctele de
intrare gazdă și oaspeți împărtășesc ajutoare read-only snapshot/clock/hash; Ciclul de viață și
recuperarea WPR dețin instanța de urmărire exactă și închirierea controlerului. Fixările de testare și
oracolele de proces rămân în atf-tests/src/test. Testele implicite nu activează niciodată ETW sau
dispozitive audio deschise.
