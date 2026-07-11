/*
 * generator.h
 * Generates a new Sudoku puzzle with a unique solution.
 */

#ifndef GENERATOR_H
#define GENERATOR_H

/*
 * Generates a puzzle and its solution.
 * difficulty: 1=Easy, 2=Medium, 3=Hard
 * puzzle[][] will have 0s for empty cells.
 * solution[][] will have the complete solved grid.
 */
void generatePuzzle(int puzzle[9][9], int solution[9][9], int difficulty);

#endif
