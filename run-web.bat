@echo off
setlocal
cd /d "%~dp0"

set "IDEA_HOME=F:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3"
set "JAVA_EXE=%IDEA_HOME%\jbr\bin\java.exe"
set "MVN_EXE=%IDEA_HOME%\plugins\maven\lib\maven3\bin\mvn.cmd"
set "APP_JAR=target\academic-management-system.jar"

netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul
if not errorlevel 1 (
  echo Academic Management System is already running.
  echo Opening http://localhost:8080/login
  start "" "http://localhost:8080/login"
  exit /b 0
)

if not exist "%JAVA_EXE%" (
  echo ERROR: Java 21 was not found.
  echo Expected: %JAVA_EXE%
  pause
  exit /b 1
)

if not exist "%APP_JAR%" (
  echo [1/2] Building the Spring Boot project...
  if not exist "%MVN_EXE%" (
    echo ERROR: Maven was not found.
    pause
    exit /b 1
  )
  call "%MVN_EXE%" -DskipTests package
  if errorlevel 1 (
    echo ERROR: Maven build failed.
    pause
    exit /b 1
  )
)

echo [2/2] Starting Academic Management System...
echo Web URL: http://localhost:8080
echo TCP server: 127.0.0.1:9090
echo Keep this window open. Press Ctrl+C to stop.
echo.
"%JAVA_EXE%" -jar "%APP_JAR%"
pause
