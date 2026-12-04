# Speech reporting — consumer atlas

## At a glance

This package composes Speech results with the delivered J10 Reporting library.
It owns no acoustic decoder, WER policy, JUnit lifecycle or renderer internals.

| Entry point | Responsibility |
|---|---|
| `SpeechReportRun` | thread-owned report, phases, existing comparisons and successful close notification |
| `SpeechObservation` | invocation-owned outcome and typed speech/stream/preparation fields |
| `MediaObservationProjection` | typed preparation to neutral fields/bodies |
| `ObservationReceiptStore` | schema-3 receipt and external artifact hash/URI references |
| `operation` | optional operational report adapter; INFO without an independent oracle |

## Streaming audit

`recordStreaming` reuses one already evaluated `TranscriptAssessment` whose
actual transcript must equal the streaming result. `recordStreamContract`
publishes technical session evidence and explicitly says quality was not
assessed. It creates no quality comparison or acoustic PASS.

`recordReplay` attaches only to the matching session and publishes the source
WAV snapshot/hash plus the adapter's after-OPEN/through-finish clock. A paced
EOF tail includes the terminal receipt write. Accelerated replay says that
live latency was not measured; session timing is not substituted for it.

Both paths retain session/engine identity, original sample counts, explicit
padding, PCM/profile/runtime hashes, startup/first-partial/session/finish/
formatting wall times, full raw/formatted text and external artifacts.
The public vocabulary hash label is `ASR vocabulary` so it is not mistaken
for a secret access token by generic redaction; the full receipt retains
the original artifact role. Do not weaken global redaction.

Rejected startup or session exchanges retain diagnostics. A secondary receipt
write failure is suppressed onto the original `SpeechFailure`; no observation
can turn that failure into a result. JUnit adapters and fixtures stay in test.

Assertions use the effective Reporting display limit (default 240), while
quality is evaluated on complete text first. Bodies retain their configured
display budget; complete raw text and events are external artifacts. There
is no node per PCM frame. Renderer fixes/regressions belong to J0.

[Module contract](../../../../../../../README.md) ·
[prototype and remaining quality gate](../../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md).

Native model selection is projected from StreamEvidence, including AUTO or an
explicit unspecified legacy value; no family is guessed by the report.
Startup diagnostics preserve their typed category, last observed phase and
external raw files. A later diagnostic overflow or cleanup uncertainty cannot
be rendered as a successfully closed native owner.

## Rejected capture diagnostics

CaptureObservationProjection includes a bounded complete packet-timing body
for successful and rejected source attempts when the worker produced it.
ObservationReceiptStore retains capture-packet-trace.tsv with URI and SHA,
including a source directory distinct from the ASR result directory. It does
not parse timings into acceptance, fabricate measurements for legacy runs or
turn packet-level ACCEPTED into a completed transcript. The same observation
is projected through the delivered Reporting pair.
