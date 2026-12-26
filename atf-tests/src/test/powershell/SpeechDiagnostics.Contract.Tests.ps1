param([Parameter(Mandatory=$true)][string]$RepositoryRoot, [Parameter(Mandatory=$true)][string]$WorkDirectory)
$ErrorActionPreference='Stop'; Set-StrictMode -Version Latest
$bundle=Join-Path $RepositoryRoot 'tools/speech/diagnostics'
$script:checks=0; $script:fixtureNumber=0
function Check([bool]$Condition,[string]$Message) { if (-not $Condition) { throw $Message }; $script:checks++ }
function Reject([scriptblock]$Action,[string]$Message) {
    $caught=$false
    try { & $Action | Out-Null } catch { $caught=$true }
    Check $caught $Message
}
function Fixture([string]$Mode='normal') {
    Remove-Module SpeechDiagnostics -Force -ErrorAction SilentlyContinue
    $module=Import-Module (Join-Path $bundle 'SpeechDiagnostics.psm1') -Force -PassThru
    & $module {
        param($mode)
        $script:fixtureMode=$mode; $script:fixtureCalls=[Collections.Generic.List[object]]::new()
        function script:Assert-DiagnosticHost { if ($script:fixtureMode -eq 'denied') { throw 'Fixture host preflight denied' } }
        function script:Wait-DiagnosticWindow { param($Seconds) }
        function script:Invoke-DiagnosticNative {
            param($Executable,$ToolArguments,$Directory,$Label,$TimeoutSeconds)
            $script:fixtureCalls.Add([pscustomobject]@{arguments=$ToolArguments;label=$Label})
            $code=0
            if ($script:fixtureMode -eq 'start-fail' -and $Label -in @('start','cleanup-stop')) { $code=1 }
            if ($script:fixtureMode -in @('marker-fail','marker-cleanup-fail') -and $Label -eq 'ready-marker') { $code=1 }
            if ($script:fixtureMode -eq 'marker-cleanup-fail' -and $Label -in @('cleanup-stop','cleanup-cancel')) { $code=1 }
            if ($ToolArguments[0] -eq '-stop' -and $code -eq 0 -and $script:fixtureMode -ne 'no-etl') {
                [IO.File]::WriteAllText($ToolArguments[1],'TEST_FIXTURE / not an actual ETW recording')
            }
            [ordered]@{operation=$Label;arguments=$ToolArguments;timedOut=$false;exitCode=$code;fixture='NO NATIVE COMMAND EXECUTED'}
        }
    } $Mode
    $script:fixtureNumber++
    $root=Join-Path $WorkDirectory ('fixture-'+$script:fixtureNumber)
    $logs=Join-Path $root ('VM $MASK & literal-'+[char]0x0219+'/Logs'); [void][IO.Directory]::CreateDirectory($logs)
    $log=Join-Path $logs 'VBox.log'; [IO.File]::WriteAllText($log,'00:00:00.000000 VirtualBox TEST_FIXTURE; no host acceptance')
    [IO.File]::WriteAllText(($log+'.1'),'prior TEST_FIXTURE')
    [pscustomobject]@{module=$module;root=$root;log=$log;hash=(Get-FileHash -LiteralPath $log).Hash;destination=(Join-Path $root 'output with spaces $0')}
}
function Receipt($Fixture) { Get-Content -LiteralPath (Join-Path $Fixture.destination 'host-collection.json') -Raw | ConvertFrom-Json }
function Calls($Fixture) { ,@(& $Fixture.module { $script:fixtureCalls.ToArray() }) }

$f=Fixture
$r=Invoke-AtfHostTrace -Destination $f.destination -VBoxLog $f.log -PlanOnly
Check ($r.state -like 'PLAN_ONLY*') 'Plan must explicitly deny actual collection'
Check ((Calls $f).Count -eq 0) 'Plan must not issue native commands'
Check (-not (Test-Path -LiteralPath (Join-Path $f.destination 'before'))) 'Plan must not snapshot the source'
Reject { Invoke-AtfHostTrace -Destination $f.destination -VBoxLog $f.log -PlanOnly } 'Existing output must be refused'
Reject { Invoke-AtfHostTrace -Destination (Join-Path $RepositoryRoot 'forbidden-host-output') -VBoxLog $f.log -PlanOnly } 'Checkout output must be refused'
Reject { Invoke-AtfHostTrace -Destination (Join-Path ([IO.Path]::GetDirectoryName($f.log)) 'forbidden') -VBoxLog $f.log -PlanOnly } 'VM log output must be refused'
Reject { Repair-AtfHostTrace -RunDirectory $f.destination } 'Plan receipts must never authorize recovery'
Reject { Invoke-AtfHostTrace -Destination '\\server\share\output' -VBoxLog $f.log -PlanOnly } 'UNC output must be refused'

$f=Fixture
$r=Invoke-AtfHostTrace -Destination $f.destination -VBoxLog $f.log -DurationSeconds 5
Check ($r.state -like 'COLLECTED*') 'Controlled happy path did not collect'
Check ($r.acceptance -like 'NOT_ASSESSED*') 'Collection must not certify audio'
Check ($r.snapshots.Count -eq 8) 'Missing rotations must remain explicit in both phases'
Check ((Get-FileHash -LiteralPath $f.log).Hash -eq $f.hash) 'Source VBox.log was modified'
Check ((Get-FileHash -LiteralPath (Join-Path $f.destination 'before/VBox.log')).Hash -eq $f.hash) 'Snapshot bytes changed'
$start = (Calls $f) | Where-Object label -eq 'start'
Check ($start.arguments[0] -ceq '-start' -and
    $start.arguments[1] -ceq ((Join-Path $f.destination 'HostAudio.wprp') + '!ATFJ3Host.Light')) 'The start command must use the rendered Light profile selector'
foreach ($call in (Calls $f)) {
    Check ($call.arguments[-2] -eq '-instancename' -and $call.arguments[-1] -eq $r.instanceName) 'Unscoped native trace command'
    Check ($call.arguments -notcontains '-filemode') 'Unbounded WPR file mode is forbidden'
}
Check ($null -ne $r.trace.sha256) 'ETL digest missing'
Reject { Repair-AtfHostTrace -RunDirectory $f.destination } 'A completed receipt cannot authorize another stop'

foreach ($mode in @('denied','start-fail','marker-fail','marker-cleanup-fail','no-etl')) {
    $f=Fixture $mode
    Reject { Invoke-AtfHostTrace -Destination $f.destination -VBoxLog $f.log -DurationSeconds 5 } ('Expected failure: '+$mode)
    $r=Receipt $f
    Check ($r.state -eq 'FAILED') ('Failure relabeled as success: '+$mode)
    if ($mode -eq 'denied') { Check ((Calls $f).Count -eq 0) 'Preflight refusal must not start or cancel ETW' }
    if ($mode -eq 'start-fail') { Check ($r.cleanup -like 'CANCELLED*') 'Scoped cancellation not retained' }
    if ($mode -eq 'marker-cleanup-fail') {
        Check ($r.error -like '*ready-marker*') 'Cleanup replaced primary marker failure'
        Check ($r.cleanup -like 'UNCONFIRMED*') 'Unconfirmed cleanup was hidden'
    }
    if ($mode -eq 'no-etl') { Check ($r.cleanup -like 'STOPPED*' -and $null -eq $r.trace) 'Zero-without-ETL cannot certify collection or trigger unrelated cleanup' }
}

$f=Fixture
$null=Invoke-AtfHostTrace -Destination $f.destination -VBoxLog $f.log -PlanOnly
$r=Receipt $f; $r.state='RUNNING'; $r.startAttempted=$true; $r.cleanup='UNCONFIRMED / TEST_FIXTURE'
$path=Join-Path $f.destination 'host-collection.json'; $r | ConvertTo-Json -Depth 16 | Set-Content -LiteralPath $path -Encoding UTF8
$lease=[IO.File]::Open((Join-Path $f.destination 'controller.lock'),[IO.FileMode]::Open,[IO.FileAccess]::Write,[IO.FileShare]::None)
try { Reject { Repair-AtfHostTrace -RunDirectory $f.destination } 'Recovery must refuse a live controller lease' } finally { $lease.Dispose() }
Check ((Calls $f).Count -eq 0) 'A live lease refusal issued native commands'
$r=Repair-AtfHostTrace -RunDirectory $f.destination
Check ($r.state -like 'RECOVERED_PARTIAL*') 'Recovery must not invent a complete original trace'

$f=Fixture
$null=Invoke-AtfHostTrace -Destination $f.destination -VBoxLog $f.log -PlanOnly
$r=Receipt $f; $r.state='RUNNING'; $r.startAttempted=$true; $r.cleanup='UNCONFIRMED'; $r.instanceName='UnrelatedTraceSession'
$r | ConvertTo-Json -Depth 16 | Set-Content -LiteralPath (Join-Path $f.destination 'host-collection.json') -Encoding UTF8
Reject { Repair-AtfHostTrace -RunDirectory $f.destination } 'Tampered instance must not be controlled'
Check ((Calls $f).Count -eq 0) 'Tampered ownership issued commands'

$f=Fixture
$null=Invoke-AtfHostTrace -Destination $f.destination -VBoxLog $f.log -PlanOnly
$r=Receipt $f; $r.state='RUNNING'; $r.startAttempted=$true; $r.cleanup='UNCONFIRMED'
$r | ConvertTo-Json -Depth 16 | Set-Content -LiteralPath (Join-Path $f.destination 'host-collection.json') -Encoding UTF8
[IO.File]::AppendAllText((Join-Path $f.destination 'HostAudio.wprp'),'tampered')
Reject { Repair-AtfHostTrace -RunDirectory $f.destination } 'Changed profile must refuse recovery'
Check ((Calls $f).Count -eq 0) 'Changed profile issued native commands'

$capture=Join-Path $WorkDirectory 'guest-source'; [void][IO.Directory]::CreateDirectory($capture)
[IO.File]::WriteAllText((Join-Path $capture 'capture-request.json'),'TEST_FIXTURE request')
[IO.File]::WriteAllText((Join-Path $capture 'capture-packet-trace.tsv'),'TEST_FIXTURE rejected packet')
[IO.File]::WriteAllText((Join-Path $capture 'stream-input.pcm'),'operational audio must not be exported')
[IO.File]::WriteAllText((Join-Path $capture 'transcript.txt'),'transcript must not be exported')
$export=Join-Path $WorkDirectory 'guest-export'
$id=[Guid]::NewGuid(); $r=Export-AtfGuestProbe -CaptureDirectory $capture -Destination $export -CorrelationId $id -ProbeLabel 'component.MICROPHONE'
Check ($r.correlationId -eq $id.ToString()) 'Shared correlation ID changed'
Check ($r.files.Count -eq 2 -and $r.missing.Count -eq 9) 'Export must retain missing evidence explicitly'
Check (-not (Test-Path -LiteralPath (Join-Path $export 'stream-input.pcm'))) 'Export copied operational PCM'
Check (-not (Test-Path -LiteralPath (Join-Path $export 'transcript.txt'))) 'Export copied transcript'
Check ((Calls $f).Count -eq 0) 'Guest export touched ETW or devices'
& $f.module {
    param($source,$destination)
    $failed=$false; try { Copy-DiagnosticSnapshot $source $destination 1 } catch { $failed=$true }
    if (-not $failed -or (Test-Path -LiteralPath $destination)) { throw 'Oversized evidence was silently truncated or published' }
} (Join-Path $capture 'capture-request.json') (Join-Path $WorkDirectory 'too-large-copy')
$script:checks++

Remove-Module SpeechDiagnostics -Force
$nativeModule=Import-Module (Join-Path $bundle 'SpeechDiagnostics.psm1') -Force -PassThru
$nativePowerShell=(Get-Process -Id $PID).Path
function Invoke-FixtureChild([string]$Label, [string]$File, [string[]]$Arguments, [int]$TimeoutSeconds) {
    $receipt=Join-Path $WorkDirectory ($Label+'.phase.json')
    $phase=[ordered]@{
        scope='CONTROLLED_SCRIPT_FIXTURE'; operation=$Label; executable=$nativePowerShell
        timeoutSeconds=$TimeoutSeconds; state='STARTED'; startedUtc=[DateTime]::UtcNow.ToString('o')
        elapsedMilliseconds=$null; result=$null; error=$null
    }
    & $nativeModule { param($path,$value) Write-DiagnosticJson $path $value } $receipt $phase
    $clock=[Diagnostics.Stopwatch]::StartNew()
    try {
        $phase.result=& $nativeModule {
            param($executable,$file,$arguments,$directory,$label,$budget)
            Invoke-DiagnosticNative $executable (@('-NoProfile','-NonInteractive','-File',$file)+$arguments) $directory $label $budget
        } $nativePowerShell $File $Arguments $WorkDirectory $Label $TimeoutSeconds
        $phase.state='RETURNED'
    } catch {
        $phase.state='FAILED'; $phase.error=$_.Exception.Message
        $phase.elapsedMilliseconds=$clock.ElapsedMilliseconds
        try { & $nativeModule { param($path,$value) Write-DiagnosticJson $path $value } $receipt $phase }
        catch { Write-Warning ('Could not retain native phase receipt: '+$_.Exception.Message) }
        throw
    }
    $phase.elapsedMilliseconds=$clock.ElapsedMilliseconds
    & $nativeModule { param($path,$value) Write-DiagnosticJson $path $value } $receipt $phase
    $phase.result
}
function Check-FixturePhase([string]$Label, [int]$Seconds, [bool]$TimedOut, $ExitCode) {
    $receipt=Get-Content -LiteralPath (Join-Path $WorkDirectory ($Label+'.phase.json')) -Raw | ConvertFrom-Json
    Check ($receipt.scope -eq 'CONTROLLED_SCRIPT_FIXTURE' -and $receipt.state -eq 'RETURNED' -and
        $receipt.executable -eq $nativePowerShell -and $receipt.timeoutSeconds -eq $Seconds -and
        $receipt.elapsedMilliseconds -ge 0 -and $receipt.result.timedOut -eq $TimedOut -and
        $receipt.result.exitCode -eq $ExitCode) ('Native phase receipt mismatch: '+$Label)
}
$echo=Join-Path $WorkDirectory 'argument-echo.ps1'; $echoOutput=Join-Path $WorkDirectory 'literal output $MASK.txt'
[IO.File]::WriteAllText($echo,'param([string]$Value,[string]$OutputFile); [IO.File]::WriteAllText($OutputFile,$Value)')
$literal='literal $0 $MASK & trailing\'
$result=Invoke-FixtureChild 'literal-arguments' $echo @('-Value',$literal,'-OutputFile',$echoOutput) 10
Check ($result.exitCode -eq 0 -and -not $result.timedOut) 'Controlled literal argument child failed'
Check-FixturePhase 'literal-arguments' 10 $false 0
Check ([IO.File]::ReadAllText($echoOutput) -ceq $literal) 'Native arguments expanded, lost spaces or changed a trailing backslash'
$exitScript=Join-Path $WorkDirectory 'native-exit.ps1'
[IO.File]::WriteAllText($exitScript,"[Console]::Error.WriteLine('fixture terminal stderr'); exit 7")
$result=Invoke-FixtureChild 'native-exit' $exitScript @() 10
Check ($result.exitCode -eq 7 -and -not $result.timedOut) 'Actual native exit code was changed'
Check-FixturePhase 'native-exit' 10 $false 7
Check ([IO.File]::ReadAllText((Join-Path $WorkDirectory $result.stderrFile)).Contains('fixture terminal stderr')) 'Native stderr was lost'
Check ($result.stderrSha256 -eq (Get-FileHash -LiteralPath (Join-Path $WorkDirectory $result.stderrFile)).Hash.ToLowerInvariant()) 'Native output digest mismatch'
$stall=Join-Path $WorkDirectory 'native-stall.ps1'; [IO.File]::WriteAllText($stall,'Start-Sleep -Seconds 60')
$result=Invoke-FixtureChild 'native-timeout' $stall @() 1
Check ($result.timedOut -and $null -eq $result.exitCode) 'Timeout forged a native exit code'
Check-FixturePhase 'native-timeout' 1 $true $null
$alive=Get-Process -Id $result.processId -ErrorAction SilentlyContinue
Check ($null -eq $alive) 'Owned timed-out helper remained alive'
$script:contractMode='CONTROLLED_FIXTURES / no ETW, VM or devices opened'
Write-Output ('ATF_DIAGNOSTIC_CONTRACT_CHECKS='+$script:checks)
