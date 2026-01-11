@echo off
echo Starting Weather Forecast Application...
echo.
echo Checking prerequisites...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven 3.6 or higher
    pause
    exit /b 1
)

echo Java and Maven are installed.
echo.
echo IMPORTANT: Make sure MySQL is running before starting the application!
echo.
echo Starting Spring Boot application...
echo You can stop the application by pressing Ctrl+C
echo.

cd /d "%~dp0"
mvn spring-boot:run

pause
