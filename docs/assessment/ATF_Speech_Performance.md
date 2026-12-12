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
| media / Discurs | snapshot, SHA, probe FFmpeg, conversie și verificare PCM | primul track audio; fără mapping PTS video |
| recunoaștere / Vorbire | inspectare/hash, verificare runtime/ASR/VAD, snapshot, version probe și proces proaspăt | modelul se încarcă per apel; cache-ul OS nu este controlat |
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
    Probe["Media + resurse"] -->|planifică| Plan["Planul dactilografiat"]
    Plan -->|dimensionează| Windows["Ferestre mărginit"]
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

<a id="persistent-sherpa-smoke"></a>
## Fum de sherpa persistent

[prototype](ATF_Speech_Sherpa_Prototype.md) implementat separă pregătirea proprietarului încărcat, timpul
de perete per-session, primul non-empty parțial, spălarea finală și formatarea. Profilul pregătit
folosește fire CPU/four, cadre de 160 ms, prefix explicit de 0,5 s și umplutură EOF de 0,8 s. Umplutura nu
intră niciodată în numărul de probe sursă sau numitorul audio-duration.

Pe gazda Windows/VirtualBox observată, șase sesiuni WAV ritmate de-a lungul rulărilor finale de redare J8
au măsurat cozi EOF de 75,8–187,1 ms sub bugetul de fum neschimbat de 1000 ms. Acestea sunt șase
măsurători pe trei dispozitive, nu șase voci independente, un p95, un benchmark isolated-host sau un SLA
de producție. Sesiunile accelerate sunt excluse din aceste intervale.

Pregătirea Model/hash și pornirea la rece rămân în afara intervalului de ritm. Ceasul de reluare începe
după DESCHIS și se termină după întoarcerea finală, inclusiv scrierea chitanței ASR. Ceasul sesiunii
motorului are o limită diferită; nu se înlocuiește cu ceasul de reluare. Finish/formatting sunt măsurători
imbricate și nu trebuie adăugate la timpul de reluare. Publicarea raportului și închiderea source-reader
sunt în afara acestui interval. Cele trei cazuri stricte de calitate sintetică eșuează în continuare la
WER 0,30 față de maxim 0,15, așa că acest rezultat de latență nu certifică adoptarea.

Decodorul media ritmat a măsurat 58,1–63,8 ms de la decodorul verificat EOF la primirea finală ASR în cele
două rulări ale suitei J8. Acesta este un ceas diferit de cele șase reluări WAV în ritm și nu este
combinat cu intervalul lor. Fiecare rulare media ritmată a observat un parțial non-empty în timp ce
decodorul real era viu. Sursa hashing/snapshot, sondarea versiunii FFmpeg, pregătirea modelului, marginea
originală PTS/live, RSS de vârf și fluxul de redare rămân măsurători separate.

În prezent, instantaneele parțiale complete costă proporțional cu textul acumulat la fiecare revizuire în
JSONL și IPC. Bugetele explicite artifact/message opresc sesiunile supradimensionate; ele nu dovedesc
debitul scalabil al long-running. STREAM-02 trebuie să evalueze acest cost și să introducă revizuiri
reconstrucbile sau rotație delimitată de enunț fără a pierde text sau istoric de audit.

## Calcul WER cu buget pentru replay lung

Evaluatorul de replay poate folosi o bandă în limita aceluiași buget de celule când matricea completă îl depășește. Acceptă scorul numai când distanța de editare dovedește că soluția optimă încape în bandă. Normalizarea și departajarea coincid cu evaluatorul obișnuit. Păstrează separat timpii de pornire, intervalul de după OPEN și închiderea. [Implementarea WER](../../atf-speech/src/main/java/atf/speech/quality/WordErrorRate.java)
