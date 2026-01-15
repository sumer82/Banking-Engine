@echo off
setlocal enabledelayedexpansion

echo 🏦 Mini Bank Application - Quick Start
echo.
echo This script will:
echo 1. Start existing services if available
echo 2. Build and deploy if services don't exist
echo.

REM Check if services are already running
docker-compose ps | findstr "Up" >nul
if %errorlevel%==0 (
    echo ✅ Services are already running
    docker-compose ps
    echo.
    echo 📌 Access Points:
    echo    Frontend: http://localhost:3000
    echo    Gateway: http://localhost:8080
    echo    Eureka: http://localhost:8761
    echo.
    echo Use manage-services.bat for more options
    pause
    exit /b 0
)

REM Check if containers exist but are stopped
docker-compose ps -a | findstr "Exited\|Created" >nul
if %errorlevel%==0 (
    echo 🚀 Starting existing services...
    docker-compose start
    echo.
    echo ✅ Services started!
    docker-compose ps
    echo.
    echo 📌 Access Points:
    echo    Frontend: http://localhost:3000
    echo    Gateway: http://localhost:8080
    echo    Eureka: http://localhost:8761
    pause
    exit /b 0
)

REM No services found, do full build
echo 🔨 No existing services found. Starting full build...
call build-and-deploy.bat 