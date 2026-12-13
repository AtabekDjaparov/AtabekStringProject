@echo off
setlocal
cd /d "%~dp0"

echo ========================================
echo   BUILD: LOSSLESS TEXT COMPRESSOR
echo ========================================

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac was not found.
    echo Install a JDK 15 or newer and add its bin folder to PATH.
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] java was not found.
    echo Install a JDK 15 or newer and add its bin folder to PATH.
    exit /b 1
)

if not exist out mkdir out

echo [INFO] Compiling Java source files...
javac --release 15 -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
    echo [ERROR] Compilation failed. Read the messages above.
    exit /b 1
)

echo [OK] Build successful.
exit /b 0
