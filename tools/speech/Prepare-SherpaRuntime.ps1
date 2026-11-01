[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][string]$Destination,
    [string]$ArtifactCache
)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
if ([Environment]::OSVersion.Platform -ne [PlatformID]::Win32NT -or -not [Environment]::Is64BitOperatingSystem) {
    throw 'This pinned prototype supports Windows x64 CPU only.'
}
$checkout = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..')).TrimEnd('\','/')
$target = [IO.Path]::GetFullPath($Destination).TrimEnd('\','/')
if ($target.Equals($checkout, [StringComparison]::OrdinalIgnoreCase) -or
    $target.StartsWith($checkout + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
    throw 'Runtime preparation must remain outside the checkout.'
}
if (Test-Path -LiteralPath $target) { throw 'Choose a new destination; existing directories are never overwritten.' }
$cache = if ($ArtifactCache) { (Resolve-Path -LiteralPath $ArtifactCache).Path } else { $null }
$manifestPath = Join-Path $PSScriptRoot 'sherpa-runtime-manifest.json'
$manifest = Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
if ($manifest.schemaVersion -ne 3 -or $manifest.profileSchemaVersion -ne 3 -or
    $manifest.finalTextMode -notin @('RECOGNIZER_NATIVE', 'RESTORE_PUNCTUATION') -or
    $manifest.modelType -notin @('CONFORMER', 'EBRANCHFORMER', 'LSTM', 'ZIPFORMER', 'ZIPFORMER2')) { throw 'Unsupported preparation manifest/model/text policy.' }
if ($manifest.finalTextMode -eq 'RESTORE_PUNCTUATION') { [void](Get-Command tar -ErrorAction Stop) }
[void](New-Item -ItemType Directory -Path $target)
$encoding = [Text.UTF8Encoding]::new($false)
function Assert-Hash([string]$File, [string]$Expected) {
    if ((Get-FileHash -LiteralPath $File -Algorithm SHA256).Hash.ToLowerInvariant() -ne $Expected) {
        throw "SHA-256 mismatch: $([IO.Path]::GetFileName($File))"
    }
}
function Get-Pinned($Entry) {
    $file = Join-Path $target $Entry.file
    if ($cache) {
        $cached = Join-Path $cache $Entry.file
        Assert-Hash $cached $Entry.sha256
        Copy-Item -LiteralPath $cached -Destination $file
    } else {
        Invoke-WebRequest -Uri $Entry.url -OutFile $file -UseBasicParsing
    }
    Assert-Hash $file $Entry.sha256
    return $file
}
$artifacts = [ordered]@{}
foreach ($entry in $manifest.files) {
    $file = Get-Pinned $entry
    $artifacts[$entry.role] = [ordered]@{path=$file;sha256=$entry.sha256}
}
if ($manifest.finalTextMode -eq 'RESTORE_PUNCTUATION') {
    $archive = Get-Pinned $manifest.punctuation
    $members = @($manifest.punctuation.members | ForEach-Object { $_.file })
    & tar -xjf $archive -C $target -- @members
    if ($LASTEXITCODE -ne 0) { throw 'Pinned punctuation archive extraction failed.' }
    foreach ($entry in $manifest.punctuation.members) {
        $file = Join-Path $target $entry.file
        Assert-Hash $file $entry.sha256
        $artifacts[$entry.role] = [ordered]@{path=$file;sha256=$entry.sha256}
    }
}
$profile = [ordered]@{schemaVersion=$manifest.profileSchemaVersion;engineVersion=$manifest.engineVersion;modelName=$manifest.modelName;
    finalTextMode=$manifest.finalTextMode;modelType=$manifest.modelType;artifacts=$artifacts;workDirectory=(Join-Path $target 'runs')}
foreach ($property in $manifest.limits.PSObject.Properties) { $profile[$property.Name] = $property.Value }
[IO.File]::WriteAllText((Join-Path $target 'sherpa.yaml'), ($profile | ConvertTo-Json -Depth 8), $encoding)
$receipt = [ordered]@{schemaVersion=1;preparedAtUtc=[DateTime]::UtcNow.ToString('o');
    manifestSha256=(Get-FileHash -LiteralPath $manifestPath).Hash.ToLowerInvariant();
    artifactCacheUsed=[bool]$cache;manifest=$manifest;qualityAcceptance='NOT CERTIFIED / run unchanged native quality gate'}
[IO.File]::WriteAllText((Join-Path $target 'preparation.json'), ($receipt | ConvertTo-Json -Depth 10), $encoding)
Write-Output ('SHERPA_CONFIG=' + (Join-Path $target 'sherpa.yaml'))
