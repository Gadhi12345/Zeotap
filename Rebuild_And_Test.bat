@echo off
cd /d "d:\Zeotap"
set "JAVA_HOME=%CD%\tools\jdk-21"
set "PATH=%CD%\tools\jdk-21\bin;%CD%\tools\maven\bin;%PATH%"

echo ===================================================
echo   REBUILDING...
echo ===================================================
call mvn clean package -DskipTests > build.log 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Build Failed. See build.log
    type build.log
    exit /b
)

echo.
echo ===================================================
echo   VERIFYING MAIN.JAVA
echo ===================================================
type src\main\java\com\zeotap\fanout\Main.java

echo.
echo ===================================================
echo   RUNNING SERVER...
echo ===================================================
start /b d:\Zeotap\tools\jdk-21\bin\java.exe -jar target/fanout-engine-1.0-SNAPSHOT.jar config.yaml > run.log 2>&1

echo [INFO] Waiting 5 seconds...
timeout /t 5 >nul

echo.
echo ===================================================
echo   CHECKING PORT 8090
echo ===================================================
netstat -an | findstr 8090

echo.
echo ===================================================
echo   SERVER LOGS
echo ===================================================
type run.log
taskkill /F /IM java.exe >nul 2>&1
