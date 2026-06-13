@echo off
REM run.bat — Compile and run on Windows
REM Usage: Double-click or run from Command Prompt

echo === Library Management System ===
echo.

mkdir out 2>nul
mkdir data 2>nul

echo Compiling...
for /r src %%f in (*.java) do javac -sourcepath src -d out "%%f"

if %errorlevel% == 0 (
    echo Compilation successful!
    echo.
    echo Running...
    echo ----------------------------------------
    java -cp out library.Main
) else (
    echo Compilation failed.
    pause
)
