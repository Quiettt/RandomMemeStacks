<#
.SYNOPSIS
    Builds all Random Meme Stacks mod JARs across Minecraft 1.20.1 through 26.4.1
    (Fabric, Forge, and NeoForge) and collects them into dist/.
#>
param(
    [string]$Target = "all"
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if ($Target -eq "all") {
    Write-Host "Running :core unit tests..." -ForegroundColor Cyan
    .\gradlew.bat :core:test --no-daemon
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    Write-Host "Building all Minecraft versions & loaders and collecting JARs into dist/..." -ForegroundColor Cyan
    .\gradlew.bat collectJars --no-daemon
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    Write-Host "Packaging pure vanilla Datapacks into dist/..." -ForegroundColor Cyan
    .\scripts\build-datapacks.ps1
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    Write-Host "`nDone! All release JARs and Datapack ZIPs are in: $PSScriptRoot\dist\" -ForegroundColor Green
    Get-ChildItem "$PSScriptRoot\dist\*" | Format-Table Name, Length
} else {
    Write-Host "Building target $Target..." -ForegroundColor Cyan
    .\gradlew.bat "${Target}:build" --no-daemon
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}
