@echo off
setlocal
cd /d "%~dp0"
title Lossless Text Compressor - Demo
chcp 65001 >nul

cls
echo ========================================
echo   LOSSLESS TEXT COMPRESSOR - DEMO
echo ========================================
echo.

call "%~dp0build.bat"
if errorlevel 1 goto error

echo.
echo [1/3] Compressing examples\raw_input.txt ...
java -Dfile.encoding=UTF-8 -cp out Main compress examples\raw_input.txt examples\compressed.txt examples\stats_output.txt
if errorlevel 1 goto error

echo.
echo [2/3] Decompressing examples\compressed.txt ...
java -Dfile.encoding=UTF-8 -cp out Main decompress examples\compressed.txt examples\restored.txt
if errorlevel 1 goto error

echo.
echo [3/3] Comparing original and restored files ...
fc /b examples\raw_input.txt examples\restored.txt >nul
if errorlevel 1 goto mismatch

echo [OK] Files are identical. No data was lost.
echo [OK] Demo completed successfully.
echo.
echo Generated files:
echo   examples\compressed.txt
echo   examples\restored.txt
echo   examples\stats_output.txt
goto finish

:mismatch
echo [ERROR] The restored file differs from the original file.
goto error

:error
echo.
echo [FAILED] Demo stopped because of an error.
echo Read the error message above. Make sure JDK 15 or newer is installed.

:finish
echo.
pause
endlocal
