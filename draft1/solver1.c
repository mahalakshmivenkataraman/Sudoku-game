#include "sudoku1.h"

int solveSudoku1(int grid[9][9]) {
    int r=-1,c=-1,empty=0;

    for(int i=0;i<9;i++){
        for(int j=0;j<9;j++){
            if(grid[i][j]==0){
                r=i;c=j;empty=1;break;
            }
        }
        if(empty) break;
    }

    if(!empty) return 1;

    for(int num=1;num<=9;num++){
        if(isValid1(grid,r,c,num)){
            grid[r][c]=num;
            if(solveSudoku1(grid)) return 1;
            grid[r][c]=0;
        }
    }
    return 0;
}
