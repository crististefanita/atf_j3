<a id="atf-speech--corpus-en-și-validare-independentă"></a>
# ATF Speech — EN corpus and independent validation

<a id="pe-scurt"></a>
## In short

The original Smoke is solved on Kroko, without changing the expected or thresholds. The [EdAcc V1](../audio/ATF_Speech_Holdout.md) pilot is now running: 32 human sources, 16 speakers, 96 correlated variants. First run has 94/96 FAIL clips and micro-WER 48.41% / 49.68% / 53.38% on clean / 20dB / 10dB. There is no acceptance for general conversational English.

<a id="speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă"></a>
## SPEECH-CORPUS-01 — from smoke to representative acceptance

**Priority: ** 97/100 = 40 + 29 + workable 20 + documentation 8. **Owner: ** corpus/oracle in consumer test;
the pure evaluator in Speech.

Selection, references, audio bytes, and conditions were fixed before inference. Micro-WER exactly, inserts on empty-reference, provenance and refusal of edited manifest are contracts delivered in [Speech](../../atf-speech/README.md#micro-wer-pe-corpus) and [consumer](../../atf-test-speech/README.md#holdout-en-explicit). There are no to-dos implementations left. The two fixed paced samples have raw/final and PCM identical to the accelerated replay.

- [ ] **Close independent acoustic review, not yet a text comparison.** The original STM/segments/utt2spk confirms all 32 references and intervals; the 96 receipts reconcile. At edacc-06607, the interval of 41.92 s is the very upstream one. Listen to the full source and attest scope to interlocutors; a structural correspondence does not certify the annotation. Do not remove case or rewrite expected after ASR.
- [ ] **Qualify a candidate on development, then open V2 only once.** Disjoint selection, pins, 84 variants, explicit training and gate blind are delivered in [atlas](../assessment/ATF_Speech_Reference_Study.md). V2 has 12 surse/voci and received no inference. Missing independent review and a justified candidate; the existence of the manifest does not close the acceptance. V1 remains regression.
- [ ] **Reduce real errors, not masking verbatim.** Diagnostic without edge punctuation remains about 38.60% clean; with diagnostic labels removed, 38.17%. It is not support and does not change EN_CASE_WHITESPACE_NFC_V1. Keep hesitations, negations, numbers, and full text in diagnoses.
- [ ] Expand the pilot of adult calls with weak voices, music and non-stationary noise; add close numbers, names and negations with criteria on critical terms, set before tuning. WER global cannot hide fifteen → fifty.
- [ ] Clarify before distribution fixture synthetic SAPI license; the origin of the generator is not alone a right of redistribution. For EdAcc keep the CC-BY-SA assignment and derivative hashes. Overlap model drive remains unknown.
- [ ] Repeat quality, continuity and latency together on independent speakers. Two rhythmic pairs do not certify all cases, p95/RSS, hours of audio or real devices. Segments must remain in the original audio coordinates.
- [ ] Extend comparison with external oracle and long evaluator cases without exceeding stated budgets. Use [performance policy](../assessment/ATF_Speech_Performance.md), with number of cases/repeats and the family matrix explicit.

**Closing:** references are independently audited, candidate passes original thresholds per clip and corpus on blind V2, and results are reproducible on stated families. Smoke, green code and more permissive normalization do not certify the recognizer. We do not fix sentences by literal rules.

<a id="diferența-sherpa-observată"></a>
## Sherpa difference observed

The five correlated failures of the old profile are closed in smoke via Kroko and the explicit native text
policy. Stable details are in
[atlas](../assessment/ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy);
[STREAM-02](ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil)
preserves endposing, resources and continuity. The new failures EdAcc are another proof, without artificially
reopening the old defect at this checkpoint.

The verified technical control is archived in [baseline](../governance/ATF_Test_Changes_Baseline.md). It validates the pilot and the audit; do not close gate ASR red.

The third development film, Cosmos Laundromat, adds a 36-word reference with complete cues and role tags in the published subtitles. Two replays on the same WASM runtime produce identical text. Strict WER remains 13/36 = 36,11%, which fails the 0,20 threshold. Lexical tokenization yields 2/36 as a diagnostic alongside canonical WER. The visible
problems are a `Do` omis, numele `Franck` redat `frank` and question punctuation. the TXT tabs do not identify
authors and unite three cues in the same row. Use the case for punctuation / endpointing regression and plan a
turn segmentation port; do not declare it diarization test and do not descend gate.

<a id="auditul-și-development-ul-livrate"></a>
## Audit and development delivered

## LibriSpeech public development control

Six public utterances were pinned before inference, with three speaker IDs in each of validation.clean and validation.other. All passed the strict per-utterance threshold of 0,15. Aggregate WER is 11/144 = 7,64%. The other split scored 8/69 = 11,59%, compared with 3/75 = 4,00% for clean. The source is read speech, and all 11 substitutions remain in the canonical
policy: seven coincides with the missing final puncture of reference, four are xA0009ZXX.

This check provides positive evidence for reading speech, does not close film dialogues and does not close
SPEAKER-01 or V2. TOS has four complete failures. Cosmos adds another FAIL: 13/36 = 36,11% at the
neschimbat 0,20.Do not adjust the model after six examples LibriSpeech or a single Cosmos dialogue. Keep WER
strictly as gate; the location of lexical errors relative to punctuation can be only diagnostic. Then compare
candidates on conversational development with independent speakers. No permissive normalization and no result
`other` does not certify guaranteed noise.


The [Tears of
Steel](../audio/ATF_Speech_Caption_Corpus.md#tears-of-steel--replici-schimbări-de-voce-și-continuări) dialog
corpus is now fixed for the test component: five extracts, SRT EN official with hash / license, FFmpeg pinned
and WAV files under 1 MB. Structural evidence passes 8/8; actual Sherpa have complete integrity/STOP/TXT but
at the unchanged 0,20 WER results are 9/38, 17/33, 9/13 and 7/29 - all FAILThe continued with the final
ellipse is excluded from WERThis is development, not V2 Blind, general benchmark or acoustical acceptance.

The fixtures and SRT → cue → audio reconciliation are complete. Remaining work includes semantic review
independent, model candidate and acceptance V2; for SPeaker-01 remain detector, mock fixtures on his behavior
and independent acoustic annotation. Celia/Thom contextual labels are not used as ground truth diarisation.

[Reference Atlas / study](../assessment/ATF_Speech_Reference_Study.md) hold the check 32/96. selection without
joint conversations, review without assumptions ASR and coverage-ul These implementation is no longer a
matter of time.-dos. The review human quality and acceptance V2 stay open.

JFK control pinned checks the 0,15 and the last token separately; does not replace the case of EdAcc
uncertain in V1 and does not make the continuation of a user attestation conditional. The full inventory of
the audit report has URI/SHA and the same bytes as the read input; preview-ul 240 remains presentation.

Across the 48 development variants, 0,8 s EOF padding yielded 45,64% micro-WER and 1,6 s yielded 45,80%. All clips exceed 0,15.
The 2 s EOF variant completed only 22 evaluations before an exchange deadline and is not eligible after partial rate. Do not increase
timeout-ul sau padding-ul The next increment must test a candidate acustic/decoder justified, with
completeness, critical errors and resources, according to ENGINE-CHOICE -02.

## Dialoguri publice suplimentare — Elephants Dream (2026-11-18)

Four fragments with questions, interruptions, and continuations marked by an ellipsis are pinned for development. The manifest records hashes for the source MP4, English subtitle track, FFmpeg, and each WAV file. It records distinct licenses for the film, MP4 mirror, the Commons file, and the TimedText. The structural component passes 6/6. This increment leaves the EdAcc V1/V2 pool unchanged, along with
normalization or the WER threshold.

| Caz | Sherpa WASM | Whisper.cpp 1.9.5 `base.en` |
|---|---:|---:|
| clockwork warning | 45,45% FAIL; S/D/I 17/2/1 | 47,73% FAIL; 16/1/4 |
| eyes command | 66,67% FAIL; 3/2/1 | 55,56% FAIL; 4/1/0 |
| left-right dialogue | 42,11% FAIL; 13/1/2 | 34,21% FAIL; 11/1/1 |
| safety interruption | 53,33% FAIL; 6/0/2 | 46,67% FAIL; 6/0/1 |

Both engines miss all four cases at 0,20. Whisper.cpp It has two relatively lower scores, but it doesn't pass
any gate. A/B comparable performance. Receipts confirms TXT/STOP/integritate, but does not validate the
reference: captions are published without independent acoustic review or speaker labels. Before tuning, we
adjudicate audio and alignment; we do not adjust expectably-ul After the output and we don't relax the
threshold.

<a id="sintel-full-film--pauză-lungă-și-schimbare-de-rol-2026-11-18"></a>
## Full text -film - long rest and role change (2026-11-18)

Two new EN fixtures extend the Sintel beyond the two-minute MDN clip. The official SRT is fixed
byte-for-byte and cross-checked against the [Wikisource transcript, revision
13782796](https://en.wikisource.org/w/index.php?title=Sintel&oldid=13782796). This transcript identifies the
textual Sintel/Shaman in the second case, but does not replace the independent acoustic annotation required by
SPEAKER-01.

| Caz | Reference | Sherpa WASM publicat | Observation |
|---|---|---:|---|
| `sintel-long-pause` | 14–15; two sentences | 50,00% FAIL; S/D/I 3/0/0 | lost commas and `Scales` → `skills` |
| `sintel-dragonlands-turn` | cues 20–23; Sintel→Shaman textual | 15,79% PASS; S/D/I 3/0/0 | the ellipsis became a full stop; `Sintel`→`scinto` |

The threshold remains 0,20. One pass leaves the model unqualified. Review and adjudicate the 50% failure to distinguish acoustic errors from subtitle, punctuation, and proper-name errors. Keep the vocabulary independent of the film and the reference transcript independent of model output. The subtitle gap of 14,75 s was
measured directly in PCM: RMS median pe 100 ms 0,008728 and p95 0,019638. So it includes music / effects and
it's not evidence of silence.

The structural component passes 19/19, the governance of the 8/8 corpus and the focused JS 20/20. Replay
receipt intentionally produced non -zero exit because one WER gate in two fails. The harnes are offline and
feed the WAV file in the raffle; his READY/inference/STOP times are not live latency. Voice-change detector,
acoustic annotation and his mocked tests remain open.

<a id="2026-11-19--sprite-fright-nouă-probă-același-prag"></a>
## 2026-11-19 - Sprite Fight: new sample, same threshold

Added a corpus of five fragments EN hash-pinned and separated from runtime. `FilmDialogueComponentSuite` trece
25/25; actual Receipts from the hostedworkerpass integrity, acknowledgements, source timeline, STOP and TXT
5/5. Four complete references miss. WER strict 0,20: 75,00% (9/0/0), 39,77% (31/0/4), 84,21% (12/3/1), 71,05%
(17/10/0). Fragmentul `moss…` not rated as long as the sentence remains open. Do not relax the threshold or
customize the decoder according to the movie lines.

<a id="îmbunătățiri-prioritare"></a>
### Priority improvements

1. Acoustically review the four windows with full reference before tuning; the Commons track warns that it
   still misses lines, music and effects. If the published text does not correspond to the auditory, place a
   separate adjudication prior to a correction.
2. Feature where words are lost in the Sherpa incremental windows; banter-ul loses the ending and multiple
   replicas, and the interruption loses almost all of -ul central. Compare decoder/model candidates on
   multi-source development, not after a single film.
3. Keep `UNRESOLVED` voice separation: subtitles do not have IDs speaker. For the requirement to detect a new
   voice, independent acoustic annotation and mocks dedicated to the segmenter's input and output
   shall be provided.
4. Confirm WER results after adjudication with a second engine on the same WAV files and with the same
   normalization; do not compare times in different harnesses.

These results are not holdout V2 and receipts times are rephrase offline burst-fed, not measurement live. New
failures increase evidence about regressions of own names, quick speech and interruptions; does not justify
yet a change of model.

<a id="ami-es2002a--replici-scurte-și-cuvinte-suprapuse"></a>
## AMI ES2002a - short lines and overlapping words

**Owner: ** reference, selection and oracles at Speech Test. Measurement of losses, endpointing and profile
assessment at Speech.

- [x] The manifest and component separate two successive exchanges from the sample with
  four speakers and overlapping. Each replica is rebuilt from ID words from manual annotations.
- [x] Localized omission prior to formatting. PCM joint is identical,
  the actual prefix recovers the first replica, and the suffix alone leaves it absent. Delaying the empty
  reset gives the same gross output in six pairs.
- [ ] Qualifies an acoustic profile with noise, low levels and clean signal.
  Greedy has 7/7 errors on the original. We drink with 2's amplitude and 400–600 ms get 0/7 on short AMI, but
  blink two checks at normal level. The weak Syntel signal and the urgent fast dialog remain FAIL. Ask WER
  strictly, first full replica, full ACK, TXT and READY/STOP budgets on the same cases and on an independent
  set. Repeat series on VM and keep separate starting runs.
- [ ] Qualify the detector for changing speaker to oracle
  runways. Overlaying windows require a separate criterion for the order of lines and the allocation of the
  speaker.

[Corpus, manifest and
limits](../audio/ATF_Speech_Caption_Corpus.md#ami-es2002a--dialog-de-ședință-cu-adnotări-manuale)

<a id="whisper-dialogue-review"></a>
### Dialogue profile and late-reply regression

The optional `Dialogue` profile recovered both closing replies on
`ed-eyes-command`. Strict WER declined from 44.44% in the earlier base-profile
run to 33.33%, above the fixed 20% threshold. The production parser rejected
out-of-range timestamps on `ed-safety-interruption` and `ami-short-handoff`.
The complete AMI handoff met the threshold at 16.67% WER. Broader dialogue
qualification remains open. [Native replay and per-case evidence](../execution/ATF_Speech_Implementation_Journal.md#native-dialogue-replay)

```yaml
testChanges:
  - id: J3-WHISPER-DIALOGUE-EN
    status: ACTIVE
    base: 003adcfabd4ea89760f4eb0cf497741e8159772b
    expires: 2027-01-19
    reason: Verify dialogue VAD arguments, preserve late replies and their offsets, and keep the published caption comparison independent.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=WhisperSettingsTest,WhisperJsonTest,ElephantsDreamDialogueCorpusComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/whisper/WhisperJsonTest.java
      - atf-speech/src/test/java/atf/speech/whisper/WhisperSettingsTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/ElephantsDreamDialogueCorpusComponentTest.java
```
