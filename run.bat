@echo off
setlocal

:: ============================================================
::  Employee Management System - Launcher Script
:: ============================================================
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "JAVA=%JAVA_HOME%\bin\java.exe"
set "BASE_DIR=%~dp0"
set "TARGET=%BASE_DIR%target"
set "MAIN_JAR=%TARGET%\EmployeeManagementSystem-1.0-SNAPSHOT.jar"
set "DEP_DIR=%TARGET%\dependency"

echo.
echo  ========================================
echo   Employee Management System - Starting
echo  ========================================
echo.

:: Check Java
if not exist "%JAVA%" (
    echo [ERROR] Java not found at: %JAVA%
    echo Please verify JDK 17 is installed at C:\Program Files\Java\jdk-17
    pause
    exit /b 1
)

:: Check main JAR
if not exist "%MAIN_JAR%" (
    echo [ERROR] Main JAR not found. Please run: mvn package first.
    pause
    exit /b 1
)

:: Build classpath from all JARs in dependency folder
set "CP=%MAIN_JAR%"
for %%f in ("%DEP_DIR%\*.jar") do (
    set "CP=!CP!;%%f"
)

:: Need delayed expansion for the for loop
setlocal enabledelayedexpansion
set "CP=%MAIN_JAR%"
for %%f in ("%DEP_DIR%\*.jar") do (
    set "CP=!CP!;%%f"
)

echo [INFO] Launching application...
"%JAVA%" -cp "!CP!" com.ems.EmployeeManagementSystem

if errorlevel 1 (
    echo.
    echo [ERROR] Application exited with an error. Check the output above.
    pause
)

endlocal
