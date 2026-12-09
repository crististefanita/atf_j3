<a id="atf-speech--tăcere-hardening-și-alegerea-motorului"></a>
# ATF Speech — silence, hardening and engine choice

<a id="pe-scurt"></a>
## In short

Local adapter exists: profile pin-uit, PCM canonical, snapshot, hash-uri, bounded process and JSON
verified. Stable contracts are in [README-ul Speech](../../atf-speech/README.md). We no longer require the
existence of the port or the adapter; the priority is robustness beyond smoke VAD.

<a id="speech-silence-02--robustețe-dincolo-de-smoke"></a>
## SPEECH-SILENCE-02 — robustness beyond smoke

**Priority:** 91/100 = impact 38 + gap 26 + workable 19 + documentation 8. **Owner:** policy VAD/ASR in
Speech; the corpus and expected in the test.

Contract VAD and limits smoke are in [README-ul Speech](../../atf-speech/README.md) and in
[corpus](../../atf-test-speech/src/test/resources/audio/README.md).

- [ ] Add long silence, music, ventilation and impulsive noise with independent references.
- [ ] Sample VAD false negatives on distinct voices, accents, and levels; the PCM / 8 variant of the same voice does not certify all weak voices.
- [ ] Evaluate debut/final of internal words and pauses, keeping original offset and 10ms quantization.
- [ ] Fix thresholds on a development set; report holdout separately without tuning after inference.

**Close:** VAD advantage and its limits have samples representative of non-speech and real speech, without
hidden hallucinations or silent losses.

<a id="speech-engine-01--integrarea-rămasă-după-pcm-canonic"></a>
## SPEECH-ENGINE-01 — remaining integration after canonical PCM

**Priority:** 88/100 = impact 38 + gap 23 + workable 20 + documentation 7. **Owner:** `atf-speech`;
process-unit fixtures remain in the Speech test, while acoustic oracles and acceptance fixtures remain in
the consumer test source set.

- [ ] Extend typed model profile before Distil/multilingual: expected type and metadata are checked explicitly; do not remove the check to accept any JSON.
- [ ] Extend 10ms temporal mapping demonstrated to future transforms/chunks; do not reuse default tolerances or offset-uri for a different pipeline.
- [ ] Try partial crash/start and cleanup failure simultaneously on full adapter with root cause preserved.
- [ ] Keep partial stdout/stderr and a structured failure receipt at limit timeout/output, with budget;
  currently there are logs for finished processes and cauza/calea artifacts. The C2/J9 device
  investigation also reproduced a broad-run deadline failure in the real legacy-charset console sample;
  its unchanged ten-second gate passed in the focused 53-case run. This is not evidence of corrupt Unicode
  or an accepted startup SLA. Retain startup/partial-output diagnostics and repeat under declared
  cold/warm contention before calling the environment stable. Do not replace the intended error with an
  accepted TIMEOUT or raise the gate.
- [ ] Evaluate OS containment for detached descendants very quickly; the current sample covers only observed children. Do not declare Job Object/kill fully guaranteed.
- [ ] Document and measure overshoot file monitoring JSON; polling is not an OS disk share.
- [ ] Try execution with external egress blocked after prefetch and repeat on a clean runtime; the fact that JUnit does not download does not replace this sample.
- [ ] Try bounded concurrent requests, modified model/runtime at runtime, and external artifact retention/cleanup policy.

<a id="checkpoint-proces--rezultat-complet-și-rezultat-izolat"></a>
### Checkpoint process — full result and isolated result

- The default reactor in the reference audit stopped in Speech: four FAILs and one ERROR in `NativeProcessTest`, with the existing budgets of five seconds.
- Three iterations of overflow received TIMEOUT instead of OUTPUT_LIMIT; sample stdout/stderr timed out, and sample interrupt PID was not observed in time.
- The same class, unmodified, passed separately 14/14.
- These results alone do not demonstrate an environmental cause or stable ALS.

- [ ] Capture cold/warm, CPU availability and startup/readiness phases for the same samples, before cause
  classification. Keep the full fail log and isolated run; don't accept TIMEOUT instead of overflow and
  don't increase the budget to get green.
- [ ] Separate this JVM child startup from exchange deadline Sherpa after 22/48 development evaluations.
  They are not the same phase and do not warrant automatic replay or WER comparison of an incomplete
  corpus.

- The JFK control recheck on the reconciled source has two PASS and a TIMEOUT startup at BASELINE; the first selection had 3/3 in each renderer.
- Worker stderr keeps loading encoder/decoder/joiner and adapter frames cause in startup with existing budget 30s.
- The generic internal message "exchange deadline" should not be automatically interpreted as a 5 s AUDIO request.
- Continued testing for READY/AUDIO/FINISH delineation and diagnostics with phase, effective and elapsed budget remain necessary before a stability conclusion.

**Close:** limits are demonstrated on the format and lifecycle declared, and actual proof supersedes
general statements.

<a id="speech-engine-choice-02--default-pe-holdout"></a>
## SPEECH-ENGINE-CHOICE-02 — default to holdout

**Priority:** 98/100 = impact 40 + gap 30 + workable 20 + documentation 8. **Owner:** benchmark evaluator
and manifest.

- [ ] Compare small.en, Distil and candidate Sherpa on development with disjoint holdout speakers; then fix blind V2 before inference. V1 EdAcc is already seen and remains regression. Separate the engine change from the model.
- [ ] Report WER and critical errors before latency, then cold/warm, RTF, total RAM and repeatability on target CPU.
- [ ] Also register rejected candidates. Smoke with six partially correlated files does not declare an overall winner.
- [ ] Fix default only after preset thresholds and measurements; keep the selection in the existing port.

- [Development-ul disjunct](../assessment/ATF_Speech_Reference_Study.md) is prepared and executed for three EOF values.
- None of them justify adoption: two have 48/48 quality FAIL, the third loses 26 evaluations after the deadline.
- Keep these rejected results; don't compare a 22/48 rate to a 48/48.
- It is no longer a ToDo of simple corpus creation, micro-WER or V2 separation.

- [ ] Pre-register the next decoder/model and the criteria on the existing development: same
  audio/references, 48/48 results, zero technical errors, WER per clip and per condition,
  negations/numbers and cost CPU/RSS. Separate a real improvement from changing normalization or oracle
  tokens.
- [ ] Extend EOF diagnosis only to independent endings and justified development cases. The JFK control
  already passes all three values ​​to 0.15, including the last token; does not prove to fix EdAcc errors.
  T=141/chunk=128 remains a guess, no retry or adoption after partial rate.
- [ ] Only after review references pin the profile and evidence chosen, then open V2 through gate
  explicitly. Do not use V2 as development.

- For streaming request, [local comparison](../assessment/ATF_Speech_Streaming_Decision.md#comparația-externă-inițială-și-condiția-de-adoptare) separate whisper per file, Nemotron/WebSocket and sherpa/Java/JNI.
- The initial candidates did not close the smoke thresholds.
- The Kroko EN profile now passes them; [CORPUS-01](ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) owns oracle and V2; STREAM-02 holds the continuous acceptance without duplicating the implementation here.
- A profile with fewer lexical errors may have higher latency or an unacceptable protocol.

<a id="speech-python-01--opțiune-condiționată-de-benchmark"></a>
## SPEECH-PYTHON-01 — benchmark conditional option

**Status:** architecture option; no defect priority until demonstrated advantage. **Owner:** engine
adapter; JVM keeps scenarios, evaluation and auditing.

- [ ] Compare whisper.cpp and faster-whisper on the same EN checkpoint, corpus and normalization, with beam/threads/quantization reported.
- [ ] Separate cold/warm; use up the faster-whisper generator before the timer stops.
- [ ] If the benefit justifies Python, pin Python/CTranslate2/PyAV and distributions with hash-uri in an isolated environment.
- [ ] Try versioned protocol, crash/restart, cancel, extraneous/truncated result and output budget; the worker does not decide the verdict.

[Engine decision](../assessment/ATF_Speech_Engine_Decision.md) and [the
journal](../execution/ATF_Speech_Implementation_Journal.md) retain the current recommendation and sample.

<a id="speech-performance-02--cost-repetat-și-măsurători-comparabile"></a>
## SPEECH-PERFORMANCE-02 — repeated cost and comparable measurements

**Priority:** 90/100 = impact 37 + gap 26 + workable 19 + documentation 8. **Owner:** execution/provenance
in Speech; bootstrap of distribution in UX-02.

- Each Whisper call checks through SHA runtime and ASR/VAD, launches trials and a process with a freshly loaded model.
- Audio can be inspectat/hash-uit in preparation, recognizer and snapshot.
- The report does not include the cost of the Maven in the launcher.
- These operations are real; not yet a cold/warm benchmark.
- Sherpa now has [persistent worker and rhythmic replay](../assessment/ATF_Speech_Sherpa_Prototype.md), with separately measured ranges.
- Robust comparison and integral quality remain open; it is no longer a ToDo of simple worker existence.

- [ ] Measure integrity, I/O, load, decoder, evaluation, publish and flush separately according to
  [metodologiei](../assessment/ATF_Speech_Performance.md); declare cache OS.
- [ ] Compare verified session/persistent worker with process per call, preserving file identity,
  invalidation and denial of changes. Don't replace SHA with mtime and don't rehash the entire input per
  window.
- [ ] Limit concurrency by metered consumption and check cancel/crash/restart. Keep the quality, offset and
  verdicts, not just throughput.

**Closing:** a repeatable benchmark justifies the chosen strategy and shows end-to-end cost, resources and
quality; there is no arbitrary promise of speed.

## SPEECH-PROCESS-BOUNDARY-03 — terminal structured-output budget

**Priority: 88/100** = impact 37 + gap 25 + actionable 18 + documentation 8.
**Owner:** BoundedProcess in Speech, with its native/process regressions.

- The current BoundedProcess checks structured-file size before waitFor, but breaks after process exit and completed drains without a final size check.
- A controlled real child creates 4,096 bytes between the last size check and exit; the declared structured budget is 64 bytes and run returns exit 0.
- The existing package-local clock seam fixes that ordering; it is not a performance measurement.
- No ASR model or audio device was started.

- WhisperJson independently rejects oversized output afterwards.
- This proof therefore demonstrates a process-boundary contract violation, not an observed false recognition PASS.
- Keep the downstream protection.

- [ ] Revalidate terminal structured output before returning success, while
  preserving the original stdout/stderr failure and owned cleanup semantics.
- [ ] Add deterministic creation/growth-at-exit, exact-boundary, nonzero-exit
  and simultaneous diagnostic-failure cases. Do not increase budgets or retry.
- [ ] State the polling scope precisely: a final check cannot guarantee an OS
  disk quota or prevent all transient overshoot during child execution.

Proof: structured-race.log under j3-host-run-c79f1aaffbba in TMP; current
compiled Speech source, real child, configured clock seam, no source edits.
