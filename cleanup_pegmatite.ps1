# Run from the project root:  powershell -ExecutionPolicy Bypass -File .\cleanup_pegmatite.ps1
$tex = "src\main\resources\assets\novamterram\textures\block"
$files = @("pegmatite.png","pegmatite_fluorite_ore.png","pegmatite_moonstone_ore.png","pegmatite_tourmaline_ore.png",
  "peridot_block.png","garnet_block.png","tourmaline_block.png","moonstone_block.png","turquoise_block.png","fluorite_block.png")
foreach ($f in $files) {
  $p = Join-Path $tex $f
  if (Test-Path $p) { Remove-Item $p -Force; Write-Host "deleted $p" }
}
if (Test-Path "src\generated") { Remove-Item "src\generated" -Recurse -Force; Write-Host "deleted src\generated" }
Write-Host "Done. Now run .\gradlew runData"
