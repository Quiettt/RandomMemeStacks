<#
.SYNOPSIS
    Packages Random Meme Stacks Datapacks for all modern Minecraft eras into dist/:
      - RandomMemeStacks-Datapack-26.x.zip            (MC 26.1 - 26.4.1: "type" modifier key + click_event)
      - RandomMemeStacks-Datapack-1.21.5-1.21.11.zip  (MC 1.21.5 - 1.21.11: "function" modifier key + click_event)
      - RandomMemeStacks-Datapack-1.21-1.21.4.zip     (MC 1.21 - 1.21.4: "function" modifier key + clickEvent)
#>
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$root = Split-Path -Parent $PSScriptRoot
$srcDir = Join-Path $root "datapack\src"
$iconPath = Join-Path $root "shared\common-resources\assets\random_meme_stacks\icon.png"
$distDir = Join-Path $root "dist"
$buildTmp = Join-Path $root "datapack\build"

New-Item -ItemType Directory -Force -Path $distDir, $buildTmp | Out-Null

# Clean up any previous old-named datapack zip
Remove-Item -Force (Join-Path $distDir "RandomMemeStacks-Datapack-1.21.5-26.4.1.zip") -ErrorAction SilentlyContinue

function Build-DatapackVariant {
    param(
        [string]$VariantName,
        [string]$PackMcmetaJson,
        [bool]$LegacyClickEvent,
        [bool]$UseTypeModifierKey,
        [string]$OutZipName
    )

    $stageDir = Join-Path $buildTmp $VariantName
    if (Test-Path $stageDir) { Remove-Item -Recurse -Force $stageDir }
    New-Item -ItemType Directory -Force -Path $stageDir | Out-Null

    Get-ChildItem $srcDir -Recurse -File | ForEach-Object {
        $rel = $_.FullName.Substring($srcDir.Length + 1)
        $dest = Join-Path $stageDir $rel
        $parent = Split-Path -Parent $dest
        if (-not (Test-Path $parent)) { New-Item -ItemType Directory -Force -Path $parent | Out-Null }

        $content = [System.IO.File]::ReadAllText($_.FullName, [System.Text.Encoding]::UTF8)
        if ($_.Extension -eq ".mcfunction") {
            if ($LegacyClickEvent) {
                $content = $content.Replace('"click_event":{"action":"run_command","command":', '"clickEvent":{"action":"run_command","value":')
            }
            if ($UseTypeModifierKey) {
                $content = $content.Replace('"function":"minecraft:', '"type":"minecraft:')
            }
        }
        [System.IO.File]::WriteAllText($dest, $content, [System.Text.UTF8Encoding]::new($false))

        if ($_.Extension -eq ".json") {
            $null = $content | ConvertFrom-Json
        }
    }

    $null = $PackMcmetaJson | ConvertFrom-Json
    [System.IO.File]::WriteAllText((Join-Path $stageDir "pack.mcmeta"), $PackMcmetaJson, [System.Text.UTF8Encoding]::new($false))

    if (Test-Path $iconPath) {
        Copy-Item $iconPath (Join-Path $stageDir "pack.png") -Force
    }

    # Build ZIP with strict POSIX forward slashes ('/')
    $zipPath = Join-Path $distDir $OutZipName
    if (Test-Path $zipPath) { Remove-Item -Force $zipPath }
    $zip = [System.IO.Compression.ZipFile]::Open($zipPath, [System.IO.Compression.ZipArchiveMode]::Create)
    try {
        Get-ChildItem $stageDir -Recurse -File | ForEach-Object {
            $entryName = $_.FullName.Substring($stageDir.Length + 1).Replace('\', '/')
            $null = [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $_.FullName, $entryName, [System.IO.Compression.CompressionLevel]::Optimal)
        }
    } finally {
        $zip.Dispose()
    }

    $fi = Get-Item $zipPath
    Write-Host ("[OK] {0,-48} | {1,6} KB" -f $fi.Name, [math]::Round($fi.Length / 1KB, 1)) -ForegroundColor Green
    return $stageDir
}

$mcmeta26x = @'
{
  "pack": {
    "description": "§6Random Meme Stacks §e(114514 / 67 / 325) §7Datapack [26.1 - 26.4.1]",
    "min_format": 101,
    "max_format": 129
  }
}
'@

$mcmeta1215 = @'
{
  "pack": {
    "description": "§6Random Meme Stacks §e(114514 / 67 / 325) §7Datapack [1.21.5 - 1.21.11]",
    "pack_format": 71,
    "supported_formats": [71, 94],
    "min_format": 71,
    "max_format": 94
  }
}
'@

$mcmeta121 = @'
{
  "pack": {
    "description": "§6Random Meme Stacks §e(114514 / 67 / 325) §7Datapack [1.21 - 1.21.4]",
    "pack_format": 48,
    "supported_formats": [48, 61]
  }
}
'@

$stage26 = Build-DatapackVariant -VariantName "mc-26.x" -PackMcmetaJson $mcmeta26x -LegacyClickEvent $false -UseTypeModifierKey $true -OutZipName "RandomMemeStacks-Datapack-26.x.zip"
$null = Build-DatapackVariant -VariantName "mc-1.21.5-1.21.11" -PackMcmetaJson $mcmeta1215 -LegacyClickEvent $false -UseTypeModifierKey $false -OutZipName "RandomMemeStacks-Datapack-1.21.5-1.21.11.zip"
$null = Build-DatapackVariant -VariantName "mc-1.21-1.21.4" -PackMcmetaJson $mcmeta121 -LegacyClickEvent $true -UseTypeModifierKey $false -OutZipName "RandomMemeStacks-Datapack-1.21-1.21.4.zip"

$unpackedDir = Join-Path $root "datapack\RandomMemeStacks-Datapack-26.x"
if (Test-Path (Join-Path $root "datapack\RandomMemeStacks-Datapack")) { Remove-Item -Recurse -Force (Join-Path $root "datapack\RandomMemeStacks-Datapack") }
if (Test-Path $unpackedDir) { Remove-Item -Recurse -Force $unpackedDir }
Copy-Item -Recurse $stage26 $unpackedDir
Remove-Item -Recurse -Force $buildTmp
Write-Host "Editable unpacked 26.x copy ready at: $unpackedDir" -ForegroundColor Cyan
