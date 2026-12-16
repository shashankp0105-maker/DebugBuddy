@echo off
setlocal
cd /d "%~dp0"
set "JAVAC=javac"
set "JAR=jar"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC=%JAVA_HOME%\bin\javac.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jar.exe" set "JAR=%JAVA_HOME%\bin\jar.exe"
if exist build\classes rmdir /s /q build\classes
mkdir build\classes
"%JAVAC%" --release 17 -encoding UTF-8 -d build\classes src\debugbuddy\*.java
if errorlevel 1 goto failure
"%JAR%" --create --file DebugBuddy.jar --main-class debugbuddy.Main -C build\classes .
if errorlevel 1 goto failure
echo Built DebugBuddy.jar successfully. Run START_WINDOWS.bat.
pause
exit /b 0
:failure
echo Build failed. Check javac -version and use a full JDK 17 or newer.
pause
exit /b 1
