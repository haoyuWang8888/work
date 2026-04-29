$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$sqlFile = Join-Path $projectRoot "backend\sql\init.sql"

if (-not (Test-Path $sqlFile)) {
    throw "SQL file not found: $sqlFile"
}

$mysql = "mysql"
if (-not (Get-Command $mysql -ErrorAction SilentlyContinue)) {
    $defaultMysql = "C:\mysql-8.0.31-winx64\bin\mysql.exe"
    if (Test-Path $defaultMysql) {
        $mysql = $defaultMysql
    } else {
        throw "mysql command not found. Install MySQL client or add it to PATH."
    }
}

$dbName = if ($env:WORK_DB_NAME) { $env:WORK_DB_NAME } else { "work" }
$dbUser = if ($env:WORK_DB_USER) { $env:WORK_DB_USER } else { "test1" }
$dbPassword = if ($env:WORK_DB_PASSWORD) { $env:WORK_DB_PASSWORD } else { "test1" }

& $mysql "-u$dbUser" "-p$dbPassword" $dbName -e "source $sqlFile"
Write-Host "Database initialized successfully."
