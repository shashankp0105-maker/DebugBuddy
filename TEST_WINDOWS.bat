@echo off
setlocal
cd /d "%~dp0"
set "JAVAC=javac"
set "JAVA_EXE=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC=%JAVA_HOME%\bin\javac.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if not exist build\test-classes mkdir build\test-classes
"%JAVAC%" --release 17 -encoding UTF-8 -d build\test-classes src\debugbuddy\*.java tests\SmokeTest.java
if errorlevel 1 goto failure
"%JAVA_EXE%" -cp build\test-classes debugbuddy.SmokeTest
if errorlevel 1 goto failure
pause
exit /b 0
:failure
echo Test failed. See output above.
pause
exit /b 1
