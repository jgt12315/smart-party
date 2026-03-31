@echo off
setlocal
pushd "%~dp0"

echo ===================================================
echo       Smart Party Building System - Stopper
echo ===================================================
echo.

:: 1. Check Docker Environment
echo [1/3] Checking Docker environment...
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Docker is not running! 
    echo [ERROR] Cannot stop services if Docker is down.
    echo.
    pause
    exit /b
)

:: 2. Check Configuration File
echo.
echo [2/3] Checking configuration...
if not exist "smart-party-building\docker-compose.dev.yml" (
    echo.
    echo [ERROR] Configuration file not found!
    echo [ERROR] Cannot find: smart-party-building\docker-compose.dev.yml
    echo.
    pause
    exit /b
)

:: 3. Stop Services
echo.
echo [3/3] Stopping all services (Containers will be preserved)...
echo       Executing: docker-compose stop
cd smart-party-building
docker-compose -f docker-compose.dev.yml stop

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Failed to stop services.
    echo.
    pause
    exit /b
)

echo.
echo ===================================================
echo [SUCCESS] All services stopped.
echo ===================================================
pause
popd
