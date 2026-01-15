@echo off
setlocal enabledelayedexpansion

echo 🏦 Starting Mini Bank Application Build and Deploy Process...

REM Step 1: Stop services but preserve data
echo 🛑 Stopping running services (preserving data)...
docker-compose stop

REM Step 2: Build all Spring Boot applications
echo 🔨 Building Spring Boot applications...

set "services=eureka-server gateway-service user-service position-service notification-service"

for %%s in (%services%) do (
    echo ✅ Building %%s...
    pushd "%~dp0backend\%%s"
    if errorlevel 1 (
        echo ❌ Failed to change directory to %%s
        pause
        exit /b 1
    )
    
    call mvnw.cmd clean package -DskipTests
    if errorlevel 1 (
        echo ❌ Failed to build %%s
        pause
        exit /b 1
    )
    
    popd
    echo ✅ Successfully built %%s
)

REM Step 3: Build and start all services
echo ✅ Starting all services with Docker Compose...
docker-compose up --build -d

REM Step 4: Wait for services to be ready
echo ✅ Waiting for services to start...
timeout /t 30 /nobreak >nul

REM Step 5: Show running services
echo 📋 Running services:
docker-compose ps

echo.
echo ✅ 🚀 Mini Bank Application is ready!
echo.
echo 📌 Access Points:
echo    Frontend: http://localhost:3000
echo    Gateway: http://localhost:8080
echo    Eureka: http://localhost:8761
echo.
echo 🔧 Management Commands:
echo    Stop services: docker-compose stop
echo    Start services: docker-compose start
echo    Restart services: docker-compose restart
echo    View logs: docker-compose logs -f [service-name]
echo    Rebuild single service: rebuild-service.bat [service-name]

pause 