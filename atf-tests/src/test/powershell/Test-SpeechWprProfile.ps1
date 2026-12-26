[CmdletBinding()]
param([Parameter(Mandatory=$true)][string]$Destination)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$bundle = Join-Path $PSScriptRoot '../../../../tools/speech/diagnostics'
$module = Import-Module (Join-Path $bundle 'SpeechDiagnostics.psm1') -Force -PassThru

& $module {
    param($requestedDirectory)
    if ([Environment]::OSVersion.Platform -ne [PlatformID]::Win32NT -or -not [Environment]::Is64BitProcess) {
        throw 'Use an installed 64-bit Windows runtime.'
    }
    $wpr = Join-Path $env:WINDIR 'System32/wpr.exe'
    if (-not (Test-Path -LiteralPath $wpr -PathType Leaf)) { throw 'Installed Windows WPR is required for this explicit check.' }

    $directory = New-DiagnosticDirectory $requestedDirectory
    $fixture = Join-Path $directory 'fixture'
    [void][IO.Directory]::CreateDirectory($fixture)
    $vboxLog = Join-Path $fixture 'VBox.log'
    [IO.File]::WriteAllText($vboxLog, 'TEST_FIXTURE')
    $plan = Invoke-AtfHostTrace -Destination (Join-Path $directory 'plan with spaces') -VBoxLog $vboxLog -PlanOnly
    if ($plan.state -notlike 'PLAN_ONLY*' -or $plan.commands.Count -ne 0 -or $plan.startAttempted) {
        throw 'Profile rendering must complete without running a collection command.'
    }
    $profile = Join-Path $plan.directory 'HostAudio.wprp'
    $selector = Get-AtfHostProfileSelector $profile
    $receipt = [ordered]@{
        schemaVersion = 1; scope = 'WPR_PROFILEDETAILS_ONLY'; status = 'STARTED'
        machine = Get-DiagnosticMachine
        tool = [ordered]@{ path=$wpr; version=[Diagnostics.FileVersionInfo]::GetVersionInfo($wpr).FileVersion; sha256=(Get-DiagnosticHash $wpr) }
        profileSha256 = $plan.profileSha256; commandTimeoutSeconds = 15; commands = @(); error = $null
    }
    $summary = Join-Path $directory 'wpr-profile.json'
    Write-DiagnosticJson $summary $receipt
    try {
        $accepted = Invoke-DiagnosticNative $wpr @('-profiledetails', $selector) $directory 'light' $receipt.commandTimeoutSeconds
        $receipt.commands += $accepted
        Write-DiagnosticJson $summary $receipt
        $rejected = Invoke-DiagnosticNative $wpr @('-profiledetails', ($selector + '.Memory')) $directory 'light-memory' $receipt.commandTimeoutSeconds
        $receipt.commands += $rejected
        Assert-DiagnosticNative $accepted
        if ((Get-Item -LiteralPath (Join-Path $directory $accepted.stdoutFile)).Length -eq 0) { throw 'WPR returned no profile details.' }
        if ($rejected.timedOut -or $rejected.exitCode -eq 0) { throw 'WPR did not reject the old selector with a native exit code.' }
        $receipt.status = 'PASS'
    } catch {
        $receipt.status = 'FAIL'
        $receipt.error = $_.Exception.Message
        throw
    } finally { Write-DiagnosticJson $summary $receipt }
    Get-Item -LiteralPath $summary
} $Destination
