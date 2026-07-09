@echo off
setlocal
cd /d "%~dp0"
set "JAVA_EXE=F:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\jbr\bin\java.exe"

if not exist "%JAVA_EXE%" (
  echo ERROR: Java 21 was not found.
  pause
  exit /b 1
)

if not exist "target\classes\com\wan\ems\network\TcpClientDemo.class" (
  echo ERROR: Run run-web.bat once to build the project.
  pause
  exit /b 1
)

"%JAVA_EXE%" -cp "target\classes" com.wan.ems.network.TcpClientDemo
pause
