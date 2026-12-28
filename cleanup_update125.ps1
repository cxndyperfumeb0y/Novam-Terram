# Deletes the generated Meltwater Basin biome file (the biome no longer exists). Run in the project folder.
$f = "src\generated\resources\data\novamterram\worldgen\biome\meltwater_basin.json"
if (Test-Path $f) { Remove-Item $f; Write-Host "Deleted $f" } else { Write-Host "Already gone: $f" }
