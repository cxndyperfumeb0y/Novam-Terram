# Run from the project root: powershell -ExecutionPolicy Bypass -File .\cleanup_k11.ps1
$j = "src\main\java\net\candyperfumeboy\novamterram"
$old = @(
 "$j\block\custom\PomegranateShrubBlock.java",
 "$j\block\custom\BlueberryBushBlock.java",
 "$j\worldgen\biome\features\AmberDunes.java",
 "$j\worldgen\biome\features\AmberOasis.java",
 "$j\worldgen\biome\features\OzarkFeatures.java",
 "$j\worldgen\biome\features\OzarkForestFloor.java",
 "$j\worldgen\biome\features\ColdFeatures.java",
 "$j\worldgen\biome\features\AutumnalFeatures.java",
 "$j\worldgen\biome\features\SaffronFeatures.java"
)
foreach ($f in $old) { if (Test-Path $f) { Remove-Item $f; Write-Host "deleted $f" } else { Write-Host "already gone $f" } }
