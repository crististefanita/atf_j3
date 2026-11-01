# Live capture — Windows device atlas

## At a glance

Microphone and the selected Windows render endpoint share one explicit WASAPI
adapter. Both supply PCM16/mono/16 kHz to the existing persistent ASR port.
Settings, imports and default tests never start a device. Local media remains
on its independent [decoder path](../../media/streaming/README.md).

| Responsibility | Owner and contract |
|---|---|
| explicit request | `CaptureSettings`: source, endpoint ID or role, frame/queue/native buffer and wall/start/stop budgets; strict YAML/JSON |
| Windows boundary | `WasapiDevice`: STA ownership, shared-mode conversion, event-driven capture, packet release and COM/handle cleanup |
| inactive render clock | owned silent render stream for loopback; Windows supplies the captured timeline, without app-estimated silence |
| nonblocking hand-off | `CaptureIngress` reuses `BoundedPcmBuffer`; `CapturePipe` owns READY and PCM publication; no pipe write on the native producer |
| worker wire | `CaptureWire` bounds a JDK-only versioned request/READY/receipt; `CaptureWorkerMessages` carries facts; parent `CaptureProtocol` projects JSON |
| process and delivery | `WindowsPcmSource`: child-only JNA, readiness, bounded pipes/diagnostics, explicit STOP plus exit/receipt/count/hash |
| ASR composition | `LiveSpeechTranscriber`: replaceable partials, source proof before finish, cancellation on failure, no replay |
| operation | `LiveSpeechCommand`: explicit capture and ASR profiles; Enter stops, stdin EOF/shutdown cancels |
| audit | `CaptureEvidence` and `LiveSpeechResult`; projection belongs to consumer main, tests and oracles to test |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
    Mic["Selected microphone"] --> Native["Owned WASAPI child"]
    Mix["Selected render mix"] --> Native
    Clock["Owned silent render clock"] -->|loopback only| Mix
    Native -->|drain; no stdout writes| Queue["Bounded ingress"]
    Queue --> Writer["Owned READY + PCM writer"]
    Writer -->|ordered PCM| ASR
    ASR["Persistent ASR session"]
    Stop["Explicit STOP"] --> Proof["Exit + receipt + count + SHA"]
    Queue --> Proof
    Proof -->|authorizes finish| Final["Complete transcript"]
    ASR --> Final
    Fault["Glitch / overflow / cancel"] -->|invalidate prefix| Reject["Diagnostic; no final or replay"]
```

<details>
<summary><strong>Legend — source completion has its own proof</strong></summary>

- The native producer never waits for inference, READY publication or stdout.
  The writer waits for successful native start before publishing READY. A
  blocked header can exhaust the bounded queue and fail; it cannot stop native
  reads, authorize a false READY or silently discard PCM. Queue overflow invalidates
  the whole stream; it cannot evict old samples and continue with PASS.
- An empty queue or quiet endpoint waits. It is not EOF. The loopback keepalive
  renders real zero samples at the native mix format; it does not alter volume or privacy settings. Unsigned PCM8/unknown silence formats are rejected.
- Every nonempty native packet is copied and released on the same STA thread.
  Only Windows' SILENT packet flag authorizes zero capture bytes.
- The first packet establishes the observed source boundary; its original
  position and initial marker are retained. No unobserved prefix is invented.
  Later glitches, timestamp-error flags, unknown flags and a backwards native
  position reject the prefix. No restart or replay is hidden.
- Native chunks can share a device position across packets. Repeated positions
  and QPC regressions are counted separately; raw times are never clamped or
  replaced with fabricated monotonic values. A QPC regression makes native
  timing unreliable, without claiming missing PCM solely from that clock.
- Canonical indices count delivered PCM. Native position/QPC are separate
  evidence; sample-rate conversion does not justify equating their coordinates.
- Child exit zero is insufficient. STOP must have been requested and all
  captured, published, delivered and ASR sample counts/hashes must correlate.
- No PCM packet is a rejected source, not successfully recorded silence.
  Actual SILENT packets still contribute nonzero sample counts and a valid hash.
- The operational command has no independent reference and makes no quality
  PASS. Technical capture and ASR smoke do not certify microphone intelligibility.

</details>

## Explicit profile and operation

```json
{
  "source": "SYSTEM_LOOPBACK",
  "endpointId": "",
  "role": "CONSOLE",
  "workDirectory": "C:/external/speech-runs",
  "frameSamples": 2560,
  "queueSamples": 32000,
  "nativeBufferMillis": 100,
  "maximumWallMillis": 60000,
  "startupTimeoutMillis": 10000,
  "stopTimeoutMillis": 5000
}
```

Use `MICROPHONE` for input. Empty ID resolves the current default for the
explicit role at start; the actual ID/name is recorded. A nonempty ID must
match the requested endpoint direction. Roles are `CONSOLE`, `MULTIMEDIA`
and `COMMUNICATIONS`. Enumerating with `WindowsCaptureWorkerMain --list` does
not start capture. Execute it with the same explicit runtime classpath.

Run `LiveSpeechCommand <capture.yaml> <sherpa.yaml>` with the application's
resolved dependencies. The command loads the pinned ASR engine before opening
the device. Capture frame/session budgets must fit the ASR profile. Enter
requests a complete drain; Ctrl+C, stdin EOF, a device failure or a reached
wall limit cancels. A wall budget is a failure boundary, not permission to
silently truncate. There is no default/background recording or cloud upload.

The parent never loads native capture code. JNA/JNA Platform 5.19.1 are pinned
Maven dependencies; their dispatcher is extracted only under the owned child
run's native directory. Windows audio/COM/AVRT remain operating-system
dependencies. MMCSS Audio/HIGH scheduling is attempted for the capture thread;
unavailability is recorded as normal scheduling, without changing OS policy.

## Budgets, timing and retained data

The defaults offer 160 ms frames, a 2 s application queue and a requested
100 ms native capture buffer. The effective buffer is recorded. Pending
framing, the OS pipe and native buffers are distinct bounded storage; the
queue's peak is not total memory or end-to-end latency. Loopback's silent
render buffer is at least 100 ms. These defaults are starting policies,
not measured p95/SLA claims.

The unchanged startup budget begins at child launch (including JVM/native
initialization and readiness), after parent profile/audit preparation. It is
not a bound on the entire CLI invocation. Bounded stderr records the last
observed startup phase and worker-relative elapsed time; a timeout retains
that context and its typed cause. READY_PUBLISHED in the child alone does not
prove the parent received it within budget. Terminal facts are encoded without
cold JSON or management-bean initialization after STOP.

Startup, capture-through-drain, stop/drain, worker CPU and stopped-source-to-ASR
final are separate clocks. The last begins after source verification and does
not include source-to-caption delay, acoustic propagation or the full STOP
tail. First partial retains the existing ASR session clock. CPU includes
worker startup; peak RSS and simultaneous-source throughput need separate probes.

The capture worker uses only Speech/JDK and the pinned JNA pair; it does not
load the JSON/YAML/reporting stack. Internal binary messages have magic,
version/type, fixed fields, strict UTF-8 and bounded lengths. A malformed or
truncated binary receipt never falls back to a different format. The parent
retains `capture-request.json` plus `.wire`, projects a verified terminal
`.wire` receipt to JSON and links both. The controlled adversary retains an
independent strict JSON seam; it is not the production worker format.

The capture worker retains settings, command, bounded stderr, native facts,
terminal reason and hashes. It does not save a second raw recording. Existing
ASR sessions retain input PCM, revisions and raw/formatted text in the explicit
external work directory for audit. Retention/deletion is operator-owned; do
not point these directories into the checkout. Test audio and transcripts
must not be uploaded as a side effect of reporting.

## VirtualBox target and evidence

The requested deployment is the current Windows VirtualBox guest, with its
emulated High Definition Audio endpoint. Native API probes in this guest are
real device attempts, but do not attest a physical microphone path through
the host. Successful file inference is a separate baseline. Neither a mature
comparison binding nor a fixture pass repairs a reported native glitch.
[Measured guest results and rejected experiments](../../../../../../../../docs/ATF_Speech_Device_Capture.md#virtualbox-capture-investigation).

## Limits and failure ownership

Loopback covers one selected shared render mix. Other outputs, exclusive or
protected streams and a YouTube URL resolver are not implicitly covered.
It can capture a browser's audible playback on that endpoint; it is not
network acquisition or speaker diarization. Both source types can have
independent owners, but are not mixed or echo-cancelled. One ASR owner still
allows one active session; simultaneous sources require separate owners and
an explicit CPU/resource comparison.

Disconnected devices, denied access and incompatible formats preserve typed
diagnostics and native HRESULT. Cancellation never returns `CaptureEvidence`
or a complete transcript. A hung native/pipe operation is contained in the
owned child and terminated after bounded deadlines; cleanup preserves the
primary error and the caller's interrupt. No Windows Job Object containment
for arbitrary detached descendants is claimed.

[Live verification and remaining criteria](../../../../../../../../docs/ATF_Speech_Device_Capture.md) ·
[ASR session atlas](../../streaming/README.md) ·
[streaming quality gate](../../../../../../../../docs/ATF_Speech_Sherpa_Prototype.md).

## Bounded packet timing diagnostics

CapturePacketTrace owns a fixed 32-row diagnostic ring beside the ingress
policy. It records native Start entry/return, first copied packet delay,
wait/read/ingress maxima and the raw position, QPC, flags and byte count of
the final packet, including rejection. WasapiDevice separates event waiting
from loopback clock service. Unknown adapter timings are -1; microphone
clock service is zero after a completed wait because it has no render owner.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
    Native["Native packet"] -->|copy + release| Trace["Bounded timing tail"]
    Trace -->|existing policy| Ingress["Strict ingress"]
    Ingress -->|glitch| Reject["Reject; no final"]
    Trace -->|terminal write only| File["Diagnostic TSV"]
    File -->|consumer projection| Audit["Extent / fallback"]
```

<details>
<summary><strong>Legend — observation is not completion</strong></summary>

- The worker writes capture-packet-trace.tsv once, after native cleanup and
  outside the packet loop. It saves no waveform or additional recording.
- ACCEPTED in a row means that packet entered the existing ingress policy;
  a later fault still invalidates the complete stream. Only the unchanged
  STOP/receipt/count/hash protocol authorizes source completion.
- Older diagnostic rows may be omitted explicitly. PCM is never evicted or
  replayed by the diagnostic ring. The rejected packet remains in the tail.
- Row event/clock-service values describe the most recent await cycle;
  several packets can drain after the same wait. These are elapsed call
  times, including possible descheduling, not pure kernel/CPU measurements.
- UTC is sampled inside a monotonic origin bracket before native Start.
  The bracket is retained; guest time does not establish host/guest clock
  synchronization, DPC/ISR causation or acoustic latency.
- No packet/start is represented by -1, not zero latency. Trace persistence
  failure cannot replace a primary native error or authorize a successful
  capture. The existing binary request/receipt version remains unchanged.

</details>

The consumer projects at most 16384 bytes as a complete diagnostic text body
and retains its external URI/SHA. Missing traces from older runs remain
unknown. Oversized diagnostics are rejected without replacing the source
failure. Recording this context does not relax any startup, stop, native
loss, ASR tail or quality gate.

## Terminal receipt after a transport timeout

After bounded child termination, WindowsPcmSource retains an existing
terminal receipt as secondary diagnostic context and projects valid wire
to JSON. A FAILED receipt preserves its typed native diagnostic. A STOPPED
receipt cannot authorize completion after the primary transport timeout.
Malformed/version/identity errors remain secondary protocol diagnostics;
none replaces TIMEOUT, returns evidence, restarts capture or resends control.
The controlled binary adversary covers FAILED, STOPPED, truncated and foreign
late receipts, including terminal rereads and released child artifacts.
