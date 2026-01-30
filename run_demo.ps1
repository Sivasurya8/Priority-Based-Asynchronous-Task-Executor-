$outDir = "out"

Write-Host "Cleaning previous build..." -ForegroundColor Cyan
if (Test-Path $outDir) {
    Remove-Item -Recurse -Force $outDir
}
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

Write-Host "Compiling..." -ForegroundColor Cyan
$sources = Get-ChildItem -Path "src\main\java\com\scheduler\*.java" -Recurse
if ($sources) {
    javac -d out $sources.FullName
} else {
    Write-Error "No Java files found!"
    exit 1
}

if ($LASTEXITCODE -ne 0) {
    Write-Error "Compilation failed!"
    exit $LASTEXITCODE
}

Write-Host "Running Main Demo..." -ForegroundColor Green
Write-Host "========================================================" -ForegroundColor Gray
java -cp out com.scheduler.Main
Write-Host "========================================================" -ForegroundColor Gray
