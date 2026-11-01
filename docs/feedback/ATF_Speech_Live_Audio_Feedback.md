# ATF Speech — streaming și captură explicită

## Pe scurt

Captura de device nu este implementată. Există acum port PCM, frame-uri
imuabile, replay determinist și buffer bounded cu overflow/gap/duplicate
explicite, fără activarea microfonului. Inferența pe ferestre și reconcilierea
textului rămân distincte de aceste contracte.

Cererea nouă de transcriere în timp real ridică sesiunea ASR la o prioritate
proprie. Captura fizică rămâne separată: întâi replay prin motorul real, apoi
device explicit. [Decizia și protocolul](../ATF_Speech_Streaming_Decision.md)
compară sursele publice și limitele rezultatului măsurat.

## SPEECH-STREAM-02 — sesiune persistentă și text incremental verificabil

**Prioritate:** 94/100 = impact 39 + lacună 27 + lucrabil 20 + documentare 8.
**Owner:** sesiunea/adaptorul în `atf-speech/src/main`; compoziția auditului în
main-ul consumerului; replay, oracole și JUnit în test.

Contractele implementate sunt în [atlasul sherpa](../ATF_Speech_Sherpa_Prototype.md):
worker persistent izolat, sesiuni independente, partial/final, EOF/cancel,
proveniență, replay accelerat/ritmat și audit Extent/fallback. CONFIG-02 este
rezolvată prin cititorul strict comun; nu mai este prerequisite activă.

Cele cinci eșecuri corelate ale profilului vechi sunt închise în smoke:
Kroko EN 2025-08-06 recunoaște corect cuvintele, iar politica nativă păstrează
capitalizarea/punctuația fără un al doilea formatter. Raw-ul, referințele,
pragurile, politica WER și integritatea granițelor rămân neschimbate.
Contractele și reproducerea vechi/nou sunt în [atlas](../ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy).
Nu mai este ToDo să reparăm `to day` prin rescriere literală sau după expected.

- [ ] Repetați calitatea și latența împreună pe corpus extins: cuvinte tăiate
  la frontiere, numere/nume/negații, vorbire continuă și pauze lungi. Nu
  extrapolați cele trei replay-uri ritmate la p95/SLA sau microphone.
- [ ] Definiți endpointing/VAD și rotația bounded pentru audio continuu;
  buffer gol nu este EOF, iar resursele nu justifică drop sau replay ascuns.
- [ ] Extindeți probele de presiune pe ingress/pipe blocat, crash JNI,
  concurență refuzată și cleanup simultan, cu containment declarat.
- [ ] Măsurați separat hash/startup, sesiune caldă, backlog, peak RSS și
  publicare/flush. Bugetele operatorului se fixează înaintea inferenței.

**Închidere:** același profil trece împreună calitatea, non-speech,
continuitatea și bugetele declarate. Lifecycle PASS nu compensează calitatea
FAIL. Captura fizică are criterii separate mai jos.

## SPEECH-MICROPHONE-01 — captură și transcript final fără pierderi ascunse

**Prioritate:** 78/100 = impact 30 + lacună 24 + lucrabil 17 + documentare 7.
**Owner:** captură în `atf-speech`; replay controlat și smoke de device în
`atf-test-speech`.

### Abordare

Java Sound `TargetDataLine` poate furniza captura PCM. Bufferul trebuie citit
suficient de repede: overflow-ul poate elimina audio vechi, deci o coadă blocată
în inferență nu este un mecanism acceptabil de backpressure.
[Contractul JDK](https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/sound/sampled/TargetDataLine.html).

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Capture["Captură PCM"] -->|indexează| Buffer["Buffer bounded"]
    Buffer -->|segmentează| Vad["VAD + overlap"]
    Vad -->|procesează| Engine["Motor local"]
    Engine -->|reconciliază| Text["Text final"]
```

<details>
<summary><strong>Legendă — audio continuu și inferență în ferestre</strong></summary>

- Captura nu așteaptă inferența; overflow-ul este contorizat și produce diagnostic/verdict.
- VAD-ul și limitele chunk-urilor păstrează indexul eșantioanelor originale.
- Whisper pe ferestre nu devine automat un recognizer cu streaming nativ.
- Textele parțiale sunt revizuibile; numai rezultatul final primește oracle-ul final.

</details>

### Criterii rămase

- [ ] Selectați explicit device-ul și formatul negociat; refuzați device lipsă, format incompatibil și permisiune refuzată cu diagnostic typed.
- [ ] Implementați start/stop/cancel și close idempotent; microfonul nu pornește din import, constructor sau test implicit.
- [ ] Conectați bufferul bounded verificat la captura și inferența reale; overflow-ul invalidează stream-ul și numără pierderea, iar politica nu poate fi transformată în drop tăcut.
- [ ] Reutilizați sesiunea și replay-ul din STREAM-02; device-ul schimbă sursa PCM, nu regulile de finalizare ori verdict.
- [ ] Păstrați indexurile originale și configurația efectivă a device-ului în receipt; latența capturii nu se deduce din timestamps ASR.
- [ ] Probați pauze lungi, tăcere, zgomot, deconectare, CPU lent, overflow și final de înregistrare cu fragment incomplet.
- [ ] După probele controlate, rulați smoke explicit pe microfonul real; retenția audio și transcriptului este configurată, fără upload cloud.
- [ ] Loopback-ul Windows și transcrierea mai multor vorbitori primesc cerințe și probe separate dacă sunt solicitate ulterior.

**Închidere:** replay-ul și smoke-ul real dovedesc continuitatea, latența și
eliberarea device-ului; o transcriere reușită din fișier nu certifică acest boundary.

## SPEECH-SOURCE-LIVE-03 — achiziție de sursă live, increment condiționat

**Scope:** candidatură ulterioară; sursa confirmată pentru incrementul curent
este fișierul local. Nu este defect neînchis al decodorului de fișiere.
**Owner:** achiziția în Speech; referințe/replay în test; fără schimbări Reporting.

Decodarea incrementală locală este livrată prin [atlasul media](../../atf-speech/src/main/java/atf/speech/media/streaming/README.md).
Un URL YouTube watch necesită rezolvare separată; codec support sau un manifest
HLS sintetic nu constituie acceptanță YouTube Live.

- [ ] Fixați sursa autorizată, resolverul/protocolul și dependențele externe;
  fără instalare, network fallback sau captură din testele implicite.
- [ ] Definiți identitatea segmentelor, expirarea URL-ului, reconnect și
  discontinuități. Fără replay după o acceptare incertă ori drop tăcut.
- [ ] Măsurați întârzierea sursă–text și live edge, nu numai flush-ul local;
  fixați backlog/timeout/retention înaintea probei.
- [ ] Separați cancelul utilizatorului de EOF autorizat și de conexiunea
  pierdută. Un prefix după pierderea sursei nu devine transcript complet.
- [ ] Verificați fixture HLS controlat și apoi sursa reală aleasă, cu referință
  independentă și verdicturile originale. Microfonul rămâne un alt boundary.

**Închidere:** dovezi distincte de achiziție, continuitate, latență și calitate
pe sursa declarată, fără a extinde implicit certificarea fișierelor locale.

### STREAM-02 — long-session revision cost

Current JSONL and IPC retain full revisable text snapshots. Their cumulative
cost grows with both frame count and text length; explicit budgets reject
overflow correctly, but do not prove hour-long throughput. Benchmark this
path before long-session adoption. Reconstructable revision deltas or bounded
utterance rotation must preserve every auditable revision and final text,
with no silent truncation, append-only assumption or uncertain replay.
