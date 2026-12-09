<a id="atf-speech--streaming-și-captură-explicită"></a>
# ATF Speech — Explicit streaming and capture

<a id="pe-scurt"></a>
## In short

- Microphone and selected Windows system output have an explicit isolated WASAPI adapter and persistent-session composition.
- The [device atlas](../audio/ATF_Speech_Device_Capture.md) owns implemented contracts.
- Physical continuity, independent acoustic quality and sustained latency remain separate acceptance criteria.
- Default tests do not touch devices; failed capture never becomes a complete transcript.

<a id="speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil"></a>
## SPEECH-STREAM-02 — persistent session and verifiable incremental text

**Priority:** 94/100 = impact 39 + gap 27 + workable 20 + documentation 8. **Owner:** sesiunea/adaptorul
in `atf-speech/src/main`; the composition of the audit in the consumer's main; replay, oracles and JUnit
in test.

The implemented contracts are in [atlasul sherpa](../assessment/ATF_Speech_Sherpa_Prototype.md): isolated
persistent worker, independent sessions, partial/final, EOF/cancel, provenance, replay accelerat/ritmat
and audit Extent/fallback. CONFIG-02 is resolved by the strict common reader; is no longer an active
prerequisite.

- The five related failures of the old profile are closed in smoke: Kroko EN 2025-08-06 correctly recognizes words and the native policy preserves capitalization/punctuation without a second formatter.
- Raw, references, thresholds, WER policy and boundary integrity remain unchanged.
- Contracts and reproduction of vechi/nou are in [atlas](../assessment/ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy).
- It is no longer ToDo to fix `to day` by literal rewriting or after expected.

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
- [ ] Repeat quality and latency together on extended corpus: cut words at borders, numere/nume/negations,
  continuous speech and long pauses. Do not extrapolate the three rhythmic replay-uri to the p95/SLA or
  microphone.
- [ ] Define endpointing/VAD and bounded rotation for continuous audio; empty buffer is not EOF, and
  resources do not justify drop or hidden replay.
- [ ] Extend pressure tests on stuck ingress/pipe, crash JNI, concurrency denied and cleanup
  simultaneously, with containment declared.
- [ ] Measure hash/startup, warm session, backlog, peak RSS and publication and flush separately. Operator
  budgets are fixed before inference.

**Close:** same profile passes quality, non-speech, continuity and declared budgets together. Lifecycle
PASS does not compensate for FAIL quality. Physical capture has separate criteria below.

<a id="speech-microphone-01--captură-și-transcript-final-fără-pierderi-ascunse"></a>
## SPEECH-MICROPHONE-01 — capture and final transcript without hidden loss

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

<a id="handoff-către-implementarea-vm--captura-hostguest-din-2026-11-01"></a>
#### Handoff to VM implementation — capture host/guest from 2026-11-01

**Firm Finding:** J3 training passed and WPR started after correcting profile selector from
`.Light.Memory` to `.Light`. 180 s host window reached `HOST_WINDOW_END`; WPR status reported 0 lost
events. A guest sample was not confirmed in that window, so run does not demonstrate continuity or cause
of audio from the VM.

**Closing Fault:**

- `wpr -stop` outperformed native deadline by 60s; the collector canceled only its own instance and kept the `FAILED` state.
- The main ETL is not a full capture.
- Temporary files allowed a recovered merge and parsing of 1,810,819 events with 0 lost over 190 s.
- The result remains diagnostic salvage and does not change the receipt verdict.

**Actions for the VM owner:**

- Prepare in the VM the configuration and a single sample device already compiled before the host window;
  do not build or download models in the measurement window.
- Start the sample after `ATF_HOST_TRACE_READY`, then export the exact directory with the same
  `ATF_CORRELATION_ID`. Attach guest artifact and receipt host together; does not infer correlation from
  approximate timestamp-uri.
- Fix the stop path so that the save ends in documented deadline, or propose a measured and explicitly
  bounded deadline. Timeout, canceled or ETL only recovered must remain `FAILED/PARTIAL`.
- Close handoff only with receipt `COLLECTED`, final parsable ETL, loss status checked, snapshot-uri VBox
  before/after and guest sample exported on same ID. Only then are offsetul/driftul clocks and causality
  evaluated.

Details and recovered hash ETL are in [deployment log](../execution/ATF_Speech_Implementation_Journal.md).

**Closure:** the same declared profiles pass physical continuity, independent
quality, complete tail/cleanup and resource/latency gates together. A negative
capture report demonstrates honest rejection, not accepted live transcription.
The concurrent Kroko/native-text increment closed the former five smoke failures; capture does not reopen that resolved criterion.

<a id="speech-speaker-01--schimbarea-vocii-și-segment-nou"></a>
## SPEECH-SPEAKER-01 — voice change and new segment

**Priority:** 86/100 = impact 37 + gap 29 + workability 12 + documentation 8. **Owner:** local
segmentation in `atf-speech`; fixture-uri/oracole multi-vorbitor and samples component/E2E in
`atf-test-speech/src/test`. The requirement is open.

The goal is to detect a sufficiently reliable voice change and start a new speaker segment for incremental
EN text. We do not infer the actual identity of the person, and we do not treat the speaker boundary as a
period or sentence ending. These are different decisions. We keep the inference local; before adding a
runtime, we compare existing pretrained options and their cost. We are not training a new model in this
increment.

- [ ] Separates segmentation rules from lexical recognition and punctuation. An uncertain decision does not
  invent a person's label and is not at a loss for words.
- [ ] Component-test with mocked evidence: same voice without false limit; clear change with new limit;
  then silence, short talk, overlap, noise and ambiguous results. These tests validate the logic, not the
  acoustic quality of the detector.
- [ ] Qualifies on audio EN multi-vorbitor with independently annotated towers and split orb disjoint. Log
  precision/recall/F1 for changes, missed and false limits, limit delay and WER on segments. It measures
  latency, CPU and RAM along with thresholds stated before the test.
- [ ] Includes non-nativi speakers, close timbres, mid-sentence pauses, same person with changed
  intonation, and simultaneous speech. Do not relax the thresholds after inspecting blind.

**Close:** speaker limit gates holdout independently and does not lexically degrade WER, latency or
budgets; the log keeps cases false-positive and false-negative.

<a id="speech-source-live-03--acceptanță-youtube-live"></a>
## SPEECH-SOURCE-LIVE-03 — live YouTube support

**Priority:** 99/100 = impact 40 + gap 30 + workable 20 + documentation 9. **Owner:** acquisition in
Speech; references/replay in test; no changes Reporting.

Preview direct uses pin-uit extractor, FFmpeg on pipes and a Sherpa session. [Launch
Guide](../execution/ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental) holds cancellation
contract, unconfirmed EOF and partial receipt. The local sample with synthetic metadata demonstrated PCM
before the last HLS segment and the rejection of an input marked as not live before the media transfer.

- [ ] Repeat samples on delimited and referenced EN speech windows. The first public broadcast produced a
  preview; a second window with non-empty PCM produced no text. Deno and local times are already in
  contract. Determine if the no-text window contains speech before assigning the cause to the pattern,
  track selection, or content.
- [ ] Define segment identity, URL timeout, reconnect and discontinuities. No replay after an uncertain
  acceptance or silent drop.
- [ ] Correlate source clock with PCM and text for live edge and upstream losses. Local times and sample
  confirmation do not cover this measure. Separate worker cold start from resolver and test rece/cald
  distributions on multiple windows.
- [ ] Extend HLS sample to sliding playlist and missing/duplicate segments. For WER, independently
  transcribe exactly PCM to window YouTube before opening hypothesis Sherpa. The verified source offered
  automatic subtitles, without an independent EN reference for the retained PCM. Replay controlled for the
  NASA archive provided a published reference and WER 45.45% on 33 words. The selected QA clip only
  provided automatic subtitles. VOD windows confirm local measurement and PCM integrity. They remain open
  WER on a live window and the reason for the lack of text in the second broadcast window. Keep noise and
  modern speech separate in a reference batch sufficient for a model decision.
- [ ] Define a proven segment boundary before publishing a FINAL. Keep STOP, loss of carriage and end of
  source distinct.

**Closing:** Distinct proofs of acquisition, continuity, latency, and quality on the declared source,
without implicitly extending certification to local files.

### STREAM-02 — long-session revision cost

- Current JSONL and IPC retain full revisable text snapshots.
- Their cumulative cost grows with both frame count and text length; explicit budgets reject overflow correctly, but do not prove hour-long throughput.
- Benchmark this path before long-session adoption.
- Reconstructable revision deltas or bounded utterance rotation must preserve every auditable revision and final text, with no silent truncation, append-only assumption or uncertain replay.

<a id="holdout-și-folosire-practică"></a>
## Holdout and practical use

- [The EN pilot](../audio/ATF_Speech_Holdout.md) is now executed and red; it is no longer a ToDo to build micro-WER or fix the first selection.
- oracle quality and alignment remain at CORPUS-01.
- [Source guide](../execution/ATF_Speech_Source_Workflows.md) separates replay files, prototype Windows, native transcript Teams/Windows and preview directly from the URL.
- Increment holdout did not start fizice/de session captures; device agent samples are documented separately.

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
