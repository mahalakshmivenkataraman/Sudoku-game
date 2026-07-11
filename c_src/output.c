/*
 * output.c
 * Sends formatted responses to Java through stdout.
 * IMPORTANT: Always flush stdout after printing so Java receives the data immediately.
 */

#include <stdio.h>
#include "output.h"

/* Sends a 9x9 grid as a single line of 81 digits (0-9) */
void sendGrid(int grid[9][9]) {
    int i, j;
    for (i = 0; i < 9; i++) {
        for (j = 0; j < 9; j++) {
            printf("%d", grid[i][j]);
        }
    }
    printf("\n");
    fflush(stdout);  /* MUST flush so Java can read immediately */
}

/* Sends a text message followed by a newline */
void sendResponse(const char *msg) {
    printf("%s\n", msg);
    fflush(stdout);
}
