<a id="atf-speech--folosire-reală-și-incrementalitate"></a>
# ATF Speech — real use and incrementality

<a id="pe-scurt"></a>
## In short

The file command covers local transcription and publication. Fixed corpus clips support repeatable checks of that workflow. Measure recognition quality separately against an independent reference.

<a id="speech-ux-02--distribuție-publicare-și-operare-reproductibilă"></a>
## SPEECH-UX-02 — distribution, publication and reproducible operation

**Priority:** 92/100 = impact 38 + gap 27 + workable 19 + documentation 8. **Owner:** normalization,
command and TXT/JSON in `atf-speech`; optional Reporting adapter in `atf-test-speech/src/main`; launcher
in `tools/speech`.

Order requested in SPEECH-UX-01 is delivered in [operational guide](../execution/ATF_Speech_Usage.md).
This is where distribution, publishing and operating beyond that smoke remain.

<a id="restanțe-care-nu-trebuie-mascate-de-un-smoke-verde"></a>
### Remaining work and verified improvements

In J1, an observation is available even when a later gate fails. J4 tests documented facts against their implementation. J7 qualifies platform entry points with an isolated workspace. In J3, the acceptance point is the isolated launch and the operator can recover outputs already written after a later failure. [J1 checkpoint design](https://github.com/crististefanita/atf_j1/blob/816d18d30d35f67820ec8022676e10acd39babfd/atf-test-practice-shop/docs/journeys/README.md) · [J4 factual checks](https://github.com/crististefanita/whist/blob/7729f1a9dea222c62aef12660b67ca668a78ce43/docs/game/README.md) · [J7 execution guides](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/docs/testing/execution/README.md)

- [ ] Ship a verified prebuilt Java launcher. The current launcher builds in isolation with JDK 21 and Maven. Measure cold start and bind any reusable build to its source hashes.
- [ ] Close [SPEECH-LONGFILE-01](#speech-longfile-01--durată-fără-plafon-arbitrar): clip length does not become product cap; segmentation is internal, resource-sensitive, and clipping-free.
- [ ] Explicitly map PTS/start delay/edit lists to track video; current segments are relative to normalized WAV, not timeline original video.
- [ ] Add track selection and explain movies with multiple languages or audio tracks; the current profile selects the first audio track and EN.
- [ ] Try very large files, disk-full, antivirus/file locks and source switching during capture; small conversion success does not certify these branches.
- [x] Build the isolated file, Web and corpus launchers from the current Maven reactor and publish the completed output paths before a later step can fail.
- [ ] Define whether TXT, JSON and HTML need a common publication contract. The current contract publishes each file separately.
- [ ] Define retention and cleanup of external artifacts; diagnostic retention does not justify unlimited accumulation of operational audio.
- [ ] Try moving the result to another host and references `file:` in the browser; a page served via HTTP can restrict them from opening, so the full path remains inspectable.

**Close:** a documented command, with predictable results and errors, works on declared files and hosts;
limits are measured and visible, with no claims of streaming or overall accuracy.

<a id="speech-longfile-01--durată-fără-plafon-arbitrar"></a>
## SPEECH-LONGFILE-01 — duration without arbitrary ceiling

- **Priority:** 95/100 = impact 40 + gap 28 + workable 19 + documentation 8.
- **Owner:** planning, resourcing and merging in `atf-speech/src/main`; corpus, benchmark and negative samples in `atf-test-speech/src/test`.
- Reporting presents the policy and results without deciding the size of the segments.
- No new module is required.

- Explicit requirement: Do not impose an arbitrary maximum duration on the clip; the limit of a window does not limit the total duration.
- Segment internally when the engine or resources require it.
- The generated Whisper profile sets a 7,200 s recognition budget, 7,200 s maximum audio duration and 512,000,000 maximum input bytes. [Profile generator](../../tools/speech/Prepare-SpeechRuntime.ps1)
- The engine enforces the declared limits for each call. Profile limits and PCM/JSON buffering still constrain long-file work. [Whisper settings](../../atf-speech/src/main/java/atf/speech/whisper/WhisperSettings.java)
- Don't blindly remove them before a resource-constrained pipeline.

- [ ] Enter a typed processing plan: sample media, RAM/VRAM and usable disk, headroom, model, threads/concurrency and throughput estimate. Measure real consumption and adapt to the competition; don't assume that duration alone determines memory.
- [ ] Read and convert incrementally and process windows with bounded memory; keep model loaded if benchmark justifies persistent worker. Avoid recitirea/hash-uirea/loading the entire file per segment.
- [ ] Prefer VAD borders when appropriate, with controlled overlap; reconcile duplications, edge words and offset on a single timeline. Don't lose silence or the end of the clip and don't cut through `-t`.
- [ ] Replace arbitrary global timeout with explicit cancel, no-progress watchdog, and per-stage/segment budgets based on measured profile. A limit explicitly requested by the operator remains configurable and appears in the receipt.
- [ ] On insufficient resources, reduce window/contention or use disk spill in budget. Explicitly refuse only when there is no feasible plan or an operator resource limit is reached; no apparent complete result dintr-un prefix.
- [ ] Add versioned checkpoint/resume and observable progress; mark the partial results. Receipt preserves source identity, configuration, segments, attempts, misses, and stop reason.
- [ ] Compare on the same host/model cold/warm, RTF, throughput, peak RAM/VRAM, disk, first text latency, and frontier WER/erori for batch, windows, and persistent worker. Choose by metrics, no unproven performance promises.
- [ ] Try clips over current limit and hours of audio, last incomplete chunk, border talk, long pauses, low-memory/disk-full/cancel and resume; fixture large are generated in TMP, not added to Git. Reuse future mic planning with distinct latency/backpressure policy.

**Closing:** a long duration does not by itself produce refusal, truncation or losses; plan adapts to
resources, merge preserves content/time, and benchmark documents choice and costs. Until then, the current
limitation is visible in [requirements](../architecture/ATF_Speech_Requirements.md), not declared
resolved.

<a id="pregătire-media-pentru-prototipul-incremental"></a>
## Media preparation for incremental prototyping

Session and local decoding are available through the Java API, with external profiles. UX-02 keeps
distribution/prebuilt CLI: pull common FFmpeg prep to avoid downloading a Whisper model only for
sherpa/media. Later unify operational command by ports, with INFO without oracle, deny overwrite and same
receipts; do not create a parallel launcher that hides the quality FAIL or duplicates the publication
TXT/JSON.

## LONGFILE-01 — recovery boundary needs an explicit contract

Checkpoint/resume is a design requirement, not a claim of implemented recovery.
Clarify it before combining long-file planning with persistent real-time sessions.

- A recoverable boundary must identify immutable source bytes, model/profile,
  sample ranges, committed FINAL segments and their durable receipts. A model
  loaded in memory is not a persisted recognizer/session checkpoint.
- Resume between clean committed segments is distinct from retransmitting an
  AUDIO whose acknowledgement is missing. An uncertain active session remains
  partial/failed; do not silently re-enter it under the same successful run ID.
- A new-run/recovery policy for uncertain work needs separate explicit design
  and tests. Missing device samples cannot be recreated by reading them again.
- Controlled segmentation overlap, if adopted, needs independent boundary-word,
  deduplication and timestamp oracles. It cannot hide a gap or authorize an
  uncertain retry. Preserve every final segment exactly once in the final result.
- Keep the planner/checkpoint protocol in Speech. Reporting publishes captured
  status/references and Kit scopes tests; neither reconstructs recognizer state.

This clarification does not raise any duration, latency or quality threshold,
permit implicit replay, or declare LONGFILE-01 delivered.

## SPEECH-REPORT-TMP-CONTEXT-17 — stable reader context in component comparisons

**Priority: P2 — owner:** the speech report adapter and component evidence in J3.

The J17 rendering audit of CanonicalPreparationComponentTest shows complete
volatile TMP paths in assertion titles and both comparison columns. Wrapping
works, but the execution directory dominates the contract a reader must assess.

- [ ] Use a stable purpose label and logical source/receipt identity in the
      primary comparison; explain the canonical-source/prepared-copy relation.
- [ ] Keep the original full-path equality oracle and 240-character preview.
      If exact technical paths are retained, place bounded context under a
      clearly named disclosure; do not replace an assertion with a path link.
- [ ] Add a consumer regression with a long staging root and an incorrect target:
      the report stays readable and the unchanged independent oracle still fails.

This concerns caller-supplied evidence, not table widths in the Reporting JAR.
The [navigation contract](../governance/libraries/ATF_Large_Report_Navigation.md) separates this finding
from PCM acceptance and acoustic recognition.
