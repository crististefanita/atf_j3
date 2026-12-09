# ATF Speech — holdout EN EdAcc V1

<a id="pe-scurt"></a>
## In short

The pilot project fixed 32 human utterances, 16 speakers and three conditions: clean, white-noise 20 dB and 10 dB. The 96 cases are correlated; it does not represent 96 voices. CLEAN means no synthetic noise added; preserves the noise and artifacts of the original call. Priority is general English with non-native speakers and noise. The first run is red: 94/96 clips exceed the original 0.15 threshold. This result blocks adoption of the profile for the declared scope.

[EdAcc](https://groups.inf.ed.ac.uk/edacc/) provides natural conversations in virtual calls, language metadata and professional references. [Hugging Face cast](https://huggingface.co/datasets/edinburghcstr/edacc/tree/d9ae7bd344f0562b766ec93ee5ce8f2f9568ce66) is fixed at the revision below. J3 policy preserves punctuation, hesitations, and reference tags. The score is not directly comparable to the leaderboard EdAcc.

Attribution: Ramon Sanabria, Nikolay Bogoychev, Nina Markl, Andrea Carmantini, Ondřej Klejch and Peter Bell, EdAcc (2023). white-noise derivatives retain source attribution and license; the pins record the transformation.

<a id="autoritatea-înghețată"></a>
## Frozen authority

| Element | Contract V1 |
|---|---|
| Dataset / split | edinburghcstr/edacc / test |
| Revizie | d9ae7bd344f0562b766ec93ee5ce8f2f9568ce66 |
| Selection SHA-256 | 614273f2a296357235236ae897a38e1e5f0339cb239246da0c9b5e2122d6652d |
| SHA-256 audio manifest | 693ab44683da3c7c714e3270384ebe14d465c307aae938deb8306a1457c16bd2 |
| Model | Kroko EN 2025-08-06, sherpa-onnx 1.13.5, RECOGNIZER_NATIVE |
| Prag | maximum 0.15 per clip and micro-WER; without compensating a FAIL clip through the aggregate |
| Normalizare | EN_CASE_WHITESPACE_NFC_V1, unchanged |
| Rights | CC-BY-SA 4.0, according to the card; attribution and provenance of derivatives are preserved |
| Training overlap | unknown; held-out for the project, no proof train-disjoint against Kroko |

[The selection](../../atf-test-speech/src/test/resources/holdout/edacc-en-v1.json) and [pinurile](../../atf-test-speech/src/test/resources/holdout/edacc-en-v1-pins.json) remain in test resources; audio is external. Not downloaded from Maven or default tests.

Selection preceded inference: pool of 1,600 lines, 12–40 original words, deterministic SHA-256 ranking in fixed layers, two utterances per speaker. Seed is in the manifest. There are 12 speakers with L1 other than English, 11 L1 families, and four English-L1 controls; metadata has eight female and eight male. L1 is not an individual measure of proficiency. The selection was frozen before listening or calculating WER.

<a id="pregătire-și-evaluare"></a>
## Preparation and assessment

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Source["EdAcc fixat"] -->|check the SHA| Clean["PCM integral"]
    Clean -->|seed + SNR| Noise["Related conditions"]
    Noise -->|check manifest| Native["Sherpa real"]
    Clean -->|human reference| Evaluation["Unique rating"]
    Native -->|full text| Evaluation
    Evaluation -->|S / D / I| Totals["Micro-WER exact"]
    Evaluation -->|existing verdict| Report["Audit J10"]
    Totals -->|derivative evidence| Report
```

<details>
<summary><strong>Caption — owners and independence</strong></summary>

- Speech holds pure evaluation and sum with valid denominator; does not average clip percentages.
- Test Speech owns selection, oracles, deterministic augmentation, and pins. FFmpeg normalizes the entire file, without cropping or artificially capping the clip.
- Stationary uniform noise uses fixed seed and common gain for headroom; SNR achieved after quantization should be within ±0.05 dB. Gain does not change report semnal/zgomot.
- Main consumer projects provenance and totals; summary declares derivation, no new inference or invented transcript comparison.
- J0 owns the renderer. Samples J3 on J9 and J10 verify preview 240 and full text access; ASR support remains separate from the renderer.

</details>

`CorpusWordErrorRate` sums S/D/I and reference words into exact long counters with overflow denied. Empty-reference remains undefined; silent inserts are separated. WER on corpus uses sum of errors / sum of words; conditions and L1/population groups remain separate. `ALL` explicitly tags related variants.

<a id="prima-rulare-și-limite"></a>
## First run and limits

| Condition | Cazuri | Reference words | S / D / I | Micro-WER |
|---|---:|---:|---|---:|
| CLEAN | 32 | 785 | 167 / 129 / 84 | 48,41% |
| WHITE_SNR20 | 32 | 785 | 176 / 130 / 84 | 49,68% |
| WHITE_SNR10 | 32 | 785 | 184 / 151 / 84 | 53,38% |
| ALL, corelat | 96 | 2355 | 527 / 410 / 252 | 50,49% |

All 96 entries reached evaluation, excluding ERROR/SKIP; two passed. Summary FAIL keeps individual failures. The first suite had three components and 97 native/derivate scenarios: 100 total, 95 FAIL. The current suite adds two cadence samples; repeating the same entries validates integrarea/randarea, does not constitute a second blind holdout.

The two paced replay-uris previously fixed have text raw/final and frames identical to the paced ones. Does not certify all 96 cases or p95. At `edacc-06607`, around 42 seconds, there is much more recognized text than the 32 words of the reference. Time alignment and scope per speaker require human audit against original source; we do not assign the entire excess to the recognizer before verification. We are not removing the case and rewriting it expected after ASR. WER can exceed 100% by inserts; we don't artificially limit it to 1.

The set is a layered pilot of adult calls with stationary synthetic noise. Does not certify music, copies, physical devices, hours of audio, journaling or purchase YouTube/Teams. The threshold remains unchanged even when verbatim/punctuation differences are diagnostically reported.

<a id="lansare-reproductibilă"></a>
## Reproducible release

PowerShell 7, Java 21 and Maven are existing prerequisites. Explicitly prepare external profiles via [tools](../../tools/speech/README.md); build launchers have their own checkout and Maven TMP cache. Choose a new corpus for preparation:

```powershell
.\tools\speech\Invoke-SpeechHoldout.ps1 -PrepareCorpus -PrepareOnly `
  -MediaConfiguration C:\ATF-runtime\media.yaml `
  -CorpusDirectory C:\ATF-data\edacc-en-v1

.\tools\speech\Invoke-SpeechHoldout.ps1 `
  -SherpaConfiguration C:\ATF-runtime\sherpa.yaml `
  -CorpusDirectory C:\ATF-data\edacc-en-v1 -Renderer BOTH
```

With `-SourceCache C:\ATF-cache\edacc-source`, the original 32 WAV files are read and verified only; missing/corrupted cache refuses without network fallback. Without cache, explicit preparation resumes metadata viewer, checks the revision, transcript, metadata and pinned bytes. If the upstream changes the serialization, the operation refuses; does not automatically accept new hashes.

The runner lists the absolute paths to corpus, logs, HTML, and summary; try both renders even if the first quality gate is red. Exit 1 remains mandatory when quality fails. IntelliJ can launch `SpeechHoldoutSuite` with the same opt-ins from [consumer](../../atf-test-speech/README.md). There is no default microphone or pattern installation.

<a id="regula-incrementului-următor"></a>
## The next increment rule

V1 was seen. For the modelului/parametrilor selection we use separate development speakers; then we fix V2 blind before inference, after independent audio–reference audit. V1 becomes regression. No retrospective filtering, reference repair via ASR or threshold relaxation. [CORPUS-01](../feedback/ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) retains the remaining criteria.

<a id="audit-ulterior-fără-rescriere-v1"></a>
## Subsequent audit without rewriting V1

[STM/PCM audit and disjoint study](../assessment/ATF_Speech_Reference_Study.md) retains the entire V1. Case 06607 is semantically unconfirmed, with the original range upstream; is not used for parameter selection. The JFK control is separately referenced and does not retrospectively supersede the case. Development and V2 have other conversations.
