# Run from the project root:  powershell -ExecutionPolicy Bypass -File .\cleanup_k8.ps1
$files = @(
  "src\main\java\net\candyperfumeboy\novamterram\entities\custom\foxes\DesertFoxRenderer.java",
  "src\main\java\net\candyperfumeboy\novamterram\entities\custom\foxes\SilverFoxRenderer.java",
  "src\main\resources\data\minecraft\loot_modifiers\global_loot_modifiers.json",
  "src\main\resources\data\novamterram\loot_modifiers\global_loot_modifiers.json"
)
foreach ($f in $files) {
  if (Test-Path $f) { Remove-Item $f -Force; Write-Host "deleted $f" } else { Write-Host "already gone: $f" }
}
