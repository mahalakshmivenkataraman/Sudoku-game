@echo off
echo ===================================
echo    Sudoku Project - Build Script
echo ===================================
echo.

echo [1/2] Compiling C engine...
gcc -o sudoku_engine.exe c_src/main.c c_src/generator.c c_src/solver.c c_src/validator.c c_src/input.c c_src/output.c c_src/ui_bridge.c -Wall
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: C compilation failed!
    echo Make sure gcc is installed and in your PATH.
    pause
    exit /b 1
)
echo    C engine compiled successfully!
echo.

echo [2/2] Compiling Java GUI...
javac -d . java_src/SudokuGUI.java
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java compilation failed!
    echo Make sure JDK is installed and javac is in your PATH.
    pause
    exit /b 1
)
echo    Java GUI compiled successfully!
echo.

echo ===================================
echo    Build complete!
echo    Run the game with: java SudokuGUI
echo ===================================
echo.
pause
