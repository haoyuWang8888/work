$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$frontendDir = Join-Path $projectRoot "frontend"

$localNode = "E:\software\nodejs"
if (Test-Path $localNode) {
    $env:Path = $localNode + ";" + $env:Path
}

$fallbackNode = "C:\Users\Wang\.cache\codex-runtimes\codex-primary-runtime\dependencies\node\bin"
if (Test-Path $fallbackNode) {
    $env:Path = $fallbackNode + ";" + $env:Path
}

$npmCommand = (Get-Command npm.cmd -ErrorAction SilentlyContinue).Source
if (-not $npmCommand) {
    $localNpm = "E:\software\nodejs\npm.cmd"
    if (Test-Path $localNpm) {
        $npmCommand = $localNpm
    }
}

if (-not $npmCommand) {
    $fallbackNpm = "C:\Program Files\Microsoft Visual Studio\2022\Community\MSBuild\Microsoft\VisualStudio\NodeJs\npm.cmd"
    if (Test-Path $fallbackNpm) {
        $npmCommand = $fallbackNpm
    }
}

if (-not $npmCommand) {
    throw "npm.cmd was not found."
}

Push-Location $frontendDir
try {
    & $npmCommand run build
} finally {
    Pop-Location
}
