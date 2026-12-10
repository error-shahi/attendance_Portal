@echo off
title BCET CSE Attendance Portal - Demo Launcher
echo ========================================================
echo   Starting BCET CSE Student Attendance Management System
echo ========================================================

cd /d "%~dp0backend"

:: Locate VS Code's bundled Maven automatically
for /f "delims=" %%i in ('powershell -NoProfile -Command "Get-ChildItem -Path \"$env:USERPROFILE\.vscode\", 'C:\Program Files' -Filter 'mvn.cmd' -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName"') do set MVN_PATH=%%i

if "%MVN_PATH%"=="" (
    echo [ERROR] Could not locate mvn.cmd. Please ensure VS Code Java Extension or Maven is installed.
    pause
    exit /b
)

echo [1/2] Launching Spring Boot Backend on http://localhost:8080 ...
start "Spring Boot Backend (Keep Open)" cmd /k ""%MVN_PATH%" spring-boot:run"

:: Wait 8 seconds for Tomcat & H2 database to initialize, then open Frontend
timeout /t 8 /nobreak >nul
echo [2/2] Opening Attendance Portal in Browser...
start "" "%~dp0frontend\index.html"

echo.
echo Portal is LIVE! Keep the Backend terminal window open during your demo.
pause