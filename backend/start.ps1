# Si ya hay una instancia del backend ocupando el puerto 8082, la detiene primero
Get-NetTCPConnection -LocalPort 8082 -State Listen -ErrorAction SilentlyContinue |
    ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }

$env:JAVA_HOME = "C:\Users\edu19\tools\jdk\jdk-17.0.21.1+2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location $PSScriptRoot
.\mvnw.cmd spring-boot:run
