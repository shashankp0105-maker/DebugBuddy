@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0DebugBuddyLauncher.ps1" -Mode Health
set "rc=%errorlevel%"
pause
exit /b %rc%
