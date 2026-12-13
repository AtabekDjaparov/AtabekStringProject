@echo off
cd /d "%~dp0"

call build.bat

echo.
echo ========================================
echo Build result: %ERRORLEVEL%
echo ========================================
echo.

pause