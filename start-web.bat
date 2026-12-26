@echo off
setlocal

set "PROJECT_DIR=%~dp0"
cd /d "%PROJECT_DIR%"

if "%DB_URL%"=="" set "DB_URL=jdbc:mysql://localhost:3306/student_management_db"
if "%DB_USER%"=="" set "DB_USER=root"
if "%DB_PASSWORD%"=="" set /p "DB_PASSWORD=Enter MySQL password for %DB_USER%: "

set "MAVEN_CMD=mvn"
where mvn >nul 2>nul
if errorlevel 1 (
    set "MAVEN_CMD=C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.2\plugins\maven\lib\maven3\bin\mvn.cmd"
)

echo Building web project...
"%MAVEN_CMD%" -q compile dependency:build-classpath -Dmdep.outputFile=classpath.txt
if errorlevel 1 (
    echo.
    echo Build failed.
    pause
    exit /b 1
)

set /p APP_CLASSPATH=<classpath.txt

cls
echo Starting Student Management DBMS web app...
echo URL: http://localhost:8080
echo Press Ctrl+C to stop the server.
echo.

java -cp "target\classes;%APP_CLASSPATH%" com.example.studentdbms.WebApp

echo.
echo Server stopped.
pause
