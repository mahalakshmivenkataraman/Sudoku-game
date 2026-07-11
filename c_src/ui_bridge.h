/*
 * ui_bridge.h
 * High-level command handlers that connect Java UI requests to C logic.
 */

#ifndef UI_BRIDGE_H
#define UI_BRIDGE_H

/* Generates a new game and sends puzzle + solution to Java */
void handleNewGame(int difficulty);

/* Validates if num belongs at (row,col) and sends VALID/INVALID */
void handleValidate(int row, int col, int num);

/* Finds a hint: if row/col >= 0, hints that specific cell; otherwise any empty cell */
void handleHint(int row, int col, const char *currentGrid);

#endif
