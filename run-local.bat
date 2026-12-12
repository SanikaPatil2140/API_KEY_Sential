@echo off
title API Key Sentinel (Local)
cd /d "%~dp0"

echo ===================================================
echo   Starting API Key Sentinel (Local Profile - H2)
echo ===================================================

set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.12"
if exist "%JAVA_HOME%\bin\java.exe" (
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA_EXE=java"
)

"%JAVA_EXE%" -jar "target\api-key-sentinel-1.0.0.jar" --spring.profiles.active=local

pause
