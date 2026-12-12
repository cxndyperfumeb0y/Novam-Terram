# Run from the project root: powershell -ExecutionPolicy Bypass -File .\cleanup_k13.ps1
Get-ChildItem -Path src -Recurse -File | Where-Object { $_.FullName -match 'item[\\/]peat\.(png|json)$' } | ForEach-Object { Remove-Item $_.FullName; Write-Host "deleted $($_.FullName)" }
