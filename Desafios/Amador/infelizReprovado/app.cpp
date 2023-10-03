#include <iostream>
#include <string>

using namespace std;


int main() {

  int n, inst=0;

 while(cin >> n){

   struct {
    int points;
    string name;
  } Student[n];

  for(int i=0; i<n; i++){

    cin >> Student[i].name >> Student[i].points;
  }

  //ORDENAÇÃO

  for(int i=0; i<n-1; i++){

    int indexMenor = 0;

      for(int j=0; j<n; j++){
        if(Student[j].points < Student[indexMenor].points){
          indexMenor = j;
        }
      } if(i != indexMenor){
        swap(Student[i], Student[indexMenor]);
      }
  }

  int sp = 0;
  while(Student[sp].points == Student[sp+1].points){

    
    int indexNM = 0;

      while((int(Student[sp].name[indexNM]) == int(Student[sp+1].name[indexNM])) && 
            (indexNM < Student[sp].name.length() && indexNM < Student[sp+1].name.length())){
              ++indexNM;
            }

            if(int(Student[sp].name[indexNM]) > int(Student[sp+1].name[indexNM])){
              swap(Student[sp], Student[sp+1]);

            }

  

  ++sp;
    
  }
  


  cout << ++inst << endl;
  for(int i=0; i<n; i++){
    cout << Student[i].name << " " << Student[i].points << endl;
  }

 }

  return 0;
}

// enquanto as notas forem ==
// enquanto a letra for == 