$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.IO.Compression.FileSystem

$distDir = Join-Path $PSScriptRoot "..\dist"
if (-not (Test-Path $distDir)) {
    Write-Error "dist/ directory not found at $distDir"
}

$jars = Get-ChildItem $distDir -Filter "*.jar" | Sort-Object Name
if ($jars.Count -eq 0) {
    Write-Error "No JAR files found in $distDir"
}

$failed = 0
foreach ($jar in $jars) {
    $zip = [System.IO.Compression.ZipFile]::OpenRead($jar.FullName)
    try {
        $entries = $zip.Entries | ForEach-Object { $_.FullName }
        $hasCore = $entries -contains "io/github/randommemestacks/core/StackCapRoller.class"
        $hasMixin = $entries -contains "random_meme_stacks.mixins.json"
        $hasLangZh = $entries -contains "assets/random_meme_stacks/lang/zh_cn.json"
        $hasLangEn = $entries -contains "assets/random_meme_stacks/lang/en_us.json"
        $hasIcon = $entries -contains "assets/random_meme_stacks/icon.png"
        $hasMeta = ($entries -contains "fabric.mod.json") -or ($entries -contains "META-INF/neoforge.mods.toml") -or ($entries -contains "META-INF/mods.toml")
        $mixinClasses = ($entries | Where-Object { $_ -like "io/github/randommemestacks/*/mixin/*.class" }).Count

        $ok = $hasCore -and $hasMixin -and $hasLangZh -and $hasLangEn -and $hasIcon -and $hasMeta -and ($mixinClasses -ge 10)
        $status = if ($ok) { "PASS" } else { "FAIL" }
        if (-not $ok) { $failed++ }
        Write-Host ("[{0}] {1,-48} | {2,6} KB | mixins={3} | core={4} meta={5} icon={6}" -f $status, $jar.Name, [math]::Round($jar.Length / 1KB, 1), $mixinClasses, $hasCore, $hasMeta, $hasIcon)
    } finally {
        $zip.Dispose()
    }
}

if ($failed -gt 0) {
    Write-Error "$failed JAR(s) failed verification!"
    exit 1
}
Write-Host "`nAll $($jars.Count) JAR(s) passed structural verification!" -ForegroundColor Green
