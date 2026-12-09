<a id="speech-lab--feedback-pentru-interfețe"></a>
# Speech Lab — feedback for interfaces

[The Web and Android Contract](../architecture/ATF_Speech_Interfaces.md) describes the browser capture,
file transcript, and criteria for Android. The Web sample uses the same navigation and sizing cues as the
Chess Lab menu.

| Prioritate | Open criterion | Evidence required |
|---:|---|---|
| 1 | Close the quality of the Sintel C fragment, after the audio-reference audit. | Actual Replay WASM has strict WER 12/29 = 41.38%, vs. 13/29 on baseline. Substitutions are present, segmentation `some one` and ending `lonely` instead of `lone hunter`. Separates decoder window alignment printr-o sample with context fixed before inference; keep case C and threshold 0.20. Owner: references in test, motor/endpoint in Speech. |
| 2 | Qualify semantic punctuation and proper names. | Lower case presentation, point to endpoint, and segment preservation are implemented. Sintel B remains 3/17 errors, including `travelling`/`traveling` and punctuation; Sintel C does not pass. A punctuation model must preserve lexical/numeric integrity and justify the cost, without reference-dependent rules. |
| 1 | Qualifies the hosted VM and Web physical route. | Repeat on URL from the README with an identifiable phrase to the real microphone input. Records device, level, first revision, STOP and TXT. Compare the full text with the independent reference through the Java evaluator. PCM delivered or an open motor does not close the acoustic quality. |
| 2 | Check for long sessions and connection drops. | Confirms PCM positions, stopping immediately after speaking, opening a second session, and refusing to export a partial result after an interruption. |
| 2 | Compare the Web profile with Kroko and the representative corpus. | The official Webpack uses the 2023 EN model, distinct from JVM's Kroko. Runs manifest unmodified, silence/noise and EN non-nativ. Public WER Java, Latency, Memory and First Download Cost; keep each failure explicit. |
| 2 | Qualifies STOP under load and recovery after timeout. | A sample HTTP competing with build did not reach the final state; isolated repetition passed. Correlate the AudioContext and flush status of the worklet, keeping the budgets. A worker closed after timeout now requires page reload; the partial result should not be exported as final. |
| 3 | Qualify APK on phone. | Add and install the Android client. Checks certificate and key, file picker, TalkBack and export TXT. Android capture requires its own permissions and a physical sample. |
| 4 | Separates the Whisper deadlock from the file stream. | It reproduces the fixed profile directly and via HTTP. It closes with a reference WAV, an actual TXT, and the limits of the current profile. |

<a id="speech-web-01--sesiuni-cumulative-și-controale-explicite"></a>
## SPEECH-WEB-01 — cumulative sessions and explicit controls

**Priority:** 89/100 = impact 36 + gap 27 + workability 18 + documentation 8. **Owner:** lifecycle Web in
`atf-speech`; composition and samples component/E2E in `atf-test-speech`. The requirement is open; the
current interface does not implement it.

- [ ] Start keeps the existing transcript. Each partial updates the active segment instead of repeatedly
  concatenating it; STOP completes that segment only once, then appends it separately from the previous
  text.
- [ ] Add **Pause/Continue**. Pause does not end the session or delete the text; stop accepting new audio
  until restart. If the engine cannot continue the same ASR session, the delimitation of the new session
  must be explicit and without loss of the completed text.
- [ ] Add **Clear text**. Clears the editor and buffer of the next export, without deleting already saved
  TXT exports. Callback old generation lags don't need to redo the text; speech after cleaning can be
  displayed.
- [ ] Compose the sequence Start → more partial results → STOP → Start → partial results → STOP; check exactly one
  copy of each end text and session separator. Also try pause, resume, cleanup, delayed callback and
  export TXT after cleanup.
- [ ] E2E Web checks interaction and visible states, not acoustic quality. The actual microphone
  qualification and the WER remain separate ports.

<a id="limită-de-calibrare-youtube"></a>
## YouTube calibration limit

Current receptions are WASM incremental replay of audio MDN Sintel compared to VTT EN public. It does not
represent live capture from the YouTube player and does not confirm the offset of that clip in the full
movie. The next gate must fix the same YouTube audio window and the original human subtitle, then check
the cue alignment before assigning a pause or error to the decoder. The revision offset is the end of the
block PCM confirmed when it occurs, not an exact word alignment. YouTube Live command supports active
broadcasts; it does not prove the stream for a VOD. Until that test, results remain replay calibration,
not live YouTube acceptance.

<a id="scope-și-calibrare--17-noiembrie-2026"></a>
## Scope and Calibration — November 17, 2026

Web recognition remains EN-only. The RO profile and language selector are suspended at the user's request;
diacritics preserved by the formatter do not mean Romanian recognition.

For punctuation s-a measured a candidate Sherpa Online Punctuation separately, without a-l linked to the
product. Using the same three actual transcripts and Sintel published subtitles, with strict WER and the
0.20 threshold unchanged:

| Fragment | Formatter curent | Candidate by endpoint segments | Prag |
|---|---:|---:|---:|
| Sintel A | 0/12 | 0/12 | 0,20 |
| Sintel B | 3/17 | 2/17 | 0,20 |
| Sintel C | 12/29 | 12/29 | 0,20 |

The win is a token in a single shard. The candidate retains the words but does not resolve the ellipsis in
'So...', the rhetorical questions or the omitted ending in C. Processing the already scored transcript as
a whole text degraded A to 1/12 and C to 13/29; we don't use it as a fallback. We are not yet adopting the
second 14.9 MB WebAssembly runtime plus the 7.1 MB punctuation model. Recalibration requires more EN films
and full comparisons before any integration.

Gap timestamp VTT are 1300ms in A; 300/450 ms in B; and 400/1200/500/1200/2850 ms in C. The median PCM RMS
energy over 10 ms windows in these ranges ranges from 0.00071 to 0.00290. The measurement is not a VAD and
does not set a silence threshold; timestamp subtitles are not exact phoneme boundaries. The new Harness
links each revision to the source PCM position so we can compare the audio time to the processing time
without inferring the pause from just the text.

In Chromium, the benchmark audio shipped through the test device went through AudioWorklet, HTTP, and
Sherpa. A separate 70-row test checked the scroll position during updates and keyboard back-to-end. See
[the journal](../execution/ATF_Speech_Implementation_Journal.md).


The physical Web sample opened the High Definition Audio microphone of the VM and completed the capture.
When rendering the reference locally with 1% volume, both capture variants yielded blank text. PCM maxima
were 354 and 483 din
32768. Automatic leveling and noise reduction were checked in sample B. Separate amplification without
       clipping of that capture gave all empty text. Closing the physical criterion requires an
       identifiable phrase at the VM microphone input and the same independent reference.

The indicator on the page shows the level PCM captured and the timer shows audio confirmed by the server.
The HTTP comparison with the real engine processed 80 fragments in 2256 ms, with a median of 10 ms per
fragment.

<a id="găzduire-și-fidelitatea-probelor"></a>
## Evidence hosting and fidelity

The static variant uses the official Sherpa WebAssembly worker and the same microphone screen. The hosted
link does not depend on the Java service of VM. The model and runtime load locally in the browser; the
capture permission and command remain explicit. APK is still ToDo for published acceptance and download; a
local debug build is not a qualified release.

A/B on the Chromium test device isolated `NotSupportedError` to the lack of its
`--use-fake-ui-for-media-stream` option. With the same catch, enabling this option opens both the original
WAV and a copy with a simplified header. The product retains the actual browser permissions. This problem
of harness does not explain the weak physical signal of VM.

Sample WebAssembly on JFK produced 21 revisions, first at 921ms and STOP at 519ms. WER contract is 3/22
i.e. 13.64% with original threshold 20%. Punctuation is preserved in the comparison. The previous zero
error score for sample JVM/Web used an exploratory comparison without scoring; should not be cited as
canonical WER. `SpeechBrowserEvidenceComponentTest` reevaluates the Web reception with the Java evaluator
and publishes assertions Extent.

Retrying the qualification at AudioContext forced to 16 kHz also failed: 6/22 = 27.27%, with incomplete
end of phrase at 13 s confirmed. This result is not hidden by the previous successful test. The 44.1
native rate variant kHz and official resampler Sherpa retained the full phrase: 3/22 = 13.64%, 20
revisions and STOP 347ms, with 590,976 samples submitted and confirmed. It is favorable A/B evidence, not
proof of the single cause of all VM discontinuities. PCM captures and per-shard offsets remain external.
Ask for repeats at 44.1/48 kHz and independent physical phrases before robustness closure. Do not increase
the capture time until WER passes and do not remove the punctuation from the evaluator.
<a id="apk-android-și-review-de-impact"></a>
## APK Android and impact review

- Qualifies WebView on Android with confirmed connectivity prior to release. Sanity initially installed
  test build and started Activity. WebView did not load the page on the first run. Repeating with APK
  public showed the EN interface at Loading local engine. Check READY and watch the model download and
  callback Worker if the engine does not start.
- It qualifies on the phone to enable and disable the microphone, STOP, TXT in the chosen directory and
  WER with independent reference.
- It checks RAG lexical retrieval on independent paraphrases and measures relevance. Abstention, source
  drift, and impact selection have component tests. [RAG
  strategy](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare)
