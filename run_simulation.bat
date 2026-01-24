@echo off
echo ========================================================
echo   Multi-Cloud AI Simulation Runner
echo ========================================================

echo.
echo [1/4] Checking Python Environment...
python --version
if %ERRORLEVEL% NEQ 0 (
    echo Error: Python is not installed or not in PATH.
    pause
    exit /b
)

echo.
echo [2/4] Starting Python AI Bridge Server (Background)...
REM Start in a new window so we can see logs
start "Python AI Bridge" cmd /k "cd LSTM && python bridge_server.py"

echo   Waiting 10 seconds for server to initialize...
timeout /t 10 >nul

echo.
echo [3/4] Running Java Multi-Cloud Simulation...
cd multicloud
echo   Compiling Java project...
call mvn clean compile -q
if %ERRORLEVEL% NEQ 0 (
    echo Error: Java compilation failed.
    pause
    exit /b
)

echo   Preparing dependencies...
call mvn dependency:copy-dependencies -DoutputDirectory=target/lib -q

echo   Executing Simulation...
echo   ----------------------------------------
REM Construct classpath
set "CP=target/classes;target/lib/*"
java -cp "%CP%" com.example.AdvancedMultiCloudSimulation
echo   ----------------------------------------
cd ..

echo.
echo [4/4] Generating Results Analysis...
cd LSTM
if exist "../multicloud/results.csv" (
    copy "../multicloud/results.csv" "results_from_sim.csv" >nul
    python analyze_results.py
    echo.
    echo   OPENING REPORT IMAGE...
    if exist "simulation_analysis.png" start simulation_analysis.png
) else (
    echo Warning: results.csv was not found in multicloud directory.
)
cd ..

echo.
echo ========================================================
echo   Run Complete!
echo   1. Check the 'Python AI Bridge' window for RL decision logs.
echo   2. Check 'simulation_analysis.png' for performance graphs.
echo ========================================================
pause
