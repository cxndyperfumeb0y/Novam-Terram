# Run from the project root, then run: .\gradlew runData
$files = @(
  "src\main\java\net\candyperfumeboy\novamterram\block\custom\BluebellClusterBlock.java",
  "src\main\resources\assets\novamterram\textures\block\bluebell_cluster.png",
  "src\main\resources\assets\novamterram\textures\block\purple_bluebell_cluster.png"
)
foreach ($f in $files) { if (Test-Path $f) { Remove-Item $f } }
if (Test-Path "src\generated") { Remove-Item "src\generated" -Recurse -Force }
Write-Host "Done. Now run .\gradlew runData"
