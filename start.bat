@echo off
setlocal
pushd "%~dp0"

echo ===================================================
echo       Smart Party Building System - Launcher
echo ===================================================
echo.

:: 1. Check Docker Environment
echo [1/4] Checking Docker environment...
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Docker is not running! 
    echo [ERROR] Please install and start Docker Desktop first.
    echo.
    pause
    exit /b
)
echo [OK] Docker is running.

:: 2. Check Configuration File
echo.
echo [2/4] Checking configuration files...
if not exist "smart-party-building\docker-compose.dev.yml" (
    echo.
    echo [ERROR] Configuration file not found!
    echo [ERROR] Cannot find: smart-party-building\docker-compose.dev.yml
    echo [ERROR] Please make sure you are running this script from the project root.
    echo.
    pause
    exit /b
)
echo [OK] Configuration found.

:: 3. Start Services
echo.
echo [3/4] Starting services (this may take 10-20 mins for the first time)...
echo       Starting Docker Compose...
cd smart-party-building
docker-compose -f docker-compose.dev.yml up -d

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Failed to start services. Check the output above.
    pause
    exit /b
)

:: 4. Final Success Message
echo.
echo [4/4] Waiting for services to initialize...
echo.
echo ===================================================
echo [SUCCESS] Smart Party Building System Started!
echo.
echo Service Access List:
echo -----------------------------------
echo [Frontend] User/Admin Portal : http://localhost:8081
echo [Backend]  API Service       : http://localhost:8080
echo [AI Chat]  Smart Q&A         : http://localhost:8000
echo [AI Check] Text Detection    : http://localhost:8002
echo.
echo NOTE: AI services may need extra time to load models.
echo.
echo You can close this window now.
echo ===================================================
pause
popd
