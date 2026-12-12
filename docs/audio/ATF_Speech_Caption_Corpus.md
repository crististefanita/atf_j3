<a id="speech-lab--clipuri-scurte-cu-subtitrări-independente"></a>
# Speech Lab — short clips with independent subtitles

<a id="pe-scurt"></a>
## In short

We use full lines from public films for reproducible samples. Subtitling is a source independent of J3; we
do not automatically assume that it is verbatim or that its tenses perfectly delimit the sound. The
collection is development, separate from blind V2 and physical microphone acceptance.

| Source | Access to reference | Current use |
|---|---|---|
| [Sintel, Blender, 14:48](https://www.youtube.com/watch?v=eRsGyueVLvQ) | Attached transcript accessed in Browser MCP; [MDN](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Audio_and_video_delivery/Adding_captions_and_subtitles_to_HTML5_video) publishes a two minute fragment and WebVTT EN | Three EN windows fastened before inference; video and WAV in external collection |
| [Sintel — full film](https://durian.blender.org/download/) | [Official English SRT](https://durian.blender.org/wp-content/content/subtitles/sintel_en.srt) and independently revising transcript fixed | Two new windows with long break, ellipse and textual roles; WAV files under 1 MB |
| [Tears of Steel](https://mango.blender.org/about/) | [Film and SRT EN published by Blender](https://mango.blender.org/download/) | Five windows EN pinned; WER WASM separately measured without blind calibration |
| [Cosmos Laundromat — First Cycle](https://commons.wikimedia.org/wiki/File:Cosmos_Laundromat_-_First_Cycle_-_Official_Blender_Foundation_release.webm) | [English subtitles published on Wikimedia Commons](https://commons.wikimedia.org/wiki/TimedText:Cosmos_Laundromat_-_First_Cycle_-_Official_Blender_Foundation_release.webm.en.srt) | A complete dialogue with roles `[man]` / `[sheep]`; corpus development and WER strict FAIL |
| [Elephants Dream](https://orange.blender.org/download/) | [EN track published on Wikimedia Commons](https://commons.wikimedia.org/wiki/TimedText:Elephants_Dream(HQ).webm.en.srt) | Four windows pinned with ellipse, controls and interruptions; speaker IDs unresolved |
| Sprite Fright | [EN track with revision fixed](../../atf-test-speech/src/test/resources/captions/sprite-fright-en-source.srt) | Five development windows with quick dialogue, interruptions and a score-free ellipse |

Only EN sources now enter calibration; RO request and language selector are suspended. Films without
dialogue are not positive proofs of recognition. Automated tracks, translations, and demo subtitles
unrelated to dialogue are not oracles of quality. For RO, an RO recognizer must first be qualified; the
currently published web profile is EN.

<a id="ownership-și-pașii-verificării"></a>
## Ownership and verification steps

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Source["Film and subtitles"] -->|fix| Pin["URI, SHA, interval"]
    Pin -->|select| Cues["Complete cues"]
    Pin -->|extracts| Audio["Pinned PCM"]
    Audio -->|transcribe| Wasm["Worker Web"]
    Wasm -->|produce| Receipt["STOP and TXT"]
    Cues -->|reference| WER["WER and Extent"]
    Receipt -->|transcript| WER
```

<details>
<summary><strong>Legend - reference, audio and result</strong></summary>

- The manifest fixes subtitles, windows, hashes and PCM. The component checks integrity without pattern.
- Replay uses actual WebAssembly. His times measure accelerated local processing.
- With the incomplete -urile remains in the corpus as border samples. WER requires a window with full
  reference.
- Independent subtitles provide the development reference. The review audio and speaker tags have separate
  evidence.

</details>

<details>
<summary><strong>Reference - selection and evaluation</strong></summary>

- [Subtitles by Red Bee Media
  Ltd](../../atf-test-speech/src/test/java/atf/speech/tests/support/captions/CaptionTrack.java)
- [Dialogue suite](../../atf-test-speech/src/test/java/atf/speech/tests/suites/FilmDialogueComponentSuite.java)
- [Assessment of
  receivers](../../atf-test-speech/src/test/java/atf/speech/tests/component/evidence/FilmDialogueInferenceEvidenceComponentTest.java)

</details>

<a id="colecția-sintel"></a>
## Sintel Collection

[Manifestul](../../atf-test-speech/src/test/resources/captions/sintel-smoke.json) captures three windows
from the MDN fragment: 18.400–27.200 s, 28.600–37.600 s, and 38.100–61.950 s. Times are of the two-minute
file, not the full YouTube movie. No assumed offset is applied between them. Video source is fixed to
commit and SHA; WAV are fixed on approved FFmpeg. Changing the binary requires an explicit training
requalification.

Line `[Test]`, comments NOTE and markup are not treated as speech. We do not cut the text to 240 before
evaluation. WER normalization remains NFC, lowercase and spaces; punctuation and diacritics remain
significant. The development threshold remains 0.20, including the failing cases.

Offline Rerulation in 18 November used Sherpa WASM pinned and the same windows selected prior to evaluation:

| Sintel Window | WER strict | S/D/I | STOP local |
|---|---:|---:|---:|
| A | 0/12 · 0% PASS | 0/0/0 | 172 ms |
| B | 3/17 · 17,65% PASS | 3/0/0 | 150 ms |
| C | 12/29 · 41,38% FAIL | 8/2/2 | 177 ms |

### Sintel C context comparison — 18 November

The manifest shall retain case C and define separately `sintel-c-context`: 35,800–67,500 ms, complete cues 5–12,
31,7 s PCM16 mono 16 kHz, 507,200 frames and SHA-256
`a644f44a4c08e8c19487b21aa6d5f58f9890865d2ff3f8e2600cd42f0dbb50ae`. C-ul initial is 38,100–61,950 ms and
select coups 6–11; are 400 ms before the first cue and 200 ms after last. The context starts exactly after
cue 4 and was fixed before the indifference.

| Comparison | Reference | S/D/I | WER strict | Threshold |
|---|---:|---:|---:|---:|
| C original | cues 6–11 · 29 words | 8/2/2 | 12/29 · 41,38% FAIL | 0,20 |
| Context, designed on the same 6–11 couplings | 29 words | 7/0/2 | 9/29 · 31,03% FAIL | 0,20 |
| Full context, cues 5–12 | 41 words | 7/0/2 | 9/41 · 21,95% FAIL | 0,20 |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Media["Sintel + WebVTT"] -->|cues 6–11| Original["C original"]
    Media -->|cues 5–12| Context["C with context"]
    Original -->|replay| Worker["Same WASM"]
    Context -->|replay| Worker
    Worker -->|transcript| WER["WER complet"]
    Worker -->|projection| Diagnostic["Cues 6–11"]
```

<details>
<summary><strong>Legend - context comparison</strong></summary>

- The original C and C with context use the same bundle. WER fully keeps the reference of each window.
- The limited projection on the 6–11 cues estimates the effect of the context. The table keeps the complete
  result separately.

</details>

<details>
<summary><strong>Reference - authority A/B</strong></summary>

- [Manifestul Sintel](../../atf-test-speech/src/test/resources/captions/sintel-smoke.json)
- [Reference
  verification](../../atf-test-speech/src/test/java/atf/speech/tests/component/evidence/CaptionReferenceComponentTest.java)

</details>

The two replicas on the same bundle produced the same transcript, all of the 507,200 frames being confirmed.
The context completely retrieves `lone hunter` and adjacent replicas; on C-ul the common errors decrease by
three. The complete transcript still exceeds the ceiling with an edit. WER designed on 6–11 cues and does not
explicitly replace the adjacent 5 and 12 lines after published; it is not aligned with the Word-level and does
not replace the complete 9/41 scores.

The first test at 35,500 ms was rejected: it started with 300 ms before the end of the cue 4 And cut it.
Component keeps rejection as regression. For this invalid start, the fast seek produced SHA-256
`023dcf63b43f5b1c010867b54e384cf21c24ab18b3859b9b962c559cc96a8c1b`, and the precise seek produced
`90ae181f87e90eb53bfefdddb3f9a3f94978a0737bf12c18d57bcf120ebf1d7b`; no result from that window enters WER
for the current evaluation. The valid context starting at 35,800 ms uses precise seeking and the hash
`a644f44a4c08e8c19487b21aa6d5f58f9890865d2ff3f8e2600cd42f0dbb50ae`. The threshold of 0,20 and the original case C
remains unchanged.

STOP/inference measures local accelerated replica, not microphone latency. Captions are published
independently of J3, but do not guarantee every word heard; scores remain calibrations on subtitles, not
acoustic truth 100%.

<a id="pauze-și-punctuație"></a>
## Pauses and punctuation

The component keeps gap of cue VTT as timeline metadata: 1300ms in A, 300/450ms in B, and
400/1200/500/1200/2850ms in C. These are not silent measures. The median RMS PCM over 10 ms windows of these
intervals was between 0.00071 and 0.00290. Music and approximate subtitle timings prevent those values from being
converted from being converted to a VAD threshold.

The formatter adds a period only when the full text does not already contain an end sign or a continuation
sign. Keeps `…`, `...`, comma, semicolon, colon, and dash. Don't infer these signs just from the duration
of a pause. Each revision binds the text to position PCM of the confirmed block when the worker
published the revision. This is block-level timing. Processing latency remains separate.

An experiment with the official Sherpa punctuation pattern on A/B/C changed WER strictly per fragments
from 0/12, 3/17, 12/29 to 0/12, 2/17, 12/29 when receiving endpoint segments. On the entire transcript
already scored it produced duplications; it is not integrated. A single error reduction does not justify
the additional runtime before a wider comparison on EN films.

<a id="fragmente-de-dialog-cu-rezultat-așteptat"></a>
### Expected dialogue fragments

The mock tests isolate **formatting** from ASR. TOS cues 2–3 check the continuation after `;` and `...`, 5–6
keeps the interruption `by-` / `it's...` and the continuation of `...alright! Fine!`, and the Cosmos `Excuse me?` replies remain separate text turns. `SpeechText` joins fragments only when the previous fragment has an explicit continuation marker. Otherwise it preserves the line break. It does not classify voices or infer punctuation from pauses in the audio.

`speech-text.test.mjs` and `browser-session.test.mjs` have passed 20/20 with mock fragments;
`FilmDialogueComponentSuite` has passed 16/16 reference and provenance checks. These samples do not prove that
ASR-ul actually issues the same signs. In addition, `CELIA` recognised in uniform letters can become `celia`;
we do not add dictionaries with names in the film and do not present this normalization as correct.

The candidate WebAssembly site ran offline on five TOS WAV files and the Cosmos window. All six receipts acknowledged the exact sample count, preserved revisions and TXT, and completed STOP in 169–499 ms. READY took 2,05–2,60 s and accelerated local inference took 2,41–7,07 s. These are replay timings. The five complete windows retained
FAIL strict la 0,20 (TOS: 23,68%, 51,52%, 69,23%, 24,14%; Cosmos: 36,11%). The OTOS open ellipse window
remains ineligible for WERFormation hasn't repaired words, punctuation. ASR sau identificarea vocilor.

Am probat the model [Sherpa online English
punctuation](https://k2-fsa.github.io/sherpa/onnx/punctuation/pretrained_models.html) outside the checkout. The ONNX Runtime pinned in J3 supports APIs 1 and 17, while the model requires API 28. Integration or a runtime upgrade requires a reproducible A/B comparison using complete dialogues.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Audio["Pinned WAV"] -->|transcribe| Wasm["Sherpa WASM"]
    Wasm -->|observed| WER["WER 0,20"]
    SRT["SRT publicat"] -->|expected| WER
    Mock["endpoints mock"] -->|simulate| Text["SpeechText"]
    Text -->|form| Boundary["Continuation / row"]
```

<details>
<summary><strong>Legend - accuracy and formatting</strong></summary>

- Replay measures the words recognised in relation to the fixed subtitles.
- The mock tests check whether the fragment continues or starts a row based on simulated signals. Voice
  detection remains a separate criterion.

</details>

<details>
<summary><strong>Reference - separate checks</strong></summary>

- [Formatatorul Web](../../atf-speech/src/main/resources/speech-web/speech-text.mjs)
- [Componentele de text](../../atf-test-speech/src/test/js/speech-text.test.mjs)
- [Evaluarea transcrierii](../../atf-speech/src/main/java/atf/speech/quality/TranscriptAssessment.java)

</details>

<a id="rulare-pas-cu-pas"></a>
## Running step by step

Run dintr-un snapshot TMP according to [the build
process](../execution/ATF_Build_And_Execution_Safety.md). The default tests do not download models, access
the YouTube, or turn on the microphone.

```powershell
$colectie = 'C:/work/atf-j3-audio-collections/caption-smoke-nou'
./tools/speech/Prepare-CaptionSmoke.ps1 -Destination $colectie -MediaConfiguration 'C:/runtime/media.yaml'
node --test atf-test-speech/src/test/js/*.test.mjs
node tools/speech/Build-SpeechBrowser.mjs --output 'C:/temp/speech-site-nou'

$site = 'C:/temp/speech-site-nou'
$recepte = 'C:/temp/caption-receipts-noi'
New-Item -ItemType Directory -Path $recepte
foreach ($id in @('sintel-a', 'sintel-b', 'sintel-c', 'sintel-c-context')) {
    node atf-test-speech/src/test/js/offline-wasm-sanity.cjs $site "$colectie/$id.wav" "$recepte/$id"
    if ($LASTEXITCODE -ne 0) { throw "Incomplete inference: $id" }
}
mvn -pl atf-test-speech -am -Dtest=SpeechWebComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test
mvn -pl atf-test-speech -am -Dtest=CaptionInferenceEvidenceComponentTest -Dsurefire.failIfNoSpecifiedTests=false "-Datf.speech.caption.receipts=$recepte" "-Datf.speech.caption.audio=$colectie" "-Datf.speech.caption.site=$site" test
```

Harness requires Node.js 22 or newer, check manifest bundle and hash asset before inference. Use VM
support for worker imports; Node flags it as experimental. Timeout 30s on startup and 5s per request are
kept and controlled from the parent thread. TXT and the new reception remain in the fresh external
directory. Explicit quality run may end with exit non-zero: FAIL remains FAIL.

For the acoustic sample, play the same segment at 2% VM volume, then use the Web mic with explicit
Start/STOPs. Compare real capture, not original injected WAV. It does not infer physical continuity from
confirmed offsets alone.

<a id="criteriile-incrementului-următor"></a>
## The criteria for the next increment

For the Sintel C, the reference audio-audit is made: the attempt 35,500 ms was discharged as a window that
cuts with the -ul 4 and 35,800–67,500 is the valid window in the manifest and component. Reception are
incremental replicay WASM of WAV files MDN; are not given from the player YouTube and do not prove alignment
with the full film. At any new clip, fix full cups before the indifference and check the hash average. The
original case remains failed; context is now a separate, pre-selected and repetitive sample.-ul Cosmos, the
corpus development included TOS, Syntel-short and the cosmos. At that time there were six FAIL and two PASS on
eight complete windows plus one case with open ellipse without score; Cosmos add a FAIL Full, no replacement
any case. The published rolls Cosmos extend the context evidence, but are not a reference of the acoustical
judgment diarisation. A multi reference-vorbitor Listened and independently judged still missing. For a gate
YouTube, fix the exact video -ul, excerpt EN and original human subtitles; check the offset and words heard
before comparing the position of the revised observed with cues. This is not word alignment-levelOrder.
YouTube Live accepts active broadcasts, not VODs. Replay The intel is not a catch YouTube live; continuity
of source and WER results and priorities are in [jurnal](../execution/ATF_Speech_Implementation_Journal.md)
and [feedback](../feedback/ATF_Speech_Interface_Feedback.md).

<a id="tears-of-steel--replici-schimbări-de-voce-și-continuări"></a>
## Tears of Steel - Replici, Voice Changes and Continuation

Full film and reception WASM i remain in the external collection. In source are only the subtitles EN
published (4,764 bytes) and five files PCM16 mono 16 kHz, each under 1 MB. SRT original is verified prior
to normalization of the space at the edge of the lines; the hash in the manifest is the file published, not the
normalized text. Attribution: `(CC) Blender Foundation | mango.blender.org`, [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) licenses. FFmpeg 8.1.2 and his SHA are fixed in the
manifest.

| Caz | Interval film | Cues | Propositions / voices | WER strict | STOP WASM |
|---|---:|---:|---|---:|---:|
| Opening | 23.000–34.500 s | 1–4 | 3 sentence heads; 2 provisionally annotated voice changes | **9/38 · 23.68% FAIL** | 169 ms |
| Rapid exchange | 191.000–206.500 s | 15–20 | Short replicas; authors remain unawarded; proxy 240 words/min | **17/33 · 51.52% FAIL** | 244 ms |
| Action / interruption | 292.000–305.000 s | 33–36 | cut and cut; voice not judged | **9/13 · 69.23% FAIL** | 150 ms |
| Celia / Thom | 347.000–363.000 s | 44–47 | 3 sentence heads; provisional voice change; maximum proxy 260 words/min | **7/29 · 24.14% FAIL** | 181 ms |
| Continuation (speaker provizoriu) | 34.500–42.000 s | 5–8 | 4 cues, 3 sentence heads, provisional voice annotation | UNEVALUATED: The last cue ends with open ellipse | 257 ms |

The threshold per case remains **0,20**The first four failed in the same run of the workshop. WebAssembly
Sherpa qualified, and the fifth does not receive WER because the window ends in the middle of a sequel. Do not
delete any FAILAll five receipts confirmed the original WAV samples, incremental revisions, TXT complete and
STOP less than the existing limit of 5 s. Timpii READY/inference descriu replay Accelerated local, not
acoustic latency or overall performance.

The component test shall verify the provenance, WAV/SRT, full text, cues, manual grouping of sentences,
changes in the speaker and refusals of the parser of SRT. Cue is not a sentence: 2–3 form a single
sentence, and cue 6 The voice change is separated from punctuation. Celia/Thom It is a provisional context,
not an independent sound reference and does not demonstrate diarisation. For unawarded cues we do not invent
author. 240/260 are calculated from words and duration of cue SRT; not acoustic measurements of the
articulation rate.

`FilmDialogueCorpusComponentTest` has passed 8/8, the new `CosmosDialogueCorpusComponentTest` 2/2, and
`CaptionReferenceComponentTest` 7/7. The two component reports. Extent were generated in TMP; In suite are
expanded tests and audited assertions. Running with Receipts TOS/Sintel/Cosmos has nine windows with WER and a
continuation with no score ellipse: seven FAIL, two PASS and a Receipt PASS only to integrity, without
ERROR/SKIP in fixture deschis. Maven iese non-zero intended for checks WER FAILIn. HTML Cosmos,
reference, transcript, expected/actual and strict verdict are visible after expansion; the width of the
document remains under viewport.-ul displayed remains 240 character but evaluation uses the reference and the
TXT file integral.

<a id="cosmos-laundromat--replici-complete-și-roluri-din-subtitrare"></a>
## Cosmos Laundromat - complete lines and roles from subtitles

The new sample uses 21–28 to 139,800–159,800 ms from the Transco -ul 480p Blender Foundation film. Video
source and SRT all remaining in the external collection; The reposition-ul contains only the WAV file PCM16
mono 16 kHz by 640.078 bytes, below the 1 MB limit, and a cleared SRT extract. The manifest fixes hashes
video/SRT/extras/audioCC BY-SA licensed 3.0, assessment and way of cleaning the two rollers. The WAV file has
been reextracted with FFmpeg 8.1.2 and produced the same bytes at SHA-256
`d133e12c7ac36132c1346abb22524c4aa220c4276b4101b97bb72b5ad5462a8c`.

| Measure | Observation |
|---|---:|
| Full Cues / Reference words | 8 / 36 |
| WER strict, policy EN_CASE_WHITESPACE_NFC_V1 | 13/36 · 36,11% FAIL, S/D/I = 12/1/0; the threshold remains 0,20 |
| Lexical diagnosis without punctuation | 2/36 · 5,56%, S/D/I = 1/1/0; location only, not gate |
| Identical WASM replays | 2/2; 320.000/320.000 samples acknowledge |
| READY / inference / STOP | 2,42 s / 3,89–5,29 s / 456–171 ms; local replicay, not live latency |

The strict gate charges punctuation with words. Separate lexical diagnosis shows a deletion (`Do`) and a name
substitution (`Franck` / `frank`); does not change normalization and does not promote the sample. Receipt
keeps the full text, but unites the contents of 26–28 in -un alone and does not issue ID by speaker. This
is a useful failure for punctuation/endpointing and for lack of diarisation, not an acceptance.

The published subtitles explicitly mark `[man]` and `[sheep]` in selected cups; unmarked cups are
provisionally treated as such only when the continuity is unambiguous and 27 remains unresolved. The component
fixes these anotations separately from the nine sentences. It verifies the -ul oracleZX and the selection,
does not claim to test a detector that does not yet exist.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Source["Video and SRT"] -->|select| Cues["8 cues"]
    Cues -->|delimited| PCM["Pinned PCM"]
    PCM -->|replay| Sherpa["Sherpa WASM"]
    Sherpa -->|transcript| Gate["WER 0,20"]
    Cues -->|reference| Gate
    Cues -->|context| Roles["Roluri textuale"]
```

<details>
<summary><strong>Legend - Cosmos Laundromat</strong></summary>

- The component also fixes the eight cups and PCM window. Sherpa produces two identical TXT receivers.
- The roles in subtitles remain textual context. Comparison with the published reference gave 13/36 errors.

</details>

<details>
<summary><strong>Reference - manifest and component</strong></summary>

- [Cosmos selection](../../atf-test-speech/src/test/resources/captions/cosmos-laundromat-dialogue.json)
- [Componenta Cosmos](../../atf-test-speech/src/test/java/atf/speech/tests/component/corpus/CosmosDialogueCorpusComponentTest.java)

</details>

The source is [file published on Wikimedia
Commons](https://commons.wikimedia.org/wiki/File:Cosmos_Laundromat_-_First_Cycle_-_Official_Blender_Foundation_release.webm),
assigned to Blender Foundation and licensed [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).
The subtitles are [published EN
runway](https://commons.wikimedia.org/wiki/TimedText:Cosmos_Laundromat_-_First_Cycle_-_Official_Blender_Foundation_release.webm.en.srt);
we don't call it independent acoustic check until the segment's manual review. The details of the body and
the assertion are in `CosmosDialogueCorpusComponentTest`; the actual assessment uses the same
`TranscriptAssessment` as TOS, without the special THRESHold.

<a id="elephants-dream--dialoguri-en-pentru-continuări-și-schimburi-de-replici"></a>
## Elephants Dream - EN dialogues for sequencing and exchange of lines

The Corpus Development adds four fragments of [Elephants Dream](https://orange.blender.org/download/)The video
source is the copy. MP4 de pe [Archive.org](https://archive.org/download/ElephantsDream/ed_hd.mp4)and the EN
comparator is the track published on [Wikimedia
Commons](https://commons.wikimedia.org/wiki/TimedText:Elephants_Dream(HQ).webm.en.srt). The `elephants-dream-dialogue.json` manifest pins the video, SRT, FFmpeg, and WAV hashes. [Blender's release](https://orange.blender.org/download/) lists the film under CC BY 2.5. Archive.org lists the MP4 mirror under CC BY 3.0 US. The [Commons video page](https://commons.wikimedia.org/wiki/File:Elephants_Dream(HQ).webm) lists CC BY-SA 2.5. The TimedText follows [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). The SRT is pinned to revision `180598373` on the [source page](https://commons.wikimedia.org/wiki/TimedText:Elephants_Dream(HQ).webm.en.srt).
Attribution: `(c) copyright 2006, Blender Foundation / Netherlands Media Art Institute / www.elephantsdream.org`.

| Fragment | Source interval | Cues | Case under investigation |
|---|---:|---:|---|
| `ed-clockwork-warning` | 267001–291953 ms | 25–33 | long dialogue, ellipse sequels and interruption |
| `ed-eyes-command` | 341156–354688 ms | 34–37 | Quick question followed by quick command |
| `ed-left-right-dialogue` | 359070–379098 ms | 38–43 | successive questions and follow-up with ellipse |
| `ed-safety-interruption` | 400105–407894 ms | 44–46 | QUESTIONS AND WARNINGS IN -un SHORT QUICK |

WAV files are PCM16 mono 16 kHz, extracted with FFmpeg 8.1.2 and all under 1 MB. hashes, sample count and cue
IDs are recorded in the manifest. The full film is kept in the external collection. The byte-for-byte reference comparison does not certify punctuation, precise
alignment, author's identity or actual sentence limits. continuarea/elipsa all identities remain `UNRESOLVED`.

`ElephantsDreamDialogueCorpusComponentTest` fix ranges, cue order, WAV hashes, sample count, provenance,
threshold 0,20 and refusals for partial cue / language translated. `FilmDialogueComponentSuite`, TOS, Cosmos
and Elephants Dream tests passed 16/16 Check. Mock tests `speech-text.test.mjs`/`browser-session.test.mjs` au
trecut 20/20: inject text and check the joint `...and you're ground to a pulp` plus separarea `Why?` / `Now!`;
do not execute ASR sau diarizare.

<a id="inferență-reală--diagnostice-nu-acceptanță"></a>
### Real-diagnostic, not accepting

Same fixture was run through the workshop Sherpa WebAssembly pinned and Whisper.cpp 1.9.5 / `base.en`.
Complete transcript, integrity, STOP and TXT has kept in external receipts.-ul strict `maximumWer=0.20` not
changed:

| Fragment | Sherpa WER (S/D/I) | Whisper.cpp WER (S/D/I) |
|---|---:|---:|
| clockwork warning | 45,45% (17/2/1) FAIL | 47,73% (16/1/4) FAIL |
| eyes command | 66,67% (3/2/1) FAIL | 55,56% (4/1/0) FAIL |
| left-right dialogue | 42,11% (13/1/2) FAIL | 34,21% (11/1/1) FAIL |
| safety interruption | 53,33% (6/0/2) FAIL | 46,67% (6/0/1) FAIL |

Both engines failed 4/4. Whisper.cpp had smaller WER in two cases, but remained FAIL in all. The durations
come from different harnesses and do not constitute a comparable benchmark. No change in the default model,
reference or threshold. Before tuning it must be accurately reviewed these fragments; the single subtitles do
not prove that the deviation originates only from ASR.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Source["SRT and MP4"] -->|select| PCM["4 ferestre PCM"]
    PCM -->|replay| Sherpa["Sherpa WASM"]
    PCM -->|replay| Whisper["Whisper.cpp"]
    Sherpa -->|transcript| Gate["WER 0,20"]
    Whisper -->|transcript| Gate
    Source -->|reference| Gate
```

<details>
<summary><strong>Legend - diagnosis of the Elephants Dream</strong></summary>

- Both engines receive the four fixed windows and use the same threshold. The table keeps the result per case.
- The component checks the source, hashes and borders. The mock formatting samples and the acoustic criterion
  for speakers have their own evidence.

</details>

<details>
<summary><strong>References - corpus and engines</strong></summary>

- [Elepants Dream Selection](../../atf-test-speech/src/test/resources/captions/elephants-dream-dialogue.json)
- [Componenta corpusului](../../atf-test-speech/src/test/java/atf/speech/tests/component/corpus/ElephantsDreamDialogueCorpusComponentTest.java)
- [Whisper.cpp
  Reception](../../atf-test-speech/src/test/java/atf/speech/tests/component/evidence/WhisperCppDialogueInferenceEvidenceComponentTest.java)

</details>

Extent structural ratio is `speech-audit-extent-2026-11-18T17-40-27.774651800Z-d2685814.html`. WER FAIL
structural ratio is `speech-audit-extent-2026-11-18T16-39-46.550763400Z-3ff82581.html` (Sherpa) and
`speech-audit-extent-2026-11-18T16-46-36.911257900Z-4ca177c8.html` (Whisper.cpp). All of these were produced
in TMP stage. Structural test passes, and the two inference suites are non -zero for FAIL checkks.

<a id="sintel--două-ferestre-din-filmul-integral"></a>
## Sintel - two windows from the full film

Manifestul
[`sintel-full-dialogue.json`](../../atf-test-speech/src/test/resources/captions/sintel-full-dialogue.json) fix
MP4-ul extern, SRT oficial, FFmpeg and the two small WAV files. The official page publishes subtitles EN
and the project license [CC BY 3.0](https://durian.blender.org/sharing/); audio source is copy [Sintel 512
kbps de pe Archive.org](https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4). SRT oficial are
SHA-256 `4ed7e1f1bc5ff69fe33606960e4c048ba6766237bf33b132fef76e1a92cb64b2`; mirror-ul Xiph has the same bytes.
Independent transcription [Wikisource, revizia
13782796](https://en.wikisource.org/w/index.php?title=Sintel&oldid=13782796) confirms the order and text, but
has not been used as an acoustic result of a manual review in this increment.

| Caz | Source interval | Cues EN | What isolates |
|---|---:|---|---|
| `sintel-long-pause` | 210500–232500 ms | 14–15 | two complete sentences, separated from 14750 ms between cues |
| `sintel-dragonlands-turn` | 445600–464250 ms | 20–23 | Sintel → Shaman textual roles and ellipse sequel |

Both WAV files are PCM16 mono 16 kHz, hash-pinned and under 1 MB; the whole film remains in the external
collection. 14–15, -ului mean PCM has 100 ms RMS median `0.008728`, p95 `0.019638`, normalized Peak `0.142334`
and 0,314% samples zero. 14,75 s are just the gap of subtitles and include music / effects; do not ressusent
acoustical silence and should not be used as THRESHAD VAD. Values come from exact pin file.-uit, not from the
-un microphone or from speaker identification.

`SintelFullDialogueCorpusComponentTest` checks the integral cups, WAV/SRT / video/FFmpeg hashes, sample count,
RMS-ul between the cues, language and published roles. In `sintel-dragonlands-turn`, Wikisourd explicitly
marks 20 as Sintel and 21–23 as Shaman. The manifest keeps these names as `SCRIPT_CONTEXT_ONLY`; SRT does
not have ID for speaker, and the test does not claim that the detector has heard or identified voice
change.

Sherpa WASM (`3cf57d77a16be58ffe576e818e01871fccefcb385ebaa6a9e45e55c1b8418231`) worker recognized the same
two WAV files by `offline-wasm-sanity.cjs`. Gate strict 0,20 remained unchanged:

| Case | Relevant final text | Strict WER (S/D/I) | Result |
|---|---|---:|---|
| `sintel-long-pause` | `Hey sit still. Good night skills.` | 50,00% (3/0/0) | FAIL |
| `sintel-dragonlands-turn` | `...see. These are dragon lands scinto...` | 15,79% (3/0/0) | PASS |

In the first case, the substitutions include the missing commas and `Scales`→`skills`; second,
`see...`→`see.`, comma after `lands` and `Sintel`→`scinto`. Un PASS Replay the model in two does not close,
and the difficult case remains visible.-ul fuel PCM Accelerated, does not measure the latency of the
microphone in real time: READY lasted 2,09–2,69 s, inference 5,74–5,79 s, STOP 143–201 ms. WER not modified by
the text expected or formatting of IU.

TMP structural running has passed `FilmDialogueComponentSuite` 19/19 and `SpeechCorpusGovernanceTest` 8/8;
Focused JS tests text/session have passed 20/20. The structural report is
`speech-audit-extent-2026-11-18T19-05-36.803023300Z-bfc2b607.html` (2.593.877 bytes); Static inspection finds
22 `<details>` initial collasse and 559 rows, with expected/actual The actual receipts test produced the
report. `speech-audit-extent-2026-11-18T18-45-32.350426100Z-8ec3b234.html` with PASS and FAIL WER, exit
non-zero Wait. building, report and runtime stay in TMP; the video source and Receipts are in the external
collection `sintel-full-dialogue-20261118-01`.

<a id="sprite-fright--dialog-rapid-întreruperi-și-elipsă-2026-11-19"></a>
## Sprite Fight - rapid dialogue, interruptions and ellipse (2026-11-19)

[Sprite Fright](https://studio.blender.org/projects/sprite-fright/) sets add five EN fragments from Blender
Studio's film. Video source is the official Blender copy indicated in the manifest; the assignment and license
of the film are CC BY 1.0. The reference is the [Wikimedia TimedText, revision
1067494470](https://commons.wikimedia.org/w/index.php?title=TimedText:Sprite_Fright_-_Blender_Open_Movie-full_movie.webm.en.srt&oldid=1067494470)
Community subtitles distributed under the CC BY-SA 4.0. The two licences are kept distinct.

[`sprite-fright-dialogue.json`](../../atf-test-speech/src/test/resources/captions/sprite-fright-dialogue.json)
The manifest fixes the Hashes of MP4, SRT, FFmpeg and WAV files. The Loader only removes the `<i>` and
`</i>` literal tags from the SRT for parser; the test demonstrates that text, order, times and punctuation
remain identical. The five WAV files PCM16 mono 16 kHz each have under 1 MB; the full film and receipts remain
in the external collection.

| Caz | Interval / cues | Scenariu | Sherpa WASM 1.13.5 |
|---|---|---|---:|
| `sprite-fright-snail-intro` | 17,375–25,125 ms · 1–3 | brief start, scientific name and sentence closure | 75,00% FAIL · S/D/I 9/0/0 |
| `sprite-fright-fast-banter` | 28,375–56,167 ms · 4–11 | rapid dialogue, contractions, names and puns | 39,77% FAIL · 31/0/4 |
| `sprite-fright-interruption` | 56,167–66,333 ms · 12–14 | Discontinuation, exchange of reply and scientific name | 84,21% FAIL · 12/3/1 |
| `sprite-fright-sprite-exchange` | 195,917–219,667 ms · 40–46 | multiple lines and sentence cut | unrated: with -ul 46 ends with open ellipse |
| `sprite-fright-distress-run` | 287,208–307,542 ms · 56–62 | rapid speech, contractions and short orders | 71,05% FAIL · 17/10/0 |

The development threshold remains 0,20. Local replay verified the WAV hash, acknowledged samples, incremental revisions, and STOP in all five receipts. The four complete cases failed the gate. The open-ended case has no WER score. Transcription loses names and short fragments in particular, and drops lines in
the rapid dialogue. No specific vocabulary is added to the film and no changes expected-ul After the output.

READY took 4,47–8,48 s, inference took 3,90–17,77 s, and STOP took 113–477 ms. These are timings from an offline, burst-fed VM replay. Live microphone latency and benchmark performance require separate measurements.

The translation is a published reference, not transcription of acoustic adjudication: the historian Commons
notes that some lines, music and effects are still missing. No speaker labels; all cases remain `UNRESOLVED`.
The crement extends the lexical and final sentences, but does not validate the separation of voice or the
actual limits between speakers.

structurii/corpusului component passes 25/25 to `FilmDialogueComponentSuite`; actual receipts sample passes
integrity/STOP/TXT and has four expected WER failures. Corpus governance is run separately. New reports are in
TMP stagings, are not source deliverables.

<a id="ami-es2002a--dialog-de-ședință-cu-adnotări-manuale"></a>
## AMI ES2002a - meeting dialogue with manual annotations

AMI publishes the transcript of spelling on speaker and time marks on words. ES2002a is a scenario meeting
with real speakers. J3 is for development. [Corpusul
AMI](https://groups.inf.ed.ac.uk/ami/corpus/overview.shtml) · [CC BY 4.0 distribution](https://groups.inf.ed.ac.uk/ami/download/)

| Window | Duration | Reference and use |
|---|---:|---|
| `ami-short-handoff` · 513,060–516,780 s | 3,720 s | Two D → B replicas separated by 1,160 s. WER strict maximum 0,20. |
| `ami-complete-handoff` · 393,420–398,710 s | 5,290 s | Questionnaire and response D → B, with 0,660 s. WER strict maximum 0,20. |
| `ami-overlapping-introductions` · 77,350–88,900 s | 11,550 s | Four speakers and overlapping words. Reference on speaker, no linear WER. |

[Manifestul](../../atf-test-speech/src/test/resources/captions/ami/es2002a-development.json) fixes URL,
hashes, ranges and ID words. The component rebuilds text from the original four XML files, checks the
order, completeness and refusal of the linear score at overlay. WAV files are cut at the level of the original
16 kHz mix, with the same PCM values on the window. The time anchors are those in the corpus. Diarisation
evaluation needs its own metrics and policy for overlaps.

The official audio source responded to HTTP 503. We used the fixed revision mirror and checked the file
against the lens's LFS object SHA-256. The notes come directly from the AMI manual annotation archive, version
1.6.2. Attribution goes to the AMI Project consortium, CC BY 4.0. J3 changes: PCM cut and word group in replicas.

<a id="rulare-și-interpretare"></a>
### Rolling and interpretation

Run the component checks from the temporary staging checkout without a model or network:

~~~powershell
mvn -B -ntp -pl atf-test-speech -am "-Dtest=AmiDialogueCorpusComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

For the replicay, transmit each WAV separately to [proba workerului
WASM](../../atf-test-speech/src/test/js/offline-wasm-sanity.cjs), with a package built in TMP and a new
evidence directory per case. Compare `transcriere.txt` with `reference` from the manifest and check the
confirmed samples from the Receipt. The results of this round are in
[jurnal](../execution/ATF_Speech_Implementation_Journal.md#2026-12-07--ami-es2002a-pentru-dezvoltare).

<a id="replica-scurtă-și-controlul-de-context"></a>
### Short replica and context control

The short AMI case uses the same D → B sequence in the component and diagnostic samples. 59.520 frames remain
the same byte with byte. The background background has 25.600 frames, exactly ten WASM blocks of 160 ms.

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Freeze["Fix PCM and AMI Reference"] --> Pair["Short window and controls"]
    Pair --> Decode["Same configuration Sherpa WASM"]
    Decode --> Trace["Unwrought text, reset and FINAL"]
    Trace --> Gate{"Full linear reference?"}
    Gate -->|Yes| Wer["WER strict ≤ 0,20"]
    Gate -->|No| Diagnostic["Observe the recovery of the reply"]
    Wer --> Review["Decizie de promovare"]
    Diagnostic --> Review
~~~

<details>
<summary><strong>Legend - input, diagnosis and verdict</strong></summary>

- The short window, 513,060–516,780 s, is the only one in the pair with full WER reference.
- The control in the corpus, 511,460–518,380 s, contains the same central frames. The edges insert cut words
  and overlapping speech. The reference on the short window remains fixed.
- The gross text shows what the decoder has issued. Revisions and TXT shows what the adapter publishes.
  Positions use frames PCMThe execution times use the sample's monotonous clock.
- The decision scheme is inspired by LangGraph pilot in J8. It is a documented review route without runtime
  dependence.

</details>

| Question | Executable test |
|---|---|
| Are the central frames identical? | **AmiDialogueCorpusComponentTest** Check hashes, offset and alignment. |
| An empty endpoint deletes the published text? | **browser-session.test.mjs** check reset, maintain confirmed replica; and FINAL. |
| The context recuperates the replica? | Four replicays separate the short window, the prefix, the suffix and both edges. |

[Componenta
AMI](../../atf-test-speech/src/test/java/atf/speech/tests/component/corpus/AmiDialogueCorpusComponentTest.java) ·
[Componenta browser](../../atf-test-speech/src/test/js/browser-session.test.mjs) · [Results and
decision](../execution/ATF_Speech_Implementation_Journal.md#2026-12-07--controlul-ami-pentru-replica-scurtă)
