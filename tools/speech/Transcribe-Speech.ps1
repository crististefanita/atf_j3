param(
 [Parameter(Mandatory=$true)][Alias('Input')][string]$InputFile,
 [string]$Output,
 [string]$Configuration=$env:ATF_SPEECH_CONFIG,
 [string]$MediaConfiguration=$env:ATF_SPEECH_MEDIA_CONFIG,
 [switch]$Metadata,
 [switch]$Report,
 [switch]$PrepareRuntime,
 [string]$RuntimeDestination=(Join-Path $env:LOCALAPPDATA 'ATF/speech')
)
$ErrorActionPreference='Stop'
$workspace=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$source=[IO.Path]::GetFullPath($InputFile)
if(!(Test-Path -LiteralPath $source -PathType Leaf)){throw ('Input file not found: '+$source)}
if([IO.Path]::GetExtension($source).ToLowerInvariant() -notin @('.wav','.mp3','.mp4')){throw 'Supported input extensions: WAV, MP3, MP4'}
if(!$Output){$Output=[IO.Path]::ChangeExtension($source,'.txt')}
$outputPath=[IO.Path]::GetFullPath($Output)
$metadataPath=[IO.Path]::ChangeExtension($outputPath,'.speech.json')
$reportPath=[IO.Path]::ChangeExtension($outputPath,'.extent.html')
$destinations=@($outputPath)
if($Metadata){$destinations+=$metadataPath}
if($Report){$destinations+=$reportPath}
foreach($file in $destinations){
 if(Test-Path -LiteralPath $file){throw ('Output already exists; choose a fresh output: '+$file)}
 if(!(Test-Path -LiteralPath ([IO.Path]::GetDirectoryName($file)) -PathType Container)){throw ('Output parent does not exist: '+$file)}
}
if($PrepareRuntime){
 & (Join-Path $PSScriptRoot 'Prepare-SpeechRuntime.ps1') -Destination $RuntimeDestination -WithMedia
 $Configuration=Join-Path $RuntimeDestination 'runtime.yaml'
 $MediaConfiguration=Join-Path $RuntimeDestination 'media.yaml'
}
if(!$Configuration){$Configuration=Join-Path $RuntimeDestination 'runtime.yaml'}
if(!(Test-Path -LiteralPath $Configuration -PathType Leaf)){throw 'Speech profile missing. Use -Configuration, ATF_SPEECH_CONFIG, or explicitly -PrepareRuntime with a fresh external destination.'}
if(!$MediaConfiguration -and (Test-Path -LiteralPath (Join-Path $RuntimeDestination 'media.yaml'))){$MediaConfiguration=Join-Path $RuntimeDestination 'media.yaml'}
if($MediaConfiguration -and !(Test-Path -LiteralPath $MediaConfiguration -PathType Leaf)){throw 'Media profile missing'}
$configurationPath=[IO.Path]::GetFullPath($Configuration)
$mediaConfigurationPath=if($MediaConfiguration){[IO.Path]::GetFullPath($MediaConfiguration)}else{$null}
$java=(Get-Command java -ErrorAction Stop).Source
$maven=(Get-Command mvn -ErrorAction Stop).Source
$stage=Join-Path ([IO.Path]::GetTempPath()) ('atf-speech-command-'+[guid]::NewGuid().ToString('N'))
[IO.Directory]::CreateDirectory($stage)|Out-Null
$checkout=Join-Path $stage 'atf_j3'
[IO.Directory]::CreateDirectory($checkout)|Out-Null
# Copy only declared source/deployment inputs; the live checkout is never built.
$modules=@('atf-test-kit','atf-core','atf-mock','atf-validation','atf-console','atf-speech','atf-test-speech','atf-tests')
foreach($name in $modules+@('lib')){
 & robocopy (Join-Path $workspace $name) (Join-Path $checkout $name) /E /XD target artifacts reports .git /NFL /NDL /NJH /NJS /NP | Out-Null
 if($LASTEXITCODE -gt 7){throw ('Isolated source copy failed: '+$name)}
}
foreach($name in @('pom.xml','atf.yaml','library-provenance.json')){Copy-Item -LiteralPath (Join-Path $workspace $name) -Destination $checkout}
$log=Join-Path $stage 'build.log'
$repository=Join-Path $stage 'maven-repository'
Push-Location $checkout
try {
 & $maven '-B' '-ntp' "-Dmaven.repo.local=$repository" '-DskipTests' install *> $log
 if($LASTEXITCODE -ne 0){throw ('Isolated Java build failed. Log: '+$log)}
 & $maven '-B' '-ntp' "-Dmaven.repo.local=$repository" '-pl' 'atf-test-speech' 'dependency:copy-dependencies' '-DincludeScope=runtime' "-DoutputDirectory=$stage/runtime-classpath" *>> $log
 if($LASTEXITCODE -ne 0){throw ('Runtime classpath preparation failed. Log: '+$log)}
 $classpath=(Join-Path $checkout 'atf-test-speech/target/classes')+';'+(Join-Path $stage 'runtime-classpath/*')
 # UTF-8 data avoids Windows launcher code-page loss in non-ASCII file arguments.
 $options=[ordered]@{'--input'=$source;'--output'=$outputPath;'--configuration'=$configurationPath}
 if($mediaConfigurationPath){$options['--media-configuration']=$mediaConfigurationPath}
 if($Metadata){$options['--metadata']=$metadataPath}
 if($Report){$options['--report']=$reportPath}
 $requestPath=Join-Path $stage 'request.json'
 [IO.File]::WriteAllText($requestPath,([ordered]@{schemaVersion=1;options=$options}|ConvertTo-Json -Depth 4),[Text.UTF8Encoding]::new($false))
 $arguments=@('-cp',$classpath,'atf.speech.operation.SpeechTranscriptionCommand','--request',$requestPath)
 & $java @arguments
 if($LASTEXITCODE -ne 0){throw ('Transcription failed. Build and diagnostics: '+$stage)}
} finally {Pop-Location}
Write-Output ('BUILD_DIAGNOSTICS='+$stage)
