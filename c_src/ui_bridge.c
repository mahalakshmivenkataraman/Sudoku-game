/*
 * ui_bridge.c
 * Connects Java UI requests to C game logic.
 * Stores the current puzzle and solution state.
 */

#include <stdio.h>
#include <stdlib.h>
#include "ui_bridge.h"
#include "generator.h"
#include "validator.h"
#include "output.h"

/* Global state: the current puzzle and its solution */
static int puzzle[9][9];
static int solution[9][9];

/* Generates a new puzzle and sends both grids to Java */
void handleNewGame(int difficulty) {
    generatePuzzle(puzzle, solution, difficulty);
    sendGrid(puzzle);     /* First line: puzzle with 0s for empty cells */
    sendGrid(solution);   /* Second line: complete solution */
}

/* Checks if the user's number matches the solution at (row, col) */
void handleValidate(int row, int col, int num) {
    /* Bounds checking */
    if (row < 0 || row > 8 || col < 0 || col > 8 || num < 1 || num > 9) {
        sendResponse("INVALID");
        return;
    }

    /* Compare against the known solution */
    if (solution[row][col] == num) {
        sendResponse("VALID");
    } else {
        sendResponse("INVALID");
    }
}

/* Finds a hint and sends it back to Java */
void handleHint(int row, int col, const char *currentGrid) {
    int i, j;
    char buf[32];

    /* If a specific cell is selected and it's empty, hint that cell */
    if (row >= 0 && row <= 8 && col >= 0 && col <= 8) {
        int idx = row * 9 + col;
        int cellVal = currentGrid[idx] - '0';
        if (cellVal == 0) {
            sprintf(buf, "HINT %d %d %d", row, col, solution[row][col]);
            sendResponse(buf);
            return;
        }
    }

    /* Otherwise, find the first empty cell */
    for (i = 0; i < 9; i++) {
        for (j = 0; j < 9; j++) {
            int idx = i * 9 + j;
            int cellVal = currentGrid[idx] - '0';

            if (cellVal == 0) {
                sprintf(buf, "HINT %d %d %d", i, j, solution[i][j]);
                sendResponse(buf);
                return;
            }
        }
    }

    /* All cells are filled */
    sendResponse("NO_HINT");
}
