#include <iostream>
using namespace std;


int busca(int arr[], int size, int value){

    int left = 0;
    int right = size - 1;

    while(left <= right){

        int middle = (left + right) / 2;

        if (arr[middle] == value) {
            return middle;
        } else if (arr[middle] < value){
            left = middle + 1;
        } else {
            right = middle - 1;
        }
    }

    return -1;
}

int main() {
  int n, v;  
  int arr[n];

  for(int i=0; i < n; i++){

    cin >> arr[i];
  }

  busca(arr, n, v);
  return 0;
}