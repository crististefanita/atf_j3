param(
    [Parameter(Mandatory=$true)][string]$Destination,
    [switch]$WithMedia,
    [ValidateSet('1.9.5','1.8.6')][string]$WhisperVersion='1.9.5',
    [ValidateSet('Base','Dialogue')][string]$Profile='Base'
)
$ErrorActionPreference='Stop'
$target=[IO.Path]::GetFullPath($Destination)
$workspace=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
if($target.TrimEnd([IO.Path]::DirectorySeparatorChar,[IO.Path]::AltDirectorySeparatorChar) -eq $workspace.TrimEnd([IO.Path]::DirectorySeparatorChar,[IO.Path]::AltDirectorySeparatorChar) -or $target.StartsWith($workspace + [IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)) {throw 'Runtime and model must be outside the checkout'}
if(Test-Path -LiteralPath $target) {throw 'Choose a fresh external destination; existing caches are preserved'}
[IO.Directory]::CreateDirectory($target) | Out-Null
function Get-Verified([string]$Url,[string]$Path,[string]$Sha256) {
 Invoke-WebRequest -Uri $Url -OutFile $Path -UseBasicParsing
 if((Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $Sha256) {throw ('SHA-256 mismatch: ' + [IO.Path]::GetFileName($Path))}
}
$archive=Join-Path $target 'whisper-bin-x64.zip'
$engine = if ($WhisperVersion -eq '1.8.6') {
    @{ Tag='v1.8.6'; Sha256='b07ea0b1b4115a38e1a7b07debf581f0b77d999925f8acb8f39d322b0ba0a822' }
} else {
    @{ Tag='b5454'; Sha256='6ba69e3482d7826214f90a6a9c84ca07782aec1e1d0c6a7c30c994fd5d816ccb' }
}
$release="https://github.com/ggml-org/whisper.cpp/releases/download/$($engine.Tag)/whisper-bin-x64.zip"
Get-Verified $release $archive $engine.Sha256
Expand-Archive -LiteralPath $archive -DestinationPath (Join-Path $target 'native')
$runtime=Join-Path $target 'native/Release'
$model=Join-Path $target 'ggml-base.en.bin'
$modelSha='a03779c86df3323075f5e796cb2ce5029f00ec8869eee3fdfb897afe36c6d002'
$modelUrl='https://huggingface.co/ggerganov/whisper.cpp/resolve/5359861c739e955e79d9a303bcbc70fb988958b1/ggml-base.en.bin'
Get-Verified $modelUrl $model $modelSha
$vad=Join-Path $target 'ggml-silero-v6.2.0.bin'
$vadSha='2aa269b785eeb53a82983a20501ddf7c1d9c48e33ab63a41391ac6c9f7fb6987'
$vadUrl='https://huggingface.co/ggml-org/whisper-vad/resolve/9ffd54a1e1ee413ddf265af9913beaf518d1639b/ggml-silero-v6.2.0.bin'
Get-Verified $vadUrl $vad $vadSha
$vadSettings=[ordered]@{
    model=$vad
    modelName='silero-v6.2.0'
    modelSha256=$vadSha
    threshold=0.5
    minimumSpeechMilliseconds=250
    minimumSilenceMilliseconds=100
    speechPaddingMilliseconds=30
}
if ($Profile -eq 'Dialogue') {
    $vadSettings.threshold=0.30
    $vadSettings.minimumSpeechMilliseconds=80
    $vadSettings.minimumSilenceMilliseconds=4000
    $vadSettings.speechPaddingMilliseconds=1000
}
$hashes=[ordered]@{}
Get-ChildItem -LiteralPath $runtime -File | Where-Object {$_.Extension -eq '.dll' -or $_.Name -eq 'whisper-cli.exe'} | Sort-Object Name | ForEach-Object {$hashes[$_.Name]=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()}
$settings=[ordered]@{schemaVersion=2;task='transcribe';language='en';engineVersion=$WhisperVersion;runtimeDirectory=$runtime;executable='whisper-cli.exe';runtimeSha256=$hashes;model=$model;modelName='base.en';modelSha256=$modelSha;vad=$vadSettings;workDirectory=(Join-Path $target 'runs');timeoutSeconds=7200;threads=4;maxAudioBytes=512000000;maxAudioSeconds=7200;maxOutputBytes=1048576}
$json=$settings | ConvertTo-Json -Depth 6
[IO.File]::WriteAllText((Join-Path $target 'runtime.yaml'),$json,[Text.UTF8Encoding]::new($false))
$provenance=[ordered]@{release="$($engine.Tag) / whisper.cpp $WhisperVersion";archiveUrl=$release;archiveSha256=$engine.Sha256;profile=$Profile;modelUrl=$modelUrl;modelSha256=$modelSha;vadUrl=$vadUrl;vadSha256=$vadSha;preparedAtUtc=[DateTime]::UtcNow.ToString('o')}
[IO.File]::WriteAllText((Join-Path $target 'prefetch-provenance.json'),($provenance | ConvertTo-Json),[Text.UTF8Encoding]::new($false))
Write-Output ('SPEECH_CONFIG=' + (Join-Path $target 'runtime.yaml'))
if($WithMedia) {
 $mediaArchive=Join-Path $target 'ffmpeg-8.1.2-essentials_build.zip'
 $mediaUrl='https://github.com/GyanD/codexffmpeg/releases/download/8.1.2/ffmpeg-8.1.2-essentials_build.zip'
 $mediaArchiveSha='db580001caa24ac104c8cb856cd113a87b0a443f7bdf47d8c12b1d740584a2ec'
 Get-Verified $mediaUrl $mediaArchive $mediaArchiveSha
 Expand-Archive -LiteralPath $mediaArchive -DestinationPath (Join-Path $target 'media')
 $ffmpeg=Join-Path $target 'media/ffmpeg-8.1.2-essentials_build/bin/ffmpeg.exe'
 $ffmpegSha='1326dde4c84ff1f96fe6b8916c5bed29e163e9b5dccf995f6f3db069d143ec5e'
 if((Get-FileHash -LiteralPath $ffmpeg).Hash.ToLowerInvariant() -ne $ffmpegSha){throw 'FFmpeg executable hash mismatch'}
 $mediaSettings=[ordered]@{schemaVersion=1;executable=$ffmpeg;sha256=$ffmpegSha;version='8.1.2';maximumInputBytes=512000000;timeoutSeconds=120}
 [IO.File]::WriteAllText((Join-Path $target 'media.yaml'),($mediaSettings|ConvertTo-Json),[Text.UTF8Encoding]::new($false))
 $mediaProvenance=[ordered]@{archiveUrl=$mediaUrl;archiveSha256=$mediaArchiveSha;executableSha256=$ffmpegSha;version='8.1.2';preparedAtUtc=[DateTime]::UtcNow.ToString('o')}
 [IO.File]::WriteAllText((Join-Path $target 'media-provenance.json'),($mediaProvenance|ConvertTo-Json),[Text.UTF8Encoding]::new($false))
 Write-Output ('SPEECH_MEDIA_CONFIG='+(Join-Path $target 'media.yaml'))
}

