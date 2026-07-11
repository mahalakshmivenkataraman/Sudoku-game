/*
 * validator.h
 * Checks if placing a number at a position is valid in Sudoku rules.
 */

#ifndef VALIDATOR_H
#define VALIDATOR_H

/* Returns 1 if placing 'num' at grid[row][col] is valid, 0 otherwise */
int isValid(int grid[9][9], int row, int col, int num);

#endif
