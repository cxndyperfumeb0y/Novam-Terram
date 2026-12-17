# Update 42 cleanup: deletes files left over from the removed golem trim system. Run from the project root. Safe to run twice.
$paths = @(
  "src\main\resources\data\novamterram\recipe\golem_trim_smithing.json",
  "src\main\resources\data\novamterram\advancement\golem_plating.json",
  "src\main\resources\data\novamterram\advancement\golem_template.json",
  "src\main\resources\data\novamterram\loot_modifiers\golem_trim_template_band.json",
  "src\main\resources\data\novamterram\loot_modifiers\golem_trim_template_chevron.json",
  "src\main\resources\data\novamterram\loot_modifiers\golem_trim_template_plate.json",
  "src\main\resources\data\novamterram\loot_modifiers\golem_trim_template_rivet.json",
  "src\main\resources\assets\novamterram\textures\entity\golem_trim"
)
$globs = @(
  "src\main\resources\assets\novamterram\textures\item\golem_*.png",
  "src\generated\resources\assets\novamterram\models\item\golem_*.json",
  "src\generated\resources\data\novamterram\recipe\golem_*.json",
  "src\generated\resources\data\novamterram\advancement\recipes\misc\golem_*.json"
)
foreach ($p in $paths) { if (Test-Path $p) { Remove-Item $p -Recurse -Force; Write-Host "deleted $p" } }
foreach ($g in $globs) { Get-ChildItem $g -ErrorAction SilentlyContinue | ForEach-Object { Remove-Item $_.FullName -Force; Write-Host "deleted $($_.FullName)" } }
Write-Host "Done. Now run .\gradlew runData"
