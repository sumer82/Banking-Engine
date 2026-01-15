@echo off
setlocal enabledelayedexpansion

if "%1"=="" (
    echo ❌ Usage: rebuild-service.bat [service-name]
    echo.
    echo Available services:
    echo   - eureka-server
    echo   - gateway-service  
    echo   - user-service
    echo   - position-service
    echo   - notification-service
    echo   - frontend
    echo.
    echo Example: rebuild-service.bat user-service
    pause
    exit /b 1
)

set "service=%1"
set "service_name=%1"

REM Map service names to container names
if "%service%"=="eureka-server" set "container_name=eurekaserver"
if "%service%"=="gateway-service" set "container_name=gatewayservice"
if "%service%"=="user-service" set "container_name=userservice"
if "%service%"=="position-service" set "container_name=positionservice"
if "%service%"=="notification-service" set "container_name=notificationservice"
if "%service%"=="frontend" set "container_name=frontend"

if "%container_name%"=="" (
    echo ❌ Invalid service name: %service%
    pause
    exit /b 1
)

echo 🔨 Rebuilding service: %service%

REM Step 1: Stop the specific service
echo 🛑 Stopping %service%...
docker-compose stop %container_name%

REM Step 2: Build the service (skip for frontend)
if not "%service%"=="frontend" (
    echo 🔨 Building %service%...
    cd C:\Users\sumer\Desktop\bank\mini-bank-app\backend\%service%
    if errorlevel 1 (
        echo ❌ Failed to change directory to %service%
        pause
        exit /b 1
    )
    
    call mvnw.cmd clean package -DskipTests
    if errorlevel 1 (
        echo ❌ Failed to build %service%
        pause
        exit /b 1
    )
    
    cd C:\Users\sumer\Desktop\bank\mini-bank-app
    echo ✅ Successfully built %service%
)

REM Step 3: Rebuild and start the service
echo 🚀 Rebuilding and starting %service%...
docker-compose up --build -d %container_name%

REM Step 4: Show service status
echo 📋 Service status:
docker-compose ps %container_name%

echo.
echo ✅ 🚀 Service %service% has been rebuilt and started!
echo.
echo 🔧 Check logs: docker-compose logs -f %container_name%

pause 