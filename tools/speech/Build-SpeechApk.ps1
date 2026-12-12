[CmdletBinding()]
param([ValidateNotNullOrEmpty()][string]$Gradle = '',
      [string]$Sdk,
      [switch]$Offline)
$ErrorActionPreference = 'Stop'
$android = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../android'))
$stage = Join-Path ([IO.Path]::GetTempPath()) ('speech-lab-apk-' + [guid]::NewGuid().ToString('N'))
[IO.Directory]::CreateDirectory($stage) | Out-Null
& robocopy $android $stage /E /XD .gradle .git build /XF local.properties /NFL /NDL /NJH /NJS /NP | Out-Null
if ($LASTEXITCODE -gt 7) { throw 'Copierea surselor Android a eșuat.' }
if ($Sdk) { $env:ANDROID_HOME = (Resolve-Path -LiteralPath $Sdk).Path }
$arguments = @('--no-daemon', ':app:assembleDebug')
if ($Offline) { $arguments += '--offline' }
Push-Location $stage
try {
    $command = if ($Gradle) { (Get-Command $Gradle -ErrorAction Stop).Source } else { Join-Path $stage 'gradlew.bat' }
    & $command @arguments *> (Join-Path $stage 'build.log')
    if ($LASTEXITCODE -ne 0) { throw "Build APK eșuat. Detalii în $stage/build.log" }
    $apk = Join-Path $stage 'app/build/outputs/apk/debug/app-debug.apk'
    Write-Output ('SPEECH_APK=' + $apk)
    Write-Output ('SPEECH_APK_SHA256=' + (Get-FileHash -LiteralPath $apk).Hash.ToLowerInvariant())
} finally {
    Pop-Location
}
