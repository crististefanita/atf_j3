# ATF Speech — streaming și captură explicită

## Pe scurt

Microphone and selected Windows system output now have an explicit isolated
WASAPI adapter and persistent-session composition. The [device atlas](../ATF_Speech_Device_Capture.md)
owns implemented contracts. Physical continuity, independent acoustic quality
and sustained latency remain separate acceptance criteria. Default tests do
not touch devices; failed capture never becomes a complete transcript.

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

- [ ] Izolați instabilitatea existentă a SherpaWorkerConnectionTest: trei rulări au produs timeout-uri în request/startup cu pragurile originale. Încălzirea suplimentară a fixture-ului nu a rezolvat startup-ul și nu este livrată. Separați handshake-ul/process startup de probele deterministe de protocol, fără acceptarea TIMEOUT ca răspuns malformed valid.
- [ ] Includeți și startup-ul nativ în aceeași probă: pe J10, aceeași selecție E2E JFK a trecut în Extent, dar fallback a avut TIMEOUT înainte de READY/audio; cauza typed și stderr sunt păstrate. Nu atribuiți incidentul rendererului fără probă cauzală și nu ascundeți prima rulare prin retry automat.
- [ ] Închideți deadline/cleanup pe o probă de presiune reproductibilă: revalidarea Extent a pierdut 21 de cazuri după un exchange TIMEOUT, iar fallback a evaluat toate intrările, dar close a produs PROCESS_EXIT. Păstrați stderr, cauza primară, health-ul workerului și refuzul replay-ului; nu declarați aceste rulări acceptanță completă și nu creșteți bugetele fără măsurare.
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

**Priority:** 94/100 = impact 38 + gap 28 + actionable 20 + documentation 8.
**Owner:** production capture/ASR composition in Speech main; projection in
consumer main; JUnit, device fixtures and independent oracles in test.

Implemented settings, endpoint/direction selection, shared conversion,
start/STOP/cancel, bounded ingress/pipe, typed diagnostics, native cleanup and
count/hash proof belong to the [source atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md).
Worker-control and process negatives cover false EOF/zero exit, malformed
receipt, loss/overflow, blocked pipe, timeout, native stop/close failure,
interrupt and STOP racing a failed worker. These are not physical-device PASS.

### Remaining criteria

- [ ] Close the reproduced loopback continuity failure. Selected output
  reports later DATA_DISCONTINUITY; it still occurs with 100/250/1000 ms
  native buffers, MMCSS and a native-mix zero render clock. Java ingress gaps
  reached about 192–289 ms in diagnostic probes. Independent NAudio 2.2.1
  reproduced five later flags at native 44.1 kHz/stereo float and six at
  canonical PCM in two-second runs, without JNA/ASR. Loss is not specific to
  Java or conversion alone; isolate driver/engine/shared-host conditions on a
  stable declared endpoint. Do not assign hardware as the sole cause. Preserve
  delivered prefixes and native diagnostic counts/hash; unacknowledged native
  PCM is not separately retained. No flag suppression, retry or replay.
  The reconciled C2/J9 matrix also rejects later microphone discontinuities:
  all six physical cases fail in each renderer, including both controlled
  speech probes. Twelve rejected directories have no delivery/composite FINAL.
  Earlier finite microphone PASS is historical, not repeatable acceptance.
  After J10 reconciliation, both physical Extent components still reject later
  discontinuity; both fallback components exceed source startup before a
  native receipt. Sixteen rejected directories across J9/J10 contain neither
  complete delivery nor composite FINAL. Do not relabel startup as PCM loss.
- [ ] Prove microphone acoustic quality with independent, attested speech,
  pauses/noise and complete-text comparison. Finite physical microphone
  delivery smoke has passed, but does not certify intelligibility. Controlled
  playback probes for both sources keep the original synthetic reference and WER maximum 0.15;
  source failure prevents a quality result instead of inventing PASS.
  A microphone probe requires an actual speaker-to-microphone path; attest
  Java Sound/default-output routing before attributing an empty or wrong
  transcript solely to ASR. This finite synthetic probe does not replace
  independently transcribed human speech and representative holdout.
- [ ] Extend physical probes to permission refusal, unsupported format,
  device removal/change, suspend, long silence and rapid stop/cancel.
  Typed binding/fixture coverage is not the corresponding physical experiment.
- [ ] Measure cold/warm startup, stop tail, source-to-caption delay, peak RSS
  and both independent sources under declared CPU contention. QPC regressions
  remain raw/unreliable, not repaired timestamps. Short finite smoke and the
  separate 1000 ms ASR-final budget are not a p95/SLA. Other owned deployments
  may run concurrently on this host; no unrelated process may be stopped to
  make a benchmark pass.
- [ ] Add bounded endpointing/utterance rotation and operator retention for
  continuous use. Both source types are supported as separate owners, without
  implicit mixing, echo cancellation, speaker separation or all-output claims.

**Closure:** the same declared profiles pass physical continuity, independent
quality, complete tail/cleanup and resource/latency gates together. A negative
capture report demonstrates honest rejection, not accepted live transcription.
The concurrent Kroko/native-text increment closed the former five smoke failures; capture does not reopen that resolved criterion.

## SPEECH-SOURCE-LIVE-03 — achiziție de sursă live, increment condiționat

**Scope:** network URL acquisition remains conditional. Local media and explicit device adapters have separate contracts; audible browser loopback does not implement a URL resolver.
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

## Holdout și folosire practică

[Pilotul EN](../ATF_Speech_Holdout.md) este acum executat și roșu; nu mai este
un ToDo de a construi micro-WER sau de a fixa prima selecție. Calitatea și
alinierea oracle-ului rămân la CORPUS-01. [Ghidul surselor](../ATF_Speech_Source_Workflows.md)
separă file replay, prototipul Windows J3 explicit, transcrierea nativă
Teams/Windows și viitoarea achiziție URL. Incrementul holdout nu a pornit
capturi fizice/de ședință; probele agentului device sunt documentate separat.
