param(
 [string]$SherpaConfiguration=$env:ATF_SPEECH_SHERPA_CONFIG,
 [string]$CorpusDirectory,
 [ValidateSet('EXTENT','FALLBACK','BOTH')][string]$Renderer='BOTH',
 [switch]$PrepareCorpus,
 [switch]$PrepareOnly,
 [string]$SourceCache,
 [string]$MediaConfiguration=$env:ATF_SPEECH_MEDIA_CONFIG
)
$ErrorActionPreference='Stop'
if($PrepareOnly -and !$PrepareCorpus){throw '-PrepareOnly requires -PrepareCorpus'}
if(!$PrepareOnly -and (!$SherpaConfiguration -or !(Test-Path -LiteralPath $SherpaConfiguration -PathType Leaf))){throw 'Provide an existing pinned Sherpa profile'}
if($SourceCache -and !$PrepareCorpus){throw '-SourceCache requires -PrepareCorpus'}
$workspace=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$run=Join-Path ([IO.Path]::GetTempPath()) ('atf-speech-holdout-'+[guid]::NewGuid().ToString('N'))
$checkout=Join-Path $run 'atf_j3'
[IO.Directory]::CreateDirectory($checkout)|Out-Null
if(!$CorpusDirectory){if(!$PrepareCorpus){throw 'Provide -CorpusDirectory or explicitly -PrepareCorpus'};$CorpusDirectory=Join-Path $run 'corpus'}
$corpus=[IO.Path]::GetFullPath($CorpusDirectory)
if($corpus.Equals($workspace,[StringComparison]::OrdinalIgnoreCase) -or $corpus.StartsWith($workspace+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){throw 'Corpus must remain outside the checkout'}
if($PrepareCorpus -and (Test-Path -LiteralPath $corpus)){throw 'Preparation requires a fresh corpus directory'}
$ancestor=$corpus
while($ancestor){
 if(Test-Path -LiteralPath $ancestor){
  if((Get-Item -LiteralPath $ancestor -Force).Attributes -band [IO.FileAttributes]::ReparsePoint){throw 'Choose a physical corpus path without reparse-point ancestors'}
 }
 $parent=[IO.Directory]::GetParent($ancestor)
 $ancestor=if($parent){$parent.FullName}else{$null}
}
if($SherpaConfiguration){$SherpaConfiguration=[IO.Path]::GetFullPath($SherpaConfiguration)}
if($SourceCache){$SourceCache=(Resolve-Path -LiteralPath $SourceCache).Path}
$maven=(Get-Command mvn -ErrorAction Stop).Source
$java=(Get-Command java -ErrorAction Stop).Source
$modules=([xml](Get-Content -LiteralPath (Join-Path $workspace 'pom.xml') -Raw)).project.modules.module
if(@($modules).Count -ne 7){throw 'Expected the approved seven Maven modules plus binary Core'}
# Isolate source and physical libraries. No build output is written to the calling checkout.
foreach($name in @($modules)+@('lib')){
 & robocopy (Join-Path $workspace $name) (Join-Path $checkout $name) /E /XD target artifacts reports .git /NFL /NDL /NJH /NJS /NP | Out-Null
 if($LASTEXITCODE -gt 7){throw ('Source copy failed: '+$name)}
}
foreach($name in @('pom.xml','atf.yaml','library-provenance.json')){Copy-Item -LiteralPath (Join-Path $workspace $name) -Destination $checkout}
$log=Join-Path $run 'build.log'
$repository=Join-Path $run 'maven-repository'
$specPath=Join-Path $checkout 'atf-test-speech/src/test/resources/holdout/edacc-en-v1.json'
$pinsPath=Join-Path $checkout 'atf-test-speech/src/test/resources/holdout/edacc-en-v1-pins.json'
$spec=Get-Content -LiteralPath $specPath -Raw|ConvertFrom-Json
$pins=Get-Content -LiteralPath $pinsPath -Raw|ConvertFrom-Json
function Assert-Hash([string]$File,[string]$Expected){
 if((Get-FileHash -LiteralPath $File -Algorithm SHA256).Hash -ine $Expected){throw ('Frozen SHA-256 mismatch: '+$File)}
}
Assert-Hash $specPath $pins.specSha256
if(!$PrepareCorpus){Assert-Hash (Join-Path $corpus 'manifest.json') (Get-FileHash -LiteralPath $pinsPath -Algorithm SHA256).Hash}
if($PrepareCorpus){
 if(!$MediaConfiguration -or !(Test-Path -LiteralPath $MediaConfiguration -PathType Leaf)){throw 'Preparation requires the frozen FFmpeg profile'}
 $media=Get-Content -LiteralPath $MediaConfiguration -Raw|ConvertFrom-Json
 Assert-Hash $media.executable $pins.mediaSha256
 if($media.sha256 -ine $pins.mediaSha256){throw 'Media profile differs from frozen authority'}
 if($SourceCache){foreach($pin in $pins.samples|Where-Object {$_.condition -eq 'CLEAN'}){Assert-Hash (Join-Path $SourceCache ($pin.id+'.wav')) $pin.sourceSha256}}
}
# Record the actual snapshot. Refuse source drift during its capture.
$manifest=@(Get-ChildItem -LiteralPath $checkout -Recurse -File|ForEach-Object {
 $relative=$_.FullName.Substring($checkout.Length+1)
 $hash=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash
 Assert-Hash (Join-Path $workspace $relative) $hash
 [ordered]@{path=$relative;sha256=$hash}
})
$manifest|ConvertTo-Json -Depth 4|Set-Content -LiteralPath (Join-Path $run 'source-manifest.json') -Encoding utf8
Push-Location $checkout
try {
 & $maven -B -ntp "-Dmaven.repo.local=$repository" -DskipTests install *> $log
 if($LASTEXITCODE -ne 0){throw ('Isolated build failed: '+$log)}
 if($PrepareCorpus){
  if(!(Test-Path -LiteralPath $MediaConfiguration -PathType Leaf)){throw 'Preparation requires -MediaConfiguration with the pinned FFmpeg executable'}
  $media=Get-Content -LiteralPath $MediaConfiguration -Raw|ConvertFrom-Json
  Assert-Hash $media.executable $pins.mediaSha256
  if($media.sha256 -ine $pins.mediaSha256){throw 'Media profile differs from the frozen preparation pin'}
  foreach($folder in @('source','clean')){[IO.Directory]::CreateDirectory((Join-Path $corpus $folder))|Out-Null}
  $assets=@()
  foreach($sample in $spec.samples){
   $pin=@($pins.samples|Where-Object {$_.id -eq $sample.id -and $_.condition -eq 'CLEAN'})[0]
   $source=Join-Path $corpus ('source/'+$sample.id+'.wav')
   if($SourceCache){
    # Explicit cache is read-only and authoritative: a missing/bad entry never triggers download.
    $cached=Join-Path $SourceCache ($sample.id+'.wav'); Assert-Hash $cached $pin.sourceSha256
    Copy-Item -LiteralPath $cached -Destination $source
   } else {
    $endpoint='https://datasets-server.huggingface.co/rows?dataset=edinburghcstr%2Fedacc&config=default&split=test&offset='+$sample.rowIndex+'&length=1'
    $response=Invoke-RestMethod -Uri $endpoint -TimeoutSec 60
    $row=@($response.rows)[0]
    if($row.row_idx -ne $sample.rowIndex){throw 'Dataset row identity drift'}
    foreach($pair in @(@('text','reference'),@('speaker','speaker'),@('l1','l1'),@('accent','accent'),@('gender','gender'))){
     if($row.row.($pair[0]) -cne $sample.($pair[1])){throw ('Dataset reference/metadata drift: '+$sample.id)}
    }
    $uri=[uri](@($row.row.audio)[0].src)
    if($uri.GetLeftPart([UriPartial]::Path) -cne $sample.sourceAsset -or $uri.Host -ne 'datasets-server.huggingface.co' -or $uri.Scheme -ne 'https'){throw 'Dataset revision/asset drift'}
    Invoke-WebRequest -Uri $uri.AbsoluteUri -OutFile $source -TimeoutSec 60
   }
   Assert-Hash $source $pin.sourceSha256
   $clean=Join-Path $corpus ('clean/'+$sample.id+'.wav')
   & $media.executable -v error -nostdin -n -i $source -map '0:a:0' -vn -sn -dn -ar 16000 -ac 1 -c:a pcm_s16le -map_metadata -1 -fflags +bitexact -flags:a +bitexact $clean
   if($LASTEXITCODE -ne 0){throw ('Normalization failed: '+$sample.id)}
   Assert-Hash $clean $pin.sha256
   $assets+=[ordered]@{id=$sample.id;sourceSha256=$pin.sourceSha256;canonicalSha256=$pin.sha256}
  }
  $acquisition=Join-Path $run 'acquisition.json'
  [IO.File]::WriteAllText($acquisition,([ordered]@{mediaPin=$pins.mediaSha256;assets=$assets}|ConvertTo-Json -Depth 5),[Text.UTF8Encoding]::new($false))
  & $maven -B -ntp "-Dmaven.repo.local=$repository" -pl atf-test-speech dependency:copy-dependencies -DincludeScope=test "-DoutputDirectory=$run/test-dependencies" *>> $log
  if($LASTEXITCODE -ne 0){throw ('Test fixture classpath failed: '+$log)}
  $classpath=(Join-Path $checkout 'atf-test-speech/target/test-classes')+';'+(Join-Path $checkout 'atf-test-speech/target/classes')+';'+(Join-Path $run 'test-dependencies/*')
  & $java -cp $classpath atf.speech.tests.holdout.HoldoutPreparation $corpus $acquisition
  if($LASTEXITCODE -ne 0){throw 'Deterministic fixture preparation failed'}
 }
 Assert-Hash (Join-Path $corpus 'manifest.json') (Get-FileHash -LiteralPath $pinsPath -Algorithm SHA256).Hash
 Write-Output ('HOLDOUT_CORPUS='+$corpus)
 $failed=$false
 if(!$PrepareOnly){
  $renderers=if($Renderer -eq 'BOTH'){@('EXTENT','FALLBACK')}else{@($Renderer)}
  foreach($selected in $renderers){
   $reports=Join-Path $run ('reports-'+$selected)
   $testLog=Join-Path $run ('test-'+$selected+'.log')
   & $maven -B -ntp "-Dmaven.repo.local=$repository" -pl atf-test-speech -am -Dtest=SpeechHoldoutSuite -Dsurefire.failIfNoSpecifiedTests=false -Datf.speech.holdout=true -Datf.speech.sherpa=true "-Datf.speech.holdout.directory=$corpus" "-Datf.speech.sherpa.config=$SherpaConfiguration" "-Datf.speech.report.renderer=$selected" "-Datf.speech.report.directory=$reports" test *> $testLog
   $code=$LASTEXITCODE
   if($code -ne 0){$failed=$true}
   Write-Output ('HOLDOUT_'+$selected+'_EXIT='+$code)
   Write-Output ('HOLDOUT_'+$selected+'_LOG='+$testLog)
   if(Test-Path -LiteralPath $reports){Get-ChildItem -LiteralPath $reports -Recurse -File|Where-Object {$_.Extension -eq '.html' -or $_.Name -eq 'corpus-summary.json'}|ForEach-Object {Write-Output ('HOLDOUT_ARTIFACT='+$_.FullName)}}
  }
 }
} finally {Pop-Location;Write-Output ('BUILD_DIAGNOSTICS='+$run)}
# A failed acoustic gate remains a failed invocation, even when the other renderer also ran.
if($failed){exit 1}
