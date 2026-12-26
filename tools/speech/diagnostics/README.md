# J3 · host and guest diagnostics

Use an already elevated 64-bit PowerShell on the Windows host for real WPR collection. Use the guest exporter after one selected probe. Plan, collection, export, packet continuity and acoustic acceptance have distinct outcomes.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Wpr["Named WPR"] --> Host["Host evidence"]
    VBox["VBox.log"] -->|bounded prefix| Host
    Guest["One guest probe"] -->|same ID| Review["Local correlation"]
    Host --> Review
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- Each WPR action uses the exact ATFJ3Host_<GUID> instance. Recovery is scoped to the same owner.
- Correlation IDs select the experiment. Host and guest clock offsets and uncertainty require independent evidence.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Host collector](Collect-HostAudioTrace.ps1)
- [Guest exporter](Export-GuestProbeEvidence.ps1)
- [WPR profiles](HostAudio.wprp)

</details>

| Owner | Output |
| --- | --- |
| [Collector composition](SpeechDiagnostics.psm1) | Collection, recovery and export. |
| [Evidence helpers](DiagnosticEvidence.ps1) | Local paths, read-only snapshots, hashes and bounded native operations. |
| [WPR profiles](HostAudio.wprp) | Audio/glitch events, process/thread/image context, CSwitch, ReadyThread, DPC and ISR. |

## Host preparation and collection

<details>
<summary><strong>Commands — plan and collect one window</strong></summary>

```powershell
$vbox = 'C:\Users\Cristi\Documents\Codex\Windows 11 VM Clean\Windows 11 VM Clean\Logs\VBox.log'
$plan = Join-Path $env:TEMP ('ATF-J3-plan-' + [Guid]::NewGuid())
./Collect-HostAudioTrace.ps1 -VBoxLog $vbox -Destination $plan -PlanOnly
```

```powershell
$run = Join-Path $env:TEMP ('ATF-J3-host-' + [Guid]::NewGuid())
./Collect-HostAudioTrace.ps1 -VBoxLog $vbox -Destination $run -DurationSeconds 120
```

</details>

- Keep all five scripts/profile files together. Use fresh fixed-drive directories outside checkout, bundle and VM/source paths. Reparse paths are rejected. PlanOnly needs no elevation or log read and starts no ETW.
- Prebuild J3 in TMP. The host window defaults to 60 seconds and accepts 5–180 seconds. Wait for ATF_HOST_TRACE_READY, retain ATF_CORRELATION_ID, then run one explicit guest input.
- Snapshots cover VBox.log and rotations .1/.2/.3 before and after the window, copying the initial open-handle length up to 64 MiB per file. Missing, shortened and oversized inputs are observable.
- The WPR memory profile requests 64 MiB system buffers and 8 MiB event buffers plus overhead. Preserve coverage and loss evidence. Control commands keep a 60-second deadline, raw stdout/stderr and the WPR binary identity.

## Guest export and interrupted runs

<details>
<summary><strong>Commands — exact guest attempt and scoped recovery</strong></summary>

```powershell
$id = 'PASTE-THE-HOST-CORRELATION-GUID'
$export = Join-Path $env:TEMP ('ATF-J3-guest-' + [Guid]::NewGuid())
./Export-GuestProbeEvidence.ps1 -CorrelationId $id -ProbeLabel 'component.MICROPHONE' `
    -CaptureDirectory 'C:\external\device-runs\device-capture-EXACT-ID' -Destination $export
```

```powershell
./Collect-HostAudioTrace.ps1 -RecoverRunDirectory $run
```

</details>

- Give the exporter the exact artifact directory. It whitelists request/command, wire/JSON receipts, packet trace, stderr and failure facts. PCM, recordings, transcripts and models stay outside the export.
- Recovery checks receipt type/schema, original directory, instance and profile hash. The exclusive lease rejects recovery while the collector is active. Only an eligible incomplete run can be stopped.
- RECOVERED_PARTIAL retains prior logs and a fresh ETL. A failed stop attempts cancellation only on the owned instance. Unconfirmed cleanup remains an error.

## Correlation and qualification

- Check hashes and IDs, then identify the VM instance and boot. Treat VBox elapsed time, UTC, host QPC and guest QPC as separate domains.
- In WPA, inspect marker coverage, event/buffer loss and bounded-ring history before scheduling and audio events. Preserve the guest packet's original flags, positions, QPC and error.
- Actual elevated collection, clock calibration and causal analysis require evidence from the intended host/guest pair. Controlled fixtures establish preparation and script contracts.

For the installed selector without collecting a trace, run the [explicit Windows qualification](../../../docs/execution/ATF_Speech_Testing.md#explicit-windows-qualification).

[WPR commands](https://learn.microsoft.com/en-us/windows-hardware/test/wpt/wpr-command-line-options) · [VirtualBox log location](https://docs.oracle.com/en/virtualization/virtualbox/7.2/user/Troubleshooting.html)
