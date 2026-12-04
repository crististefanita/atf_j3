# ATF Speech — costuri, resurse și criterii de performanță

## Pe scurt

Performanța se măsoară împreună cu fidelitatea textului și auditul rezultatului.
Opt module, EN/local și preview 240 sunt constrângeri păstrate; Python și
captura fizică sunt decizii separate. Nici durata audio, nici un smoke rapid
nu justifică pierderea conținutului sau o promisiune de latență generală.

## Traseul actual

| Etapă / owner | Cost existent | Limită a măsurătorii |
|---|---|---|
| launcher PowerShell | copiere source, repository Maven nou, build și classpath la fiecare comandă | nu intră în timpul ASR din raport; nu există launcher preconstruit |
| media / Speech | snapshot, SHA, probe FFmpeg, conversie și verificare PCM | primul track audio; fără mapping PTS video |
| recognizer / Speech | inspectare/hash, verificare runtime/ASR/VAD, snapshot, version probe și proces proaspăt | modelul se încarcă per apel; cache-ul OS nu este controlat |
| evaluator / Speech | tokenizare și două rânduri de aliniere WER | fast paths exacte; O(R × H) lucru netrivial, O(H) stare primitivă; fără obiecte per celulă |
| audit / consumer | receipt, hash-uri de artifact, proiecții și închiderea HTML | nu sunt timp pur de inferență; intervalele suprapuse nu se adună |

Profilul generat are 120 s audio, 8.000.000 bytes și timeout 120 s. Constructorul
Whisper permite cel mult 1800 s / 64.000.000 bytes și timeout 3600 s. Acestea
sunt limite curente ale implementării, nu un plafon acceptat pentru produs.
WER are implicit 10.000 cuvinte pe text și 4.000.000 celule netriviale.
Tokenurile identice și laturile goale nu consumă aliniere carteziană; limita
de cuvinte rămâne activă. `AlignmentBudget` explicit permite un buget mai
mare fără schimbarea normalizării, tie-break-ului sau pragului de calitate.
Două rânduri reutilizează șase array-uri primitive; alocările tokenizării
rămân reale. Probează separat cazurile egale și cele modificate.

SHA-urile protejează proveniența; optimizarea nu le înlocuiește cu nume,
mtime ori un cache neverificat. Copiile PCM/replay sunt mărginite, dar replay-ul
în byte array nu reprezintă streaming pentru fișiere arbitrar de lungi.

## Benchmark comparabil

Un benchmark fixează înaintea rulării corpusul, referințele, modelul,
cuantizarea, VAD, decoding, threads/concurența și hostul. Raportează separat:

- timp end-to-end al comenzii, bootstrap/build, pregătire, load, inference,
  evaluare, publicare și flush; numai intervalele disjuncte sunt aditive;
- proces proaspăt, worker persistent și starea cache-ului OS, fără a numi
  automat fiecare proces nou un host cold;
- WER integral, S/D/I, erori critice, inserții pe non-speech și omisiuni la
  frontiere, înainte de a compara viteza;
- RTF = timp de procesare / durată audio; RTFx este inversa etichetată explicit;
- throughput, latența primului/finalului de text, număr de cazuri/repetări și
  p50/p95 când setul permite interpretarea lor;
- peak RSS al arborelui de procese, heap, alocări cumulative, disc și VRAM
  dacă există; allocated bytes nu reprezintă peak RSS;
- timeout, cancel, lipsă de progres, concurență și limitele efective ale
  operatorului, cu rezultat parțial distinct de unul complet.

Nu există încă un SLA sau un câștigător demonstrat batch/worker/alt motor.
Rezultatele unui run rămân în TMP și jurnal; acest document deține metodologia.

## Ținta pentru fișiere lungi

Următorul traseu este propus, nu implementat:

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Probe["Media + resurse"] -->|planifică| Plan["Plan typed"]
    Plan -->|dimensionează| Windows["Ferestre bounded"]
    Windows -->|reconciliază| Merge["Text + timeline"]
    Merge -->|publică| Output["Rezultat auditat"]
```

<details>
<summary><strong>Legendă — limită de fereastră și continuitate</strong></summary>

- Durata totală nu este un motiv arbitrar de refuz; fereastra și concurența se
  adaptează resurselor, motorului și bugetelor explicite ale operatorului.
- Citirea incrementală evită încărcarea întregului clip în heap. Overlap-ul,
  VAD-ul și îmbinarea păstrează cuvintele și indexul eșantioanelor originale.
- Modelul persistent se justifică prin benchmark; o clasă worker nouă nu
  demonstrează singură un beneficiu și nu impune Python.
- Un plan imposibil, cancel sau lipsa de progres produc diagnostic și stare
  parțială explicită; nu se publică un prefix drept transcript complet.

</details>

[Fișiere lungi](../feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar) ·
[cost repetat](../feedback/ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile) ·
[contract WER](../../atf-speech/README.md#refuzuri-și-evidence).

## Persistent sherpa smoke

The implemented [prototype](ATF_Speech_Sherpa_Prototype.md) separates loaded
owner readiness, per-session wall time, first non-empty partial, final flush
and formatting. The prepared profile uses CPU/four threads, 160 ms frames,
0.5 s explicit prefix and 0.8 s EOF padding. Padding never enters the source
sample count or audio-duration denominator.

On the observed Windows/VirtualBox host, six paced WAV sessions across the final J8
renderer runs had measured EOF tails of 75.8–187.1 ms under the unchanged 1000 ms
smoke budget. These are six measurements on three
fixtures, not six independent voices, a p95, an isolated-host benchmark or
a production SLA. Accelerated sessions are excluded from these ranges.

Model/hash preparation and cold startup remain outside the paced interval.
The replay clock starts after OPEN and ends after finish returns, including
the ASR receipt write. The engine session clock has a different boundary;
it is not substituted for the replay clock. Finish/formatting are nested
measurements and must not be added to replay time. Report publication and
source-reader close are outside this interval. The three strict synthetic quality cases still fail at WER 0.30
against maximum 0.15, so this latency result does not certify adoption.

The paced media decoder measured 58.1–63.8 ms from verified decoder EOF to
ASR final receipt in the two J8 suite runs. This is a different clock from
the six paced WAV replays and is not pooled with their range. Every paced
media run observed a non-empty partial while the real decoder was alive.
Source hashing/snapshot, FFmpeg version probing, model readiness, original
PTS/live edge, peak RSS and renderer flush remain separate measurements.

Full partial snapshots currently cost proportional to accumulated text on
every revision in JSONL and IPC. The explicit artifact/message budgets stop
oversized sessions; they do not prove scalable long-running throughput.
STREAM-02 must benchmark this cost and introduce reconstructable revisions
or bounded utterance rotation without losing text or audit history.
