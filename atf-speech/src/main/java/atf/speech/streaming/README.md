# Speech streaming — contract atlas

## At a glance

This package owns the renderer-neutral incremental API. It contains no
reference text, JUnit, device activation or model download.

| Contract | Meaning |
|---|---|
| `SpeechStreamEngine` | caller-owned loaded engine, independent serial sessions |
| `SpeechStreamSession.accept` | contiguous original PCM; one full revisable PARTIAL snapshot |
| `SpeechStreamSession.finish` | explicit EOF; exactly one complete `StreamingTranscript` |
| `cancel` / `close` | terminal cancellation; no implicit finish or transcript |
| `StreamUpdate` | session ID, monotonic revision, acknowledged original samples, text, emission wall offset |
| `StreamEvidence` | input/policy/artifact hashes, prefix/padding, startup/session/finish/formatting times |
| `StreamingFileTranscriber` | verified bounded owned WAV snapshot to the same PCM session port |
| `StreamingReplayResult` | replay mode, verified source WAV, first nonblank partial and final receipt on the post-OPEN clock |

Paced replay records the media offset of the frame that first yields nonblank
text. The delay after that frame's due time includes local scheduling and
processing. The end-of-file tail uses the same post-OPEN clock. Accelerated
replay has no due-time metric. A replay with no nonblank partial leaves that
observation absent. The replay clock applies to the retained local audio.

## Ownership and timing

Partials replace earlier text; they must not be appended. A FINAL is a
technical completion, not a quality PASS. Only a separate assessment with
an independent reference can decide quality.

Paced replay waits until each frame's last sample is available. Accelerated
replay is useful for throughput/continuity, not live emission latency.
The last incomplete frame remains byte-exact. Source samples exclude native
context padding. A broken session cannot be transparently replayed.

The replay clock includes the finish receipt and excludes OPEN/readiness.
Session timing starts earlier and ends at its evidence snapshot; it must not
be substituted for the file adapter's measured EOF tail. Accelerated replay
publishes no live tail. Reporting/publication and source-reader close are
outside the replay interval.

The file adapter leaves the loaded engine open for its caller. Try-with-resources
on a session cancels an unfinished prefix. No device thread may assume this
synchronous API is itself a non-blocking microphone buffer.

[Sherpa implementation](../sherpa/README.md) ·
[operating profile and limits](../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md).

## Native selection evidence

StreamEvidence also carries the declared native model selection and final-text
policy. The Sherpa adapter projects its effective profile value (including
legacy AUTO) without guessing from modelName or recognized text. Old Java
evidence constructors report an explicit unspecified legacy value. This is
configuration provenance, not independent acoustic or model-family detection.
The renderer remains outside this port.
