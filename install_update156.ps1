# Run from the project root (next to build.gradle):  powershell -ExecutionPolicy Bypass -File .\install_update156.ps1
$ErrorActionPreference = 'Stop'
if (-not (Test-Path .\build.gradle) -and -not (Test-Path .\build.gradle.kts)) { Write-Host 'Run this from the project root.'; exit 1 }
Expand-Archive -Path .\novamterram_update156.zip -DestinationPath .\_nt_update -Force
Copy-Item -Path .\_nt_update\payload\* -Destination . -Recurse -Force
Remove-Item .\_nt_update -Recurse -Force
Remove-Item .\novamterram_update156.zip -Force
Write-Host 'Installed. Now run: .\gradlew runData'
Remove-Item $MyInvocation.MyCommand.Path -Force
