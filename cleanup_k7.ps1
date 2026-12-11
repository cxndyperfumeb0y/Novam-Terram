# Run from the project root:  powershell -ExecutionPolicy Bypass -File .\cleanup_k7.ps1
$java = "src\main\java\net\candyperfumeboy\novamterram"
$tex  = "src\main\resources\assets\novamterram\textures"
$files = @(
  "$java\block\custom\AuraBlock.java",
  "$java\block\custom\Aura.java",
  "$java\worldgen\ConfigGate.java",
  "$java\worldgen\biome\surface\HeightFilter.java",
  "$java\worldgen\NTGemWorldgen.java",
  "$java\worldgen\NTCaveWorldgen.java",
  "$java\item\custom\MapleSyrupItem.java",
  "$java\item\custom\HerbalTeaItem.java",
  "$java\worldgen\NTOrePlacement.java",
  "$tex\block\opal_block.png",
  "$tex\block\iolite_block.png",
  "$tex\block\kyanite_block.png",
  "$tex\block\jadeite_block.png",
  "$tex\block\rhodochrosite_block.png"
)
foreach ($f in $files) {
  if (Test-Path $f) { Remove-Item $f -Force; Write-Host "deleted $f" } else { Write-Host "already gone: $f" }
}
if (Test-Path "src\generated") { Remove-Item "src\generated" -Recurse -Force; Write-Host "deleted src\generated (run .\gradlew runData)" }
