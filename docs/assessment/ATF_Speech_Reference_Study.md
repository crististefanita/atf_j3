<a id="atf-speech--auditul-referințelor-și-study-en-disjunct"></a>
# ATF Speech — reference audit and study EN disjoint

<a id="pe-scurt"></a>
## In short

V1 remains frozen regression: 94/96 strict comparisons FAIL. The new audit accurately reproduces the
results and verifies the carriage of all 96 entries. All 32 references have unique counterpart in original
STM, segments and utt2spk. This is structural verification, without human listening attestation. It does
not prove that each interval is fully semantically transcribed upstream.

Development and V2 have other conversations than V1 and have no common conversations with each other. No
model received V2 in this increment. There is no accepted candidate for General Conversational English;
the threshold remains 0.15.

<a id="autoritate-și-limitele-auditului-v1"></a>
## Audit Authority and Limits V1

[EdAcc original distribution](https://doi.org/10.7488/ds/7914) publishes recordings, text, ranges and
speaker bindings separately. I only extracted the test metadata from the first 8 MiB of the archive,
printr-o request HTTP Range, without downloading the approximately 5.5 GiB archive. Hash are fixed in
[local authority](../../atf-test-speech/src/test/resources/study/edacc-original-authority.json).

| Level verified | Result | What does not certify |
|---|---|---|
| Text + speaker + interval original | 32/32 unique correspondences; NFC/case for identity only | intelligibility, acoustic scope or correctness of each annotation |
| Duration PCM | each interval corresponds within the limit of a resampled sample | the existence of all words in the source |
| Archived native receipt | 96/96 WAV payload → PCM native, hashes, sample counts, transcripts and WER reproduced | new inference or repeated stability |
| Strict Verdict V1 | 94 FAILs kept; two original PASS | automatic separation of all oracle errors from ASR ones |

At edacc-06607, the original STM also declares 1181.95–1223.87 s and the same 32-word reference. The
suspicion is not explained by another duration introduced by J3. Independent listening of the entire
interval and scope interlocutors remain open. We do not remove it, cut audio, or rewrite expected by
assumption ASR. Inserts can produce WER over 100%.

[The upstream
protocol](https://datashare.ed.ac.uk/server/api/core/bitstreams/23371402-f1d6-46f3-b5d8-9104f207f83a/content)
has its own rules for sounds, hesitations and overlaps. J3 retains existing strict policy, including
referral tokens; the results are not an official EdAcc score. The difference does not justify changing the
threshold or hiding tokens in gates. We do not confuse L1 metadata with individual English level.

<a id="selecția-preregistrată"></a>
## Pre-recorded selection

[Planul](../../atf-test-speech/src/test/resources/study/edacc-study-v2.json) and
[pinurile](../../atf-test-speech/src/test/resources/study/edacc-study-v2-pins.json) are in the test resources;
the 84 WAV files are external. Selection was made from 5,900 available metadata lines, before new
audio/inference, by SHA-ranking in the declared roster, with 12 -40 words per source.

| Partition | Sources | Speeches | Conversations | Related conditions |
|---|---:|---:|---:|---:|
| DEVELOPMENT | 16 | 8 | 4 | 48 |
| BLIND_V2 | 12 | 12 | 6 | 36 |

V2 has nine voices with L1 non-English and three English-L1, six L1 non-English families, five female and
seven male in metadata. It's a small adult conversation pilot, not a population estimate. Development and
V2 use disjoint subsets of split EdAcc test; they are not renamed as split upstream validation. Overlap
model drive remains unknown.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Original["STM and intervals"] -->|reconciliate| V1["V1 frozen"]
    Dev["Development disjunct"] -->|fix| Candidate["Candidate and evidence"]
    Review["Review acustic"] -->|sign| Gate{"Binding V2 valid?"}
    Candidate -->|provide hash| Gate
    Gate -->|valid| V2["Assessment of V2"]
    Gate -->|incomplet| Closed["V2 remains blind"]
```

<details>
<summary><strong>Legend - transition to blind evaluation</strong></summary>

- Isolation uses complete conversation, including the other interlocutor and P0/P1/P2 parts.
- The reviewer listens without the ASR hypothesis. A UNREVIEWED template leaves -ul cooking closed.
- Releases -ul link selection, pins, profile and development evidence. Gate checks binding-ul. The quality
  is measured at running.
- After first evaluation, V2 becomes seen set. Another tuning cycle requires development and a subsequent
  blind version.

</details>

<details>
<summary><strong>Reference - authority, plan and gate</strong></summary>

- [Original
  authority](../../atf-test-speech/src/test/java/atf/speech/tests/holdout/reference/OriginalReferenceAuthority.java)
- [Frozen study](../../atf-test-speech/src/test/java/atf/speech/tests/holdout/study/FrozenStudy.java)
- [Gate blind](../../atf-test-speech/src/test/java/atf/speech/tests/holdout/BlindStudyGate.java)

</details>

<a id="experimentul-eof-pe-development"></a>
## The EOF experiment on development

The Kroko pinned encoder declares decode_chunk_len=128 and T=141. The profile used had EOF 12,800
samples. Three values ​​were pre-registered, with the same models, audio, references, threads, decoding
and deadlines. The third value was corrected to the existing configurable maximum of 32,000 before
inference; the amendment and the first manifest are kept in the external journal.

| EOF | Full ratings | Micro-WER strict | Interpretare |
|---|---:|---:|---|
| 0,8 s / 12.800 | 48/48 | 45,64% | 48 quality FAIL; summary FAIL suplimentar |
| 1,6 s / 25.600 | 48/48 | 45,80% | 48 quality FAIL; more words does not mean less errors |
| 2,0 s / 32.000 | 22/48 | ineligible for full comparison | exchange deadline, then invalid owner; 26 ratings missing |

The geometric hypothesis is not a proven quality fix. We do not promote the 1.6s padding and do not select
the 2s variant after the partial rate. There is no automatic retry, timeout increase, new model or Python
introduced from this experiment. The next candidate must be compared on development, with audited oracles,
completeness and declared resources, before consuming V2.

<a id="calibrare-publică-librispeech"></a>
## LibriSpeech Public Calibration

For an English control with an independent transcript, we pinned revision 71cacbfb7e2354c4226d01e70d77d5fca3d04ba1 of the
[LibriSpeech mirror](https://huggingface.co/datasets/openslr/librispeech_asr/commit/71cacbfb7e2354c4226d01e70d77d5fca3d04ba1).
[OpenSLR SLR12](https://www.openslr.org/12/) specifies CC BY 4.0. Before inference, deterministic selection chose the first eligible row of 10–35 words for three speaker IDs per validation split. The manifest records assignment and original FLAC checksums. The repository keeps six derived 16 kHz mono PCM16 files under 1 MB. This is a development control.

| Partition | Utterances | Reference words | S/D/I | Strict WER | Per-utterance threshold | Result |
|---|---:|---:|---:|---:|---:|---|
| clean/validation | 3 | 75 | 3/0/0 | 4,00% | 15% | 3/3 PASS |
| other/validation | 3 | 69 | 8/0/0 | 11,59% | 15% | 3/3 PASS |
| total | 6 | 144 | 11/0/0 | 7,64% | 15% per utterance | 6/6 PASS |

The diagnostic breakdown of those 11 substitutions is clean: 3 final punctuation / 0 lexical; other: 4 final
punctuation / 4 lexical. Classification does not change score and is not used as an alternative threshold.

Replay Use Sherpa ONNX WebAssembly 1.13.5 and zipformer model-en-2023-06-21. receipts correspond to
hashes and sample count; timeline-ul incremental e monoton, the TXT complete fillets and STOP sub 5 s. These
are local files already loaded, not measuring by microfon/live sau SLA. Extent publish six individual
assessments and aggregated reconciliation; ceiling remains 0,15 per utterance.

All 11 substitutions remain in the canonical EN_CASE_WHITESPACE_NFC_V1 score. Seven coincide with
the final missing point of public reference, and four remain lexical. We have not relaxed normalization,
threshold or verdict. A separate lexical diagnosis can guide future triage, but does not replace WER strict.
other is spoken read, not proof of noise or non speakers-nativiThe small result does not cancel those. 4
failures on TOS dialogue, 94/96 failures EdAcc V1 or requirement V2 Blind; model not adjusted on this sample.
Independent control `jfk-en` uses the existing pinned source and reference, the strict 0,15 threshold, and a separate
assertion for the last token. The first selection has 3/3 PASS in each renderer; reconciliated reverification
Extent has two PASS and a TIMEOUT startup without acoustic evaluation for that call. It is not a selected
fragment of EdAcc We do not block development on a user attestation for uncertain cases.

<a id="coverage-și-rapoarte"></a>
## Coverage and reports

`SpeechCorpusCoverage` belongs to main Test Speech. Expected/evaluated/missing are separated from WER and the
verdict. A partial summary shows INCOMPLETE; the sum must correspond to the evaluated number. The legacy
caller without expected gets UNKNOWN, without invented completeness. V1 and study use overload typed. JSON
full and condition panels remain distinct from preview 240. `corpus-summary.json` retains existing group
format; typed complement is in report fields and in `acceptance-observation.json`. "Complete corpus summary"
means payload in full, including when the assessment is INCOMPLETE; the verdict and the 26 absences remain
explicit.

`SpeechReferenceAuditComponentTest` has three scenarios and compares the archived native evidence with the
original authority; PASS stands for reconciliation, not acoustic quality. Attach the copy of the actual
inventory read, with all references and assumptions in full, plus the V1 selection/pins.
`recordSupportingArtifact` in the consumer adapter binds URI/SHA without fabricating result or verdict ASR; J0
still applies the policy of randare/embedding. Thus preview 240 of a comparison is not the only evidence
available. `SpeechStudyContractComponentTest` checks the two arrays without ASR. `SpeechStudyAuditSuite`
aggregates them into five scenarios. `SpeechStudyE2eTest` performs inference only with opt-in, and
`SpeechStudySuite` composes the component and E2E. Any clip and micro-WER stay at max 0.15; comparisons are
collapsible.

<a id="pregătire-și-review-independent"></a>
## Independent preparation and review

```powershell
.\tools\speech\Prepare-SpeechStudy.ps1 `
  -Destination C:\ATF-data\edacc-study-v2 `
  -MediaConfiguration C:\ATF-runtime\media.yaml `
  -SourceCache C:\ATF-cache\study-source `
  -ReviewDirectory C:\ATF-review\v2
```

The optional Cache contains the 28 originals as the id.wav and is read-only. A missing/corrupt file
refuses before the build; does not produce network fallback. No cache, explicit prep checks row/revision
and hashes. Rate limiting stops the operation; does not launch continuous polling. Models and device are
not turned on. Build and repository Maven have their own TMP, seven modules + binary Core.

The review pack copies the full sources and displays the audio, reference, interval and hash, without
autoplay or guesses ASR. `review-template.json` has empty reviewer, independentFromAsr=false and all
verdicts UNREVIEWED. Listening and any APPROVED_EXACT are explicit endorsements by the reviewer. Any
abnormality keeps V2 closed; data correction requires a new version.

For V1, the entry point test-only `StudyReviewPackage` additionally accepts the arguments V1 and the
original directory STM/segments/utt2spk. It is not the operational transcription command and does not
modify V1.

<a id="rulare-explicită-din-stage"></a>
## Explicit run from stage

Use `-Dtest=SpeechStudyAuditSuite`, with atf.speech.study=true, atf.speech.study.directory,
atf.speech.reference.audit=true, atf.speech.reference.original, atf.speech.reference.saved, and
atf.speech.holdout.directory to audit the five scenarios without ASR. The renderer and external directory
are chosen via the existing Speech properties.

E2E additionally requires atf.speech.sherpa=true, sherpa pinned profile,
atf.speech.study.partition=DEVELOPMENT and an explicit candidate ID from the plan. BLIND_V2 first requires
candidate.release and reference.review; their absence or drift refuse before the creation of engine. The
default run does not download audio, does not run V2, and does not turn on the microphone.

The full names of the V2 properties are `atf.speech.study.candidate.release` and
`atf.speech.study.reference.review`. The JFK control is selected separately with
`-Dtest=SpeechReferenceControlComponentTest`, `atf.speech.sherpa=true`,
`atf.speech.reference.control=true` and `atf.speech.reference.control.profiles`, the directory of the
three profiles `sherpa-BASELINE.yaml`, `sherpa-WINDOW_COVERED.yaml`, `sherpa-MAXIMUM_SUPPORTED.yaml`.
These external profiles keep the same six hashes and budgets; only the EOF differs.

<a id="checkpoint-verificat-și-limite"></a>
## Checkpoint checked and limits

| Sample | Proven result | Scope |
|---|---|---|
| Final technical gate | 93 PASS: 26 unity + 67 governance | without ASR or default device |
| Final audit suite | 5 PASS in each renderer | 96 receipts V1, 84 study variants; zero inferences V2 |
| Initial JFK control | 3 PASS in each renderer | threshold 0.15 and independent end |
| Control JFK reconciliat | Extent: 2 PASS + 1 startup ERROR; fallback: 3 PASS | startup remains unstable; no hidden retry |
| Witness E2E development | 1 quality FAIL in each renderer, WER 35% | 105,760 samples delivered, zero ERROR/SKIP/container failure |
| Portable training | 84 variants, manifest byte-identic; three preflight refusals | no ASR, crop, overwrite or network fallback |

The default full attempt stopped in `NativeProcessTest` with four FAILs and one ERROR; the unmodified class
passed separately 14/14. The final technical Gate is an explicit selection, not a fully declared green
reactor. These differences and startup Sherpa have criterion in [feedback
engine](../feedback/ATF_Speech_Engine_Feedback.md#checkpoint-proces--rezultat-complet-și-rezultat-izolat).
Runs/repeats overlap; the numbers in the table not add up as single coverage.

[Feedback left](../feedback/ATF_Speech_Quality_Feedback.md) · [V1 and original
results](../audio/ATF_Speech_Holdout.md) · [Diary](../execution/ATF_Speech_Implementation_Journal.md).
