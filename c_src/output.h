/*
 * output.h
 * Sends formatted responses to Java via stdout.
 */

#ifndef OUTPUT_H
#define OUTPUT_H

/* Sends a 9x9 grid as a single line of 81 digits */
void sendGrid(int grid[9][9]);

/* Sends a text message followed by newline, then flushes stdout */
void sendResponse(const char *msg);

#endif
