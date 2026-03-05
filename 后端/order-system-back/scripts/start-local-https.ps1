$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$projectRoot = Resolve-Path (Join-Path $scriptDir "..")

Set-Location $projectRoot

Write-Host "[https] starting backend with profile: local-https"
Write-Host "[https] url: https://localhost:8081"

mvn spring-boot:run "-Dspring-boot.run.profiles=local-https"

