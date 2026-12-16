@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0DebugBuddyLauncher.ps1" -Mode Launch
set "rc=%errorlevel%"
if not "%rc%"=="0" pause
exit /b %rc%
