<a id="speech-lab--clipuri-scurte-cu-subtitrări-independente"></a>
# Speech Lab — short clips with independent subtitles

<a id="pe-scurt"></a>
## In short

We use full lines from public films for reproducible samples. Subtitling is a source independent of J3; we
do not automatically assume that it is verbatim or that its tenses perfectly delimit the sound. The
collection is development, separate from V2 orb and physical microphone acceptance.

| Source | Access to the reference | Current use |
|---|---|---|
| [Sintel, Blender, 14:48](https://www.youtube.com/watch?v=eRsGyueVLvQ) | Attached transcript accessed in MCP Browser; [MDN](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Audio_and_video_delivery/Adding_captions_and_subtitles_to_HTML5_video) publishes a two minute snippet and WebVTT EN | Three fixed EN windows before inference; video and WAV in external collection |
| [Tears of Steel](https://www.youtube.com/watch?v=R6MlUcmOul8) | [The author publishes SRT subtitles](https://mango.blender.org/download/) | Next candidate; bytes, segment and audio alignment not yet qualified |

Only EN sources now enter calibration; RO request and language selector are suspended. Films without
dialogue are not positive proofs of recognition. Automated tracks, translations, and demo subtitles
unrelated to dialogue are not oracles of quality. For RO, an RO recognizer must first be qualified; the
currently published web profile is EN.

<a id="ownership-și-pașii-verificării"></a>
## Ownership and verification steps

```mermaid
flowchart LR
    Author["Author + subtitle"] --> Pin["URI · SHA · timeline"]
    Pin --> Select["Cue-uri complete"]
    Pin --> Audio["Video extern → PCM fixat"]
    Audio --> Worker["Production Web Worker"]
    Worker --> Receipt["Revisions · STOP · TXT"]
    Select --> Quality["Java Evaluator · WER strict"]
    Receipt --> Quality
    Quality --> Extent["Extent · PASS / FAIL"]
```

<details>
<summary><strong>Legend—level of evidence</strong></summary>

- Fixture, selection and audit are in `atf-test-speech/src/test`.
- `CaptionTrack` is a reference reader for tests without model access.
- The worker, decoder and text presentation belong to `atf-speech`.
- Harness offline runs real WebAssembly with the same worker build; does not open browser or microphone.
- Accelerated Replay does not measure acoustic latency to text. The time reported is local processing time.
- Reporting consumes the existing evaluation; a generic rendering problem belongs to J0.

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

<a id="pauze-și-punctuație"></a>
## Pauses and punctuation

The component keeps gap of cue VTT as timeline metadata: 1300ms in A, 300/450ms in B, and
400/1200/500/1200/2850ms in C. These are not silence measurements. The median RMS PCM over 10 ms windows
of these intervals was between 0.00071 and 0.00290. Music and approximate subtitle timings prevent values
​​from being converted to a VAD threshold.

The formatter adds a period only when the full text does not already contain an end sign or a continuation
sign. Keeps `…`, `...`, comma, semicolon, colon, and dash. Don't infer these signs just from the duration
of a pause. Each revision binds the text to position PCM of the confirmed block when the worker
publicat-o; it is not exact word alignment. Processing latency remains separate.

An experiment with the official Sherpa punctuation pattern on A/B/C changed WER strictly per fragments
from 0/12, 3/17, 12/29 to 0/12, 2/17, 12/29 when receiving endpoint segments. On the entire transcript
already scored it produced duplications; it is not integrated. A single error reduction does not justify
the additional runtime before a wider comparison on EN films.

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
foreach ($id in @('sintel-a', 'sintel-b', 'sintel-c')) {
    node atf-test-speech/src/test/js/offline-wasm-sanity.cjs $site "$colectie/$id.wav" "$recepte/$id"
    if ($LASTEXITCODE -ne 0) { throw "Inferență incompletă: $id" }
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

Before assigning an omission to the capture or decoder, it audits the reference audio and the last word of
each window. Current receptions are WASM incremental replay of WAV MDN; they are not captures from the
YouTube player and do not prove alignment to the full movie. Keep the already failed cases and add context
as a separate test without the window choice after WER. For a YouTube gate, fix exactly video, the EN
excerpt and the original human subtitle; check the offset and heard words before comparing the position of
the observed revision with cue. This is not alignment word-level. YouTube Live command supports active
broadcast-uri, not VOD-uri. For the second film, Tears of Steel is a candidate; first fix the EN track,
rights, bytes and times. Results and priorities are in
[journal](../execution/ATF_Speech_Implementation_Journal.md) and
[feedback](../feedback/ATF_Speech_Interface_Feedback.md).
