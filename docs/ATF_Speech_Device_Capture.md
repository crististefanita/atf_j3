# ATF Speech — microphone and Windows loopback

## At a glance

This increment adds explicit microphone and selected system-output capture
to the persistent English ASR session. It keeps the seven-module deployment
and consumed Core C2 and J10 Reporting pairs. Production source, controls and process
containment belong to Speech; observation projection belongs to consumer main.
JUnit, physical-device smoke, fixtures and oracles remain in test.

The [device atlas](../atf-speech/src/main/java/atf/speech/capture/live/README.md)
is the context map for settings, native ownership, queue/pipe, STOP/cancel,
receipts and CLI. The ASR quality gate remains independent and unchanged.

## Evidence boundaries

| Layer | Proof and limit |
|---|---|
| pure ingress | exact framing/hash, incomplete tail, temporary emptiness, explicit silence, loss, overflow, cancellation, position reset and unmodified unreliable QPC |
| controlled child process | explicit-stop correlation, forged/missing receipt, count/hash mismatch, zero exit, odd PCM, timeout, permission diagnostic and interrupt/cleanup |
| orchestration | source/callback failure cancels without final/replay; proof precedes finish; cleanup and correlation failures cannot publish FINAL |
| consumer fixture | both typed source projections, external artifacts and no invented acoustic-quality PASS |
| physical source | opt-in device-specific capture and ASR smoke; environment failures retain their actual verdict |
| controlled physical speech | both source types compare actual capture with the pinned synthetic reference and original WER maximum 0.15; no missing acoustic path or capture failure becomes PASS |
| representative acceptance | independent acoustic reference, full quality gate, source-to-caption timing, long-session and concurrent-source resource measurements remain separate |

`LiveCaptureSuite` shares one report and contains fixture component, actual
device component and actual device/ASR E2E categories. Default runs execute
only the fixture projection; native tests require `atf.speech.capture=true`.
E2E additionally requires `atf.speech.sherpa=true` and its pinned profile.
Provide both `atf.speech.capture.microphone.config` and
`atf.speech.capture.system.config`; no test discovers/starts a default device
as a fallback for missing explicit configuration.

Run from the owned TMP stage, with its private Maven repository:

```powershell
mvn -B "-Dmaven.repo.local=C:/owned/cache" -pl atf-test-speech -am "-Dtest=LiveCaptureSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.capture=true" "-Datf.speech.sherpa=true" "-Datf.speech.sherpa.config=C:/external/sherpa.yaml" "-Datf.speech.capture.microphone.config=C:/external/microphone.yaml" "-Datf.speech.capture.system.config=C:/external/system.yaml" "-Datf.speech.report.directory=C:/owned/reports" test
```

Select the classes individually with the same properties in IntelliJ.
Add `atf.speech.capture.playback=true` only for the explicitly authorized local
speech playback probes for both sources. The microphone case requires an
actual speaker-to-microphone acoustic path; Java Sound's default output is
not an attested endpoint-ID mapping. A failed routing/continuity probe cannot
be attributed solely to the recognizer. Add `atf.speech.report.renderer=FALLBACK` for the other
renderer. Different device runs have different physical inputs; their outcomes
need not match. The same observation/verdict must never be changed by rendering.

## Platform decision

WASAPI uses capture endpoints for microphones and shared render endpoints
for loopback. Windows 10 1703+ supports event-driven loopback. Windows' own
audio engine performs channel/rate conversion; the ATF adds no custom
resampler. An owned silent render stream keeps the selected loopback clock
active during pauses. It renders real zero samples at the native mix format,
without an extra resampler for keepalive or estimated capture silence.
Unsupported unsigned/encoded zero representations are rejected before playback.

Primary contracts:

- [Microsoft loopback recording](https://learn.microsoft.com/en-us/windows/win32/coreaudio/loopback-recording).
- [Capture packet flags, clocks and release ownership](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudiocaptureclient-getbuffer).
- [Shared conversion and event flags](https://learn.microsoft.com/en-us/windows/win32/coreaudio/audclnt-streamflags-xxx-constants).
- [Native render-buffer ownership](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudiorenderclient-releasebuffer).
- [MMCSS task ownership](https://learn.microsoft.com/en-us/windows/win32/api/avrt/nf-avrt-avsetmmthreadcharacteristicsw).
- [JNA 5.19.1 source and changes](https://github.com/java-native-access/jna/tree/5.19.1).
- [Chromium's native packet grouping and initial-marker handling](https://chromium.googlesource.com/chromium/src/media/+/d1c24c965ff14f0f6a789bbd0b8482bd13151176/audio/win/audio_low_latency_input_win.cc).

The upstream Chromium implementation documents repeated positions for packets
belonging to one native chunk, and undefined first-call discontinuity behavior.
This informed correction of the initial strict prototype oracle. The ATF
retains an initial marker/native origin, rejects later discontinuities and
does not adopt Chromium's repaired/fake timestamp policy. QPC regressions are
retained and explicitly invalidate native timing claims, not normalized away.
The acquired PCM boundary starts at the first observed packet; there is no
promise of audio before it or inferred silent prefix.

## Reproduction and acceptance status

Keep technical delivery, physical continuity and acoustic quality separate.
The two-second initial native probe accepted canonical output from both
endpoints on this Windows host. The microphone reported later discontinuities
and clock anomalies; idle loopback returned no packets before the silent
clock increment. These observations motivated explicit rejection and the
owned render clock. They are not successful real-time transcription evidence.

Fresh complete test and renderer results are recorded in the implementation
journal after verification. The current Kroko/native-text profile closes the former synthetic failures without changing the gates.
Do not extrapolate finite capture smoke to continuous use or restore a fixture-specific correction.

The two-thread ASR profile completed a finite microphone/ASR lifecycle probe;
it did not close loopback continuity or microphone acoustic acceptance. A
capture-only interpreter experiment did not improve continuity and was reverted.
Native buffer tuning is capacity headroom, not permission to ignore a glitch.

## Process verification context

The observed-child timeout fixture now lives at `BoundedProcess`, the owner of
tree cleanup. A package-private monotonic clock seam triggers the same timeout
only after a real child is published atomically; a separate default-clock test
still exercises the real deadline. No production timeout increased. Pipe drains
and termination waits use dedicated daemon platform threads, as in the other
Windows workers; Java 21 blocking pipe reads can pin virtual carriers.

The functional capture protocol tests use the existing default 10000 ms
readiness budget. Dedicated deadline negatives still shorten it explicitly.
Cold fixture startup is not counted as proof that a two-second child-cleanup
precondition was exercised. No missing child, empty PCM or zero exit is PASS.

The capture wire adversary is now JDK-only, with a single test-classes path.
Its controlled JSON does not use the production mapper or typed receipt
constructors; the production reader must detect the deliberately inconsistent
wire facts. This removes cold serializer startup from the child fixture and
reduces oracle coupling. Child JVM resource caps do not enlarge startup,
request, stop, native-continuity or acoustic-quality budgets. The Sherpa wire
adversary follows the same JDK-only boundary; its limited ASCII controls are
fixture data, not a production JSON parser. Real worker initialization and
physical acceptance remain separate probes. Sherpa's bounded native termination
wait now also uses a dedicated daemon platform thread, consistently with its
stdout/stderr owners and the other Windows process boundaries.

[Active feedback](feedback/ATF_Speech_Live_Audio_Feedback.md) ·
[test workflow](ATF_Speech_Testing.md) ·
[implementation journal](ATF_Speech_Implementation_Journal.md).

The [OBS native loopback implementation](https://github.com/obsproject/obs-studio/blob/master/plugins/win-wasapi/win-wasapi.cpp)
provides a primary-source comparison for native-mix zero render buffers. This
informed the keepalive implementation; it is not proof that this host passed
continuity or permission to ignore a reported glitch.

## Independent native comparison

A task-local NAudio 2.2.1 probe, downloaded from the official NuGet registry
with package/assembly SHA-256 receipts, exercised the same selected endpoint.
Its STA/MMCSS capture had no JNA, ASR, Java queue or transcript oracle. It
observed **five later discontinuities in 2012 ms at native IEEE float
44.1 kHz/stereo, and six in 2003 ms at canonical PCM16/16 kHz/mono**. Both used
an explicit silent render owner and a 1000 ms capture buffer; no audio was saved.

This reproduces loss independently of the Java binding and ASR. It does not
identify hardware, driver, audio engine or shared-host contention as the sole
cause, and is not an acoustic quality benchmark. A new .NET product runtime
was not added. [Pinned comparator](https://www.nuget.org/packages/NAudio.Wasapi/2.2.1)
and [capture API source](https://github.com/naudio/NAudio/blob/v2.2.1/NAudio.Wasapi/CoreAudioApi/AudioCaptureClient.cs).

The current capture policy rejects these flags. A mature binding that returns
buffers despite warnings does not justify claiming complete auditable audio.
The next acceptance step needs a stable declared endpoint/host and independent
speech, with the same loss, quality and latency gates.

## C2/J9 checkpoint before J10 reconciliation

The seven-module default reactor passes 773 cases: 756 PASS, 17 explicit
opt-in SKIP, zero FAIL/ERROR. The 53-case capture/process focus and 11-case
Sherpa wire/cleanup regression pass. Native Extent consumer checks finish
four PASS / ten ERROR; fallback source checks finish two fixture PASS / six
physical ERROR. Every physical source case rejects a later discontinuity,
including microphone, persistent ASR and controlled playback. Twelve rejected
source directories publish neither complete delivery nor composite FINAL.

These are failed physical acceptance probes, not successful transcription
benchmarks. The file check also encountered four cold-start errors; its two
completed cases preserve original quality gates. Historical successful finite
microphone probes and the concurrent Kroko smoke remain labeled separately.

Both fresh J9 renderers were inspected in a browser: collapsed assertions,
five-row tails, keyboard, complete capture JSON, persistent request references
and actual failure diagnostics. Effective preview remains 240. Common System
metadata is asymmetric (six Extent fields versus one fallback field), raised
at [J0's owner boundary](feedback/ATF_Speech_Reporting_Feedback.md#speech-report-metadata-05--common-system-metadata-across-renderers).
Reporting source, binaries, root catalog and provenance are not rewritten by
this device increment. The [journal](ATF_Speech_Implementation_Journal.md)
keeps the precise run scopes, prior failed checkpoints and current result.

## Current J10 delivery

Live subsequently delivered Reporting J10; Core C2, the seven-module catalog
and the audio/ASR implementation remain unchanged. The consumer plus governance
selection passes 111 cases: 94 PASS, 17 explicit SKIP, zero FAIL/ERROR.
Fresh capture components in each renderer have two fixture PASS and two
physical ERROR. Extent rejects later discontinuity; fallback exceeds source
startup before a worker receipt exists. These are new bounded source attempts,
not replay of an uncertain prefix. Full native ASR/playback evidence above
belongs to J9; it is not relabeled as a new J10 inference.

Sixteen rejected directories across those matrices have no complete delivery
or composite FINAL. J10 browser checks preserve the system body's visibility
and final assertion while the microphone scenario is toggled by mouse,
Enter and Space. Fallback keeps native disclosure/keyboard behavior. Both
effective previews remain 240; the six-versus-one System gap persists at J0.
