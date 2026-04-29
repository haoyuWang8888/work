$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$backendDir = Join-Path $projectRoot "backend"

if (-not (Test-Path $backendDir)) {
    throw "Backend directory not found: $backendDir"
}

function Test-JdkHome([string]$path) {
    if (-not $path) {
        return $false
    }
    return (Test-Path (Join-Path $path "bin\javac.exe"))
}

if (-not (Test-JdkHome $env:JAVA_HOME)) {
    $defaultJdk = "C:\Program Files\Java\jdk1.8.0_311"
    if (Test-JdkHome $defaultJdk) {
        $env:JAVA_HOME = $defaultJdk
    }
}

if (-not (Test-JdkHome $env:JAVA_HOME)) {
    throw "JAVA_HOME is not set. Please point it to a JDK 8 installation."
}

$env:Path = (Join-Path $env:JAVA_HOME "bin") + ";" + $env:Path

Push-Location $backendDir
try {
    mvn spring-boot:run
} finally {
    Pop-Location
}
