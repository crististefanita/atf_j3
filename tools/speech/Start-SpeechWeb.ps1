[CmdletBinding()]
param(
    [string]$Configuration,
    [string]$SherpaConfiguration,
    [string]$MediaConfiguration,
    [ValidateRange(1024, 65535)][int]$Port = 8765,
    [string]$Bind,
    [string]$HttpsOrigin,
    [string]$KeyStore,
    [switch]$Offline
)
$ErrorActionPreference = 'Stop'
$live = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
if (!$Configuration -and !$SherpaConfiguration) { throw 'Precizează un profil de microfon sau de fișier.' }
if ($MediaConfiguration -and !$Configuration) { throw 'Profilul media cere și profilul pentru fișiere.' }
$configurationPath = if ($Configuration) { (Resolve-Path -LiteralPath $Configuration).Path }
$sherpaPath = if ($SherpaConfiguration) { (Resolve-Path -LiteralPath $SherpaConfiguration).Path }
$mediaPath = if ($MediaConfiguration) { (Resolve-Path -LiteralPath $MediaConfiguration).Path }
if (($Bind -or $HttpsOrigin -or $KeyStore) -and !($Bind -and $HttpsOrigin -and $KeyStore)) {
    throw 'Pentru HTTPS, precizează împreună -Bind, -HttpsOrigin și -KeyStore.'
}
$keyStorePath = if ($KeyStore) { (Resolve-Path -LiteralPath $KeyStore).Path }
$stage = Join-Path ([IO.Path]::GetTempPath()) ('speech-lab-web-' + [guid]::NewGuid().ToString('N'))
$source = Join-Path $stage 'source'
[IO.Directory]::CreateDirectory($source) | Out-Null
foreach ($name in '.mvn', 'atf-speech', 'atf-test-speech', 'atf-validation', 'atf-tests', 'lib') {
    & robocopy (Join-Path $live $name) (Join-Path $source $name) /E /XD target artifacts reports .git /NFL /NDL /NJH /NJS /NP | Out-Null
    if ($LASTEXITCODE -gt 7) { throw "Copierea a eșuat pentru $name" }
}
foreach ($name in 'pom.xml', 'atf.yaml', 'library-provenance.json') {
    Copy-Item -LiteralPath (Join-Path $live $name) -Destination $source
}

$repository = Join-Path $stage 'maven-repository'
$seed = Join-Path $env:USERPROFILE '.m2/repository'
if (Test-Path -LiteralPath $seed -PathType Container) {
    & robocopy $seed $repository /E /R:0 /W:0 /NFL /NDL /NJH /NJS /NP | Out-Null
    if ($LASTEXITCODE -gt 7) { throw 'Copierea depozitului Maven a eșuat.' }
}
$log = Join-Path $stage 'build.log'
$dependencies = Join-Path $stage 'runtime-classpath'
$mavenArgs = @('-B', '-ntp', "-Dmaven.repo.local=$repository")
if ($Offline) { $mavenArgs += '-o' }
Push-Location $source
try {
    & mvn @mavenArgs '-pl' 'atf-speech' '-am' '-DskipTests' 'package' *> $log
    if ($LASTEXITCODE -ne 0) { throw "Build Speech Lab eșuat. Detalii în $log" }
    & mvn @mavenArgs '-pl' 'atf-speech' 'org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies' '-DincludeScope=runtime' "-DoutputDirectory=$dependencies" *>> $log
    if ($LASTEXITCODE -ne 0) { throw "Classpath Speech Lab indisponibil. Detalii în $log" }
} finally {
    Pop-Location
}
$classPath = (Join-Path $source 'atf-speech/target/classes') + [IO.Path]::PathSeparator + "$dependencies/*"
$arguments = @('--work', (Join-Path $stage 'requests'), '--port', "$Port")
if ($configurationPath) { $arguments += @('--configuration', $configurationPath) }
if ($sherpaPath) { $arguments += @('--sherpa-configuration', $sherpaPath) }
if ($mediaPath) { $arguments += @('--media-configuration', $mediaPath) }
if ($HttpsOrigin) { $arguments += @('--bind', $Bind, '--https-origin', $HttpsOrigin, '--keystore', $keyStorePath) }
Write-Output "SPEECH_WEB_STAGE=$stage"
& java '-cp' $classPath 'atf.speech.web.SpeechWebCommand' @arguments
if ($LASTEXITCODE -ne 0) { throw "Serviciul s-a oprit cu codul $LASTEXITCODE" }
