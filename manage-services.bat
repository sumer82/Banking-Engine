@echo off
setlocal enabledelayedexpansion

:menu
cls
echo.
echo 🏦 ========================
echo    Mini Bank Service Manager
echo 🏦 ========================
echo.
echo 1. Start All Services
echo 2. Stop All Services  
echo 3. Restart All Services
echo 4. Build and Deploy All Services
echo 5. Rebuild Single Service
echo 6. View Service Status
echo 7. View Service Logs
echo 8. Clean Stop (Remove containers, keep data)
echo 9. Full Clean (Remove containers and data - DANGEROUS!)
echo 0. Exit
echo.
set /p choice=Enter your choice (0-9): 

if "%choice%"=="1" goto start_all
if "%choice%"=="2" goto stop_all
if "%choice%"=="3" goto restart_all
if "%choice%"=="4" goto build_deploy_all
if "%choice%"=="5" goto rebuild_single
if "%choice%"=="6" goto view_status
if "%choice%"=="7" goto view_logs
if "%choice%"=="8" goto clean_stop
if "%choice%"=="9" goto full_clean
if "%choice%"=="0" goto exit
goto menu

:start_all
echo 🚀 Starting all services...
docker-compose start
goto wait_and_menu

:stop_all
echo 🛑 Stopping all services...
docker-compose stop
goto wait_and_menu

:restart_all
echo 🔄 Restarting all services...
docker-compose restart
goto wait_and_menu

:build_deploy_all
echo 🔨 Building and deploying all services...
call build-and-deploy.bat
goto menu

:rebuild_single
echo.
echo Available services:
echo   - eureka-server
echo   - gateway-service
echo   - user-service
echo   - position-service
echo   - notification-service
echo   - frontend
echo.
set /p service_name=Enter service name to rebuild: 
if "%service_name%"=="" goto menu
call rebuild-service.bat %service_name%
goto menu

:view_status
echo 📋 Service Status:
docker-compose ps
goto wait_and_menu

:view_logs
echo.
set /p service_name=Enter service name for logs (or press Enter for all): 
if "%service_name%"=="" (
    docker-compose logs -f
) else (
    docker-compose logs -f %service_name%
)
goto menu

:clean_stop
echo ⚠️  This will stop and remove containers but keep your data
set /p confirm=Are you sure? (y/N): 
if /i "%confirm%"=="y" (
    echo 🧹 Stopping and removing containers...
    docker-compose down
    echo ✅ Containers removed, data preserved
) else (
    echo ❌ Cancelled
)
goto wait_and_menu

:full_clean
echo 🚨 DANGER: This will remove ALL containers AND DATA!
echo 🚨 You will lose all PostgreSQL data!
set /p confirm=Type 'DELETE' to confirm: 
if "%confirm%"=="DELETE" (
    echo 🧹 Removing all containers and data...
    docker-compose down -v
    docker system prune -f
    echo ✅ Full cleanup completed
) else (
    echo ❌ Cancelled
)
goto wait_and_menu

:wait_and_menu
echo.
pause
goto menu

:exit
echo �� Goodbye!
exit /b 0 