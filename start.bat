@echo off
REM Student Management System - Startup Script for Windows
REM This script starts the Student Management System with proper environment setup

setlocal enabledelayedexpansion

REM Banner
echo.
echo ╔══════════════════════════════════════════════════════════════════════════════╗
echo ║                    🎓 Student Management System                       ║
echo ║                        Startup Script v1.0                           ║
echo ╚══════════════════════════════════════════════════════════════════════════════╝
echo.

REM Function to check Java version
:check_java
echo 🔍 Checking Java installation...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java not found
    echo 📥 Please install Java 21+:
    echo    • Oracle JDK: https://www.oracle.com/java/technologies/downloads/
    echo    • OpenJDK: https://adoptium.net/
    echo    • Windows Package Manager: winget install Microsoft.OpenJDK.21
    pause
    exit /b 1
)

REM Get Java version
for /f "tokens=3" %%i in ('java -version 2^>^&1 ^| findstr "version"') do (
    set JAVA_VERSION_STRING=%%i
)
set JAVA_VERSION_STRING=!JAVA_VERSION_STRING:"=!
for /f "tokens=1-3 delims=." %%a in ("!JAVA_VERSION_STRING!") do (
    if "%%a"=="1" (
        set JAVA_VERSION=%%b
    ) else (
        set JAVA_VERSION=%%a
    )
)

if !JAVA_VERSION! geq 21 (
    echo ✅ Java !JAVA_VERSION! found
) else (
    echo ❌ Java 21+ required, found Java !JAVA_VERSION!
    echo 📥 Please install Java 21 or higher
    pause
    exit /b 1
)

REM Check Maven installation
echo 🔍 Checking Maven installation...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Maven not found
    echo 📥 Please install Maven 3.8+:
    echo    • Download: https://maven.apache.org/download.cgi
    echo    • Windows Package Manager: winget install Apache.Maven
    echo    • Chocolatey: choco install maven
    pause
    exit /b 1
) else (
    for /f "tokens=3" %%i in ('mvn -version 2^>^&1 ^| findstr "Apache Maven"') do (
        echo ✅ Maven %%i found
    )
)

REM Check if we're in the right directory
if not exist "pom.xml" (
    echo ❌ pom.xml not found
    echo ⚠️  Please run this script from the project root directory
    pause
    exit /b 1
)

REM Check database configuration
echo 🔍 Checking database configuration...
if exist "src\main\resources\application.properties" (
    echo ✅ Configuration file found
    echo 💡 Make sure your MySQL database is running and configured properly
) else (
    echo ⚠️  Configuration file not found, using defaults
)

echo.

REM Build the application
echo 🔨 Building application...
mvn clean compile -q
if %errorlevel% neq 0 (
    echo ❌ Build failed
    echo 🔧 Try running: mvn clean compile
    pause
    exit /b 1
) else (
    echo ✅ Build successful
)

echo.
echo 🚀 Starting Student Management System...
echo 📝 Note: The application will automatically create database tables on first run
echo 🛑 Press Ctrl+C to stop the application
echo.

REM Start the application
mvn exec:java -Dexec.mainClass="ro.***REMOVED***.alinmiron.App" -q

REM Keep window open if there's an error
if %errorlevel% neq 0 (
    echo.
    echo ❌ Application encountered an error
    pause
)
