# Novam Terram cleanup (update 98): deletes classes merged into others and the removed blue lichen files.
# Run from the project root:  powershell -ExecutionPolicy Bypass -File .\cleanup_update98.ps1
# Install update 98 (and run runData) FIRST. Only the exact paths below are touched; missing files are skipped. Add -WhatIf to preview.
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
    'src\main\java\net\candyperfumeboy\novamterram\block\custom\WreathBlock.java',
    'src\main\resources\assets\novamterram\textures\block\agave.png',
    'src\main\resources\assets\novamterram\textures\block\lavender_wreath.png',
    'src\main\resources\assets\novamterram\textures\item\lavender_wreath.png',
    'src\main\resources\assets\novamterram\textures\block\goldenrod_wreath.png',
    'src\main\resources\assets\novamterram\textures\item\goldenrod_wreath.png',
    'src\main\resources\assets\novamterram\textures\block\heather_wreath.png',
    'src\main\resources\assets\novamterram\textures\item\heather_wreath.png',
    'src\main\java\net\candyperfumeboy\novamterram\worldgen\biome\features\ShoreFlora.java',
    'src\main\resources\assets\novamterram\textures\block\blue_moss_block.png',
    'src\main\resources\assets\novamterram\textures\block\bunchberry.png',
    'src\main\resources\assets\novamterram\textures\block\flame_azalea.png',
    'src\main\resources\assets\novamterram\textures\block\willow_leaves.png',
    'src\main\resources\assets\novamterram\textures\block\labrador_tea.png',
    'src\main\resources\assets\novamterram\textures\block\bracken.png',
    'src\main\resources\assets\novamterram\textures\block\pickerelweed_bottom.png',
    'src\main\resources\assets\novamterram\textures\block\pickerelweed_top.png',
    'src\main\resources\assets\novamterram\textures\block\wintergreen.png',
    'src\main\resources\assets\novamterram\textures\item\spruce_cone.png',
    'src\main\resources\assets\novamterram\textures\item\labrador_infusion.png',
    'src\main\resources\assets\novamterram\textures\item\spruce_tip_tea.png',
    'src\main\resources\assets\novamterram\textures\item\wintergreen_tea.png',
    'src\main\resources\data\novamterram\loot_modifiers\spruce_cone_from_leaves.json',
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
