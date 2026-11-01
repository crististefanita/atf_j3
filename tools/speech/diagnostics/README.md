# ATF J3 — host and guest diagnostic collection

## In brief

Run the host collector on the Windows host, with an already elevated 64-bit
PowerShell that permits these local scripts. Use the guest exporter in J3
after one explicit probe. Preparation, collection, export and audio acceptance
are separate outcomes. Neither script starts a VM, changes its configuration,
changes VirtualBox logging categories, opens a microphone, downloads software or uploads
evidence. J3 capture/ASR thresholds and replay policy remain unchanged.

| Entry point | Owner and output |
|---|---|
| [Collect-HostAudioTrace.ps1](Collect-HostAudioTrace.ps1) | host-only WPR lifecycle, VBox.log snapshots and ownership receipt |
| [Export-GuestProbeEvidence.ps1](Export-GuestProbeEvidence.ps1) | one selected guest capture directory; bounded metadata export |
| [SpeechDiagnostics.psm1](SpeechDiagnostics.psm1) | collection/recovery/export composition |
| [DiagnosticEvidence.ps1](DiagnosticEvidence.ps1) | local paths, read-only snapshots, clocks, hashes and bounded native control |
| [HostAudio.wprp](HostAudio.wprp) | audio performance/glitch events, process/thread/image context, CSwitch, ReadyThread, DPC and ISR |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    VBox["Host VBox.log"] -->|read-only prefix| Host["Host evidence"]
    WPR["Named WPR instance"] -->|bounded window| Host
    Probe["One J3 probe"] -->|explicit directory| Guest["Guest evidence"]
    Host -->|same correlation ID| Review["Clock + coverage review"]
    Guest -->|raw clock domains| Review
```

<details>
<summary><strong>Legend — collected evidence has limited authority</strong></summary>

- WPR control always ends with the exact `-instancename ATFJ3Host_<GUID>`.
  Start/marker/status/stop/cancel never target the default instance. Collector
  names also contain that run ID. A busy or unsupported trace fails; other
  sessions are not stopped to make room.
- The memory profile requests 64 MiB of system buffers and 8 MiB of event
  buffers, plus implementation overhead. It can overwrite earlier trace
  context. Native status is retained without interpreting localized text.
  Zero exit, a nonempty ETL or two markers does not certify loss-free coverage.
- VBox snapshots copy exactly the opened handle's initial length, up to
  64 MiB per file. Later append/rotation is possible and recorded as such.
  Oversized/shortened files fail explicitly. The source is never edited;
  failed partial copies remain diagnostic artifacts.
- Correlation ID links the selected experiment. Host/guest UTC may differ;
  their QPC epochs must not be subtracted. Export time is not capture time.
  Clock offset/drift and uncertainty require independent evidence.

</details>

## Prepare on the host

Copy this complete directory, or the prepared ZIP, to a fresh host folder.
Keep the five script/profile files together. The bundle is independent of
Java, Maven, J3 source, models and a writable guest share. No new VirtualBox
share is needed. Script source hashes and the generated profile hash enter
the receipt. Outputs must be fresh local fixed-drive directories, outside
the checkout, bundle and VM/source directory; reparse paths are refused.

The current operator-provided host log is:

```text
C:\Users\Cristi\Documents\Codex\Windows 11 VM Clean\Windows 11 VM Clean\Logs\VBox.log
```

That path is not available through the guest's current X: mapping. It is a
locator supplied by the operator, not evidence already read by J3.

A plan requires no administrator token and does not read VBox.log or start
ETW. Choose a separate destination for the later real collection:

```powershell
$vbox = 'C:\Users\Cristi\Documents\Codex\Windows 11 VM Clean\Windows 11 VM Clean\Logs\VBox.log'
$plan = Join-Path $env:TEMP ('ATF-J3-plan-' + [Guid]::NewGuid())
./Collect-HostAudioTrace.ps1 -VBoxLog $vbox -Destination $plan -PlanOnly
```

## Collect one bounded window

Prebuild J3 in TMP before starting host tracing. Use an already permitted,
elevated host shell. Scripts do not elevate, change execution policy, grant
privileges, change timer/power settings or install WPR/WPA. A VirtualBox guest
is refused for real host collection. The default window is 60 seconds;
the diagnostic window accepts 5–180 seconds and does not change J3 budgets.

```powershell
$run = Join-Path $env:TEMP ('ATF-J3-host-' + [Guid]::NewGuid())
./Collect-HostAudioTrace.ps1 -VBoxLog $vbox -Destination $run -DurationSeconds 120
```

Wait for `ATF_HOST_TRACE_READY`, then copy `ATF_CORRELATION_ID`. Run one
explicit microphone or loopback invocation in the guest. Use a new window
and ID for the next case; an uncertain source is not restarted or replayed.
Useful existing cases are DeviceCaptureComponentTest and LiveCaptureE2eTest;
select the intended source invocation in the prepared TMP run configuration.
Do not include a build, model download or unrelated workload changes in the
measurement window. Existing unrelated workloads remain running.

The collector snapshots active VBox.log and rotations .1/.2/.3 before and
after the window. Missing rotations are explicit. WPR records HOST_READY and
HOST_WINDOW_END markers with the ID, then retains collector status and saves
a new ETL with `-skipPdbGen`. Native commands have their own 60-second control
deadline and unique byte-preserving stdout/stderr files with hashes. WPR
file version/hash are observed during host preflight. Trace temporary files
stay in the owned output directory. A timeout or failed stop never becomes
COLLECTED. `finally` attempts cleanup only for this invocation's instance.

## Export the exact guest attempt

After the probe returns, select its artifact directory printed by J3. The
exporter does not search by newest filename, infer ASR identity or launch
anything. Keep a distinct ID/label per selected experiment:

```powershell
$id = 'PASTE-THE-HOST-CORRELATION-GUID'
$export = Join-Path $env:TEMP ('ATF-J3-guest-' + [Guid]::NewGuid())
./Export-GuestProbeEvidence.ps1 -CorrelationId $id -ProbeLabel 'component.MICROPHONE' `
    -CaptureDirectory 'C:\external\device-runs\device-capture-EXACT-ID' -Destination $export
```

The whitelist includes request/command, native wire/JSON receipt, bounded
packet trace, stderr, failure and optional delivery/composite receipts.
Missing files remain explicit. PCM, recordings, transcripts and models are
excluded. Existing artifacts are read-only prefix snapshots; export does not
certify that a still-changing source directory was complete. Copy the host
and guest output directories together for local analysis through an existing
authorized transfer route; these scripts do not create a transfer service.

## Interrupted collection

A forcibly closed controller can leave its bounded memory trace active.
Retain the original output directory. Recovery checks the receipt's kind,
schema, ID-derived instance, original directory and generated profile hash.
An exclusive controller lease refuses recovery while the collector is alive.
PLAN_ONLY, preflight-only, completed and confirmed-cancelled receipts cannot
authorize another stop. Recovery saves a fresh ETL and retains prior logs:

```powershell
./Collect-HostAudioTrace.ps1 -RecoverRunDirectory $run
```

Recovery is marked RECOVERED_PARTIAL. A failed stop attempts cancel only on
the same named instance. Unconfirmed cleanup remains an error in the receipt;
there is no default-instance or global cleanup fallback. Retention/deletion
of output is operator-owned.

## Correlation and closure

1. Verify source/bundle/profile/output hashes and the same correlation ID.
2. Identify the VM instance/boot from the raw VBox headers and process context.
   VBox elapsed timestamps, UTC, host QPC and guest QPC are distinct domains.
3. Inspect host ETL in an already available WPA: marker coverage, event/buffer
   loss and bounded-ring history first, then VirtualBoxVM scheduling, DPC/ISR
   and audio events. Host events do not measure guest DPC/ISR automatically.
4. Preserve the guest packet's original flags/positions/QPC and primary error.
   Use its UTC origin bracket only with measured clock-offset uncertainty.
5. Keep technical delivery, physical continuity and acoustic quality separate.
   Logs and temporal coincidence alone do not establish the cause of a glitch.

Actual elevated host collection, ETL coverage, host/guest clock calibration
and causal analysis remain acceptance work. Profile enumeration and controlled
fixtures are preparation evidence. Windows PowerShell 5.1 syntax and allowed
PowerShell 7 execution are checked separately; restricted script policy is
reported rather than changed. No Reporting implementation or binary changes.

Primary contracts: [WPR commands and named instances](https://learn.microsoft.com/en-us/windows-hardware/test/wpt/wpr-command-line-options),
[kernel keywords](https://learn.microsoft.com/en-us/windows-hardware/test/wpt/keyword--in-systemprovider-),
[multiplexed system tracing](https://learn.microsoft.com/en-us/windows/win32/etw/configuring-and-starting-a-systemtraceprovider-session),
and [VirtualBox log location](https://docs.oracle.com/en/virtualization/virtualbox/7.2/user/Troubleshooting.html).
