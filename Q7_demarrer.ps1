$ErrorActionPreference='Stop'
$root=Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location -LiteralPath $root
function Launch($name,$port) {
    $listener=Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if ($listener) {
        Write-Warning "$name : port $port occupe. Arreter l'ancienne instance, puis relancer son Q7_run.ps1."
        return
    }
    $path=Join-Path $root "$name/Q7_run.ps1"
    if (-not (Test-Path $path)) { Write-Warning "$name absent"; return }
    Start-Process powershell.exe -ArgumentList "-NoExit -ExecutionPolicy Bypass -File `"$path`""
    Write-Host "Demarrage : $name (port $port)" -ForegroundColor Green
}
function Wait-Health($port) {
    for ($i=0; $i -lt 45; $i++) {
        try {
            $r=Invoke-WebRequest -Uri "http://localhost:$port/actuator/health" -UseBasicParsing -TimeoutSec 2
            if ($r.StatusCode -eq 200) { return }
        } catch {}
        Start-Sleep -Seconds 2
    }
    Write-Warning "Le port $port n'est pas confirme UP. Consulter sa fenetre PowerShell."
}
Launch 'eureka-server' 8761
Wait-Health 8761
Launch 'config-server' 8888
Wait-Health 8888
Launch 'customer-command-service' 8081
Launch 'customer-query-service' 8082
Launch 'inventory-command-service' 8083
Launch 'inventory-query-service' 8084
Launch 'order-command-service' 8085
Launch 'order-query-service' 8086
Launch 'api-gateway' 8080
Write-Host 'Verifier Eureka: http://localhost:8761' -ForegroundColor Cyan
Write-Host 'Verifier Config: http://localhost:8888/api-gateway/default' -ForegroundColor Cyan
Write-Host 'Verifier Gateway: http://localhost:8080/api/customer-query/customers' -ForegroundColor Cyan