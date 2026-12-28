# Run from the project root. Deletes the hand-written swamp_hut tag that duplicated the generated one.
Remove-Item -LiteralPath ".\src\main\resources\data\minecraft\tags\worldgen\biome\has_structure\swamp_hut.json" -Force -ErrorAction SilentlyContinue
Write-Host "Removed the duplicate swamp_hut.json"
