/*
 * solver.c
 * Backtracking Sudoku solver with both deterministic and randomized variants.
 */

#include <stdlib.h>
#include "solver.h"
#include "validator.h"

/*
 * Solves the Sudoku grid using standard backtracking.
 * Tries numbers 1-9 in order. Used for verifying solutions.
 */
int solveSudoku(int grid[9][9]) {
    int i, j;

    /* Find the first empty cell (value == 0) */
    for (i = 0; i < 9; i++) {
        for (j = 0; j < 9; j++) {
            if (grid[i][j] == 0) {
                int num;
                /* Try each number 1-9 */
                for (num = 1; num <= 9; num++) {
                    if (isValid(grid, i, j, num)) {
                        grid[i][j] = num;
                        if (solveSudoku(grid))
                            return 1;  /* Solution found */
                        grid[i][j] = 0;  /* Backtrack */
                    }
                }
                return 0;  /* No valid number works here */
            }
        }
    }
    return 1;  /* All cells filled = solved */
}

/* Helper: shuffles an array of integers using Fisher-Yates algorithm */
static void shuffleArray(int arr[], int n) {
    int i;
    for (i = n - 1; i > 0; i--) {
        int j = rand() % (i + 1);
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}

/*
 * Solves the Sudoku grid using randomized backtracking.
 * Tries numbers in shuffled order so each run produces a different grid.
 * Used by the generator to create new puzzles.
 */
int solveSudokuRandom(int grid[9][9]) {
    int i, j;

    /* Find the first empty cell */
    for (i = 0; i < 9; i++) {
        for (j = 0; j < 9; j++) {
            if (grid[i][j] == 0) {
                int nums[9] = {1, 2, 3, 4, 5, 6, 7, 8, 9};
                int k;

                shuffleArray(nums, 9);

                for (k = 0; k < 9; k++) {
                    if (isValid(grid, i, j, nums[k])) {
                        grid[i][j] = nums[k];
                        if (solveSudokuRandom(grid))
                            return 1;
                        grid[i][j] = 0;
                    }
                }
                return 0;
            }
        }
    }
    return 1;
}
