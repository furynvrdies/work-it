@echo off
cd /d "%~dp0" || exit /b 1
title Work It - EXE Builder
echo ============================================
echo        Work It - Portable EXE Builder
echo ============================================
echo.

if not exist "index.html" (
    echo [ERROR] index.html was not found in this folder!
    echo Extract the entire ZIP before running this script.
    echo.
    pause
    exit /b 1
)

where node >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Node.js is not installed.
    echo Download and install Node.js LTS from https://nodejs.org/ and run this script again.
    echo.
    pause
    exit /b 1
)

echo [1/2] Installing Electron build tools (first time takes 1-2 minutes)...
call npm install
if %errorlevel% neq 0 (
    echo [ERROR] npm install failed. Check your internet connection and try again.
    pause
    exit /b 1
)

echo.
echo [2/2] Compiling standalone WorkIt.exe...
call npm run build
if %errorlevel% neq 0 (
    echo [ERROR] Build failed.
    pause
    exit /b 1
)

echo.
echo ============================================
echo   SUCCESS! Your app is ready at:
echo   dist\WorkIt.exe
echo ============================================
explorer dist
pause
