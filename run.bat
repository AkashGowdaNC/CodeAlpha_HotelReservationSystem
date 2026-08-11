@echo off
REM Compiles and runs the project. Usage: double-click, or type run.bat
setlocal

set JAVAC_CMD=javac
set JAVA_CMD=java

where javac >nul 2>nul
if %errorlevel% neq 0 (
    if defined JAVA_HOME (
        if exist "%JAVA_HOME%\bin\javac.exe" (
            set JAVAC_CMD="%JAVA_HOME%\bin\javac.exe"
            set JAVA_CMD="%JAVA_HOME%\bin\java.exe"
        )
    )
    if exist "C:\Program Files\Microsoft\jdk-21.0.12.8-hotspot\bin\javac.exe" (
        set JAVAC_CMD="C:\Program Files\Microsoft\jdk-21.0.12.8-hotspot\bin\javac.exe"
        set JAVA_CMD="C:\Program Files\Microsoft\jdk-21.0.12.8-hotspot\bin\java.exe"
    )
    if exist "C:\Users\Akash\.jdk17\bin\javac.exe" (
        set JAVAC_CMD="C:\Users\Akash\.jdk17\bin\javac.exe"
        set JAVA_CMD="C:\Users\Akash\.jdk17\bin\java.exe"
    )
)

echo Compiling...
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
%JAVAC_CMD% -d out @sources.txt
if errorlevel 1 (
    echo Compilation failed.
    del sources.txt
    pause
    exit /b 1
)
del sources.txt
echo Starting Hotel Reservation System...
echo.
%JAVA_CMD% -cp out com.codealpha.hotel.Main
pause