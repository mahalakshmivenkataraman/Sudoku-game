#include "sudoku1.h"

int isValid1(int grid[9][9], int row, int col, int num) {
    for(int i=0;i<9;i++)
        if(grid[row][i]==num || grid[i][col]==num)
            return 0;

    int sr = row-row%3, sc = col-col%3;

    for(int i=0;i<3;i++)
        for(int j=0;j<3;j++)
            if(grid[sr+i][sc+j]==num)
                return 0;

    return 1;
}
