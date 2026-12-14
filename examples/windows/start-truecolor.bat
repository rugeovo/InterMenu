@echo off
setlocal
if not exist "%~dp0start.bat" (
    echo Place this file next to your server's start.bat.
    pause
    exit /b 1
)
set "COLORTERM=truecolor"
call "%~dp0start.bat"
exit /b %ERRORLEVEL%
