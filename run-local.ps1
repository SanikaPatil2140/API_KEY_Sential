# API Key Sentinel - Run Script (Local Embedded Profile)
Set-Location -Path $PSScriptRoot

Write-Host "===================================================" -ForegroundColor Cyan
Write-Host "  Starting API Key Sentinel (Local Profile - H2)   " -ForegroundColor Cyan
Write-Host "===================================================" -ForegroundColor Cyan

$javaExe = "C:\Program Files\Java\jdk-21.0.12\bin\java.exe"
if (-not (Test-Path $javaExe)) {
    $javaExe = "java"
}

& $javaExe -jar "target\api-key-sentinel-1.0.0.jar" --spring.profiles.active=local
