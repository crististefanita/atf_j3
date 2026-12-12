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

**Priority:** 94/100 = impact 39 + gap 27 + workable 20 + documentation 8. **Owner:** sesiunea/adaptorul in
`atf-speech/src/main`; the composition of the audit in the consumer's main; replay, oracles and JUnit in test.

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
  continuous speech and long pauses. Do not extrapolate the three rhythmic replays to the p95/SLA or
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

**Priority: ** 98/100 = 40 + 29 + actionable 20 + documentation 9. **Owner: ** production capture/ASR
composition in Speech main; supply in consumer main; JUnit, device fixtures and independent oracles in test.

Implemented settings, endpoint/direction selection, shared conversion,
start/STOP/cancel, bounded ingress/pipe, typed diagnostics, native cleanup and
count/hash proof belong to the [source atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md).
Worker-control and process negatives cover false EOF/zero exit, malformed
receipt, loss/overflow, blocked pipe, timeout, native stop/close failure,
interrupt and STOP racing a failed worker. These are not physical-device PASS.

### Remaining criteria

- [ ] Close microphone and loopback continuity in this VirtualBox 7.2.22 guest.
  The first current matrix rejects twelve source attempts; eight have observed Java ingress gaps below the
  native 100 ms buffer and four exceed it. A bounded Java Sound zero-render/preroll experiment still rejects
  both sources and is not delivered. The new bounded trace measures Start entry/return and first observed
  packet; host/backend timing remains unmeasured. The [guest
  atlas](../audio/ATF_Speech_Device_Capture.md#guest-continuity-evidence-beyond-java-scheduling) defines the
  next host/guest-correlated Audio/HDA/timing trace. The operator confirms host Windows 11 Home 10.0.26300,
  WASAPI/HostAudioWas, Realtek output, Intel Smart Sound input and HDA/STAC9221. Rates/buffers and correlated
  host timing remain unmeasured; the operator confirms VBox.log is not mapped into the guest, and owned guest
  ETW session creation is denied; guest loopback is not the entire host mix. Do not claim a sole driver cause,
  add an unproven duplex policy, suppress flags, enlarge deadlines, stop unrelated workloads or replay a
  prefix. The final matrix is recorded separately in the journal; isolated finite delivery is not steady
  continuity acceptance. The 2026-11-08 microphone trials reproduced the native discontinuity at buffers of
  100 and 250 ms. The larger-buffer trial reached packet sequence 36 and rejected the prefix, even though
  queue drops were zero. Do not promote that buffer change. Use the retained native packet positions and clock
  values to align a new host/guest trace before attempting a fix. A fresh guest-only probe rejected packet 20
  with the default 100 ms buffer. Its maximum observed ingress gap was 49.864 ms and queue drops were zero.
  Its metadata export is prepared. Pair a fresh guest launch with a host WPR window using the shared ID before
  collection ends, then verify marker coverage and clock-offset uncertainty before attributing the
  discontinuity or attempting a native fix. The 2026-11-09 interleaved guest matrix compared the current
  Audio/HIGH worker with WASAPI RAW and Audio/CRITICAL on the same microphone. All three had 0/4 verified STOP
  completions and 4/4 later native flags. The requested variants were accepted by Windows and app queue drops
  were zero in all 12 attempts. Neither variant is a candidate for live adoption on this endpoint. Use the
  paired host and guest trace to select the next intervention. [Matrix and
  limits](../execution/ATF_Speech_Implementation_Journal.md#2026-11-09--microphone-ab-in-the-virtualbox-guest)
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
- [x] Start direct capture only after Sherpa acknowledges OPEN. The console
  names the ready device and prints the TXT path and ASR_UNVERIFIED after a
  verified STOP. The component suite exercises ordered startup, STOP, device
  failure and a discontinuity after acknowledged PCM.
- [ ] Establish a repeatable microphone STOP and direct TXT in the guest.
  Three direct microphone attempts reached READY and ended on a native
  discontinuity. No non-empty PARTIAL, STOP or TXT was verified. Elevated
  guest ETW paired the rejected read to one waiting switch-out,
  ReadyThread and switch-in on the capture TID. The 43.2076 ms blocked
  interval preceded the 0.0695 ms ReadyThread-to-CSwitch interval.
  Do not infer endpoint notification time from either. Preserve the
  flag and position gates, including their previously observed
  independent failures. Repeat guest correlation across clean and
  rejected waits and identify the endpoint signal before attributing the
  blocked interval. For Internet playback used as speech, attest the
  route and exact reference segment. Keep chat cue, source onset, empty
  updates, first non-empty text and verified STOP/TXT distinct.
  [Live microphone and ETW evidence](../execution/ATF_Speech_Implementation_Journal.md#2026-11-09--guest-microphone-cue-and-elevated-etw-evidence).
- [ ] Restore waveform continuity on the guest process-loopback branch.
  The 448-frame bounded Weather deficit at source 4234.7392 ms
  coincides with a 1792-versus-1344 frame advance in the paired AudioDG
  event 158 records. Event 115 resolves to ReleaseOutputDataPointer
  and AddTimestampMessage. The same-size prior skip inside a single
  native packet is an independent playback. Four other Weather
  brackets do not show the same position delta.
  Localize the PCM transfer inside this output path. Event 159 was
  absent and event 115 reported zero frames. Require an instrumented
  copy receipt or a qualified capture route on both pinned clips
  before changing the device implementation. The explicit endpoint
  route rejected discontinuities on both clips. Keep native flags,
  STOP and the 15% WER gate.
  [Guest stack and position evidence](../execution/ATF_Speech_Implementation_Journal.md#2026-11-09--guest-wasapi-stack-correlation-and-long-capture-limits).
- [ ] Correlate Sherpa AUDIO deadlines with capture backpressure on long VM runs.
  The direct GetBuffer weather trial exhausted the capture queue and hit
  the AUDIO #287 deadline. Retain timestamps for producer, transport and
  Sherpa acknowledgement in the same guest clock before assigning causality.
  The full ETW and spool Weather attempt later rejected 2560 samples.
  The buffered diagnostic retry closed without an application drop.
  Treat those outcomes as separate from the native waveform divergence.
  Keep the existing queue and deadlines.
- [ ] Qualify clean Sherpa shutdown after long live captures.
  The first render-rate control retained STOPPED, FINAL and TXT, then
  reproduced Worker did not close cleanly. Its endpoint collector failed
  separately and the runner timing record is unavailable.
  In the traced runs, CLOSE ACK to exit was 114–450 ms and
  recognizer release was 74–287 ms. Retain those phase timings
  on a failing run before changing the two second budget or wait.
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

- Prepare in the VM the configuration and a single device already compiled before the host window; do not
  build or download models in the measurement window.
- Start the sample after `ATF_HOST_TRACE_READY`, then export the exact directory with the same
  `ATF_CORRELATION_ID`. Attach guest artifact and receipt host together; does not infer correlation from
  approximate timestamps.
- Fix the stop path so that the save ends in documented deadline, or propose a measured and explicitly
  bounded deadline. Timeout, canceled or ETL only recovered must remain `FAILED/PARTIAL`.
- Close handoff only with receipt `COLLECTED`, final parsable ETL, loss status checked, snapshots VBox
  before/after and guest sample exported on same ID. Only then are offsetul/driftul clocks and causality
  evaluated.

Details and recovered hash ETL are in [deployment log](../execution/ATF_Speech_Implementation_Journal.md).

**Closure:** the same declared profiles pass physical continuity, independent
quality, complete tail/cleanup and resource/latency gates together. A negative
capture report demonstrates honest rejection, not accepted live transcription.
The concurrent Kroko/native-text increment closed the former five smoke failures; capture does not reopen that resolved criterion.

<a id="speech-speaker-01--schimbarea-vocii-și-segment-nou"></a>
## SPEECH-SPEAKER-01 — voice change and new segment

**XPriority: ** 86/100 = 37 + 29 + 12 + 8 documentation. **Owner: ** local segmentation in `atf-speech`;
fixtures and oracles for multiple speakers and samples component/E2E in `atf-test-speech/src/test`. The
requirement is open.

The goal is to detect a sufficiently reliable voice change and start a new speaker segment for incremental
EN text. We do not infer the actual identity of the person, and we do not treat the speaker boundary as a
period or sentence ending. These are different decisions. We keep the inference local; before adding a
runtime, we compare existing pretrained options and their cost. We are not training a new model in this
increment.

- [x] Fix the fixtures development EN from four films and check the component
  The separation of the cup / sentence / tower. TOS has five windows (one with open ellipse without WER);
  Sintel-short has three windows plus context, and the whole film add two; Cosmos has a dialogue with eight
  cups; Elephants Dream has four extracts. 15 complete windows have 12 FAIL and 3 PASS at 0,20. The two windows
  are giving us the 50,00% (3/0/0) FAIL after a capture break 14,75 s and 15,79% (3/0/0) PASS on exchange
  Sintel/Shaman; The threshold stayed the same. PCM RMS measurements showed the long gap contained music and
  effects, there is silence. Wikisourd offers textual labels Sintel/Shamanbut these are not acoustic oracles.
  Cosmos remains 13/36 WER strict; Elephants Dream fails 4/4 both Sherpaas well as with Whisper.cppThe rolls
  in captions don't close the diarisation.
- [x] Separate text formatting of ASR to `SpeechText` and cover endpoint -uri
  muck: TOS `;` / ellipse / dash, Cosmos and Elephants Dream continuations remain distinct. JS tests pass
  20/20 and the 16/16 component checks; they do not validate an acoustic detector.
- [ ] Separate the lexical recognition punctuation. Replay leaves questions
  without `?` and its own small-letter names; 12/15 complete development windows exceed WER 0,20, including
  all four Elephants Dream fragments. Do not correct lexical with film-specific dictionaries and do not relax
  the threshold.
- [ ] Qualify an EN punctuation restorer with compatible runtime.
  official Sherpa test asks ONNX Runtime API 28; runtim-ul pinned provides API 1/17. Until compatibility and
  A/B complete, only preserves ellipses and limits when explicit in the model text.
- [ ] Once you find a compatible model, put the restoration behind a port
  ASR with local implementation in `atf-speech` and mock/golden tests in `atf-test-speech`. The port does not
  rewrite words; it evaluates complete transcripts on all pinned, WER strict 0,20 clips, latency and loading
  cost before becoming implicit.
- [ ] After there is a segmentation port, the -test component with mocked evidence:
  Same voice without false limit; clear change with new limit; then silence, short speech, overlap, noise and
  ambiguous results. These samples validate logic, not sound quality of the detector. The mocks
  validates formatation, and SRT fixtures check the oracle-ul; voice change detector does not yet exist and is
  not covered by these tests.
- [ ] Qualify on audio EN multi-vorbitor with independent acoustic annotated towers
  and disjunct blind split. Record precision/recall/F1 for changes, missed and false limits, delay limit and
  WER in segments. Measure latency, CPU and RAM together with declared thresholds prior to the test.
- [ ] Includes non--nativi speakers, close stamps, breaks in the middle
  Proposition, same person with changed intonation and simultaneous speech. Do not relax thresholds after
  inspection of the blind set.

**Close:** speaker limit gates holdout independently and does not lexically degrade WER, latency or
budgets; the log keeps cases false-positive and false-negative.

<a id="speech-source-live-03--acceptanță-youtube-live"></a>
## SPEECH-SOURCE-LIVE-03 — live YouTube support

**Priority: ** 99/100 = 40 + 30 + workable 20 + documentation 9. **Owner: ** acquisition in Speech;
references/replay in test; no changes Reporting.

Preview direct uses pinned extractor, FFmpeg on pipes and a Sherpa session. [Launch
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
  NASA archive provided a published reference and WER 45.45% on 33 words. The selected QA clip only provided
  automatic subtitles. VOD windows confirm local measurement and PCM integrity. They remain open WER on a live
  window and the reason for the lack of text in the second broadcast window. Keep noise and modern speech
  separated in a reference batch sufficient for a model decision.
- [ ] Define a proven segment boundary before publishing a FINAL. Keep STOP, loss of carriage and end of
  source distinct.

**Closing:** Distinct proofs of acquisition, continuity, latency, and quality on the declared source,
without implicitly extending certification to local files.

### STREAM-02 — long-session revision cost

- The revision journal now stores reconstructable UTF-16 prefix and suffix fields.
  It retains every revision and the full FINAL text. The original
  artifact budget qualified the 28 min 55.54 s local replay at WER 1.40%.
- IPC still carries full revisable text snapshots. Benchmark longer
  runs and the worker exchange independently before changing
  utterance rotation or worker response encoding.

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

### Development dialogue increment — Elephants Dream (2026-11-18)

Four EN windows are fitted with WAV/SRT hashes and the existing 0,20 threshold. The corpus component passes
6/6; TOS/Cosmos/Elephants Dream suite passes 16/16, and the sesiune/text mock tests pass 20/20. They check the
provenance, ellipse continuations, interruptions and successive rows; do not check the voice in audio.

Sherpa and Whisper.cpp fail both 4/4 to WER strictly. Whisper.cpp is not accepted candidate and no lexical
rules specific to the film are added. Subtitrations have no speaker labels; identities remain `UNRESOLVED`.
The next step is independent acoustic review, then mock samples for a turn segregation port if that port is
implemented.
