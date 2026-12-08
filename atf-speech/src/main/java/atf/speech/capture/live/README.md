# Windows capture · device and completion contracts

Opt-in Windows capture delivers PCM from a microphone or a selected render source. The WASAPI worker owns devices and native resources. The Java parent owns transport, STOP admission and composition with the persistent recognizer.

```mermaid
flowchart LR
    Device["WASAPI worker"] -->|copies| Queue["PCM ingress"]
    Queue -->|ordered frames| Session["ASR session"]
    Queue -->|STOP proof| Gate["Delivery gate"]
    Gate -->|permits finish| Session
    Gate -.->|failure| Cancel["Cancel"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- A separate writer publishes PCM. The native producer enqueues without waiting on pipe writes.
- Verified STOP correlates receipt, delivered positions, counts and SHA-256 with ASR input before finish.
- A failure cancels the existing prefix. No hidden restart or replay supplies replacement PCM.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Device ownership](WasapiDevice.java)
- [Worker and parent boundary](WindowsPcmSource.java)
- [ASR composition](LiveSpeechTranscriber.java)

</details>

| Boundary | Owner and contract |
| --- | --- |
| `CaptureSettings` | Source, endpoint ID or role, frame/queue/native buffer and wall/start/stop budgets. Strict profile. |
| `WasapiDevice` | Owns STA, shared-mode capture, native packet release and COM/handle cleanup. Loopback can service an owned silent render clock. |
| `CaptureIngress` · `CapturePipe` | BoundedPcmBuffer and separate READY/PCM publication. Overflow rejects the prefix. |
| `CaptureWire` · `CaptureProtocol` | Bounded versioned binary request/READY/receipt with strict UTF-8. The parent projects verified wire facts to JSON. |
| `LiveSpeechCommand` · `LiveSpeechTranscriber` | Explicit start, revisable partials, terminal drain and verification prior to composite FINAL. |

<a id="explicit-profile-and-operation"></a>

## Explicit source and operation

<details>
<summary><strong>Example — selected render mix</strong></summary>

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

</details>

- MICROPHONE selects input. A blank endpointId resolves the chosen role at startup. CONSOLE, MULTIMEDIA and COMMUNICATIONS are explicit. --list enumerates without starting capture.
- SYSTEM_LOOPBACK selects a shared render endpoint. endpointId process:<pid> is an explicit process-tree route on Windows build 20348 or later. READY and STOP record the PID. Activation failure is terminal.
- Use LiveSpeechCommand <capture.yaml> <sherpa.yaml> with the resolved application classpath. Wait for Capturing after OPEN and device readiness. Enter requests STOP/drain. Ctrl+C, stdin EOF, wall limit or capture failure cancels.
- A verified run prints FINAL, the absolute TXT path, ASR_UNVERIFIED and the capture evidence directory. The label marks the reference-based verdict as absent.

<a id="bounded-packet-timing-diagnostics"></a>

## Packet integrity and timing

```mermaid
flowchart LR
    Packet["Native packet"] -->|copy / release| Ingress["Strict ingress"]
    Ingress -->|terminal snapshot| Trace["Diagnostic TSV"]
    Qpc["Guest QPC"] -->|correlates| Trace
    Ingress -.->|loss| Fail["Capture failure"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- The 32-row ring holds a diagnostic tail, including the rejected packet. It never evicts PCM.
- ACCEPTED labels one ingress outcome. Only the STOP receipt proves source completion.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Packet trace](CapturePacketTrace.java)
- [Ingress policy](CaptureIngress.java)
- [Device checks](../../../../../../../../docs/ATF_Speech_Device_Capture.md)

</details>

- The packet lease must copy and release successfully. Only native SILENT permits zero-filled bytes without pointer access. Process loopback compares two copies inside one lease. A mismatch retains byte offset and packet size.
- The first packet defines the observed boundary. Later glitches, timestamp errors, unknown flags or backwards native position reject the prefix. Repeated positions are distinct from QPC regressions. A clock regression alone does not prove PCM loss.
- Canonical positions count delivered PCM. Raw device positions and QPC remain separate through resampling. No packet is a rejected source. A genuine SILENT packet contributes real samples and a hash.
- Frame default is 160 ms, queue 2 s and requested native buffer 100 ms. Capture saves the effective buffer. Startup, capture/drain, STOP, worker CPU and post-verification ASR finalization use separate clocks.
- capture-packet-trace.tsv is written once after cleanup. Keep canonical offsets, device/QPC coordinates and the terminal frequency/sample bracket. WASAPI packet QPC uses 100 ns units. Unavailable timings use -1.
- If transport times out, preserve the original error and terminal diagnostics. A child receipt or zero exit alone cannot establish that the parent received complete PCM. Keep native logs, receipts and ASR artifacts outside the checkout.

## Physical acceptance

The declared target is a Windows VirtualBox guest using an emulated High Definition Audio endpoint. Guest attempts establish the observed boundary. Physical microphone continuity, under-load loopback and acoustic fidelity still require joint evidence. Shared render mix covers audible playback on the selected endpoint. Browser-origin audio and diarization require their own contracts.

[Guest investigation](../../../../../../../../docs/ATF_Speech_Device_Capture.md#virtualbox-capture-investigation) · [Source workflows](../../../../../../../../docs/ATF_Speech_Source_Workflows.md) · [ASR sessions](../../streaming/README.md)
