/*
 * solver.h
 * Solves a Sudoku grid using backtracking.
 */

#ifndef SOLVER_H
#define SOLVER_H

/* Solves the grid in-place using backtracking. Returns 1 if solved, 0 if no solution. */
int solveSudoku(int grid[9][9]);

/* Same as solveSudoku but tries numbers in random order (used for puzzle generation). */
int solveSudokuRandom(int grid[9][9]);

#endif
