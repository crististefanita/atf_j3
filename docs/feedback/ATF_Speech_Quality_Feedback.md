<a id="atf-speech--corpus-en-și-validare-independentă"></a>
# ATF Speech — EN corpus and independent validation

<a id="pe-scurt"></a>
## In short

The original Smoke is solved on Kroko, without changing the expected or thresholds. The [EdAcc V1](../audio/ATF_Speech_Holdout.md) pilot is now running: 32 human sources, 16 speakers, 96 correlated variants. First run has 94/96 FAIL clips and micro-WER 48.41% / 49.68% / 53.38% on clean / 20dB / 10dB. There is no acceptance for general conversational English.

<a id="speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă"></a>
## SPEECH-CORPUS-01 — from smoke to representative acceptance

**Priority:** 97/100 = impact 40 + gap 29 + workable 20 + documentation 8. **Owner:** corpus/oracle in
consumer test; the pure evaluator in Speech.

Selection, references, audio bytes, and conditions were fixed before inference. Micro-WER exactly, inserts on empty-reference, provenance and refusal of edited manifest are contracts delivered in [Speech](../../atf-speech/README.md#micro-wer-pe-corpus) and [consumer](../../atf-test-speech/README.md#holdout-en-explicit). There are no ToDo-uri implementations left. The two fixed paced samples have raw/final and PCM identical to the accelerated replay.

- [ ] **Close independent acoustic review, not yet a text comparison.** The original STM/segments/utt2spk confirms all 32 references and intervals; the 96 receipts reconcile. At edacc-06607, the interval of 41.92 s is the very upstream one. Listen to the full source and attest scope to interlocutors; a structural correspondence does not certify the annotation. Do not remove case or rewrite expected after ASR.
- [ ] **Qualify a candidate on development, then open V2 only once.** Disjoint selection, pins, 84 variants, explicit training and gate blind are delivered in [atlas](../assessment/ATF_Speech_Reference_Study.md). V2 has 12 surse/voci and received no inference. Missing independent review and a justified candidate; the existence of the manifest does not close the acceptance. V1 remains regression.
- [ ] **Reduce real errors, not masking verbatim.** Diagnostic without edge punctuation remains about 38.60% clean; with diagnostic labels removed, 38.17%. It is not support and does not change EN_CASE_WHITESPACE_NFC_V1. Keep hesitations, negations, numbers, and full text in diagnoses.
- [ ] Expand the pilot of adult calls with weak voices, music and non-stationary noise; add close numbers, names and negations with criteria on critical terms, set before tuning. WER global cannot hide fifteen → fifty.
- [ ] Clarify before distribution fixture synthetic SAPI license; the origin of the generator is not alone a right of redistribution. For EdAcc keep the CC-BY-SA assignment and derivative hashes. Overlap model drive remains unknown.
- [ ] Repeat quality, continuity and latency together on independent speakers. Two rhythmic pairs do not certify all cases, p95/RSS, hours of audio or real device-uri. Segments must remain in the original audio coordinates.
- [ ] Extend comparison with external oracle and long evaluator cases without exceeding stated budgets. Use [performance policy](../assessment/ATF_Speech_Performance.md), with number of cases/repeats and the family matrix explicit.

**Closing:** references are independently audited, candidate passes original thresholds per clip and corpus on blind V2, and results are reproducible on stated families. Smoke, green code and more permissive normalization do not certify the recognizer. We do not fix sentences by literal rules.

<a id="diferența-sherpa-observată"></a>
## Sherpa difference observed

The five correlated failures of the old profile are closed in smoke via Kroko and the explicit native text policy. Stable details are in [atlas](../assessment/ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy); [STREAM-02](ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil) preserves endpointing, resources and continuity. The new FAIL-uri EdAcc are another proof, without artificially reopening the old defect today/to day.

The verified technical control is archived in [baseline](../governance/ATF_Test_Changes_Baseline.md). It validates the pilot and the audit; do not close gate ASR red.

<a id="auditul-și-development-ul-livrate"></a>
## Audit and development delivered

[The reference/study atlas](../assessment/ATF_Speech_Reference_Study.md) holds check 32/96, selection
without common conversations, review without assumptions ASR and coverage explicit of summary. These
implementations are no longer ToDo-uri. Review human, quality and V2 acceptance remain open.

The JFK pin-uit control checks the 0.15 threshold and the last token separately; does not replace the
uncertain EdAcc case in V1 and does not condition continuation on a user attestation. The full inventory
from the audit report has URI/SHA and the same bytes as the read input; preview 240 remains presentation.

On the 48 development variants, EOF 0.8 s has micro-WER 45.64%, and 1.6 s 45.80%; all clips exceed 0.15.
EOF 2 s only has 22 ratings before an exchange deadline and is not eligible after the partial rate. Do not
increase timeout or padding on the assumption that a longer result is better. The next increment must test
a justified acustic/decoder candidate with completeness, critical errors and resources as per
ENGINE-CHOICE-02.
