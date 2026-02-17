@echo off
echo Check for Java...
java -version
if %errorlevel% neq 0 (
    echo Java is not installed or not in PATH. Please install Java 21+.
    pause
    exit /b 1
)

echo Check for Maven...
call mvn -version
if %errorlevel% neq 0 (
    echo Maven is not installed or not in PATH. Please install Maven 3.8+.
    pause
    exit /b 1
)

echo Building project...
call mvn clean package
if %errorlevel% neq 0 (
    echo Build failed.
    pause
    exit /b 1
)

echo Running Application...
java -jar target/fanout-engine-1.0-SNAPSHOT.jar config.yaml
pause
