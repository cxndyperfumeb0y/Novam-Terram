# Run from the project root: powershell -ExecutionPolicy Bypass -File .\cleanup_k12.ps1
# Removes the sphagnum moss and silverbirch leaves (and their generated files). Re-run .\gradlew runData afterwards.
$gone = Get-ChildItem -Path src -Recurse -File | Where-Object { $_.Name -match '^(sphagnum_moss|silverbirch_leaves)\.(png|json)$' }
foreach ($f in $gone) { Remove-Item $f.FullName; Write-Host "deleted $($f.FullName)" }
