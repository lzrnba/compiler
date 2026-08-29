#include <stdio.h>
#include "sub2.c"

int main(void) {
    int E;
    int pc = 0;
    int r;
    while (pc >= 0) {
        switch (pc) {
        case 0: E = 1; pc = 1; break;
        case 1: E = (E + 1); pc = 2; break;
        case 2: r = sub2(); pc = 2 + r; break;
        case 3: E = (E + 1); pc = 4; break;
        case 4: E = (E + 1); pc = 5; break;
        case 5: printf("%d\n", E); pc = 6; break;
        case 6: pc = -1; break;
        default: pc = -1; break;
        }
    }
    return 0;
}
