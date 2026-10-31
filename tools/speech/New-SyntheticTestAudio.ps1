param([Parameter(Mandatory=$true)][string]$Destination)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Speech
[IO.Directory]::CreateDirectory([IO.Path]::GetFullPath($Destination)) | Out-Null
$voice = New-Object System.Speech.Synthesis.SpeechSynthesizer
try {
    $selected = $voice.GetInstalledVoices() | Where-Object { $_.Enabled -and $_.VoiceInfo.Culture.Name -eq 'en-US' } | Select-Object -First 1
    if (-not $selected) { throw 'An enabled local en-US SAPI voice is required; no voice is installed by this script' }
    $voice.SelectVoice($selected.VoiceInfo.Name)
    $format = New-Object System.Speech.AudioFormat.SpeechAudioFormatInfo(16000,[System.Speech.AudioFormat.AudioBitsPerSample]::Sixteen,[System.Speech.AudioFormat.AudioChannel]::Mono)
    $target = Join-Path ([IO.Path]::GetFullPath($Destination)) 'synthetic-en.wav'
    if (Test-Path -LiteralPath $target) { throw 'Refusing to overwrite an existing fixture' }
    $pcm = [IO.MemoryStream]::new()
    $voice.SetOutputToAudioStream($pcm,$format)
    $voice.Speak('Please open the blue folder. The weather is clear today.')
    $voice.SetOutputToNull()
    $samples = $pcm.ToArray()
    $pcm.Dispose()
    $output = [IO.File]::Open($target,[IO.FileMode]::CreateNew)
    $writer = [IO.BinaryWriter]::new($output)
    try {
        $writer.Write([Text.Encoding]::ASCII.GetBytes('RIFF')); $writer.Write([uint32](36+$samples.Length))
        $writer.Write([Text.Encoding]::ASCII.GetBytes('WAVEfmt ')); $writer.Write([uint32]16)
        $writer.Write([uint16]1); $writer.Write([uint16]1); $writer.Write([uint32]16000); $writer.Write([uint32]32000)
        $writer.Write([uint16]2); $writer.Write([uint16]16); $writer.Write([Text.Encoding]::ASCII.GetBytes('data'))
        $writer.Write([uint32]$samples.Length); $writer.Write($samples)
    } finally { $writer.Dispose(); $output.Dispose() }
    [pscustomobject]@{voice=$selected.VoiceInfo.Name;culture=$selected.VoiceInfo.Culture.Name;reference='Please open the blue folder. The weather is clear today.';file=$target} | ConvertTo-Json
} finally { $voice.Dispose() }

