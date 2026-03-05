param(
    [string]$SourceDir = "",
    [string]$TargetDir = ""
)

$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

if ([string]::IsNullOrWhiteSpace($SourceDir)) {
    # 默认：点餐系统/前端/点餐系统-用户端/static
    $SourceDir = Join-Path $scriptDir "..\..\..\前端\点餐系统-用户端\static"
}

if ([string]::IsNullOrWhiteSpace($TargetDir)) {
    # Spring Boot 访问 /static/** 时，对应 classpath:/static/static/**
    $TargetDir = Join-Path $scriptDir "..\src\main\resources\static\static"
}

$SourceDir = (Resolve-Path $SourceDir).Path

if (-not (Test-Path $SourceDir)) {
    throw "源目录不存在: $SourceDir"
}

if (-not (Test-Path $TargetDir)) {
    New-Item -Path $TargetDir -ItemType Directory -Force | Out-Null
}

Write-Host "[sync] source: $SourceDir"
Write-Host "[sync] target: $TargetDir"

# /MIR 让目标目录与源目录一致；如不希望删除目标多余文件，可改成 /E
robocopy $SourceDir $TargetDir /MIR /R:2 /W:1 /NFL /NDL /NP | Out-Null

Write-Host "[sync] done."
Write-Host "访问示例: http://localhost:8081/static/menu/banner-1.jpg"

