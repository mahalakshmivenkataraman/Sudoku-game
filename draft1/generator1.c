#include <stdlib.h>
#include <time.h>
#include "sudoku1.h"

void generatePuzzle1(int grid[9][9], int difficulty) {
    srand(time(NULL));

    for(int i=0;i<9;i++)
        for(int j=0;j<9;j++)
            grid[i][j]=0;

    solveSudoku1(grid);

    int remove = (difficulty==1)?30:(difficulty==2)?45:55;

    while(remove--){
        int r=rand()%9,c=rand()%9;
        grid[r][c]=0;
    }
}
