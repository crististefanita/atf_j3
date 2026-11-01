#requires -Version 5.1
[CmdletBinding(DefaultParameterSetName='Collect')]
param(
    [Parameter(Mandatory=$true,ParameterSetName='Collect')][string]$Destination,
    [Parameter(Mandatory=$true,ParameterSetName='Collect')][string]$VBoxLog,
    [Parameter(ParameterSetName='Collect')][ValidateRange(5,180)][int]$DurationSeconds=60,
    [Parameter(ParameterSetName='Collect')][Guid]$CorrelationId=[Guid]::NewGuid(),
    [Parameter(ParameterSetName='Collect')][switch]$PlanOnly,
    [Parameter(Mandatory=$true,ParameterSetName='Recover')][string]$RecoverRunDirectory
)
$ErrorActionPreference='Stop'
Import-Module (Join-Path $PSScriptRoot 'SpeechDiagnostics.psm1') -Force
if ($PSCmdlet.ParameterSetName -eq 'Recover') { Repair-AtfHostTrace -RunDirectory $RecoverRunDirectory }
else { Invoke-AtfHostTrace -Destination $Destination -VBoxLog $VBoxLog -DurationSeconds $DurationSeconds -CorrelationId $CorrelationId -PlanOnly:$PlanOnly }
