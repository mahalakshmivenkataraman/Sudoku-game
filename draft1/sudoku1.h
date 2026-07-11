#ifndef SUDOKU1_H
#define SUDOKU1_H

#define SIZE 9

void generatePuzzle1(int grid[SIZE][SIZE], int difficulty);
int solveSudoku1(int grid[SIZE][SIZE]);
int isValid1(int grid[SIZE][SIZE], int row, int col, int num);

#endif
