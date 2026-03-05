param(
    [string]$StorePassword = "changeit"
)

$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$projectRoot = Resolve-Path (Join-Path $scriptDir "..")
$sslDir = Join-Path $projectRoot "src\main\resources\ssl"
$p12Path = Join-Path $sslDir "local-https.p12"

if (-not (Test-Path $sslDir)) {
    New-Item -Path $sslDir -ItemType Directory -Force | Out-Null
}

Write-Host "[https] generating certificate: $p12Path"

# 生成 localhost 自签证书，包含 IPv4/IPv6 SAN
keytool -genkeypair `
  -alias local-https `
  -keyalg RSA `
  -keysize 2048 `
  -storetype PKCS12 `
  -keystore "$p12Path" `
  -validity 3650 `
  -storepass "$StorePassword" `
  -keypass "$StorePassword" `
  -dname "CN=localhost, OU=Dev, O=OrderSystem, L=Beijing, ST=Beijing, C=CN" `
  -ext "SAN=dns:localhost,ip:127.0.0.1,ip:::1"

Write-Host "[https] done."
Write-Host "[https] keystore: $p12Path"
Write-Host "[https] password: $StorePassword"
Write-Host "[https] alias: local-https"

