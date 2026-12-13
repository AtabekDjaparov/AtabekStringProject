@echo off
setlocal
cd /d "%~dp0"
title Lossless Text Compressor - Tests
chcp 65001 >nul

cls
echo ========================================
echo   LOSSLESS TEXT COMPRESSOR - TESTS
echo ========================================
echo.

call "%~dp0build.bat"
if errorlevel 1 goto error

echo.
echo [INFO] Running all test cases...
echo.
java -Dfile.encoding=UTF-8 -cp out Main test
if errorlevel 1 goto error

echo.
echo [OK] Test command finished.
goto finish

:error
echo.
echo [FAILED] Tests could not be completed.
echo Read the error message above. Make sure JDK 15 or newer is installed.

:finish
echo.
pause
endlocal
