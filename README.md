# Sudoku Game - C Backend + Java GUI

A Sudoku puzzle game with modular C backend and Java Swing graphical interface.

## Folder Structure

```
sudokupr1/
├── c_src/                    ← C source code (game engine)
│   ├── main.c                ← Command loop (reads stdin, dispatches)
│   ├── generator.c / .h      ← Generates new Sudoku puzzles
│   ├── solver.c / .h         ← Backtracking Sudoku solver
│   ├── validator.c / .h      ← Validates number placements
│   ├── input.c / .h          ← Parses commands from Java
│   ├── output.c / .h         ← Sends responses to Java
│   └── ui_bridge.c / .h      ← Connects Java requests to C logic
├── java_src/                 ← Java source code (GUI)
│   └── SudokuGUI.java        ← Swing-based graphical interface
├── build.bat                 ← One-click compile script
├── sudoku_engine.exe          ← Compiled C engine (after build)
├── SudokuGUI.class            ← Compiled Java class (after build)
└── README.md                 ← This file
```

## How to Build and Run

### Prerequisites
- **MinGW GCC** - C compiler (gcc.exe must be in PATH)
- **Java JDK** - Java compiler and runtime (javac and java must be in PATH)

### Step 1: Open Command Prompt
- Press `Win + R`, type `cmd`, press Enter
- Navigate to the project folder:
  ```
  cd C:\Users\KHUSHI\Desktop\sudokupr1
  ```

### Step 2: Compile (choose one method)

**Method A - Use build.bat (easiest):**
- Double-click `build.bat` in File Explorer
- OR run in Command Prompt: `build.bat`

**Method B - Manual compilation:**
```
gcc -o sudoku_engine.exe c_src/main.c c_src/generator.c c_src/solver.c c_src/validator.c c_src/input.c c_src/output.c c_src/ui_bridge.c -Wall
javac -d . java_src/SudokuGUI.java
```

### Step 3: Run the Game
```
java SudokuGUI
```

## How It Works

### Architecture
```
Java GUI (SudokuGUI.java)
    │
    │  launches sudoku_engine.exe as subprocess
    │  sends text commands via stdin
    │  reads text responses via stdout
    │
C Engine (sudoku_engine.exe)
    ├── generator → creates puzzle
    ├── solver    → solves puzzle (backtracking)
    └── validator → checks placements
```

### Communication Protocol
Java and C communicate through text commands over stdin/stdout:

| Java sends              | C responds                    | Meaning                    |
|------------------------|-------------------------------|----------------------------|
| `NEW 1`               | puzzle (81 digits) + solution | Generate easy puzzle       |
| `NEW 2`               | puzzle + solution             | Generate medium puzzle     |
| `NEW 3`               | puzzle + solution             | Generate hard puzzle       |
| `VALIDATE 3 4 7`      | `VALID` or `INVALID`          | Check if 7 goes at (3,4)  |
| `HINT 3 4 <81chars>`  | `HINT 3 4 7`                  | Hint for cell (3,4)       |
| `HINT -1 -1 <81chars>`| `HINT r c val`                | Hint for any empty cell    |
| `QUIT`                | (process exits)               | Shutdown engine            |

### Game Features
- **Difficulty Selection**: Easy (30 cells removed), Medium (45), Hard (55)
- **Color Feedback**: Green = correct, Red = wrong
- **Hint Button**: Fills the selected cell (or any empty cell)
- **Timer**: Shows elapsed time
- **Win Detection**: Congratulations popup when puzzle is complete

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `'gcc' is not recognized` | Add MinGW bin folder to system PATH. Example: `C:\MinGW\bin` or `C:\TDM-GCC-64\bin` |
| `'javac' is not recognized` | Add JDK bin folder to system PATH. Example: `C:\Program Files\Java\jdk-25\bin` |
| `'java' is not recognized` | Same as javac - add JDK bin to PATH |
| Blank window / nothing happens | Make sure `sudoku_engine.exe` is in the same folder where you run `java SudokuGUI` |
| Game freezes | The C engine might have crashed. Close and rerun `java SudokuGUI` |
| Numbers not accepted | Only digits 1-9 are allowed. Click a white cell first. |

## Module Descriptions

| Module | Purpose |
|--------|---------|
| `main.c` | Entry point. Runs a loop reading commands from stdin and dispatching them. |
| `generator.c` | Creates a new puzzle: fills grid using randomized backtracking, then removes cells. |
| `solver.c` | Implements backtracking algorithm to solve Sudoku. Has both deterministic and random versions. |
| `validator.c` | Checks if placing a number violates Sudoku rules (row, column, 3x3 box). |
| `input.c` | Parses text commands (NEW, VALIDATE, HINT, QUIT) into a Command struct. |
| `output.c` | Formats and sends responses (grids, text) to Java via stdout. |
| `ui_bridge.c` | High-level handlers that connect commands to game logic. Stores puzzle state. |
| `SudokuGUI.java` | Java Swing GUI with difficulty menu, interactive grid, timer, and hint system. |
