#include <iostream>
#include <string>

using namespace std;

int getSumPoints(int points[], int n){

  for(int i=0; i < n-1; i++){

    int minorIndex = i;

    for(int j = i+1; j < n; j++){

      if(points[j] < points[minorIndex]){

        minorIndex = j;
      }
    }

    if(i != minorIndex){
      swap(points[i], points[minorIndex]);
    }
  }

    int sumPoints = 0;
    for(int i=1; i < n-1; i++){
        sumPoints = sumPoints + points[i];
    }

  return sumPoints;
}



int main() {
  
  int j;
  int teste = 0;

  while(cin >> j && j > 0){

    struct {

      string name;
      int points[12];
      int pontuation;
      int classify = 1;

    } player[j];

    // recebendo dados

    for(int i=0; i < j; i++){

      cin >> player[i].name;

      for(int p=0; p < 12; p++){

        cin >> player[i].points[p];
      }

      player[i].pontuation = getSumPoints(player[i].points, 12);
      
    }



    // get cassify
     for(int i=0; i < j; i++){

      for(int p=0; p< j; p++){
        if(p != i){

          if(player[i].pontuation < player[p].pontuation){
            player[i].classify++;
          }
        }
      }
    }

    // get orderlist

    for(int i=0; i < j-1; i++){

      int bestPosition = i;

        for(int p=i+1; p < j; p++){

          if(player[bestPosition].classify == player[p].classify){

            int charVerify = 0;

            int limitNameOne = player[bestPosition].name.length();
            int limitNameTwo = player[p].name.length();

            int orderNameOne = int(player[bestPosition].name[charVerify]);
            int orderNameTwo = int(player[p].name[charVerify]);

          
          if(orderNameOne != orderNameTwo){

            if(orderNameOne > orderNameTwo){
                  
               bestPosition = p;

            }

          } else {

            while((orderNameOne == orderNameTwo) && (charVerify < limitNameOne && charVerify < limitNameTwo)) {

                  ++charVerify;

                  orderNameOne = int(player[bestPosition].name[charVerify]);
                  orderNameTwo = int(player[p].name[charVerify]);

                  if(orderNameOne > orderNameTwo){
                    
                    bestPosition = p;

                  }
                }

              }
          
          } else {
            
            if(player[bestPosition].classify > player[p].classify){

              bestPosition = p;

            }

          }

    }

    if(bestPosition != i){

            swap(player[i], player[bestPosition]);
          }

  }


  cout << "Teste " << ++teste << endl;   

    for(int i=0; i < j; i++){

    cout << player[i].classify << " " << player[i].pontuation << " " << player[i].name << endl;

  }

  cout << endl;

    


    
  }



  return 0;
}