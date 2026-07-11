/*
 * generator.c
 * Generates a new Sudoku puzzle by:
 * 1. Creating a fully solved grid using randomized backtracking
 * 2. Removing cells based on difficulty level
 */

#include <stdlib.h>
#include <string.h>
#include "generator.h"
#include "solver.h"

void generatePuzzle(int puzzle[9][9], int solution[9][9], int difficulty) {
    int removals, removed;

    /* Step 1: Start with an empty grid */
    memset(puzzle, 0, sizeof(int) * 81);

    /* Step 2: Fill it completely using randomized solver */
    solveSudokuRandom(puzzle);

    /* Step 3: Copy the complete grid as the solution */
    memcpy(solution, puzzle, sizeof(int) * 81);

    /* Step 4: Determine how many cells to remove based on difficulty */
    if (difficulty == 1)
        removals = 30;       /* Easy: 51 clues remain */
    else if (difficulty == 2)
        removals = 45;       /* Medium: 36 clues remain */
    else
        removals = 55;       /* Hard: 26 clues remain */

    /* Step 5: Randomly remove cells */
    removed = 0;
    while (removed < removals) {
        int r = rand() % 9;
        int c = rand() % 9;
        if (puzzle[r][c] != 0) {
            puzzle[r][c] = 0;
            removed++;
        }
    }
}
