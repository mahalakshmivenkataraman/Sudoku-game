/*
 * input.c
 * Parses text commands coming from Java via stdin.
 * Command format examples:
 *   NEW 1
 *   VALIDATE 3 4 7
 *   HINT 530070000600195000...
 *   QUIT
 */

#include <string.h>
#include <stdio.h>
#include "input.h"

int parseCommand(const char *line, Command *cmd) {
    /* Initialize command to defaults */
    cmd->type = CMD_UNKNOWN;
    cmd->arg1 = 0;
    cmd->arg2 = 0;
    cmd->arg3 = 0;
    cmd->gridData[0] = '\0';

    if (strncmp(line, "NEW", 3) == 0) {
        cmd->type = CMD_NEW;
        sscanf(line + 3, " %d", &cmd->arg1);
        return 1;
    }
    else if (strncmp(line, "VALIDATE", 8) == 0) {
        cmd->type = CMD_VALIDATE;
        sscanf(line + 8, " %d %d %d", &cmd->arg1, &cmd->arg2, &cmd->arg3);
        return 1;
    }
    else if (strncmp(line, "HINT", 4) == 0) {
        cmd->type = CMD_HINT;
        /* Format: HINT <row> <col> <81-char grid> */
        /* row/col = -1 means "any empty cell" */
        sscanf(line + 4, " %d %d %81s", &cmd->arg1, &cmd->arg2, cmd->gridData);
        return 1;
    }
    else if (strncmp(line, "QUIT", 4) == 0) {
        cmd->type = CMD_QUIT;
        return 1;
    }

    return 0;
}
