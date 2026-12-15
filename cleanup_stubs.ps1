# Deletes the empty stub classes left behind by earlier updates. Run from the project root:
#   powershell -ExecutionPolicy Bypass -File .\cleanup_stubs.ps1
# A file is only deleted if it still contains the marker "empty class can be deleted".
$base = "src\main\java\net\candyperfumeboy\novamterram"
$files = @(
    "$base\worldgen\tree\JungleTree.java",
    "$base\golemtrim\GolemTrimLayer.java",
    "$base\golemtrim\GolemTrimClient.java",
    "$base\golemtrim\GourdHeadLayer.java"
)
foreach ($f in $files) {
    if (Test-Path $f) {
        if ((Get-Content $f -Raw) -match "empty class can be deleted") {
            Remove-Item $f
            Write-Host "Deleted $f"
        } else {
            Write-Host "Skipped $f (no longer an empty stub)"
        }
    } else {
        Write-Host "Not found: $f"
    }
}
Write-Host "Done."
