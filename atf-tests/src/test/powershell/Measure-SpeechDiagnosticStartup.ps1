[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][string]$Destination,
    [ValidateRange(1,20)][int]$Samples = 8,
    [int]$ReactorProcessId = 0
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$bundle = Join-Path $PSScriptRoot '../../../../tools/speech/diagnostics'
$module = Import-Module (Join-Path $bundle 'SpeechDiagnostics.psm1') -Force -PassThru
$shell = (Get-Process -Id $PID).Path
$scriptPath = $PSCommandPath
$reactor = if ($ReactorProcessId) { Get-Process -Id $ReactorProcessId -ErrorAction Stop }
try {
    & $module {
        param($requestedDirectory, $count, $shell, $scriptPath, $reactor)
        $directory = New-DiagnosticDirectory $requestedDirectory
        $child = Join-Path $directory 'literal argument child.ps1'
        [IO.File]::WriteAllText($child, @'
param([string]$Value, [string]$OutputFile)
$entry = [Diagnostics.Stopwatch]::GetTimestamp()
$ErrorActionPreference = 'Stop'
[IO.File]::WriteAllText($OutputFile, $Value)
$written = [Diagnostics.Stopwatch]::GetTimestamp()
[Console]::WriteLine("$entry,$written")
'@)
        $literal = 'literal $0 $MASK & trailing\'
        $receipt = [ordered]@{
            schemaVersion = 1; scope = 'DIAGNOSTIC_LITERAL_CHILD_STARTUP'; status = 'STARTED'
            machine = Get-DiagnosticMachine; logicalProcessors = [Environment]::ProcessorCount
            executable = $shell; executableSha256 = Get-DiagnosticHash $shell
            scriptSha256 = Get-DiagnosticHash $scriptPath; childSha256 = Get-DiagnosticHash $child
            childTimeoutSeconds = 10; samples = $count; rows = @(); error = $null
            condition = $(if ($null -eq $reactor) { 'BASELINE' } else { 'MAVEN_REACTOR_OVERLAP' })
            reactor = $(if ($null -ne $reactor) { [ordered]@{ pid=$reactor.Id; name=$reactor.ProcessName; startedUtc=$reactor.StartTime.ToUniversalTime().ToString('o') } })
        }
        $summary = Join-Path $directory 'startup.json'
        Write-DiagnosticJson $summary $receipt
        try {
            for ($sample = 1; $sample -le $count; $sample++) {
                if ($null -ne $reactor -and $reactor.HasExited) { throw 'The declared reactor ended before the next sample.' }
                $output = Join-Path $directory ("literal output `$MASK-$sample.txt")
                $result = Invoke-DiagnosticNative $shell @('-NoProfile','-NonInteractive','-File',$child,'-Value',$literal,'-OutputFile',$output) $directory "sample-$sample" $receipt.childTimeoutSeconds
                $row = [ordered]@{ sample=$sample; command=$result; reactorActiveThroughSample=$(if ($null -ne $reactor) { -not $reactor.HasExited }) }
                $row.outputExists = [IO.File]::Exists($output)
                $receipt.rows += $row
                Write-DiagnosticJson $summary $receipt
                if ($row.reactorActiveThroughSample -eq $false) { throw 'The declared reactor ended during the sample.' }
                if ($result.timedOut) { continue }
                Assert-DiagnosticNative $result
                if ([IO.File]::ReadAllText($output) -cne $literal) { throw 'Literal argument changed in the child process.' }
                $ticks = [IO.File]::ReadAllText((Join-Path $directory $result.stdoutFile)).Trim()
                if ($ticks -notmatch '^(\d+),(\d+)$') { throw 'The child did not report both monotonic timestamps.' }
                $entry = [long]$Matches[1]; $written = [long]$Matches[2]
                if ($entry -lt $result.before.afterTicks -or $written -lt $entry -or $written -gt $result.after.beforeTicks) {
                    throw 'Parent and child monotonic timestamps are out of sequence.'
                }
                $factor = 1000.0 / $result.before.frequency
                $row.childEntryTicks = $entry
                $row.childWrittenTicks = $written
                $row.startupMs = [Math]::Round(($entry - $result.before.afterTicks) * $factor, 3)
                $row.writeMs = [Math]::Round(($written - $entry) * $factor, 3)
                $row.runnerMs = [Math]::Round(($result.after.beforeTicks - $result.before.afterTicks) * $factor, 3)
                Write-DiagnosticJson $summary $receipt
            }
            if ($receipt.rows.command.timedOut -contains $true) {
                throw 'At least one sample reached the 10-second native wait. See the retained rows.'
            }
            $receipt.status = 'PASS'
        } catch {
            $receipt.status = 'FAIL'
            $receipt.error = $_.Exception.Message
            throw
        } finally { Write-DiagnosticJson $summary $receipt }
        Get-Item -LiteralPath $summary
    } $Destination $Samples $shell $scriptPath $reactor
} finally {
    if ($null -ne $reactor) { $reactor.Dispose() }
}
