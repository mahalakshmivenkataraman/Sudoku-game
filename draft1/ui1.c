#include <SDL2/SDL.h>
#include <SDL2/SDL_ttf.h>
#include <stdio.h>
#include <time.h>
#include "sudoku1.h"

#define CELL 60

int grid[9][9], solution[9][9];
int selectedRow=-1, selectedCol=-1;
int feedback[9][9];

time_t startTime;
TTF_Font *font;

/* same drawText function */

void runUI1() {
    SDL_Init(SDL_INIT_VIDEO);
    TTF_Init();

    SDL_Window *win = SDL_CreateWindow("Sudoku",
        SDL_WINDOWPOS_CENTERED,SDL_WINDOWPOS_CENTERED,
        540,600,0);

    SDL_Renderer *r = SDL_CreateRenderer(win,-1,0);

    font = TTF_OpenFont("font.ttf",24);
    if (!font) 
    {
    printf("Font load failed: %s\n", TTF_GetError());
    }

    int difficulty = 1;

    generatePuzzle1(grid,difficulty);

    for(int i=0;i<9;i++)
        for(int j=0;j<9;j++)
            solution[i][j]=grid[i][j];

    solveSudoku1(solution);

    startTime = time(NULL);

    SDL_Event e;
    int running=1;

    while(running){
        while(SDL_PollEvent(&e)){
            if(e.type==SDL_QUIT) running=0;

            if(e.type==SDL_MOUSEBUTTONDOWN){
                selectedRow=e.button.y/CELL;
                selectedCol=e.button.x/CELL;
            }

            if(e.type==SDL_KEYDOWN && selectedRow!=-1){
                int num = e.key.keysym.sym - SDLK_0;

                if(num>=1 && num<=9){
                    if(isValid1(grid,selectedRow,selectedCol,num)){
                        grid[selectedRow][selectedCol]=num;
                        feedback[selectedRow][selectedCol]=1;
                    } else {
                        feedback[selectedRow][selectedCol]=-1;
                    }
                }
            }
        }

        /* drawGrid same as before */
        SDL_Delay(16);
    }

    SDL_Quit();
}
