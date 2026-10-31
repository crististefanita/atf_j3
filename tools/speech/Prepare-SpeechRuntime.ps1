param([Parameter(Mandatory=$true)][string]$Destination)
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
$release='https://github.com/ggml-org/whisper.cpp/releases/download/b5454/whisper-bin-x64.zip'
Get-Verified $release $archive '6ba69e3482d7826214f90a6a9c84ca07782aec1e1d0c6a7c30c994fd5d816ccb'
Expand-Archive -LiteralPath $archive -DestinationPath (Join-Path $target 'native')
$runtime=Join-Path $target 'native/Release'
$model=Join-Path $target 'ggml-base.en.bin'
$modelSha='a03779c86df3323075f5e796cb2ce5029f00ec8869eee3fdfb897afe36c6d002'
$modelUrl='https://huggingface.co/ggerganov/whisper.cpp/resolve/5359861c739e955e79d9a303bcbc70fb988958b1/ggml-base.en.bin'
Get-Verified $modelUrl $model $modelSha
$hashes=[ordered]@{}
Get-ChildItem -LiteralPath $runtime -File | Where-Object {$_.Extension -eq '.dll' -or $_.Name -eq 'whisper-cli.exe'} | Sort-Object Name | ForEach-Object {$hashes[$_.Name]=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()}
$settings=[ordered]@{schemaVersion=1;task='transcribe';language='en';engineVersion='1.9.5';runtimeDirectory=$runtime;executable='whisper-cli.exe';runtimeSha256=$hashes;model=$model;modelName='base.en';modelSha256=$modelSha;workDirectory=(Join-Path $target 'runs');timeoutSeconds=120;threads=4;maxAudioBytes=8000000;maxAudioSeconds=120;maxOutputBytes=1048576}
$json=$settings | ConvertTo-Json -Depth 6
[IO.File]::WriteAllText((Join-Path $target 'runtime.yaml'),$json,[Text.UTF8Encoding]::new($false))
$provenance=[ordered]@{release='b5454 / whisper.cpp 1.9.5';archiveUrl=$release;archiveSha256='6ba69e3482d7826214f90a6a9c84ca07782aec1e1d0c6a7c30c994fd5d816ccb';modelUrl=$modelUrl;modelSha256=$modelSha;preparedAtUtc=[DateTime]::UtcNow.ToString('o')}
[IO.File]::WriteAllText((Join-Path $target 'prefetch-provenance.json'),($provenance | ConvertTo-Json),[Text.UTF8Encoding]::new($false))
Write-Output ('SPEECH_CONFIG=' + (Join-Path $target 'runtime.yaml'))

