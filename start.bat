@echo off
setlocal
cd /d "%~dp0"

netstat -ano | findstr ":8080" | findstr "LISTENING" >nul 2>&1
if %ERRORLEVEL%==0 (
    echo Poly Execute is already running at http://localhost:8080
    start http://localhost:8080
    exit /b 0
)

set "JAVA_EXE=java"
if exist "C:\Users\phani\.jdks\jdk-21.0.13.1+2\bin\java.exe" (
    set "JAVA_EXE=C:\Users\phani\.jdks\jdk-21.0.13.1+2\bin\java.exe"
)

echo Starting Poly Execute at http://localhost:8080 ...
start "" /b cmd /c "timeout /t 5 /nobreak >nul & start http://localhost:8080"
"%JAVA_EXE%" -jar "target\poly-execute-1.0.0.jar" %*
