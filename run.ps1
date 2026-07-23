# ============================================================
#  Employee Management System - PowerShell Launcher
# ============================================================
$JAVA_HOME = "C:\Program Files\Java\jdk-17"
$JAVA = "$JAVA_HOME\bin\java.exe"
$BASE_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$TARGET = "$BASE_DIR\target"
$MAIN_JAR = "$TARGET\EmployeeManagementSystem-1.0-SNAPSHOT.jar"
$DEP_DIR = "$TARGET\dependency"

Write-Host ""
Write-Host " ========================================" -ForegroundColor Cyan
Write-Host "  Employee Management System - Starting  " -ForegroundColor Cyan
Write-Host " ========================================" -ForegroundColor Cyan
Write-Host ""

# Verify Java
if (-not (Test-Path $JAVA)) {
    Write-Host "[ERROR] Java not found at: $JAVA" -ForegroundColor Red
    Write-Host "Please install JDK 17 at C:\Program Files\Java\jdk-17" -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

# Verify main JAR
if (-not (Test-Path $MAIN_JAR)) {
    Write-Host "[ERROR] Main JAR not found at: $MAIN_JAR" -ForegroundColor Red
    Write-Host "Please build the project first using Maven." -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

# Build classpath
$depJars = Get-ChildItem -Path $DEP_DIR -Filter "*.jar" -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName }
$classpath = (@($MAIN_JAR) + $depJars) -join ";"

Write-Host "[INFO] Java: $JAVA" -ForegroundColor Green
Write-Host "[INFO] Main JAR: $MAIN_JAR" -ForegroundColor Green
Write-Host "[INFO] Dependencies: $($depJars.Count) JARs loaded" -ForegroundColor Green
Write-Host "[INFO] Launching application..." -ForegroundColor Green
Write-Host ""

# Launch
& $JAVA -cp $classpath com.ems.EmployeeManagementSystem

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[ERROR] Application exited with code $LASTEXITCODE" -ForegroundColor Red
    Read-Host "Press Enter to exit"
}
