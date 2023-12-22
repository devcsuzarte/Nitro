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
        if(j != i){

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

          if(player[i].classify == player[p].classify){

            int charVerify = 0;

            if(charVerify == 0){

              int orderNameOne = int(player[i].name[charVerify]) + 32;
              int orderNameTwo = int(player[p].name[charVerify]) + 32;


            } else {
              
              
              int orderNameOne = int(player[i].name[charVerify]);
              int orderNameTwo = int(player[p].name[charVerify]);

            
              int limitNameOne = player[i].name.length();
              int limitNameTwo = player[p].name.length();


              if(orderNameOne != orderNameTwo){

                  if(orderNameOne < orderNameTwo){
                  
                  bestPosition = p;

                }

              } else {
                

                while((orderNameOne == orderNameTwo) && (charVerify < limitNameOne && charVerify < limitNameTwo)) {

                  orderNameOne = int(player[i].name[++charVerify]);
                  orderNameTwo = int(player[p].name[++charVerify]);

                  if(orderNameOne < orderNameTwo){
                    
                    bestPosition = p;

                  }
                }

                

              }




          } 
        } else {
            
            if(player[i].classify < player[p].classify){

              bestPosition = p;

            }

          }
    }

  }

    


  //   for(int i=0; i < j; i++){

  //   cout << "Nome: " <<  player[i].name << endl;
    
  //   for(int p=0; p<12; p++){
  //     cout << player[i].points[p] << " ";
  //   }

  //   cout << endl;
  // }
  }



  return 0;
}