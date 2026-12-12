[CmdletBinding()]
param(
    [Parameter(Mandatory)][string] $Destination,
    [Parameter(Mandatory)][string] $MediaConfiguration
)
$ErrorActionPreference = 'Stop'
$projectRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$target = [IO.Path]::GetFullPath($Destination)
if ($target.Equals($projectRoot, [StringComparison]::OrdinalIgnoreCase) -or
    $target.StartsWith($projectRoot + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase) -or
    (Test-Path -LiteralPath $target)) { throw 'Use a new destination outside the source checkout.' }
$specPath = Join-Path $projectRoot 'atf-test-speech/src/test/resources/captions/sintel-smoke.json'
$spec = Get-Content -LiteralPath $specPath -Raw | ConvertFrom-Json
$media = Get-Content -LiteralPath $MediaConfiguration -Raw | ConvertFrom-Json
if ($media.sha256 -cne $spec.ffmpegSha256 -or
    (Get-FileHash -LiteralPath $media.executable -Algorithm SHA256).Hash.ToLowerInvariant() -cne $media.sha256) {
    throw 'FFmpeg does not match the configured SHA-256.'
}
New-Item -ItemType Directory -Path $target | Out-Null
$video = Join-Path $target 'sintel-short.mp4'
Invoke-WebRequest -Uri $spec.media.url -OutFile $video -TimeoutSec 120
if ((Get-FileHash -LiteralPath $video).Hash.ToLowerInvariant() -cne $spec.media.sha256) { throw 'Video source hash mismatch.' }
Copy-Item -LiteralPath (Join-Path (Split-Path $specPath) 'sintel-en.vtt') -Destination $target
foreach ($sample in (@($spec.cases) + @($spec.contextExperiments))) {
    $start = ([double]$sample.startMillis / 1000).ToString('0.###', [Globalization.CultureInfo]::InvariantCulture)
    $duration = (([double]$sample.endMillis - $sample.startMillis) / 1000).ToString('0.###', [Globalization.CultureInfo]::InvariantCulture)
    $wav = Join-Path $target $sample.file
    if ($sample.seekMode -eq 'precise') {
        & $media.executable -v error -n -i $video -ss $start -t $duration -vn -ac 1 -ar 16000 -c:a pcm_s16le $wav
    } else {
        & $media.executable -v error -n -ss $start -i $video -t $duration -vn -ac 1 -ar 16000 -c:a pcm_s16le $wav
    }
    if ($LASTEXITCODE -ne 0) { throw "Media preparation failed for $($sample.id)." }
    if ((Get-FileHash -LiteralPath $wav).Hash.ToLowerInvariant() -cne $sample.sha256) { throw "Prepared WAV hash mismatch for $($sample.id)." }
}
$receipt = [ordered]@{
    schemaVersion = 1; sourceManifestSha256 = (Get-FileHash -LiteralPath $specPath).Hash.ToLowerInvariant()
    source = $spec.media.url; videoSha256 = $spec.media.sha256; ffmpegSha256 = $media.sha256
    preparedAtUtc = [DateTime]::UtcNow.ToString('o'); classification = 'development-smoke; not blind holdout or physical acceptance'
}
$receipt | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath (Join-Path $target 'preparation.json') -Encoding utf8
Write-Output "CAPTION_SMOKE_DIRECTORY=$target"
