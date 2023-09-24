#include <iostream>
#include <string>

using namespace std;


int main() {

  struct {
    string name;
    int points;
  } Student[0];  
  
  int n, instancia = 0;


  while(cin >> n){
    ++instancia;
     Student[n];


  for (int i=0; i < n; i++){

    cin >> Student[i].name >> Student[i].points;
  }

  }

  for (int i=0; i < n; i++){

    cout << Student[i].name << " " << Student[i].points;
  }
  

  return 0;
}