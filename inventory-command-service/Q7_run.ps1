$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$envFile = Join-Path (Split-Path $PSScriptRoot -Parent) '.env'
if (Test-Path $envFile) {
    $line = Get-Content $envFile | Where-Object { $_ -match '^MYSQL_PASSWORD=' } | Select-Object -First 1
    if ($line) { $env:MYSQL_PASSWORD = ($line -split '=',2)[1].Trim() }
}
& '.\mvnw.cmd' 'spring-boot:run'