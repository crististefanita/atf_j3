# ATF Speech — microphone and Windows loopback

## At a glance

Speech owns the Windows capture worker and the persistent English ASR session.
Consumer main projects observedions. JUnit, physical smoke, fixtures and
oracles live in test. The [live library provenance](../../library-provenance.json)
records the selected binaries.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Device["Windows source"] -->|reads PCM| Worker["WASAPI worker"]
    Worker -->|queues frames| Parent["Parent process"]
    Parent -->|streams| ASR["Sherpa session"]
    Parent -->|checks STOP| Proof{"Count and SHA match?"}
    Proof -->|yes| Final["Finish and TXT"]
    Proof -->|no| Cancel["Cancel and diagnose"]
    ASR -->|revises| Partial["PARTIAL"]
```

<details>
<summary><strong>Legend — verified completion</strong></summary>

- The explicit profile selects one microphone or render endpoint. The worker maintains packet positions and a bounded queue.
- The parent reconciles STOP, sample count and SHA before asking ASR to finish. An incomplete source retains diagnostic evidence.
- A verified TXT establishes delivery. Acoustic quality requires a reference and its own gate.

</details>

<details>
<summary><strong>References — device and session</strong></summary>

- [Capture atlas](../../atf-speech/src/main/java/atf/speech/capture/live/README.md)
- [Native worker](../../atf-speech/src/main/java/atf/speech/capture/live/windows/WindowsCaptureWorkerMain.java)
- [Live transcriber](../../atf-speech/src/main/java/atf/speech/capture/live/LiveSpeechTranscriber.java)

</details>

## Evidence boundaries

| Layer | Proof and limit |
|---|---|
| pure ingress | exact framing/hash, incomplete tail, temporary emptiness, explicit silence, loss, overflow, cancellation, position reset and unmodified unreliable QPC |
| controlled child process | explicit-stop correlation, forged/missing receipt, count/hash mismatch, zero exit, odd PCM, timeout, permission diagnostic and interrupt/cleanup |
| orchestration | source/callback failure cancels without final/replay; proof precedes finish; cleanup and correlation failures cannot publish FINAL |
| consumer fixture | both typed source projections, external artifacts and no invented acoustic-quality PASS |
| physical source | opt-in device-specific capture and ASR smoke; environment failures retain their actual verdict |
| controlled physical speech | both source types compare actual capture with the pinned synthetic reference and original WER maximum 0.15; no missing acoustic path or capture failure becomes PASS |
| representative acceptances | independent acoustic reference, full quality gate, source-to-caption timing, long-session and concurrent-source resource measurements remain separate |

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
need not match. The same observedion/verdict must never be changed by rendering.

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
clock increment. These observedions motivated explicit rejection and the
owned render clock. They are not successful real-time transcription evidence.

Fresh complete test and renderer results are recorded in the implementation
journal after verification. The current Kroko/native-text profile closes the former synthetic failures without changing the gates.
Do not extrapolate finite capture smoke to continuous use or restore a fixture-specific correction.

Rejected native packets use the same one-based `packetSequence` as the
packet trace. `acceptedPackets` counts only the accepted prefix. The worker
receipt's `droppedSamples` measures queue overflow only; zero does not
exclude native loss. A failed source withholds any uncommitted tail and
cannot authorize a complete transcript or a WER result.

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

[Active feedback](../feedback/ATF_Speech_Live_Audio_Feedback.md) ·
[test workflow](../execution/ATF_Speech_Testing.md) ·
[implementation journal](../execution/ATF_Speech_Implementation_Journal.md).

The [OBS native loopback implementation](https://github.com/obsproject/obs-studio/blob/master/plugins/win-wasapi/win-wasapi.cpp)
provides a primary-source comparison for native-mix zero render buffers. This
informed the keepalive implementation; it is not proof that this host passed
continuity or permission to ignore a reported glitch.

## Independent native comparison

A task-local managed .NET/NAudio 2.2.1 probe, downloaded from the official NuGet registry with
package/assembly SHA-256 receipts, exercised the same selected endpoint. Its STA/MMCSS capture had no JNA,
ASR, Java queue or transcript oracle. It observed **five later discontinuities in 2012 ms at native IEEE float
44.1 kHz/stereo, and six in 2003 ms at canonical PCM16/16 kHz/mono**. Both used an explicit silent render
owner and a 1000 ms capture buffer; no audio was saved.

This reproduces loss independently of the Java binding and ASR. It does not
identify hardware, driver, audio engine or shared-host contention as the sole
cause, and is not an acoustic quality benchmark. A new .NET product runtime
was not added. [Pinned comparator](https://www.nuget.org/packages/NAudio.Wasapi/2.2.1)
and [capture API source](https://github.com/naudio/NAudio/blob/v2.2.1/NAudio.Wasapi/CoreAudioApi/AudioCaptureClient.cs).

The current capture policy rejects these flags. A mature binding that returns
buffers despite warnings does not justify claiming complete auditable audio.
The next acceptance step remains the requested VirtualBox guest, with correlated
guest/host evidence and independent speech under the same loss, quality and
latency gates. An alternative physical endpoint does not close that criterion.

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
metadata is asymmetric (six Extent fields versus one fallback field), recorded historically at J0; [display contract](../governance/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) fixes the common defaults.
Reporting source, binaries, root catalog and provenance are not rewritten by
this device increment. The [journal](../execution/ATF_Speech_Implementation_Journal.md)
keeps the precise run scopes, prior failed checkpoints and current result.

<a id="current-j10-delivery"></a>

## J10 delivery checkpoint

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

## VirtualBox capture investigation

The target is explicitly the current Windows guest: innotek/VirtualBox,
four logical processors, 8 GiB guest memory and the emulated High Definition
Audio controller (VEN_8384/DEV_7680). Windows API execution in that guest is
an actual endpoint probe, not certification of a physical host microphone.
The host audio backend and host scheduling remain unmeasured; virtualization
alone is not established as the sole cause.

The producer previously published READY synchronously after native Start.
A blocked stdout could therefore prevent all native packet reads. Publication
now belongs to a separate `CapturePipe`; its gate opens only after native
Start succeeds. Regression tests block READY, observe native production and
require terminal OVERFLOW, and verify failed Start emits no READY or PCM.
No queue eviction, source restart or retry is introduced.

The native subprocess now uses a bounded JDK-only wire for request, READY
and terminal receipt. JSON remains the parent-owned audit projection. Native
interfaces bind only the calls used, and terminal CPU measurement avoids cold
management-bean setup. Startup diagnostics retain the last observed phase;
parent receipt, explicit STOP, native cleanup, count/hash and all existing
loss, startup, stop and ASR quality gates still apply.

Exploratory two-second diagnostic probes counted later discontinuities rather
than authorizing capture. The original worker showed microphone/system waits
of about 301/284 ms and 19/5 later flags. A 2 ms poll, Pro Audio scheduling,
a fixed initial heap and a timer-resolution lease did not establish continuity.
Those variants are not delivered. The timer experiment overlapped a build
and cannot isolate a causal comparison. A dispatcher-cache experiment also
failed to establish a startup advantage and is not delivered. No timer, OS,
VM, driver, volume or privacy setting was changed by the delivered solution.

The unchanged 10000 ms source startup deadline includes child launch and
readiness; parent profile/audit preparation is outside that existing metric.
No end-to-end CLI-start SLA is claimed. Later discontinuity remains fatal even
when published PCM is a valid prefix. A timeout without a terminal receipt is
not reclassified as measured sample loss. See the fresh run matrix in the
[implementation journal](../execution/ATF_Speech_Implementation_Journal.md).

## Guest continuity evidence beyond Java scheduling

Guest Additions and the host-reported VirtualBox version are both 7.2.22;
controller identity and selected endpoint/mix remain those recorded above.
The first explicit-family matrix rejects all twelve source attempts across
both renderers. Eight receipts show a maximum observed Java ingress gap below
the effective 100 ms buffer, including loopback gaps about 19 ms and microphone
gaps about 30 ms. Four show larger gaps. This does not identify a sole cause:
start-to-first-packet delay, driver/audio-engine service and host scheduling
are not measured by that statistic. It does show that increasing the Java
queue or polling faster is not a demonstrated explanation for every flag.

A separate bounded diagnostic kept Java Sound's output clock active with real
zero render samples and a one-second initial preroll, kept active across the
two independent strict source runs.
Both microphone and loopback still reject a later native discontinuity.
No capture silence was invented; no valid delivery or speech quality was
certified. The duplex workaround is not added to production.

The next experiment requires a host/guest-correlated trace on this same VM:
record the host audio backend and Audio/HDA/TM/HM-or-NEM portions of VBox.log,
then correlate the bounded source attempt, native flags/positions/QPC and
guest audio/DPC/ISR timing. Keep startup failures separate. Host endpoint formats/latencies and
first-packet delay remain unmeasured; version identity alone is not causation.
No unrelated workload is stopped, no VM/driver/privacy/volume setting is
changed, and no blind timer/power-management workaround is prescribed.
[Oracle's troubleshooting reference](https://docs.oracle.com/en/virtualization/virtualbox/7.2/user/Troubleshooting.html)
and [Microsoft's audio stack/timing reference](https://learn.microsoft.com/en-us/windows-hardware/drivers/audio/low-latency-audio)
provide investigation context, not proof that this guest meets continuity.

## Confirmed host and guest scope

The operator confirms host Windows 11 Home 10.0.26300, Default resolving to
HostAudioWas/WASAPI, output Speakers (Realtek(R) Audio), default input Intel
Smart Sound microphone array, and virtual Intel HDA/STAC9221. Host and Guest
Additions version 7.2.22 are also observed from the guest property/driver.
Host endpoint rates, backend buffer state and DPC/ISR timing are not yet
independently measured. The VM remains running; no setting was changed.

Guest loopback observes the selected guest render mix. It does not acquire
all audio from applications running on the Windows host, and does not prove
that every sample reached the physical Realtek output. Guest microphone
observes the emulated endpoint fed by the selected host input; a matching
source/ASR hash proves that observed guest boundary, not the complete upstream
physical acoustic path. The one finite microphone E2E pass remains technical
delivery without an independent quality claim.

The [upstream WASAPI backend reference](https://github.com/VirtualBox/virtualbox/blob/main/src/VBox/Devices/Audio/DrvHostAudioWasApi.cpp)
reads host flags/positions/QPC while its capture interface delivers PCM bytes.
ATF has no host-side flag/clock evidence in the current guest receipt. This
main-branch architecture comparison is not verification of the deployed
175245 source or proof of the cause of the observed guest flags. The next
correlated trace must distinguish host WASAPI/Intel/Realtek behavior from
HDA emulation and guest scheduling, with the same audit gates.

## Packet timing investigation and inaccessible host evidence

The worker now retains the first observed packet delay and a bounded raw
packet tail, including the rejected packet. Native Start entry and return
are separate; neither is the parent READY receipt. The timing atlas defines
the fixed ring, unknown values, most-recent-await row context and unchanged
completion policy. No diagnostic writes occur in the packet loop.

The guest failure artifact records the exact ASR session identity from OPEN.
It also records acknowledged samples, the terminal receipt URI and its
SHA-256 when available. The metadata export includes this artifact. The ASR
receipt itself stays in its original session directory.

The first two renderer matrices each execute fourteen cases: six original
WAV quality and two projection fixtures PASS; all six actual source attempts
reject later DISCONTINUITY. Seven of twelve maximum observed packet gaps
are below 100 ms; five exceed it. First packet observedion is 1.35-4.28 ms
after Start returns, while Start entry-to-first-packet is 16.90-155.86 ms.
Read/ingress maxima are below 2.69/16.52 ms in this finite matrix. These facts
do not exclude an earlier backend glitch or establish a sole host cause.

Two separate native diagnostics preserve the same capture policy and add
bounded JVM GC/safepoint logging only. Microphone completes one finite
technical delivery; loopback rejects a later flag after a 230.02 ms observed
gap with no recorded GC or safepoint. This excludes a recorded stop-the-world
pause as the sole explanation in that loopback attempt, not OS/VM scheduling
or every JVM cost. The initial aggregate await includes event wait and clock
service; the final implementation measures those calls separately.

Both owned guest ETW session starts return Access is denied (2147942405).
No trace session was created, no global session stopped and no privilege or
VM setting changed. There is no ETW evidence or DPC/ISR attribution from
these failed starts. Native timing remains local observedion, not a repair.

The operator confirms VBox.log is not accessible from this guest. Its host
location is `C:\Users\Cristi\Documents\Codex\Windows 11 VM Clean\Windows 11 VM Clean\Logs\VBox.log`.
The only current mapping is X: to C:\tools\AndroidVMClient, which excludes
Logs. This path is an operator-provided locator, not a read/verified artifact.
The next causal trace requires read-only host Audio/HDA/backend/timing logs
and an authorized guest scheduling trace correlated to a fresh bounded run.
No host workaround is adopted from version identity or analogy alone.

The split trace locates a 279.27 ms elapsed event-wait call in one failed loopback attempt; clock service
stays below 0.97 ms in that attempt. Event waiting is requested for 50 ms, but these elapsed observedions
include the binding/runtime and possible guest/host descheduling. They are not isolated kernel CPU or DPC
measurements. The GC diagnostic above is a separate run. [Microsoft's wait
contract](https://learn.microsoft.com/en-us/windows/win32/api/synchapi/nf-synchapi-waitforsingleobject)
defines the wait state; no timer/power workaround is adopted from this sample.

A task-local ABBA experiment changes only loopback start order. Original A1
rejects, clock-first B1/B2 reject, and original A2 completes finite technical
delivery. No acoustic quality is assessed. Clock-first is not delivered; the
original finite pass does not establish stable continuous capture.

The split standalone matrix exposes one primary transport TIMEOUT with a
retained failed native wire receipt but no JSON projection. That audit gap
is now fixed: after bounded termination, the parent projects an existing
receipt and attaches native failure as secondary context. TIMEOUT remains
primary. STOPPED/foreign/truncated receipts cannot turn uncertainty into
completion. The four controlled negatives pass; the combined suites below
exercise the final parent and diagnostic projection on fresh sources.

## Prepared host collection workflow

The [portable host/guest atlas](../../tools/speech/diagnostics/README.md) now owns
ready-to-run scripts: bounded-memory WPR audio/scheduling/DPC/ISR collection,
read-only VBox.log/rotation snapshots, unique-instance markers/status/cleanup,
interrupted-controller recovery and an explicit guest metadata export.
The current X: share remains unchanged. The package can be copied to the
host independently; source/output hashes preserve the selected experiment.

WPR accepts the generated profile through read-only enumeration in the guest.
PowerShell 5.1 parses the scripts, while its local script execution policy
blocks -File; the policy is unchanged. Functional contracts use an explicitly
selected, already permitted PowerShell 7. This is preparation evidence with
controlled fixtures, not an elevated host recording or a causal conclusion.

A shared correlation ID does not synchronize clocks. Before attributing a
native flag to the host, verify ETL coverage/loss, VM log instance and measured
clock-offset uncertainty against the original guest trace. Memory rings can
overwrite context even when a command exits zero. Record tracing overhead
when comparing independent control/instrumented windows under unchanged gates.
Actual host collection, trace coverage, clock calibration and physical
acceptance remain open. The source/ASR identity gap is unchanged.

The J11 library increment reaccepts System defaults and the neutral fallback index with fresh PCM fixture reports. Historical device/ASR measurements above retain their original binaries and outcomes.
