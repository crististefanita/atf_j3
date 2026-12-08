# Speech reporting · consumer contracts

This package projects Speech observations through the delivered Reporting pair. The consumer owns evidence and projection. The decoder, evaluator, JUnit lifecycle and renderer each have independent owners.

| Entry point | Contract |
| --- | --- |
| `SpeechReportRun` | Thread-owned report, phases, existing comparisons and notification after successful close. |
| `SpeechObservation` | Invocation outcome and typed speech, stream and preparation fields. |
| `MediaObservationProjection` | Typed preparation projected as neutral fields and bodies. |
| `ObservationReceiptStore` | Schema 3 receipts and external artifact URIs and hashes. |
| `operation` | Optional operational adapter publishing INFO without a quality comparison. |

## Streaming and rejected capture

- recordStreaming reuses a single assessed transcript matching the result. recordStreamContract publishes technical completion. recordReplay requires the same session and keeps the post-OPEN clock through finish.
- Retain engine/session identity, original samples, padding, hashes, raw/formatted text and phase times. ASR vocabulary is the public hash label. The receipt retains the original role.
- Keep the declared model family, including AUTO or unspecified legacy. Rejected startup retains typed cause and last phase. Secondary receipt failure is suppressed onto the original SpeechFailure.
- CaptureObservationProjection includes bounded packet timing when available. capture-packet-trace.tsv retains URI and SHA for the source directory, which can differ from ASR output. Packet ACCEPTED describes delivery at that boundary.
- Evaluate complete text before the effective preview limit, normally 240. Full text and events remain external. J0 owns renderer regressions.

[Module contract](../../../../../../../README.md) · [Prototype and quality](../../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md)
