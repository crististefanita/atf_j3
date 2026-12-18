function Copy-SpeechBuildWorkspace {
    param(
        [Parameter(Mandatory)][string]$Workspace,
        [Parameter(Mandatory)][string]$Destination
    )

    [IO.Directory]::CreateDirectory($Destination) | Out-Null
    foreach ($file in 'pom.xml', 'atf.yaml', 'library-provenance.json') {
        Copy-Item -LiteralPath (Join-Path $Workspace $file) -Destination $Destination
    }

    $reactor = [xml](Get-Content -LiteralPath (Join-Path $Destination 'pom.xml') -Raw)
    $modules = @($reactor.project.modules.module)
    foreach ($directory in $modules + @('.mvn', 'lib', 'config/atf-governance-tools')) {
        & robocopy (Join-Path $Workspace $directory) (Join-Path $Destination $directory) /E /XJ /R:0 /W:0 /XD target artifacts reports .git /NFL /NDL /NJH /NJS /NP | Out-Null
        if ($LASTEXITCODE -gt 7) { throw "Speech build input $directory could not be copied to $Destination" }
    }
}
