Set-StrictMode -Version Latest
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'DiagnosticEvidence.ps1')

function Save-HostReceipt($Receipt, [string]$Directory) { Write-DiagnosticJson (Join-Path $Directory 'host-collection.json') $Receipt }
function Get-AtfHostProfileSelector([string]$Profile) { $Profile + '!ATFJ3Host.Light' }
function Invoke-HostWpr($Receipt, [string]$Directory, [string]$Label, [string[]]$ToolArguments) {
    $result=Invoke-DiagnosticNative (Join-Path $env:WINDIR 'System32/wpr.exe') ($ToolArguments + @('-instancename',$Receipt.instanceName)) $Directory $Label
    $Receipt.commands += $result
    Save-HostReceipt $Receipt $Directory
    $result
}
function Copy-HostLogs($Receipt, [string]$Directory, [string]$Phase) {
    $folder=Join-Path $Directory $Phase; [void][IO.Directory]::CreateDirectory($folder)
    foreach ($suffix in @('', '.1', '.2', '.3')) {
        $source=$Receipt.vboxLog + $suffix
        if (-not (Test-Path -LiteralPath $source -PathType Leaf)) {
            if ($suffix -eq '') { throw 'The active VBox.log is missing; no trace is started without its source.' }
            $Receipt.snapshots += [ordered]@{ source=$source; phase=$Phase; status='NOT_PRESENT' }; continue
        }
        [void](Assert-DiagnosticPath $source)
        $snapshot=Copy-DiagnosticSnapshot $source (Join-Path $folder ('VBox.log'+$suffix))
        $snapshot.phase=$Phase; $snapshot.status='COPIED_PREFIX'; $Receipt.snapshots += $snapshot
    }
    Save-HostReceipt $Receipt $Directory
}
function Assert-DiagnosticHost {
    if (-not (Test-DiagnosticAdministrator)) { throw 'Run collection from an already elevated host PowerShell. No elevation or privilege change is performed.' }
    $machine=Get-CimInstance Win32_ComputerSystem -OperationTimeoutSec 5
    if (($machine.Manufacturer + ' ' + $machine.Model) -match 'VirtualBox|innotek') { throw 'This is the VirtualBox guest. Use PlanOnly here; actual host collection belongs on the host.' }
}
function Wait-DiagnosticWindow([int]$Seconds) {
    $clock=[Diagnostics.Stopwatch]::StartNew()
    while ($clock.Elapsed.TotalSeconds -lt $Seconds) { Start-Sleep -Milliseconds 250 }
}
function Stop-OwnedHostTrace($Receipt, [string]$Directory, [string]$Label) {
    $Receipt.cleanup='UNCONFIRMED / stop attempted'
    $file=Join-Path $Directory ('host-' + $Label + '-' + [Guid]::NewGuid().ToString('N') + '.etl')
    $stopped=Invoke-HostWpr $Receipt $Directory ($Label+'-stop') @('-stop',$file,'-skipPdbGen')
    if (-not $stopped.timedOut -and $stopped.exitCode -eq 0) {
        $Receipt.cleanup='STOPPED / owned instance only'
        if (-not (Test-Path -LiteralPath $file -PathType Leaf) -or (Get-Item -LiteralPath $file).Length -eq 0) { throw 'WPR returned zero without a nonempty ETL; collection is not accepted.' }
        $Receipt.trace=[ordered]@{ path=$file; bytes=(Get-Item -LiteralPath $file).Length; sha256=(Get-DiagnosticHash $file) }
        return
    }
    $cancelled=Invoke-HostWpr $Receipt $Directory ($Label+'-cancel') @('-cancel')
    if ($cancelled.timedOut -or $cancelled.exitCode -ne 0) { $Receipt.cleanup='UNCONFIRMED / inspect the exact owned instance; never cancel another session' }
    else { $Receipt.cleanup='CANCELLED / owned instance only; trace incomplete' }
    throw 'Owned trace stop failed; scoped cancel was attempted and logs were retained.'
}
function Invoke-AtfHostTrace {
    [CmdletBinding()]
    param([Parameter(Mandatory=$true)][string]$Destination, [Parameter(Mandatory=$true)][string]$VBoxLog,
        [ValidateRange(5,180)][int]$DurationSeconds=60, [Guid]$CorrelationId=[Guid]::NewGuid(), [switch]$PlanOnly)
    if ([Environment]::OSVersion.Platform -ne [PlatformID]::Win32NT -or -not [Environment]::Is64BitProcess) { throw 'Windows host diagnostics require 64-bit Windows PowerShell.' }
    if ($CorrelationId -eq [Guid]::Empty) { throw 'A nonempty correlation ID is required.' }
    $source=Assert-DiagnosticPath $VBoxLog
    if ([IO.Path]::GetFileName($source) -ine 'VBox.log') { throw 'Select the active VBox.log explicitly.' }
    $sourceRoot=[IO.Path]::GetDirectoryName($source)
    if ([IO.Path]::GetFileName($sourceRoot) -ieq 'Logs') { $sourceRoot=[IO.Path]::GetDirectoryName($sourceRoot) }
    $directory=New-DiagnosticDirectory $Destination $sourceRoot
    $lease=[IO.File]::Open((Join-Path $directory 'controller.lock'),[IO.FileMode]::CreateNew,[IO.FileAccess]::Write,[IO.FileShare]::None)
    $id=$CorrelationId.ToString('N'); $profile=Join-Path $directory 'HostAudio.wprp'
    $traceTemp=Join-Path $directory 'etw-temp'; [void][IO.Directory]::CreateDirectory($traceTemp)
    $receipt=[ordered]@{ schemaVersion=1; kind='ATF_J3_HOST_DIAGNOSTICS'; correlationId=$CorrelationId.ToString(); directory=$directory; instanceName=('ATFJ3Host_'+$id);
        state='PREPARING'; durationSeconds=$DurationSeconds; vboxLog=$source; machine=(Get-DiagnosticMachine); commands=@(); snapshots=@(); trace=$null;
        profileSha256=''; startAttempted=$false; cleanup='NOT_REQUIRED'; error=$null; acceptance='NOT_ASSESSED / collection is not audio acceptance';
        traceCoverage='Bounded memory ring; beginning may be overwritten. Event/buffer loss and marker coverage require WPA review.' }
    $attempted=$false; $cleanupAttempted=$false; $primary=$null
    try {
        $template=[IO.File]::ReadAllText((Join-Path $PSScriptRoot 'HostAudio.wprp'))
        [IO.File]::WriteAllText($profile,$template.Replace('__RUN_ID__',$id),[Text.UTF8Encoding]::new($false))
        $receipt.profileSha256=Get-DiagnosticHash $profile
        $receipt.bundle=@(foreach ($name in @('DiagnosticEvidence.ps1','SpeechDiagnostics.psm1','Collect-HostAudioTrace.ps1','Export-GuestProbeEvidence.ps1','HostAudio.wprp')) {
            [ordered]@{file=$name;sha256=(Get-DiagnosticHash (Join-Path $PSScriptRoot $name))}
        })
        $receipt.state= $(if ($PlanOnly) { 'PLAN_ONLY / no trace or source snapshot' } else { 'PREFLIGHT' })
        Save-HostReceipt $receipt $directory
        if ($PlanOnly) { return $receipt }
        Assert-DiagnosticHost
        $wpr=Join-Path $env:WINDIR 'System32/wpr.exe'
        $receipt.tool=[ordered]@{path=$wpr;sha256=(Get-DiagnosticHash $wpr);fileVersion=[Diagnostics.FileVersionInfo]::GetVersionInfo($wpr).FileVersion}
        Copy-HostLogs $receipt $directory 'before'
        $receipt.state='START_ATTEMPTED'; $receipt.startAttempted=$true; $receipt.cleanup='UNCONFIRMED / start attempted'; Save-HostReceipt $receipt $directory; $attempted=$true
        Assert-DiagnosticNative (Invoke-HostWpr $receipt $directory 'start' @('-start',(Get-AtfHostProfileSelector $profile),'-recordtempto',$traceTemp))
        Assert-DiagnosticNative (Invoke-HostWpr $receipt $directory 'ready-marker' @('-marker',('ATFJ3|'+$id+'|HOST_READY')))
        $receipt.state='RUNNING'; $receipt.ready=Get-DiagnosticClock; Save-HostReceipt $receipt $directory
        Write-Host ('ATF_CORRELATION_ID='+$CorrelationId.ToString())
        Write-Host ('ATF_HOST_TRACE_READY='+$directory)
        Wait-DiagnosticWindow $DurationSeconds
        Assert-DiagnosticNative (Invoke-HostWpr $receipt $directory 'end-marker' @('-marker',('ATFJ3|'+$id+'|HOST_WINDOW_END')))
        $receipt.windowEnded=Get-DiagnosticClock
        Assert-DiagnosticNative (Invoke-HostWpr $receipt $directory 'status' @('-status','collectors','-details'))
        $cleanupAttempted=$true; Stop-OwnedHostTrace $receipt $directory 'normal'
        Copy-HostLogs $receipt $directory 'after'; $receipt.state='COLLECTED / trace review pending'
    } catch { $primary=$_; $receipt.error=$_.Exception.ToString(); $receipt.state='FAILED' }
    finally {
        try {
            if ($attempted -and -not $cleanupAttempted) {
                try { Stop-OwnedHostTrace $receipt $directory 'cleanup' }
                catch { if ($null -eq $primary) { $primary=$_ }; $receipt.state='FAILED' }
            }
            $receipt.finished=Get-DiagnosticClock; Save-HostReceipt $receipt $directory
        } finally { $lease.Dispose() }
    }
    if ($null -ne $primary) { throw $primary }
    $receipt
}
function Repair-AtfHostTrace {
    [CmdletBinding()]
    param([Parameter(Mandatory=$true)][string]$RunDirectory)
    $directory=Assert-DiagnosticPath $RunDirectory
    $path=Join-Path $directory 'host-collection.json'
    if (-not (Test-Path -LiteralPath $path -PathType Leaf) -or (Get-Item -LiteralPath $path).Length -gt 1048576) { throw 'Missing or oversized owned host receipt.' }
    $decoded=Get-Content -LiteralPath $path -Raw -Encoding UTF8 | ConvertFrom-Json
    $receipt=[ordered]@{}; foreach ($property in $decoded.PSObject.Properties) { $receipt[$property.Name]=$property.Value }
    $id=[Guid]::Parse($receipt.correlationId)
    if ($receipt.schemaVersion -ne 1 -or $receipt.kind -ne 'ATF_J3_HOST_DIAGNOSTICS' -or $id -eq [Guid]::Empty -or $receipt.directory -ine $directory -or
        $receipt.instanceName -cne ('ATFJ3Host_'+$id.ToString('N')) -or $receipt.state -notin @('START_ATTEMPTED','RUNNING','FAILED') -or -not $receipt.startAttempted -or
        $receipt.cleanup -match '^(STOPPED|CANCELLED)') { throw 'Receipt is not an eligible owned interrupted collection.' }
    if ((Get-DiagnosticHash (Join-Path $directory 'HostAudio.wprp')) -cne $receipt.profileSha256) { throw 'Owned profile integrity mismatch; no trace command was sent.' }
    Assert-DiagnosticHost
    $lease=[IO.File]::Open((Join-Path $directory 'controller.lock'),[IO.FileMode]::Open,[IO.FileAccess]::Write,[IO.FileShare]::None)
    try {
        Stop-OwnedHostTrace $receipt $directory 'recovery'
        $receipt.state='RECOVERED_PARTIAL / original recording may be incomplete'; $receipt.cleanup='STOPPED / owned instance only'; $receipt.finished=Get-DiagnosticClock
    } catch { $receipt.state='FAILED'; $receipt.error=$_.Exception.ToString(); throw }
    finally { try { Save-HostReceipt $receipt $directory } finally { $lease.Dispose() } }
    $receipt
}
function Export-AtfGuestProbe {
    [CmdletBinding()]
    param([Parameter(Mandatory=$true)][string]$CaptureDirectory, [Parameter(Mandatory=$true)][string]$Destination,
        [Parameter(Mandatory=$true)][Guid]$CorrelationId, [Parameter(Mandatory=$true)][ValidatePattern('^[A-Za-z0-9_.-]{1,100}$')][string]$ProbeLabel)
    if ($CorrelationId -eq [Guid]::Empty) { throw 'A nonempty host correlation ID is required.' }
    $source=Assert-DiagnosticPath $CaptureDirectory
    if (-not (Test-Path -LiteralPath (Join-Path $source 'capture-request.json') -PathType Leaf)) { throw 'Select one explicit J3 capture artifact directory.' }
    $directory=New-DiagnosticDirectory $Destination $source
    $receipt=[ordered]@{schemaVersion=1;kind='ATF_J3_GUEST_PROBE_EXPORT';correlationId=$CorrelationId.ToString();probeLabel=$ProbeLabel;source=$source;
        exportedClock=(Get-DiagnosticMachine);state='COPYING';files=@();missing=@();error=$null;acceptance='NOT_ASSESSED / export time is not capture time; no cross-machine clock alignment or audio PASS'}
    try {
        foreach ($name in @('capture-request.json','capture-request.wire','capture-command.json','capture-worker-receipt.json','capture-worker-receipt.wire','capture-packet-trace.tsv',
                'capture.stderr.log','capture-failure.txt','capture-delivery.json','live-speech-receipt.json','live-speech-failure.txt')) {
            $file=Join-Path $source $name
            if (Test-Path -LiteralPath $file -PathType Leaf) { [void](Assert-DiagnosticPath $file); $receipt.files += Copy-DiagnosticSnapshot $file (Join-Path $directory $name) }
            else { $receipt.missing += $name }
        }
        $receipt.state='EXPORTED / completeness and source outcome not assessed'
    } catch { $receipt.state='FAILED'; $receipt.error=$_.Exception.ToString(); throw }
    finally { Write-DiagnosticJson (Join-Path $directory 'guest-probe.json') $receipt }
    $receipt
}
Export-ModuleMember -Function Invoke-AtfHostTrace,Repair-AtfHostTrace,Export-AtfGuestProbe
