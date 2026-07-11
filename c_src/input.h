/*
 * input.h
 * Parses text commands received from Java via stdin.
 */

#ifndef INPUT_H
#define INPUT_H

/* Command type constants */
#define CMD_UNKNOWN  0
#define CMD_NEW      1
#define CMD_VALIDATE 2
#define CMD_HINT     3
#define CMD_QUIT     4

/* Holds a parsed command and its arguments */
typedef struct {
    int type;           /* CMD_NEW, CMD_VALIDATE, CMD_HINT, CMD_QUIT */
    int arg1;           /* difficulty (NEW), row (VALIDATE) */
    int arg2;           /* col (VALIDATE) */
    int arg3;           /* num (VALIDATE) */
    char gridData[82];  /* 81-char grid string (HINT) */
} Command;

/* Parses a line of text into a Command struct. Returns 1 on success, 0 on failure. */
int parseCommand(const char *line, Command *cmd);

#endif
