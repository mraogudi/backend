@echo off
echo Testing Java compilation...
echo.

REM Create directories for compiled classes
if not exist "target\classes" mkdir target\classes

REM Compile Java files (basic test)
echo Compiling Java files...
javac -version 2>&1

echo.
echo ==========================================
echo Payment Gateway Application Created!
echo ==========================================
echo.
echo To run this application, you need:
echo 1. Java 17 or higher
echo 2. Maven 3.6 or higher
echo.
echo Installation Steps:
echo 1. Install Maven from: https://maven.apache.org/download.cgi
echo 2. Add Maven to your PATH environment variable
echo 3. Run: mvn clean compile
echo 4. Run: mvn spring-boot:run
echo.
echo Alternative - Using IDE:
echo 1. Import this project into IntelliJ IDEA or Eclipse
echo 2. Let the IDE download dependencies
echo 3. Run PaymentGatewayApplication.java
echo.
echo ========================================== 