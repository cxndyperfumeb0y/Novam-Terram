# Deletes the two leftover Meltwater Basin terrain files (the biome was removed in update 125). Run in the project folder.
$files = @(
  "src\main\resources\data\novamterram\worldgen\density_function\meltwater_boost.json",
  "src\main\resources\data\novamterram\worldgen\noise\meltwater_kettles.json"
)
foreach ($f in $files) { if (Test-Path $f) { Remove-Item $f; Write-Host "Deleted $f" } else { Write-Host "Already gone: $f" } }
