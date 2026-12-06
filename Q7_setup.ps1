# Q7 - Gateway + Eureka + Config Server
# Placer ce fichier a la racine du projet 'Examen blanc' puis executer.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location -LiteralPath $root
if (-not (Test-Path 'customer-command-service/pom.xml')) {
    throw "Placer Q7_setup.ps1 dans le dossier racine 'Examen blanc'."
}
$utf8 = [System.Text.UTF8Encoding]::new($false)
function Save-Text([string]$path, [string]$content) {
    $parent = Split-Path -Parent $path
    if ($parent) { New-Item -ItemType Directory -Path $parent -Force | Out-Null }
    [System.IO.File]::WriteAllText((Join-Path $root $path), $content, $utf8)
}

# Versions confirmees pour Spring Boot 4.2.0
$cloudVersion = '2026.0.0'
$specs = @(
    @{ Name='eureka-server'; Pkg='eurekaserver'; Main='EurekaServerApplication'; Port=8761;
       Imports='import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;'; Annotation='@EnableEurekaServer';
       Deps=@('org.springframework.boot:spring-boot-starter-webmvc','org.springframework.cloud:spring-cloud-starter-netflix-eureka-server','org.springframework.boot:spring-boot-starter-actuator') },
    @{ Name='config-server'; Pkg='configserver'; Main='ConfigServerApplication'; Port=8888;
       Imports='import org.springframework.cloud.config.server.EnableConfigServer;'; Annotation='@EnableConfigServer';
       Deps=@('org.springframework.boot:spring-boot-starter-webmvc','org.springframework.cloud:spring-cloud-config-server','org.springframework.boot:spring-boot-starter-actuator') },
    @{ Name='api-gateway'; Pkg='apigateway'; Main='ApiGatewayApplication'; Port=8080;
       Imports=''; Annotation='';
       Deps=@('org.springframework.cloud:spring-cloud-starter-gateway-server-webflux','org.springframework.cloud:spring-cloud-starter-netflix-eureka-client','org.springframework.cloud:spring-cloud-starter-loadbalancer','org.springframework.cloud:spring-cloud-starter-config','org.springframework.boot:spring-boot-starter-actuator') }
)

$pomTemplate = @'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.2.0</version>
        <relativePath/>
    </parent>
    <groupId>org.sid</groupId>
    <artifactId>__ARTIFACT__</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <properties>
        <java.version>21</java.version>
    </properties>
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>2026.0.0</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
    <dependencies>
__DEPENDENCIES__
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
'@
foreach ($s in $specs) {
    $deps = foreach ($d in $s.Deps) {
        $v = $d -split ':', 2
        "        <dependency><groupId>$($v[0])</groupId><artifactId>$($v[1])</artifactId></dependency>"
    }
    $pom = $pomTemplate.Replace('__ARTIFACT__', $s.Name).Replace('__DEPENDENCIES__', ($deps -join "`n"))
    Save-Text "$($s.Name)/pom.xml" $pom
    $class = @"
package org.sid.$($s.Pkg);
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
$($s.Imports)
@SpringBootApplication
$($s.Annotation)
public class $($s.Main) {
    public static void main(String[] args) {
        SpringApplication.run($($s.Main).class, args);
    }
}
"@
    Save-Text "$($s.Name)/src/main/java/org/sid/$($s.Pkg)/$($s.Main).java" $class
    switch ($s.Name) {
        'eureka-server' {
            $p = @'
spring.application.name=eureka-server
server.port=8761
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
eureka.instance.hostname=localhost
management.endpoints.web.exposure.include=health,info
'@
        }
        'config-server' {
            $p = @'
spring.application.name=config-server
server.port=8888
spring.profiles.active=native
spring.cloud.config.server.native.search-locations=file:../config-repo
management.endpoints.web.exposure.include=health,info
'@
        }
        'api-gateway' {
            $p = @'
spring.application.name=api-gateway
server.port=8080
spring.config.import=configserver:http://localhost:8888
eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/
management.endpoints.web.exposure.include=health,info,gateway
'@
        }
    }
    Save-Text "$($s.Name)/src/main/resources/application.properties" $p
    foreach ($wrapper in @('.mvn', 'mvnw', 'mvnw.cmd')) {
        if (-not (Test-Path "$($s.Name)/$wrapper")) {
            Copy-Item -Path "customer-command-service/$wrapper" -Destination "$($s.Name)/$wrapper" -Recurse -Force
        }
    }
    Write-Host "Cree : $($s.Name)" -ForegroundColor Green
}

# Configuration centralisee pour les routes Gateway (Config Server native)
$services = @('customer-command-service','customer-query-service','inventory-command-service','inventory-query-service','order-command-service','order-query-service')
$aliases  = @('customer-command','customer-query','inventory-command','inventory-query','order-command','order-query')
$routeLines = @()
for ($i=0; $i -lt $services.Count; $i++) {
    $prefix = "spring.cloud.gateway.server.webflux.routes[$i]"
    $routeLines += "$prefix.id=$($aliases[$i])"
    $routeLines += "$prefix.uri=lb://$($services[$i].ToUpperInvariant())"
    $routeLines += "$prefix.predicates[0]=Path=/api/$($aliases[$i])/**"
    $routeLines += "$prefix.filters[0]=StripPrefix=2"
}
Save-Text 'config-repo/api-gateway.properties' ($routeLines -join "`n")

# Enregistrer les six microservices existants sur Eureka, sans effacer leur configuration.
$bom = @'
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>2026.0.0</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
'@
$eurekaDep = @'
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
        </dependency>
'@
foreach ($s in $services) {
    $file = "$s/pom.xml"
    if (-not (Test-Path $file)) { Write-Warning "Module absent : $s"; continue }
    $pom = Get-Content $file -Raw
    if ($pom -notmatch 'spring-cloud-dependencies') {
        $pom = $pom.Replace('<dependencies>', "$bom`n    <dependencies>")
    }
    if ($pom -notmatch 'spring-cloud-starter-netflix-eureka-client') {
        $end = $pom.LastIndexOf('</dependencies>')
        if ($end -lt 0) { throw "Balise </dependencies> absente : $file" }
        $pom = $pom.Insert($end, "$eurekaDep`n")
    }
    Save-Text $file $pom
    $propsPath = "$s/src/main/resources/application.properties"
    if (Test-Path $propsPath) {
        $props = Get-Content $propsPath -Raw
        if ($props -notmatch 'eureka\.client\.serviceUrl\.defaultZone') {
            Save-Text $propsPath ($props.TrimEnd() + "`neureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/`n")
        }
    }
    Write-Host "Client Eureka ajoute : $s" -ForegroundColor Green
}

# Lanceur commun, reutilise pour chaque module (avec chargement du mot de passe MySQL)
$moduleRunner = @'
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$envFile = Join-Path (Split-Path $PSScriptRoot -Parent) '.env'
if (Test-Path $envFile) {
    $line = Get-Content $envFile | Where-Object { $_ -match '^MYSQL_PASSWORD=' } | Select-Object -First 1
    if ($line) { $env:MYSQL_PASSWORD = ($line -split '=',2)[1].Trim() }
}
& '.\mvnw.cmd' 'spring-boot:run'
'@
foreach ($s in @('eureka-server','config-server','api-gateway') + $services) {
    if (Test-Path $s) { Save-Text "$s/Q7_run.ps1" $moduleRunner }
}
$launcher = @'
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
'@
Save-Text 'Q7_demarrer.ps1' $launcher
Write-Host 'Q7 PRET. Demarrer via : powershell -ExecutionPolicy Bypass -File .\Q7_demarrer.ps1' -ForegroundColor Cyan
