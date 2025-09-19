@echo off
echo ==========================================
echo Payment Gateway Demo Launcher
echo ==========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher and try again
    pause
    exit /b 1
)

REM Check if Maven is installed
mvn -version >nul 2>&1
if errorlevel 1 (
    echo WARNING: Maven is not installed or not in PATH
    echo.
    echo To start the backend manually:
    echo 1. Install Maven from: https://maven.apache.org/download.cgi
    echo 2. Add Maven to your PATH
    echo 3. Run: mvn spring-boot:run
    echo.
    echo For now, opening frontend only...
    echo.
    goto :frontend_only
)

echo Starting Payment Gateway Backend...
echo.
start "Payment Gateway Backend" cmd /k "mvn spring-boot:run"

echo Waiting for backend to start...
timeout /t 10 /nobreak >nul

:frontend_only
echo Opening Payment Gateway Frontend...
echo.

REM Try to open the demo page with default browser
if exist "frontend\demo.html" (
    echo Opening demo page with test data...
    start "" "frontend\demo.html"
) else (
    echo Demo file not found, opening main page...
    start "" "frontend\index.html"
)

echo.
echo ==========================================
echo Payment Gateway Demo Started!
echo ==========================================
echo.
echo Frontend: Opened in your default browser
echo Backend: http://localhost:8080/api/payments/health
echo.
echo Demo Features:
echo - Pre-filled test data for easy testing
echo - All payment methods supported
echo - Real-time backend connection status
echo.
echo Test Scenarios:
echo - Success: Card ending with 0366
echo - Declined: Card ending with 0000  
echo - Delay: Card ending with 1111
echo.
echo Press any key to exit...
pause >nul 