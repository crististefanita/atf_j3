# Transcript quality and performance

Acoustic acceptance compares what the engine recognized with independently prepared English reference text. The identity of the audio window, the engine profile and the scoring rules make that comparison reproducible.

<a id="wer"></a>

## From reference to WER

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Audio["Identified audio window"] -->|run a pinned profile| Output["Complete hypothesis"]
    Reference["Independent reference"] -->|normalize and tokenize| Score["Alignment and WER"]
    Output -->|same scoring rules| Score
    Score -->|compare with declared limits| Result["Acceptance decision"]
```

<details>
<summary><strong>Legend — what correctness is measured against</strong></summary>

- The reference is prepared independently of the hypothesis. Match both to the same audio window before alignment.
- WER uses the complete normalized word sequences. Keep S, D, I and the number of reference words alongside the score.
- Silence and false speech have separate controls. For an empty reference, inspect the dedicated silence decision.

</details>

<details>
<summary><strong>References — implementation and contracts</strong></summary>

- [Word alignment](../../atf-speech/src/main/java/atf/speech/quality/WordErrorRate.java)
- [Transcript assessment](../../atf-speech/src/main/java/atf/speech/quality/TranscriptAssessment.java)
- [Dialogue corpus](../ATF_Speech_Caption_Corpus.md)

</details>

`WER = (S + D + I) / N` where S is substitutions, D deletions, I insertions and N reference words. For an aggregate corpus score, use the total edit counts divided by the total reference word count. [Corpus aggregation](../../atf-speech/src/main/java/atf/speech/quality/CorpusWordErrorRate.java)

| Observation | Interpretation |
| --- | --- |
| Punctuation or case differs | Inspect readability and formatting separately from normalized word error. |
| Caption and spoken words differ | Audit transcript source, timing and disputed windows before drawing a conclusion. |
| Final output drops a visible partial | Retain the revision sequence, terminal text and export. Verify both lifecycle and quality. |
| Silence or noise produces words | Inspect silence and false-speech assertions with the declared audio window. |

<a id="corpus"></a>

## Corpora and evidence boundaries

| Evidence | Scope | Reference |
| --- | --- | --- |
| Six-file Whisper VAD smoke | Initial controlled EN scenarios, including speech, silence and noise. | [Testing guide](../ATF_Speech_Testing.md) |
| Aligned public dialogue | Declared windows, captions or other references, exclusions, engine profile and run-specific WER. | [Corpus atlas](../ATF_Speech_Caption_Corpus.md) |
| EdAcc V1 | The initial holdout showed 94/96 clip failures. Keep those results tied to that profile and protocol. | [Holdout](../ATF_Speech_Holdout.md) |
| Reference audit and blind V2 | Treat reference audits and tuning as development evidence. Protected V2 evidence is a separate qualification step. | [Reference study](../ATF_Speech_Reference_Study.md) |

Preserve the audio and reference identity, window, inclusion rule, original hypothesis, profile and threshold when reporting results. Keep evidence for refusals and excluded windows with their rationale.

<a id="performance"></a>

## Compare performance on equivalent work

- Report preparation, model startup and inference separately from publication and report close. The operational elapsed time serves a different question from recognizer throughput.
- Derive audio duration from frames. Name which measured time enters the real-time factor, then divide that time by the audio duration.
- For streaming, retain partial and final latency, continuity and queue evidence. An offline throughput result alone cannot establish live behavior.
- Keep audio, reference, thresholds and execution environment comparable across profiles. Treat long-file limits and profile changes as separate acceptance questions.

[Measurement and budgets](../ATF_Speech_Performance.md) · [Assessment](../ATF_Speech_Assessment.md) · [Open quality feedback](../feedback/ATF_Speech_Quality_Feedback.md)

[Handbook](../README.md) · [Project overview](../../README.md)
