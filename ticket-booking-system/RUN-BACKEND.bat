@echo off
setlocal enabledelayedexpansion

REM Backend startup script for Windows

echo ========================================
echo Ticket Booking System - Backend Startup
echo ========================================

REM Set Java home
set JAVA_HOME=C:\Program Files\Java\jdk-20.0.2
if not exist "%JAVA_HOME%" (
    set JAVA_HOME=C:\Program Files\Java\jdk-20
)

echo Java Home: %JAVA_HOME%

REM Check if Maven is installed
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo Maven not found in PATH. Attempting to download...
    
    REM Download Maven
    set MAVEN_DIR=D:\maven-3.9.16
    set MAVEN_ZIP=D:\maven.zip
    set MAVEN_URL=https://archive.apache.org/dist/maven/maven-3/3.9.16/binaries/apache-maven-3.9.16-bin.zip
    
    if not exist "!MAVEN_DIR!" (
        echo Downloading Apache Maven 3.9.16...
        powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object System.Net.WebClient).DownloadFile('%MAVEN_URL%', '%MAVEN_ZIP%'); Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath 'D:\' -Force; Remove-Item '%MAVEN_ZIP%' -Force}"
        echo Maven downloaded and extracted.
    )
    
    set PATH=!MAVEN_DIR!\bin;!PATH!
)

REM Navigate to backend
cd /d d:\TicketBookingSystemAsessment\ticket-booking-system\backend

echo.
echo Starting Spring Boot application...
echo Access frontend at: http://localhost:3000
echo Backend API will be at: http://localhost:8080/api
echo.

REM Run Maven
mvn spring-boot:run -DskipTests

pause
