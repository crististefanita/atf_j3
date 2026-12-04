# ATF Speech — streaming și captură explicită

## Pe scurt

- Microphone and selected Windows system output have an explicit isolated WASAPI adapter and persistent-session composition.
- The [device atlas](../audio/ATF_Speech_Device_Capture.md) owns implemented contracts.
- Physical continuity, independent acoustic quality and sustained latency remain separate acceptance criteria.
- Default tests do not touch devices; failed capture never becomes a complete transcript.

## SPEECH-STREAM-02 — sesiune persistentă și text incremental verificabil

**Prioritate:** 94/100 = impact 39 + lacună 27 + lucrabil 20 + documentare 8.
**Owner:** sesiunea/adaptorul în `atf-speech/src/main`; compoziția auditului în
main-ul consumerului; replay, oracole și JUnit în test.

Contractele implementate sunt în [atlasul sherpa](../assessment/ATF_Speech_Sherpa_Prototype.md):
worker persistent izolat, sesiuni independente, partial/final, EOF/cancel,
proveniență, replay accelerat/ritmat și audit Extent/fallback. CONFIG-02 este
rezolvată prin cititorul strict comun; nu mai este prerequisite activă.

- Cele cinci eșecuri corelate ale profilului vechi sunt închise în smoke: Kroko EN 2025-08-06 recunoaște corect cuvintele, iar politica nativă păstrează capitalizarea/punctuația fără un al doilea formatter.
- Raw-ul, referințele, pragurile, politica WER și integritatea granițelor rămân neschimbate.
- Contractele și reproducerea vechi/nou sunt în [atlas](../assessment/ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy).
- Nu mai este ToDo să reparăm `to day` prin rescriere literală sau după expected.

- The [startup atlas](../assessment/ATF_Speech_Sherpa_Prototype.md#guest-startup-investigation) owns the implemented schema-3 model family, canonical child JSON, absolute exchange deadline and shared bounded phase trace.
- Functional adversaries prepare their real control codec before READY; no disposable warmup or retry is delivered.
- Fourteen connection regressions cover typed startup/requests, no replay and late diagnostic overflow during CLOSE.
- Those code gaps are no longer separate implementation ToDos.

- [ ] Establish cold startup and request/cleanup behavior under declared guest
  pressure. ABBA model-construction measurements show an explicit-family cost
  reduction, not a universal SLA. The first explicit/YAML matrix still records
  one 30000 ms TIMEOUT at CREATING_RECOGNIZER; it is retained. The final canonical-JSON matrix has 12/12 worker READY, six quality and four
  session/timing PASS per renderer. Retain those finite results with phase,
  stderr, CPU policy and per-case outcomes together. Do not attribute a source
  or worker startup failure to Extent/fallback without causal evidence.
- [ ] Close the earlier pressure-run lifecycle gap: one exchange failure left
  later cases on an invalid owner; another completed comparisons but failed
  CLOSE. The adapter now preserves late diagnostic overflow/termination
  uncertainty, but that deterministic regression is not the full pressure
  experiment. Keep the primary error, owner health and missing acceptance
  visible. No uncertain AUDIO/FINISH is resent and no budget is increased.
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

**Priority:** 98/100 = impact 40 + gap 29 + actionable 20 + documentation 9.
**Owner:** production capture/ASR composition in Speech main; projection in
consumer main; JUnit, device fixtures and independent oracles in test.

Implemented settings, endpoint/direction selection, shared conversion,
start/STOP/cancel, bounded ingress/pipe, typed diagnostics, native cleanup and
count/hash proof belong to the [source atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md).
Worker-control and process negatives cover false EOF/zero exit, malformed
receipt, loss/overflow, blocked pipe, timeout, native stop/close failure,
interrupt and STOP racing a failed worker. These are not physical-device PASS.

### Remaining criteria

- [ ] Close microphone and loopback continuity in this VirtualBox 7.2.22 guest.
  The first current matrix rejects twelve source attempts; eight have observed
  Java ingress gaps below the native 100 ms buffer and four exceed it. A bounded
  Java Sound zero-render/preroll experiment still rejects both sources and is
  not delivered. The new bounded trace measures Start entry/return and first observed packet;
  host/backend timing remains unmeasured.
  The [guest atlas](../audio/ATF_Speech_Device_Capture.md#guest-continuity-evidence-beyond-java-scheduling)
  defines the next host/guest-correlated Audio/HDA/timing trace. The operator
  confirms host Windows 11 Home 10.0.26300, WASAPI/HostAudioWas, Realtek output,
  Intel Smart Sound input and HDA/STAC9221. Rates/buffers and correlated host
  timing remain unmeasured; the operator confirms VBox.log is not mapped into
  the guest, and owned guest ETW session creation is denied; guest loopback is not the entire host mix. Do not claim a
  sole driver cause, add an unproven duplex policy, suppress flags, enlarge
  deadlines, stop unrelated workloads or replay a prefix. The final matrix is
  recorded separately in the journal; isolated finite delivery is not steady
  continuity acceptance.
  The 2026-11-08 microphone trials reproduced the native discontinuity at
  buffers of 100 and 250 ms. The larger-buffer trial reached packet sequence
  36 and rejected the prefix, even though queue drops were zero. Do not
  promote that buffer change. Use the retained native packet positions and
  clock values to align a new host/guest trace before attempting a fix.
  A fresh guest-only probe rejected packet 20 with the default 100 ms
  buffer. Its maximum observed ingress gap was 49.864 ms and queue drops
  were zero. Its metadata export is prepared. Pair a fresh guest launch
  with a host WPR window using the shared ID before collection ends, then
  verify marker coverage and clock-offset uncertainty before attributing
  the discontinuity or attempting a native fix.
- [ ] Complete the parent preparation/native-open and host/guest scheduling
  comparison. The [packet timing atlas](../audio/ATF_Speech_Device_Capture.md#packet-timing-investigation-and-inaccessible-host-evidence)
  now owns Start entry/return, first packet delay, bounded raw rejected packet,
  split event/clock-service calls and inline Extent/fallback diagnostics.
  These are delivered mechanisms, not open implementation ToDos. The split
  trace separates a long event wait from short clock service; an ABBA clock-
  first variant still glitches and is not delivered. A retained terminal
  native receipt after a transport timeout is now secondary context with JSON
  projection; four negatives forbid replacing TIMEOUT or accepting a prefix. Guest ETW
  starts are denied and host VBox.log is not mapped into the guest; keep this
  evidence gap explicit. The [host diagnostic bundle](../../tools/speech/diagnostics/README.md)
  now supplies scoped WPR/VBox collection, interrupted-owner recovery and
  explicit metadata-only guest export. Preparation/profile validation and
  controlled lifecycle tests are delivered; actually collect on the host,
  review ETL loss/coverage, establish clock-offset uncertainty and correlate
  a fresh unchanged-gate J3 attempt. Do not reopen script preparation as an
  implementation ToDo or mark host acquisition/causality complete. Sherpa phase context and source READY/count/hash/STOP
  proof retain their own gates.
  READY_PUBLISHED alone does not prove timely parent receipt. Earlier polling,
  scheduling, timer and dispatcher-cache experiments established no general
  fix. A startup timeout is not measured PCM loss or a renderer defect.
- [x] Correlate source failure with its ASR session before the first partial.
  The live failure artifact now records the identity exposed after OPEN,
  acknowledged samples, and the terminal receipt URI and SHA-256 when
  available. Failure before PCM and after a partial both retain the original
  source error and cancel the same session. The existing artifact links and
  guest export carry the failure metadata.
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

#### Handoff către implementarea VM — captura host/guest din 2026-11-01

**Constatare fermă:** pregătirea J3 a trecut, iar WPR a pornit după corectarea
selectorului de profil din `.Light.Memory` în `.Light`. Fereastra host de 180 s
a ajuns la `HOST_WINDOW_END`; statusul WPR a raportat 0 evenimente pierdute.
O probă guest nu a fost confirmată în acea fereastră, deci run-ul nu demonstrează
continuitatea sau cauza audio din VM.

**Defect de închidere:**

- `wpr -stop` a depășit deadline-ul nativ de 60 s; colectorul a anulat numai instanța proprie și a păstrat starea `FAILED`.
- ETL-ul principal nu este o captură completă.
- Fișierele temporare au permis un merge recuperat și parsarea a 1.810.819 evenimente cu 0 pierdute pe 190 s.
- Rezultatul rămâne salvage diagnostic și nu schimbă verdictul receipt-ului.

**Acțiuni pentru ownerul VM:**

- Pregătește în VM configurația și o singură probă device deja compilată înainte
  de fereastra host; nu construi și nu descărca modele în fereastra de măsurare.
- Pornește proba după `ATF_HOST_TRACE_READY`, apoi exportă directorul exact cu
  același `ATF_CORRELATION_ID`. Atașează artefactul guest și receipt-ul host
  împreună; nu deduce corelarea din timestamp-uri aproximative.
- Repară calea de stop astfel încât salvarea să se încheie în deadline-ul
  documentat, sau propune un deadline măsurat și explicit bounded. Timeout-ul,
  cancelul ori ETL-ul doar recuperat trebuie să rămână `FAILED/PARTIAL`.
- Închide handoff-ul numai cu receipt `COLLECTED`, ETL final parsabil, status
  de pierderi verificat, snapshot-uri VBox înainte/după și probă guest exportată
  pe același ID. Abia apoi se evaluează offsetul/driftul ceasurilor și cauzalitatea.

Detaliile și hash-ul ETL-ului recuperat sunt în [jurnalul implementării](../execution/ATF_Speech_Implementation_Journal.md).

**Closure:** the same declared profiles pass physical continuity, independent
quality, complete tail/cleanup and resource/latency gates together. A negative
capture report demonstrates honest rejection, not accepted live transcription.
The concurrent Kroko/native-text increment closed the former five smoke failures; capture does not reopen that resolved criterion.

## SPEECH-SPEAKER-01 — schimbarea vocii și segment nou

**Prioritate:** 86/100 = impact 37 + lacună 29 + lucrabilitate 12 + documentare 8.
**Owner:** segmentarea locală în `atf-speech`; fixture-uri/oracole multi-vorbitor
și probe component/E2E în `atf-test-speech/src/test`. Cerința este deschisă.

Scopul este să detectăm o schimbare suficient de sigură a vocii și să începem
un nou segment de vorbitor pentru textul incremental EN. Nu deducem identitatea
reală a persoanei și nu tratăm limita de vorbitor drept punct sau final de
propoziție. Acestea sunt decizii diferite. Păstrăm inferența locală; înainte
de a adăuga un runtime, comparăm opțiuni pretrained existente și costul lor.
Nu antrenăm un model nou în acest increment.

- [ ] Separă regulile de segmentare de recunoașterea lexicală și de punctuație.
  O decizie incertă nu inventează eticheta unei persoane și nu pierde cuvinte.
- [ ] Component-test cu dovezi mocked: aceeași voce fără limită falsă;
  schimbare clară cu limită nouă; apoi tăcere, vorbire scurtă, suprapunere,
  zgomot și rezultate ambigue. Aceste probe validează logica, nu calitatea
  acustică a detectorului.
- [ ] Califică pe audio EN multi-vorbitor cu turnuri adnotate independent și
  split orb disjunct. Înregistrează precision/recall/F1 pentru schimbări,
  limite ratate și false, întârzierea limitei și WER pe segmente. Măsoară
  latența, CPU și RAM împreună cu pragurile declarate înainte de test.
- [ ] Include vorbitori non-nativi, timbre apropiate, pauze în mijlocul
  propoziției, aceeași persoană cu intonație schimbată și vorbire simultană.
  Nu relaxa pragurile după inspectarea blind-ului.

**Închidere:** limita de vorbitor trece poarta pe holdout independent și nu
degradează lexical WER, latența sau bugetele; jurnalul păstrează cazurile
false-positive și false-negative.

## SPEECH-SOURCE-LIVE-03 — acceptanță YouTube live

**Prioritate:** 99/100 = impact 40 + lacună 30 + lucrabil 20 + documentare 9.
**Owner:** achiziția în Speech; referințe/replay în test; fără schimbări Reporting.

Preview-ul direct folosește extractor pin-uit, FFmpeg pe pipe și o sesiune
Sherpa. [Ghidul de lansare](../execution/ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental)
deține contractul de cancel, EOF neconfirmat și receipt parțial. Proba locală
cu metadate sintetice a demonstrat PCM înainte de ultimul segment HLS și
refuzul unui input marcat ca nelive înaintea transferului media.

- [ ] Repetați probele pe ferestre EN de vorbire delimitate și referențiate.
  Primul broadcast public a produs preview; o a doua fereastră cu PCM
  nevid nu a produs text. Deno și timpii locali sunt deja în contract.
  Stabiliți dacă fereastra fără text conține vorbire înainte de a atribui
  cauza modelului, selecției pistei sau conținutului.
- [ ] Definiți identitatea segmentelor, expirarea URL-ului, reconnect și
  discontinuități. Fără replay după o acceptare incertă ori drop tăcut.
- [ ] Corelați ceasul sursei cu PCM și textul pentru live edge și pierderile
  din amonte. Timpii locali și confirmarea eșantioanelor nu acoperă această
  măsură. Separați pornirea rece a workerului de resolver și testați
  distribuțiile rece/cald pe mai multe ferestre.
- [ ] Extindeți proba HLS la playlist glisant și segmente lipsă/duplicate.
  Pentru WER, transcrieți independent exact PCM-ul ferestrei YouTube
  înainte de a deschide ipoteza Sherpa. Sursa verificată oferea subtitrări
  automate, fără o referință EN independentă pentru PCM-ul reținut.
  Replay-ul controlat pentru arhiva NASA a oferit o referință publicată și
  WER 45,45% pe 33 de cuvinte. Clipul QA selectat a oferit doar subtitrări
  automate. Ferestrele VOD confirmă măsurarea locală și integritatea PCM.
  Rămân deschise WER pe o fereastră live și cauza lipsei textului în a doua
  fereastră de broadcast. Păstrați separat zgomotul și vorbirea modernă
  într-un lot de referințe suficient pentru o decizie asupra modelului.
- [ ] Definiți o limită de segment dovedită înaintea publicării unui FINAL.
  Păstrați distincte STOP, pierderea transportului și sfârșitul sursei.

**Închidere:** dovezi distincte de achiziție, continuitate, latență și calitate
pe sursa declarată, fără a extinde implicit certificarea fișierelor locale.

### STREAM-02 — long-session revision cost

- Current JSONL and IPC retain full revisable text snapshots.
- Their cumulative cost grows with both frame count and text length; explicit budgets reject overflow correctly, but do not prove hour-long throughput.
- Benchmark this path before long-session adoption.
- Reconstructable revision deltas or bounded utterance rotation must preserve every auditable revision and final text, with no silent truncation, append-only assumption or uncertain replay.

## Holdout și folosire practică

- [Pilotul EN](../audio/ATF_Speech_Holdout.md) este acum executat și roșu; nu mai este un ToDo să construim micro-WER sau să fixăm prima selecție.
- Calitatea și alinierea oracle-ului rămân la CORPUS-01.
- [Ghidul surselor](../execution/ATF_Speech_Source_Workflows.md) separă file replay, prototipul Windows, transcrierea nativă Teams/Windows și preview-ul direct din URL.
- Incrementul holdout nu a pornit capturi fizice/de ședință; probele agentului device sunt documentate separat.

### Review of the host improvement handoff — scope and missing evidence

- The current selector correction and journalled host attempt are useful
  evidence. COLLECTED is still unproved: stop exceeded 60 seconds, scoped cancel
  succeeded and only a recovered partial ETL is reported.
- A proposed measured timeout is not acceptance under the current unchanged
  60-second stop gate. Diagnose stop/merge/storage phases separately; a larger
  budget cannot retrospectively close this run or the current task's gate.
- The journal reports zero lost events in its parsed data. That alone does not
  prove marker/window coverage, no memory-ring overwrite or matched guest audio.
- Before a new coordinated attempt, precompile exactly one probe per source
  outside the measurement window. Bind readiness, explicit guest artifact and
  host receipt to one ID; inspect clock offset/drift and trace coverage before
  inferring causality. Do not replay an uncertain capture.
- The preceding review did not independently inspect the host ETL from this
  guest. Keep journal/operator evidence distinct from locally read raw artifacts.

No VM, audio backend, WPR policy, threshold or capture implementation is changed
by this review. The safe next proof is a bounded, paired capture/trace attempt;
it is not another ASR benchmark or a claim of repeatable audio acceptance.
