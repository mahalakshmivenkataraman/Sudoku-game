/*
 * main.c
 * Entry point for the Sudoku engine.
 * Runs a command loop: reads commands from stdin, dispatches to handlers.
 * This executable is launched by the Java GUI as a subprocess.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include "input.h"
#include "ui_bridge.h"

int main() {
    char line[256];
    Command cmd;

    /* Seed random number generator for puzzle generation */
    srand((unsigned int)time(NULL));

    /* Main command loop - reads from stdin until EOF or QUIT */
    while (fgets(line, sizeof(line), stdin) != NULL) {
        /* Remove trailing newline characters */
        line[strcspn(line, "\r\n")] = '\0';

        /* Skip empty lines */
        if (strlen(line) == 0)
            continue;

        /* Parse and execute the command */
        if (parseCommand(line, &cmd)) {
            switch (cmd.type) {
                case CMD_NEW:
                    handleNewGame(cmd.arg1);
                    break;
                case CMD_VALIDATE:
                    handleValidate(cmd.arg1, cmd.arg2, cmd.arg3);
                    break;
                case CMD_HINT:
                    handleHint(cmd.arg1, cmd.arg2, cmd.gridData);
                    break;
                case CMD_QUIT:
                    return 0;
                default:
                    break;
            }
        }
    }

    return 0;
}
