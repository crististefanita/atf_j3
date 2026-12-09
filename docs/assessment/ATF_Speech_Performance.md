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
| audit / consumer | receipt, artifact hash-uri, projections and closing HTML | they are not pure time of inference; overlapping intervals do not add up |

The generated profile has 120 s audio, 8,000,000 bytes and timeout 120 s. The Whisper builder allows at
most 1800 s / 64,000,000 bytes and timeout 3600 s. These are current implementation limits, not an
accepted ceiling for the product. WER defaults to 10,000 words per text and 4,000,000 non-trivial cells.
Identical tokens and empty sides do not consume Cartesian alignment; the word limit remains active.
`AlignmentBudget` explicitly allows a higher budget without changing the normalization, tie-break or
quality threshold. Two rows reuse six array-uri primitives; tokenization allocations remain real. Try the
equal and modified cases separately.

SHA protects provenance; optimization does not replace them with names, mtimes or an unverified cache.
PCM/replay copies are bounded, but replay in byte array does not represent streaming for arbitrarily long
files.

## Benchmark comparabil

A benchmark fixes the corpus, references, model, quantization, VAD, decoding, threads/concurrency and host
before running. Report separately:

- command time end-to-end, bootstrap/build, prepare, load, infer, evaluate, publish, and flush; only
  disjoint intervals are additive;
- fresh process, persistent worker and cache OS state, without automatically calling each new process a
  cold host;
- WER integral, S/D/I, critical errors, insertions on non-speech and border omissions, before comparing
  speed;
- RTF = processing time / audio duration; RTFx is explicitly labeled reverse;
- throughput, latency primului/finalului of text, number of cases/repetitions and p50/p95 when the set
  allows their interpretation;
- peak RSS of the process tree, heap, cumulative allocations, disk and VRAM if any; allocated bytes do not
  represent peak RSS;
- timeout, cancel, no progress, concurrency, and effective operator limits, with partial result distinct
  from full.

There is no SLA or proven winner batch/worker/alt engine yet. The results of a run remain in the TMP and
log; this document holds the methodology.

<a id="ținta-pentru-fișiere-lungi"></a>
## Target for long files

The following route is proposed, not implemented:

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Probe["Media + resources"] -->|plan| Plan["Plan typed"]
    Plan -->|dimension| Windows["Ferestre bounded"]
    Windows -->|reconcile| Merge["TexText + timeline
    Merge -->|public| Output["RAudited result]
```

<details>
<summary><strong>Caption — Window Boundary and Continuity</strong></summary>

- Total duration is not an arbitrary reason for refusal; the window and competition adapt to the
  operator's explicit resources, engine and budgets.
- Incremental reading avoids loading the entire clip onto the heap. Overlap, VAD and the merge retain the
  words and index of the original samples.
- The persistent model is justified by the benchmark; a new worker class does not prove a benefit by
  itself and does not impose Python.
- An impossible plan, cancel or lack of progress produce diagnosis and explicit partial status; a prefix
  is ​​not published as a complete transcript.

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
