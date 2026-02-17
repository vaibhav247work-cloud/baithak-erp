@echo off
REM Baithak ERP Quick Start Script for Windows

echo =========================================
echo   Baithak ERP - Quick Start Script
echo =========================================
echo.

REM Check Java
echo Checking Java installation...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed or not in PATH
    pause
    exit /b 1
)
echo [OK] Java found

REM Check Maven
echo Checking Maven installation...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Maven is not installed or not in PATH
    pause
    exit /b 1
)
echo [OK] Maven found

echo.
echo =========================================
echo   Setup Options
echo =========================================
echo 1. Docker Setup (Recommended)
echo 2. Local Development Setup
echo 3. Build Only
echo 4. Exit
echo.
set /p choice="Choose an option [1-4]: "

if "%choice%"=="1" goto docker
if "%choice%"=="2" goto local
if "%choice%"=="3" goto build
if "%choice%"=="4" goto end
goto invalid

:docker
echo.
echo Starting Docker setup...
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not installed or not running
    pause
    exit /b 1
)
echo Building and starting services...
docker-compose up -d
echo.
echo [SUCCESS] Services started successfully!
echo.
echo Access the application at:
echo   - API: http://localhost:8080
echo   - Swagger: http://localhost:8080/swagger-ui.html
echo   - Health: http://localhost:8080/actuator/health
echo.
echo View logs with: docker-compose logs -f
pause
goto end

:local
echo.
echo Starting local development setup...
echo Please ensure MySQL is running and database 'baithak_erp' exists
pause
echo Building project...
call mvn clean install -DskipTests
if %errorlevel% neq 0 (
    echo [ERROR] Build failed
    pause
    exit /b 1
)
echo.
echo Starting application...
call mvn spring-boot:run
goto end

:build
echo.
echo Building project...
call mvn clean install
if %errorlevel% neq 0 (
    echo [ERROR] Build failed
    pause
    exit /b 1
)
echo.
echo [SUCCESS] Build successful!
echo Run with: java -jar target\baithak-erp-1.0.0.jar
pause
goto end

:invalid
echo [ERROR] Invalid option
pause
exit /b 1

:end
exit /b 0
