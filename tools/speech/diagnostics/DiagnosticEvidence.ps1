Set-StrictMode -Version Latest

function Get-DiagnosticClock {
    $before = [Diagnostics.Stopwatch]::GetTimestamp()
    $utc = [DateTime]::UtcNow.ToString('o')
    [ordered]@{ utc=$utc; beforeTicks=$before; afterTicks=[Diagnostics.Stopwatch]::GetTimestamp(); frequency=[Diagnostics.Stopwatch]::Frequency }
}
function Write-DiagnosticJson([string]$Path, $Value) {
    $temporary = $Path + '.' + [Guid]::NewGuid().ToString('N') + '.tmp'
    [IO.File]::WriteAllText($temporary, ($Value | ConvertTo-Json -Depth 16), [Text.UTF8Encoding]::new($false))
    if ([IO.File]::Exists($Path)) { [IO.File]::Replace($temporary, $Path, [NullString]::Value) }
    else { [IO.File]::Move($temporary, $Path) }
}
function Get-DiagnosticHash([string]$Path) { (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant() }
function Assert-DiagnosticPath([string]$Path) {
    if ([string]::IsNullOrWhiteSpace($Path) -or $Path -match '["\x00-\x1f]' -or $Path.StartsWith('\\')) { throw 'Use an explicit local Windows path without quotes or control characters.' }
    $full = [IO.Path]::GetFullPath($Path).TrimEnd('\','/')
    if (([IO.DriveInfo]::new([IO.Path]::GetPathRoot($full))).DriveType -ne [IO.DriveType]::Fixed) { throw 'Use a local fixed drive; mapped/network/removable destinations are not supported.' }
    $ancestor = $full
    while ($ancestor) {
        if ((Test-Path -LiteralPath $ancestor) -and ((Get-Item -LiteralPath $ancestor -Force).Attributes -band [IO.FileAttributes]::ReparsePoint)) { throw "Reparse paths are not supported: $ancestor" }
        $ancestor = [IO.Path]::GetDirectoryName($ancestor)
    }
    $full
}
function Test-DiagnosticWithin([string]$Path, [string]$Root) {
    $Path.Equals($Root, [StringComparison]::OrdinalIgnoreCase) -or $Path.StartsWith($Root.TrimEnd('\') + '\', [StringComparison]::OrdinalIgnoreCase)
}
function New-DiagnosticDirectory([string]$Destination, [string]$ProtectedSource) {
    $full = Assert-DiagnosticPath $Destination
    $protected = @($PSScriptRoot)
    $ancestor = $PSScriptRoot
    while ($ancestor) {
        if (Test-Path -LiteralPath (Join-Path $ancestor 'pom.xml')) { $protected += $ancestor; break }
        $ancestor = [IO.Path]::GetDirectoryName($ancestor)
    }
    if ($ProtectedSource) { $protected += (Assert-DiagnosticPath $ProtectedSource) }
    foreach ($root in $protected) { if (Test-DiagnosticWithin $full $root) { throw 'Diagnostic output must remain outside the checkout, bundle and source directory.' } }
    if (Test-Path -LiteralPath $full) { throw 'Choose a fresh destination; existing output is never overwritten.' }
    [void][IO.Directory]::CreateDirectory($full)
    $full
}
function Copy-DiagnosticSnapshot([string]$Source, [string]$Destination, [long]$MaximumBytes = 67108864) {
    $clock = Get-DiagnosticClock
    $inputStream = [IO.File]::Open($Source, [IO.FileMode]::Open, [IO.FileAccess]::Read, ([IO.FileShare]::ReadWrite -bor [IO.FileShare]::Delete))
    try {
        $length = $inputStream.Length
        if ($length -gt $MaximumBytes) { throw "Diagnostic source exceeds $MaximumBytes bytes; no silent truncation: $Source" }
        $outputStream = [IO.File]::Open($Destination, [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None)
        try {
            $buffer = New-Object byte[] 65536; $remaining = $length
            while ($remaining -gt 0) {
                $read = $inputStream.Read($buffer, 0, [int][Math]::Min($remaining, $buffer.Length))
                if ($read -eq 0) { throw 'Source shortened during snapshot; partial output retained as failed evidence.' }
                $outputStream.Write($buffer, 0, $read); $remaining -= $read
            }
            $outputStream.Flush()
        } finally { $outputStream.Dispose() }
        $after = $inputStream.Length
    } finally { $inputStream.Dispose() }
    [ordered]@{ source=$Source; file=[IO.Path]::GetFileName($Destination); beforeOpen=$clock; afterRead=(Get-DiagnosticClock); lengthAtOpen=$length; handleLengthAfter=$after; bytesCopied=$length;
        sha256=(Get-DiagnosticHash $Destination); policy='Initial-length prefix from one read-only shared handle; concurrent append/rotation possible; not an atomic source snapshot' }
}
function Invoke-DiagnosticNative([string]$Executable, [string[]]$ToolArguments, [string]$Directory, [string]$Label, [int]$TimeoutSeconds = 60) {
    $quoted = foreach ($value in $ToolArguments) {
        if ($value -match '["\x00-\x1f]') { throw 'Invalid native argument.' }
        '"' + [regex]::Replace($value, '(\\+)$', '$1$1') + '"'
    }
    $info = [Diagnostics.ProcessStartInfo]::new()
    $info.FileName=$Executable; $info.Arguments=($quoted -join ' '); $info.WorkingDirectory=$Directory
    $info.UseShellExecute=$false; $info.CreateNoWindow=$true; $info.RedirectStandardOutput=$true; $info.RedirectStandardError=$true
    $process = [Diagnostics.Process]::new(); $process.StartInfo=$info; $clock=Get-DiagnosticClock
    $callId=$Label+'-'+[Guid]::NewGuid().ToString('N'); $outFile=$callId+'.stdout.log'; $errFile=$callId+'.stderr.log'
    $outStream=$null; $errStream=$null
    try {
        $outStream=[IO.File]::Open((Join-Path $Directory $outFile),[IO.FileMode]::CreateNew,[IO.FileAccess]::Write,[IO.FileShare]::Read)
        $errStream=[IO.File]::Open((Join-Path $Directory $errFile),[IO.FileMode]::CreateNew,[IO.FileAccess]::Write,[IO.FileShare]::Read)
        if (-not $process.Start()) { throw 'Native diagnostic command did not start.' }
        $stdout=$process.StandardOutput.BaseStream.CopyToAsync($outStream); $stderr=$process.StandardError.BaseStream.CopyToAsync($errStream)
        $timedOut = -not $process.WaitForExit($TimeoutSeconds * 1000)
        if ($timedOut) { $process.Kill(); [void]$process.WaitForExit(5000) }
        if (-not $stdout.Wait(5000) -or -not $stderr.Wait(5000)) { throw 'Native diagnostic output termination is unconfirmed.' }
        $outStream.Flush(); $errStream.Flush(); $outStream.Dispose(); $errStream.Dispose(); $outStream=$null; $errStream=$null
        [ordered]@{ operation=$Label; executable=$Executable; arguments=$ToolArguments; processId=$process.Id; stdoutFile=$outFile; stderrFile=$errFile;
            stdoutSha256=(Get-DiagnosticHash (Join-Path $Directory $outFile)); stderrSha256=(Get-DiagnosticHash (Join-Path $Directory $errFile));
            outputEncoding='Native bytes / no decoding or normalization';
            before=$clock; after=(Get-DiagnosticClock); timedOut=$timedOut; exitCode= $(if ($timedOut) { $null } else { $process.ExitCode }) }
    } finally { if ($null -ne $outStream) { $outStream.Dispose() }; if ($null -ne $errStream) { $errStream.Dispose() }; $process.Dispose() }
}
function Assert-DiagnosticNative($Result) {
    if ($Result.timedOut -or $Result.exitCode -ne 0) { throw "Diagnostic $($Result.operation) failed / exit=$($Result.exitCode) / timeout=$($Result.timedOut); inspect retained logs." }
}
function Test-DiagnosticAdministrator {
    $identity=[Security.Principal.WindowsIdentity]::GetCurrent()
    try { ([Security.Principal.WindowsPrincipal]::new($identity)).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator) }
    finally { $identity.Dispose() }
}
function Get-DiagnosticMachine {
    [ordered]@{ computer=[Environment]::MachineName; os=[Environment]::OSVersion.VersionString; powershell=$PSVersionTable.PSVersion.ToString(); clock=(Get-DiagnosticClock);
        synchronization='NOT MEASURED / UTC and QPC do not establish cross-machine offset or causality' }
}
