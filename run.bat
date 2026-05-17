@echo off
setlocal

set "PROJECT_DIR=%~dp0"
cd /d "%PROJECT_DIR%"

set "MAVEN_CMD=mvn"
where mvn >nul 2>nul
if errorlevel 1 (
    set "MAVEN_CMD=C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.2\plugins\maven\lib\maven3\bin\mvn.cmd"
)

"%MAVEN_CMD%" -q compile dependency:build-classpath -Dmdep.outputFile=classpath.txt
if errorlevel 1 (
    echo Build failed.
    pause
    exit /b 1
)

set /p APP_CLASSPATH=<classpath.txt
java -cp "target\classes;%APP_CLASSPATH%" com.example.studentdbms.App

pause
