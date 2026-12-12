param(
 [Parameter(Mandatory=$true)][string]$Destination,
 [Parameter(Mandatory=$true)][string]$MediaConfiguration,
 [string]$SourceCache,
 [string]$ReviewDirectory
)
$ErrorActionPreference='Stop'
Set-StrictMode -Version Latest
$workspace=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$corpus=[IO.Path]::GetFullPath($Destination)
function Assert-ExternalFresh([string]$Directory){
 if($Directory.Equals($workspace,[StringComparison]::OrdinalIgnoreCase) -or
    $Directory.StartsWith($workspace+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){
  throw 'Output must remain outside the calling checkout'
 }
 if(Test-Path -LiteralPath $Directory){throw 'Choose a fresh output directory; overwrite is forbidden'}
 $ancestor=$Directory
 while($ancestor){
  if((Test-Path -LiteralPath $ancestor) -and ((Get-Item -LiteralPath $ancestor -Force).Attributes -band [IO.FileAttributes]::ReparsePoint)){
   throw 'Choose a physical output path without reparse-point ancestors'
  }
  $parent=[IO.Directory]::GetParent($ancestor);$ancestor=if($parent){$parent.FullName}else{$null}
 }
}
function Assert-Hash([string]$File,[string]$Expected){
 if((Get-FileHash -LiteralPath $File -Algorithm SHA256).Hash -ine $Expected){throw ('Frozen SHA-256 mismatch: '+$File)}
}
Assert-ExternalFresh $corpus
if($ReviewDirectory){$ReviewDirectory=[IO.Path]::GetFullPath($ReviewDirectory);Assert-ExternalFresh $ReviewDirectory}
$resource='atf-test-speech/src/test/resources/study/'
$specFile=Join-Path $workspace ($resource+'edacc-study-v2.json')
$pinsFile=Join-Path $workspace ($resource+'edacc-study-v2-pins.json')
$spec=Get-Content -LiteralPath $specFile -Raw|ConvertFrom-Json
$pins=Get-Content -LiteralPath $pinsFile -Raw|ConvertFrom-Json
Assert-Hash $specFile $pins.studySha256
$media=Get-Content -LiteralPath $MediaConfiguration -Raw|ConvertFrom-Json
$mediaPin='1326dde4c84ff1f96fe6b8916c5bed29e163e9b5dccf995f6f3db069d143ec5e'
if($media.sha256 -ine $mediaPin){throw 'Use the frozen FFmpeg 8.1.2 preparation profile'}
Assert-Hash $media.executable $mediaPin
if($SourceCache){
 $SourceCache=(Resolve-Path -LiteralPath $SourceCache).Path
 foreach($pin in $pins.cases|Where-Object {$_.condition -eq 'CLEAN'}){
  Assert-Hash (Join-Path $SourceCache ($pin.id+'.wav')) $pin.sourceSha256
 }
}
$maven=(Get-Command mvn -ErrorAction Stop).Source
$java=(Get-Command java -ErrorAction Stop).Source
$run=Join-Path ([IO.Path]::GetTempPath()) ('atf-speech-study-'+[guid]::NewGuid().ToString('N'))
Write-Output ('BUILD_DIAGNOSTICS='+$run)
$checkout=Join-Path $run 'atf_j3';[IO.Directory]::CreateDirectory($checkout)|Out-Null
$modules=([xml](Get-Content -LiteralPath (Join-Path $workspace 'pom.xml') -Raw)).project.modules.module
if(@($modules).Count -ne 7){throw 'Expected seven Maven modules plus binary Core'}
foreach($name in @($modules)+@('lib')){
 & robocopy (Join-Path $workspace $name) (Join-Path $checkout $name) /E /XD target artifacts reports .git /NFL /NDL /NJH /NJS /NP|Out-Null
 if($LASTEXITCODE -gt 7){throw ('Snapshot copy failed: '+$name)}
}
foreach($name in @('pom.xml','atf.yaml','library-provenance.json')){Copy-Item -LiteralPath (Join-Path $workspace $name) -Destination $checkout}
$snapshot=@(Get-ChildItem -LiteralPath $checkout -Recurse -File|ForEach-Object{
 $relative=$_.FullName.Substring($checkout.Length+1);$hash=(Get-FileHash -LiteralPath $_.FullName).Hash
 Assert-Hash (Join-Path $workspace $relative) $hash
 [ordered]@{path=$relative;sha256=$hash}
})
[IO.File]::WriteAllText((Join-Path $run 'source-manifest.json'),($snapshot|ConvertTo-Json -Depth 4))
Assert-Hash (Join-Path $checkout ($resource+'edacc-study-v2.json')) $pins.studySha256
Assert-Hash (Join-Path $checkout ($resource+'edacc-study-v2-pins.json')) (Get-FileHash -LiteralPath $pinsFile).Hash
[IO.Directory]::CreateDirectory($corpus)|Out-Null
foreach($partition in $spec.partitions){foreach($clip in $partition.clips){
 $folder=Join-Path $corpus $partition.purpose
 foreach($part in @('source','clean')){[IO.Directory]::CreateDirectory((Join-Path $folder $part))|Out-Null}
 $source=Join-Path $folder ('source/'+$clip.id+'.wav');$clean=Join-Path $folder ('clean/'+$clip.id+'.wav')
 $pin=@($pins.cases|Where-Object {$_.id -eq $clip.id -and $_.condition -eq 'CLEAN'})[0]
 if($SourceCache){Copy-Item -LiteralPath (Join-Path $SourceCache ($clip.id+'.wav')) -Destination $source}
 else{
  $uri='https://datasets-server.huggingface.co/rows?dataset=edinburghcstr%2Fedacc&config=default&split=test&offset='+$clip.rowIndex+'&length=1'
  $data=Invoke-RestMethod -Uri $uri -TimeoutSec 45;$row=$data.rows[0]
  if($row.row_idx -ne $clip.rowIndex -or $row.row.text -cne $clip.reference -or $row.row.speaker -cne $clip.speaker){throw 'Frozen metadata drift'}
  $asset=[uri]$row.row.audio[0].src
  if($asset.GetLeftPart([UriPartial]::Path) -cne $clip.sourceAsset){throw 'Frozen source revision/asset drift'}
  Invoke-WebRequest -Uri $asset.AbsoluteUri -OutFile $source -TimeoutSec 45
 }
 Assert-Hash $source $pin.sourceSha256
 & $media.executable -v error -nostdin -n -i $source -map '0:a:0' -vn -sn -dn -ar 16000 -ac 1 -c:a pcm_s16le -map_metadata -1 -fflags +bitexact -flags:a +bitexact $clean
 if($LASTEXITCODE -ne 0){throw ('Canonical preparation failed: '+$clip.id)}
 Assert-Hash $clean $pin.sha256
}}
$repository=Join-Path $run 'maven-repository';$log=Join-Path $run 'build.log'
Write-Output ('BUILD_LOG='+$log)
Push-Location $checkout
try{
 & $maven -B -ntp "-Dmaven.repo.local=$repository" '-DskipTests' install *> $log
 if($LASTEXITCODE -ne 0){throw ('Isolated build failed: '+$log)}
 & $maven -B -ntp "-Dmaven.repo.local=$repository" -pl atf-test-speech dependency:copy-dependencies '-DincludeScope=test' "-DoutputDirectory=$run/test-dependencies" *>> $log
 if($LASTEXITCODE -ne 0){throw ('Fixture classpath failed: '+$log)}
 $classpath=(Join-Path $checkout 'atf-test-speech/target/test-classes')+';'+(Join-Path $checkout 'atf-test-speech/target/classes')+';'+(Join-Path $run 'test-dependencies/*')
 & $java -cp $classpath atf.speech.tests.holdout.study.StudyPreparation $corpus
 if($LASTEXITCODE -ne 0){throw 'Frozen test preparation failed'}
 Assert-Hash (Join-Path $corpus 'manifest.json') (Get-FileHash -LiteralPath (Join-Path $checkout ($resource+'edacc-study-v2-pins.json'))).Hash
 if($ReviewDirectory){
  & $java -cp $classpath atf.speech.tests.holdout.study.StudyReviewPackage $corpus $ReviewDirectory
  if($LASTEXITCODE -ne 0){throw 'Independent reference package failed'}
 }
 Write-Output ('STUDY_CORPUS='+$corpus)
 Write-Output 'V2_STATUS=BLIND / no ASR or acoustic approval performed'
}finally{Pop-Location;Write-Output ('BUILD_DIAGNOSTICS='+$run)}
