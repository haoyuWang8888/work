$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$frontendDir = Join-Path $projectRoot "frontend"

if (-not (Test-Path $frontendDir)) {
    throw "Frontend directory not found: $frontendDir"
}

function Get-NodeMajorVersion {
    $nodeCommand = Get-Command node -ErrorAction SilentlyContinue
    if (-not $nodeCommand) {
        return $null
    }
    $version = (& $nodeCommand.Source -v).Trim()
    if ($version -match "^v(\d+)") {
        return [int]$matches[1]
    }
    return $null
}

function Get-NpmCommand {
    $npmCommand = Get-Command npm.cmd -ErrorAction SilentlyContinue
    if ($npmCommand) {
        return $npmCommand.Source
    }

    $localNpm = "E:\software\nodejs\npm.cmd"
    if (Test-Path $localNpm) {
        return $localNpm
    }

    $fallbackNpm = "C:\Program Files\Microsoft Visual Studio\2022\Community\MSBuild\Microsoft\VisualStudio\NodeJs\npm.cmd"
    if (Test-Path $fallbackNpm) {
        return $fallbackNpm
    }

    return $null
}

$nodeMajor = Get-NodeMajorVersion
if (-not $nodeMajor -or $nodeMajor -lt 18) {
    $localNode = "E:\software\nodejs"
    if (Test-Path $localNode) {
        $env:Path = $localNode + ";" + $env:Path
        $nodeMajor = Get-NodeMajorVersion
    }
}

if (-not $nodeMajor -or $nodeMajor -lt 18) {
    $fallbackNode = "C:\Users\Wang\.cache\codex-runtimes\codex-primary-runtime\dependencies\node\bin"
    if (Test-Path $fallbackNode) {
        $env:Path = $fallbackNode + ";" + $env:Path
        $nodeMajor = Get-NodeMajorVersion
    }
}

if (-not $nodeMajor -or $nodeMajor -lt 18) {
    throw "Node.js 18+ is required for the frontend."
}

$npmCommand = Get-NpmCommand
if (-not $npmCommand) {
    throw "npm.cmd was not found."
}

Push-Location $frontendDir
try {
    & $npmCommand run dev -- --host 127.0.0.1 --port 5173
} finally {
    Pop-Location
}
