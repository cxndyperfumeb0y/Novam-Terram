# Novam Terram cleanup (update 95): deletes classes merged into others and the removed blue lichen files.
# Run from the project root:  powershell -ExecutionPolicy Bypass -File .\cleanup_update95.ps1
# Install update 95 (and run runData) FIRST. Only the exact paths below are touched; missing files are skipped. Add -WhatIf to preview.
param([switch]$WhatIf)
$ErrorActionPreference = 'Stop'
if (-not (Test-Path (Join-Path (Get-Location) 'gradlew.bat'))) {
    Write-Host 'Run this from the project root (the folder with gradlew.bat).' -ForegroundColor Red; exit 1
}
$files = @(
    'src\main\java\net\candyperfumeboy\novamterram\golemtrim\GolemDispenser.java',
    'src\main\java\net\candyperfumeboy\novamterram\golemtrim\GolemTrimEvents.java',
    'src\main\java\net\candyperfumeboy\novamterram\golemtrim\NTGolemTrims.java',
    'src\main\java\net\candyperfumeboy\novamterram\entities\NTDaylightSpawnEvents.java',
    'src\main\java\net\candyperfumeboy\novamterram\item\custom\OliveItem.java',
    'src\main\java\net\candyperfumeboy\novamterram\block\custom\HangingBlueLichenBlock.java',
    'src\main\resources\assets\novamterram\textures\block\blue_lichen.png',
    'src\main\resources\assets\novamterram\textures\block\hanging_blue_lichen.png',
    'src\main\resources\assets\novamterram\textures\block\hanging_blue_lichen_tip.png'
)
foreach ($f in $files) {
    $p = Join-Path (Get-Location) $f
    if (Test-Path $p) {
        if ($WhatIf) { Write-Host "Would delete $f" } else { Remove-Item -LiteralPath $p -Force; Write-Host "Deleted $f" }
    }
}
$dir = Join-Path (Get-Location) 'src\main\java\net\candyperfumeboy\novamterram\golemtrim'
if ((Test-Path $dir) -and -not (Get-ChildItem -LiteralPath $dir -Force) -and -not $WhatIf) { Remove-Item -LiteralPath $dir; Write-Host 'Removed empty golemtrim folder' }
