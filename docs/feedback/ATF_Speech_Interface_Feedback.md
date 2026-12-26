<a id="speech-lab--feedback-pentru-interfețe"></a>
# Speech Lab — feedback for interfaces

[The Web and Android Contract](../architecture/ATF_Speech_Interfaces.md) describes the browser capture,
file transcript, and criteria for Android. The Web sample uses the same navigation and sizing cues as the
Chess Lab menu.

| Priority | Open criterion | Proof required |
|---:|---|---|
| 1 | Resolve the remaining lexical errors in Sintel C. | The component rejects the 35,5 s start because it cuts cue 4. The valid 35,8–67,5 s context covers full cues 5–12 and reduces the score of C projected onto cues 6–11 from 12/29 to 9/29. The full-context score remains 9/41 = 21,95%, which fails the 0,20 gate. Replays produce identical text and recover `lone hunter`. Isolate `land of/or`, `someone/some one`, and punctuation while retaining C and leaving the holdout and threshold unchanged. The test owns references. Speech owns the decoder and endpointing. |
| 2 | Qualify semantic punctuation and proper names. | Cosmos yielded identical text in 2/2 replays. Strict WER is 13/36 = 36,11%, a failure. The lexical diagnostic is 2/36 (`Do` was omitted and `Franck` became `frank`). Strict WER remains the gate. Sintel B remains at 3/17, including `travelling` and `traveling`, and C still fails. Qualify punctuation separately using lines with questions, pauses, and names. Keep the rules independent of the reference. |
| 1 | Qualify the VM hardware route and the hosted Web app. | Repeat on the URL in the README using an identifiable phrase on the physical microphone. Record the device, level, first revision, STOP and TXT. Compare the complete text with independent reference via Java evaluator. PCM delivered or an open engine does not close the acoustic quality. |
| 2 | Check long sessions and connection interruptions. | Confirm PCM positions, stop immediately after speech, open a second session and refuse to export a partial result after a interruption. |
| 2 | Compare the Web profile with Kroko and representative corpus. | The official Web package uses the 2023 model EN, distinct from Kroko JVM. Run the unchanged manifest, silence / noise and EN non-nativ. Publish WER Java, latency, memory and cost of the first download; keep each failure explicit. |
| 2 | Qualifies STOP under load and recovery after timeout. | A HTTP sample competed with the built -ul failed to reach its final state; the isolated repetition has passed. It correlates the state AudioContext and flush-ul worklet, keeping the budgets. A closed worker after the timeout now requires the page reloading; the partial result should not be exported as a final. |
| 3 | Qualifies APK-ul on your phone. | Install APK-ul signed, confirm permission, issue a reference phrase, stop and check TXT and WER. Probe refuzul/reacordarea permission and TalkBack. |
| 4 | Separate Whisper block from file stream. | Reproduces the profile directly and through HTTP. Close with a reference WAV, an actual TXT and current profile limits. |
| 5 | [iOS — deferred](#ios-deferred) | Review the scope when iOS returns to the active roadmap. |

<a id="ios-deferred"></a>
## iOS — deferred

**Priority 1/100.** iOS is the lowest priority. Current interface work focuses
on Web and Android. When iOS returns to the roadmap, define the supported
device route and schedule acceptance.

<a id="speech-web-01--sesiuni-cumulative-și-controale-explicite"></a>
## SPEECH-WEB-01 — cumulative sessions and explicit controls

**Prioritate:** 89/100 = impact 36 + gap 27 + lucrabilitate 18 + documentare 8. **Owner:** lifecycle-ul Web in
`atf-speech`; composition and evidence component/E2E ed `atf-test-speech`. **Status: closed for lifecycle-ul
UI**, after the mocked tests; the physical microphone and acoustic accuracy remain separate criteria.

- [x] Start keeps the existing transcript right before receiving the first
  PCM response. Each part updates the active segment instead of the -l repeatedly concatenates; STOP completes
  that segment once, then adds it separately from the previous text.
- [x] **Pause/Resume** do not complete the session and do not delete
  text; no new audio is accepted until restart. If the engine cannot continue the same ASR session, the
  delimitation of the new session must be explained without the loss of the completed text.
- [x] **Clear text ** empties the publisher and buffer of the following export,
  without deleting TXT already saved. The delayed -urile of the old generation must not remake text; the
  post-cleaning speech can be displayed.
- [x] Component and E2E mocked covers Start → multiple partial results → STOP → Start →
  partial results → STOP; check exactly one copy of each final text and the separator between sessions. Test
  and pause, resume, clean, late callback and export TXT after cleaning.
- [x] E2E Web verifies the interaction and visible states, not quality
Acoustics. The qualification of the real microphone and WER remain separate gates.

Current evidence: Node 20/20; `SpeechWebComponentTest` 8/8; E2E mocked browser passes to 320/390/1180 pX at
the simultaneous input below 1% full-scale. He explicitly verifies that the previous text remains in the text
while the first PCM is unresponsive; STOP produces TXT cumulatively once. See [matricea de
teste](../execution/ATF_Speech_Testing.md) and [jurnalul](../execution/ATF_Speech_Implementation_Journal.md).

<a id="speech-web-02--dialog-ritmat-cu-semnal-slab-și-coadă-saturată"></a>
## SPEECH-WEB-02 - rhythmic dialog with weak signal and saturated tail

**Owner: ** controller and worker in Speech, fixtures and checks in Speech Test. The terms remain 5 for tail
and decoder response. WER thresholds used in this set are 0,15 for synthetic dialogues and 0,20 for the
published subtitles.

- [x] Reproduced and repaired the export after the interruption. A partial remained in
  the buffer of the completed sessions and reached TXT after the next STOP. The components simulate closed
  track, saturated tail and delayed response.
- [x] The browser audit shall keep the export checked to WER FAIL itself.
  Control the positions of the frames, the number of bytes and the separate final acknowledgement.
- [ ] Isolate the difference in the weak control/semnal at catch and recogniser level.
  Station dialogue has 0/17 in control and 8/17 in 0,02 gain by Chromium test capture. Compare the same PCM
  input to 44,1 and 16 kHz with the fixed reference. The identity of local positions covers the delivery of
  PCM observed by the browser.
- [ ] Measure the time on each block before the next change of
  performance. Rapid dialogue and attenuated film produced `MIC_LAG` in the rhythmic sample. Compare isolated
  workshop with window width and maintain the refusal to saturation.
- [ ] Repeat the VM physical sample with confirmed playback to 2%.
  Play and the first PCM with useful signal. Ask STOP and TXT before WER.

[Selection and evidence](../execution/ATF_Speech_Testing.md#dialog-live-ritmat-și-întreruperi-web)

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

Sherpa Online Punctuation was evaluated independently without connecting it to the
product. Using the same three actual transcripts and Sintel published subtitles, with strict WER and the
0.20 threshold unchanged:

| Fragment | Current formatter | Candidate by endpoint segment | Threshold |
|---|---:|---:|---:|
| Sintel A | 0/12 | 0/12 | 0,20 |
| Sintel B | 3/17 | 2/17 | 0,20 |
| Sintel C | 12/29 | 12/29 | 0,20 |

The candidate retains the words but does not resist the ellipsis in So...; the Rhetorial questions or the
omitted ending in C. Processing the already scored transcript as a whole text degraded A to 1/12 and C to
13/29; we don't use it as a fallback. We are not yet adopting the second 14.9 MB WebAssembly runtime plus the
7.1 MB punctuation model. Recalibration requires more EN films and full comparisons before any integration.

Gap timestamp VTT are 1300ms in A; 300/450 ms in B; and 400/1200/500/1200/2850 ms in C. The median PCM RMS
energy over 10 ms windows in these ranges ranges from 0.00071 to 0.00290. The measurement is not a VAD and
does not set a silence threshold; timestamp subtitles are not exact phoneme boundaries. The new Harness links
each revision to the source PCM position so we can compare the audio time to the processing time without
inferring the pause from just the text.

In Chromium, the benchmark audio shipped through the test device went through AudioWorklet, HTTP, and
Sherpa. A separate 70-row test checked the scroll position during updates and keyboard back-to-end. See
[the journal](../execution/ATF_Speech_Implementation_Journal.md).


The physical Web sample opened the High Definition Audio microphone of the VM and completed the capture.
When rendering the reference locally with 1% volume, both capture variants yielded blank text. PCM maxima
were 354 and 483 from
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
capture permission and command remain explicit. The signed APK is published
and installation on the API 35 emulator is recorded. Engine readiness and
physical-device speech acceptance are still open. [APK status](../architecture/ATF_Speech_Interfaces.md#aplicația-android)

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

<a id="disponibilitate-web-și-verificare-rag"></a>
## Web availability and RAG verification

- [ ] Close sound acceptance on [The Host URL](https://crististefanita.github.io/atf_j3/).
  With the VM's physical microphone and 2% playback, the previous public package produced 15 revisions prior
  to `MIC_LAG`. All 931.392 samples shipped to the worker were confirmed. The number excludes the
  non-controlled tail. In the headless sample on the EN package, the Windows device entered Listening to 48
  kHz and obtained 84.672 confirmed samples; the process failed prior to the first revision.
- [ ] Isolate the difference between time of arrival at the workshop, time of
  Consignor and duration in decoder. Record positions, verified volume, cadraj and age of blocks on a single
  watch. Compare the same entry to 44,1/48 kHz and complete the sample with independent EN reference.
  Acceptance requires STOP in budget, TXT identical and WER according to original threshold.
- [ ] It reproduces separately the two HTTP timeouts from the live Web selection.
  Cases failed at GET for cumulative controls and upload for complete transcription. Measure server start and
  time of response with the separate browser. The two cases have switched to isolated repetition. Keep the readiness gate and record each request's cause if the errors recur.
- [ ] Extend RAG with native receivers after the access model fixes
  The manifest, version and the hash evidence. The review currently checks questions and patch impact, and
  the paths without a rule remain explicit. Add independent questions with paraffray and measure relevance on
  each guide before a change of recovery. [Matricea RAG](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare)

## APK 0.1.0 qualification

- [ ] On API 35, the signed APK receipt confirms installation, Activity launch, and the English WebView interface. Continue from Loading local engine to READY. Correlate the model request and worker messages with the screenshot and APK.
- [ ] On the physical phone, check the refusal and granting of the microphone, PARTIAL,
  STOP, TXT selector, the hash result and WER reference.

<a id="stop-și-clear-text"></a>
## Stop and Clear Text

The button under the texture has separate samples for position, catch lock and export deletion. Node component
test confirmed that Stop keeps the final text, a new start continues transcription, and Clear keeps TXT files
already downloaded.

- [ ] Resume Chromium on the public version. The position of the button was
  Check with 320, 390 and 1180 pX before the start button is up. Confirm PARTIAL, Stop, TXT and Clear in the
  same run and record the status of the workshop if the start is blocked.
- [ ] Resume HTTP component and check the five assertion by expansion
  in Extent. The last sample report recorded the expiry of the local connection prior to the first
  verification of the content.
- [ ] Confirm stop and clear controls in WebView, along with TXT selector.

[Testarea controlului](../execution/ATF_Speech_Testing.md#verificarea-pentru-stop-și-clear-text)
