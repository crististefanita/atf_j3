<a id="atf-speech--costuri-resurse-și-criterii-de-performanță"></a>
# ATF Speech — costs, resources and performance criteria

<a id="pe-scurt"></a>
## In short

Performance is measured along with text fidelity and output auditing. Eight modules, EN/local and preview
240 are retained constraints; Python and physical capture are separate decisions. Neither audio duration
nor fast smoke justify the loss of content or a promise of general latency.

<a id="traseul-actual"></a>
## Current route

| Stage / owner | Existing cost | Measurement limit |
|---|---|---|
| launcher PowerShell | copy source, new Maven repository, build and classpath to each command | does not enter time ASR in the report; there is no prebuilt launcher |
| media / Speech | snapshot, SHA, samples FFmpeg, conversion and verification PCM | the first audio track; without video PTS mapping |
| recognizer / Speech | inspectare/hash, check runtime/ASR/VAD, snapshot, trial version and fresh process | the model is loaded per call; cache OS is not controlled |
| evaluator / Speech | tokenization and two lines of alignment WER | exact fast paths; O(R × H) non-trivial thing, O(H) primitive state; no objects per cell |
| audit / consumer | receipt, artifact hashes, projections and closing HTML | they are not pure time of inference; overlapping intervals do not add up |

The generated profile has 120 s audio, 8,000,000 bytes and timeout 120 s. The Whisper builder allows at
most 1800 s / 64,000,000 bytes and timeout 3600 s. These are current implementation limits, not an
accepted ceiling for the product. WER defaults to 10,000 words per text and 4,000,000 non-trivial cells.
Identical tokens and empty sides do not consume Cartesian alignment; the word limit remains active.
`AlignmentBudget` explicitly allows a higher budget without changing the normalization, tie-break or
quality threshold. Two rows reuse six primitive arrays; tokenization allocations remain real. Try the
equal and modified cases separately.

SHA protects provenance; optimization does not replace them with names, mtimes or an unverified cache.
PCM/replay copies are bounded, but replay in byte array does not represent streaming for arbitrarily long
files.

## Benchmark comparabil

Before running, it fixes the corpus, references, model, quantification, VAD, decoding, number of wires,
competition and host.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Inputs["Pinned protocol"] -->|running| Run["Process or worker"]
    Run -->|measure| Time["Time and latency"]
    Run -->|measure| Memory["Memory and Disc"]
    Run -->|compare| Quality["Quality and refusals"]
    Time -->|correlate| Review["Comparable result"]
    Memory -->|correlate| Review
    Quality -->|admite| Review
```

<details>
<summary><strong>Legend - comparability</strong></summary>

- Measure loading, inference and publication separately. Collect only disjunct intervals and record the status
  of the cache.
- Compare WER, critical errors and borders before interpreting speed. The number of repetitions limits the
  conclusion.
- Archives measurements in TMP. The log notes what was demonstrated for each route.

</details>

<details>
<summary><strong>References - execution and criteria</strong></summary>

- [Jurnalul probelor](../execution/ATF_Speech_Implementation_Journal.md)
- [Streaming decision](ATF_Speech_Streaming_Decision.md)
- [Performance
  feedback](../feedback/ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile)

</details>

| Axis | Ce raportezi |
|---|---|
| Time | Duration of order, build, preparation, load, inference, evaluation, publication, flush. Fresh process or persistent worker. |
| Speed | RTF = audio processing / duration. RTFx is reversed. Includes throughput, first and last text, repetition and p50/p95 when the set allows. |
| Memorie | Peak RSS of the process tree, heap, cumulative allocations, disc and VRAM. |
| Calitate | WER integral, S/D/I, critical errors, insertions on non -speech and omissions at borders. |
| Resistance | Timeout, cancellation, lack of progress, competition, budgets and partial result status. |

The choice of batch/worker/alt engine and a performance ALS remain evaluation criteria.

## Bounded WER evaluation for long replay

The long-replay protocol validates the source WAV hash, acknowledged PCM
hash and sample count against independent full references. The corpus and
replay configuration remain external to the checkout.

Long-file replay uses the explicit bounded-band WER evaluator.
When a full matrix exceeds the existing cell budget, it fits a
diagonal band within that same budget. It accepts the score only
when the edit distance proves that all optimal paths fit inside
the band. The ordinary evaluator keeps its full-matrix budget
contract, and both use the same normalization and tie-break.

The engine opens once and the cases run sequentially. Reported timings
separate engine startup, the complete replay call and the interval
after OPEN. The receipt retains first text, final flush and formatting.
RTF divides the post-OPEN replay time by audio duration. Session
artifact bytes exclude the input snapshot and the Extent report.
The measurements define no latency SLA.

The JSONL revision journal keeps one row per partial. A
prefix-utf16-v1 row reconstructs the full revision from the first
textPrefixUtf16 UTF-16 code units of the preceding text followed by
textSuffix. The first revision starts with an empty previous text.
FINAL retains its full text field. Older snapshot rows retain text
as their complete revision. Sample counts, ordering and emission
timing stay available on each row.

## Long live capture with mocks

LongLiveCaptureComponentTest generates canonical PCM one frame at a time
for 10, 30 and 60 minutes of samples. It verifies the short final frame,
the independent capture and recognizer digests and the order of STOP and
FINAL. Two 30-minute cases inject equal-count PCM substitution and a
STOP transport timeout. Both retain the acknowledged sample count and
reject the final receipt.

CaptureIngressTest also delivers a 30-minute prefix and fills the
32,000-sample queue with whole 2,560-sample frames. The next frame must
fail explicitly with overflow. This tests the existing queue limit
with a deterministic producer and consumer schedule.

The duration labels describe sample counts. The report records accelerated
wall time for regression comparison. Hardware acceptance and acoustic WER
are measured separately.

<a id="ținta-pentru-fișiere-lungi"></a>
## Target for long files

The following route is proposed, not implemented:

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Input["Average and resources"] -->|plan| Plan["Plan de ferestre"]
    Plan -->|size| Windows["Ferestre PCM"]
    Windows -->|reconciliate| Merge["Text and timeline"]
    Merge -->|publish| Output["Audited result"]
```

<details>
<summary><strong>Legend - Proposition for long files</strong></summary>

- The window and competition shall be adapted to the resources, engine and budgets of the operator.
- The incremental reading and reconciliation keep the original words and positions. The pattern persistence
  requires benchmark.
- Cancellation or lack of progress produces diagnosis and explicit partial state.

</details>

<details>
<summary><strong>References - requirements and limits</strong></summary>

- [LONGFILE
  Requirement](../feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar)
- [Repeated cost](../feedback/ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile)
- [WER contract](../../atf-speech/README.md#refuzuri-și-evidence)

</details>

[Long files](../feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar)
· [recurring
cost](../feedback/ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile)
· [contract WER](../../atf-speech/README.md#refuzuri-și-evidence).

## Persistent sherpa smoke

The implemented [prototype](ATF_Speech_Sherpa_Prototype.md) separates loaded
owner readiness, per-session wall time, first non-empty partial, final flush
and formatting. The prepared profile uses CPU/four threads, 160 ms frames,
0.5 s explicit prefix and 0.8 s EOF padding. Padding never enters the source
sample count or audio-duration denominator.

On the observed Windows/VirtualBox host, six paced WAV sessions across the final J8
renderer runs had measured EOF tails of 75.8–187.1 ms under the unchanged 1000 ms
smoke budget. These are six measurements on three
fixtures, not six independent voices, a p95, an isolated-host benchmark or
a production SLA. Accelerated sessions are excluded from these ranges.

Model/hash preparation and cold startup remain outside the paced interval.
The replay clock starts after OPEN and ends after finish returns, including
the ASR receipt write. The engine session clock has a different boundary;
it is not substituted for the replay clock. Finish/formatting are nested
measurements and must not be added to replay time. Report publication and
source-reader close are outside this interval. The three strict synthetic quality cases still fail at WER 0.30
against maximum 0.15, so this latency result does not certify adoption.

The paced media decoder measured 58.1–63.8 ms from verified decoder EOF to
ASR final receipt in the two J8 suite runs. This is a different clock from
the six paced WAV replays and is not pooled with their range. Every paced
media run observed a non-empty partial while the real decoder was alive.
Source hashing/snapshot, FFmpeg version probing, model readiness, original
PTS/live edge, peak RSS and renderer flush remain separate measurements.

Full partial snapshots currently cost proportional to accumulated text on
every revision in JSONL and IPC. The explicit artifact/message budgets stop
oversized sessions; they do not prove scalable long-running throughput.
STREAM-02 must benchmark this cost and introduce reconstructable revisions
or bounded utterance rotation without losing text or audit history.
