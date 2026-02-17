@echo off
cd /d "d:\Zeotap"
if exist "tools\jdk-21\bin\java.exe" (
    set "JAVA_HOME=%CD%\tools\jdk-21"
    set "PATH=%CD%\tools\jdk-21\bin;%CD%\tools\maven\bin;%PATH%"
)
echo JAVA_HOME=%JAVA_HOME%
java -version
mvn -version
