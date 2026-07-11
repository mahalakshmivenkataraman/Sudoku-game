/*
 * validator.c
 * Checks Sudoku rules: row, column, and 3x3 box constraints.
 */

#include "validator.h"

int isValid(int grid[9][9], int row, int col, int num) {
    int i, j;

    /* Check if 'num' already exists in the same row */
    for (i = 0; i < 9; i++) {
        if (grid[row][i] == num)
            return 0;
    }

    /* Check if 'num' already exists in the same column */
    for (i = 0; i < 9; i++) {
        if (grid[i][col] == num)
            return 0;
    }

    /* Check if 'num' already exists in the 3x3 box */
    {
        int startRow = row - (row % 3);
        int startCol = col - (col % 3);
        for (i = 0; i < 3; i++) {
            for (j = 0; j < 3; j++) {
                if (grid[startRow + i][startCol + j] == num)
                    return 0;
            }
        }
    }

    return 1;  /* Valid placement */
}
