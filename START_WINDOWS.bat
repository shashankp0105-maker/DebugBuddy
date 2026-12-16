@echo off
setlocal
cd /d "%~dp0"
set "JAVA_EXE=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
"%JAVA_EXE%" -version
if errorlevel 1 (
  echo Install a full JDK 17 or newer and set JAVA_HOME or PATH.
  pause
  exit /b 1
)
if not exist DebugBuddy.jar (
  echo DebugBuddy.jar is missing. Run BUILD_WINDOWS.bat first.
  pause
  exit /b 1
)
"%JAVA_EXE%" -cp "DebugBuddy.jar;lib/*" debugbuddy.Main
if errorlevel 1 (
  echo Could not launch DebugBuddy. Check that you are using JDK 17 or newer.
  pause
)
