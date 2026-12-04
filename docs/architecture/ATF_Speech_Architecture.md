# ATF Speech — arhitectură și ownership

## Pe scurt

`atf-speech` deține PCM, conversia media, procesul bounded, VAD/whisper.cpp, evaluarea pură și contractele de captură.
`atf-test-speech` compune produsul cu Kit și JAR-ul Reporting.
JUnit și fixture-urile rămân în source-set-ul de test. Bibliotecile comune sunt descrise în [lib](../../lib/README.md).

Source modules: 4.

Test Speech Kit scope: `test`.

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
    File["WAV / MP3 / MP4"] -->|normalizează explicit| Media["PCM canonic"]
    Media -->|auditează fără ASR| Preparation["Pregătire typed"]
    Preparation -->|publică observație| Report
    Media -->|capturează| Snapshot["Input + SHA"]
    Pin["Runtime + model"] -->|verifică hash| Engine["Proces local"]
    Snapshot -->|argumente separate| Engine
    Engine -->|validează JSON| Result["Transcript + evidence"]
    Result -->|evaluează| Oracle["Referință + WER"]
    Oracle -->|publică verdict| Report["Reporting JAR"]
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

| Owner | Contract implementat | Limită rămasă |
|---|---|---|
| `atf-speech` | PCM, profil pin-uit, proces, JSON, evidence și WER | calitate streaming integrală, endpointing și fișiere lungi |
| `atf-test-speech/src/main` | compoziție report, observații speech și adaptor operațional opțional | publicare/flush și scenarii de cleanup simultan |
| `atf-test-speech/src/test` | JUnit, corpus smoke, componente, E2E și probe negative | audit oracle, V2 orb și acceptanță fizică microphone/loopback |
| `atf-test-kit` | clasificare, assertion audit, scope, timing și notificare | primitive neutre numai când reutilizarea este demonstrată |
| `atf-tests` | catalog, boundaries, integritate JAR, corpus, AST Markdown și reguli source assertions | proza factuală, Mermaid, URL-uri externe și modele redenumite |
| J0 Reporting | renderer și regresii generice | orice defect comun de randare |

The YouTube watch URL enters through the pinned extractor and Deno. The
extractor delegates HLS audio to pinned FFmpeg, which emits PCM to the existing
Sherpa session. The receipt separates worker startup, acquisition and first
text, and distinguishes local PCM acknowledgement from upstream continuity.
An unconfirmed end or operator cancellation retains only a partial preview.
The separate device path requires verified capture bytes before ASR finalization.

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
pentru copii detașați foarte rapid. Bugetul JSON este verificat periodic și
înainte de parsare; nu este o cotă de disc impusă de sistemul de operare.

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

## Incremental implementation

The [prototype atlas](../assessment/ATF_Speech_Sherpa_Prototype.md) owns the persistent child,
partial/final lifecycle, strict formatter and local media-to-PCM pipe.
FFmpeg decoding and ASR completion have distinct evidence. Renderer/JUnit
remain outside production Speech; see [library provenance](../../library-provenance.json)
for the current Reporting pair. The [YouTube preview](../execution/ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental)
uses the same incremental session through a network-specific PCM source.
Quality adoption, long-stream rotation and real broadcast acceptance remain open.

## Politica finalului Sherpa

Speech deține `SherpaTextFormatter` și capabilitatea explicită a profilului:
text punctuat nativ sau restaurare prin model separat. `StreamEvidence` și
receipt-ul transportă modul efectiv; main-ul consumerului îl proiectează în
raport. Rendererul nu îl deduce din text. Profilurile schema 1 și constructorii
existenți păstrează restaurarea originală; schema 2 cere mod și pinuri exacte.
Nu se adaugă un recognizer ascuns sau o regulă lexicală dependentă de fixture.

## Device boundary

The [capture atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
adds a source family beside finite media. Worker-internal `CaptureDevice`
separates COM ownership from queue/control/receipt lifecycle; its factory is
not a runtime fake-device selector. Parent and child independently hash/count
delivery, then correlate it with ASR. Rendering projects facts and existing
verdicts only. Native source loss cancels ASR without final or replay.

## Device startup and publication ownership

The [capture atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
separates native STA reads, bounded ingress and the blocking READY/PCM writer.
Successful native Start releases the writer gate; it does not move packet
reads onto the pipe or ASR thread. The isolated child uses a strict JDK-only
wire; parent JSON is an audit projection, never a second completion oracle.
Native failure, blocked publication or a deadline remains terminal without
replay. The requested live target is the current VirtualBox guest; its
continuity and acoustic acceptance require their own evidence.

## Coverage și oracolele study

SpeechCorpusCoverage și proiecția completitudinii aparțin main-ului Test Speech; nu modifică rendererul J0. UNKNOWN păstrează lipsa unui expected la callerii legacy. Comparările și verdicturile rămân independente de observațiile descriptive.

OriginalReferenceAuthority, PcmPayloadAudit, FrozenStudy și BlindStudyGate sunt oracole/fixture-uri în test. Pregătirea și review-ul nu sunt noi componente Maven sau un recognizer. [Atlasul](../assessment/ATF_Speech_Reference_Study.md) separă corespondența structurală de validarea semantică a sunetului.

## Native model selection and startup diagnostics

The [Sherpa atlas](../../atf-speech/src/main/java/atf/speech/sherpa/README.md) owns
schema-3 explicit model selection, canonical child JSON and all runtime pins.
Schemas 1/2 and old Java constructors retain AUTO; no type is inferred from a
model name. StreamEvidence carries the selected policy to consumer metadata.
WorkerStartupTrace belongs to Speech process support and is shared with the
capture boundary. It observes phases; it never authorizes readiness, replay
or a complete transcript. CLOSE preserves late diagnostic/termination errors.

## Capture packet diagnostic ownership

Speech owns CapturePacketTrace and the worker-internal timing getters on
CaptureDevice. WasapiDevice measures its event wait and optional render-clock
service; a controlled adapter defaults to unknown rather than inheriting
invented native timings. The fixed ring is written only at termination.
The [capture atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md#bounded-packet-timing-diagnostics)
defines row scope and the unchanged completion protocol. Consumer projection
retains bounded complete text and references without adding renderer state.

## Host diagnostic tooling boundary

The [diagnostic bundle](../../tools/speech/diagnostics/README.md) belongs to tools,
beside runtime preparation. It does not enter Speech, Kit, the Reporting JAR
or the Maven module catalog. Host and guest entry points share read-only
snapshot/clock/hash helpers; WPR lifecycle and recovery own their exact trace
instance and controller lease. Test fixtures and process oracles remain in
atf-tests/src/test. Default tests never enable ETW or open audio devices.
