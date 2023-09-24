#include <iostream>
using namespace std;

int hanoi(int n, int orig, int dest, int temp, int mov) {
    mov = mov + 1;

    if(n == 1){
        return mov;
    } else {

        if(orig != 0){
            hanoi(n-1, orig, 0, temp, mov);
            temp = temp + 1;
            orig = orig - 1;
            
        } else if(orig == 0 && temp > 0) {
            hanoi(n-1, orig, 0, temp, mov);
            temp = temp + 1;
            orig = orig - 1;
        } 

        return mov;  
    }



}

int main() {

    int n;
    cin >> n;
    
    hanoi(n, n, 0, 0, 0);
  return 0;
}