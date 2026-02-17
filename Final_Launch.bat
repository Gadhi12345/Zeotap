@echo off
title EMERGENCY SYSTEM START
color 0E
cls
cd /d "d:\Zeotap"

echo ===================================================
echo   [1/5] KILLING OLD PROCESSES...
echo ===================================================
taskkill /F /IM java.exe /T 2>nul
timeout /t 2 >nul

echo ===================================================
echo   [2/5] CLEANING BUILD ARTIFACTS...
echo ===================================================
if exist "target\fanout-engine-1.0-SNAPSHOT.jar" (
    del /F /Q "target\fanout-engine-1.0-SNAPSHOT.jar"
    if exist "target\fanout-engine-1.0-SNAPSHOT.jar" (
        color 0C
        echo.
        echo [FATAL ERROR] Could not delete old JAR file.
        echo Please RESTART YOUR COMPUTER or use Task Manager, then run this again.
        echo.
        pause
        exit /b
    )
)

echo ===================================================
echo   [3/5] BUILDING PROJECT...
echo ===================================================
if exist "tools\jdk-21\bin\java.exe" (
    set "JAVA_HOME=%CD%\tools\jdk-21"
    set "PATH=%CD%\tools\jdk-21\bin;%CD%\tools\maven\bin;%PATH%"
)
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    color 0C
    echo.
    echo [FATAL ERROR] Build Failed.
    pause
    exit /b
)

echo ===================================================
echo   [4/5] LAUNCHING SERVER (PORT 8090)...
echo ===================================================
echo.
echo    This window must stay open for the backend to run.
echo    Opening browser...
echo.

:: Launch browser after 5 seconds
start /min cmd /c "timeout /t 5 >nul & start http://localhost:8090 & exit"

java -jar target/fanout-engine-1.0-SNAPSHOT.jar config.yaml
pause
