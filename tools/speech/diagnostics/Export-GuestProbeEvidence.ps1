#requires -Version 5.1
[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][string]$CaptureDirectory,
    [Parameter(Mandatory=$true)][string]$Destination,
    [Parameter(Mandatory=$true)][Guid]$CorrelationId,
    [Parameter(Mandatory=$true)][ValidatePattern('^[A-Za-z0-9_.-]{1,100}$')][string]$ProbeLabel
)
$ErrorActionPreference='Stop'
Import-Module (Join-Path $PSScriptRoot 'SpeechDiagnostics.psm1') -Force
Export-AtfGuestProbe -CaptureDirectory $CaptureDirectory -Destination $Destination -CorrelationId $CorrelationId -ProbeLabel $ProbeLabel
