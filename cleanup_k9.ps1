# Run from the project root:  powershell -ExecutionPolicy Bypass -File .\cleanup_k9.ps1
# Deletes the hand-written trim overlay models; datagen now makes them (run .\gradlew runData afterwards).
$dir = "src\main\resources\assets\novamterram\models\item\trim_overlay"
if (Test-Path $dir) { Remove-Item $dir -Recurse -Force; Write-Host "deleted $dir" } else { Write-Host "already gone: $dir" }
