#include <iostream>
using namespace std;


// CLASSE PAI
class Veiculo {
  public:
    string marca;

    void businar() {
      cout << "POM POM" << endl;
    }
};


// CARRO É FILHO DE VEICULO

class Carro : public Veiculo {
};

// BICICLETA É FILHO DE VEICULO

class Bicicleta : public Veiculo {
  public:
  void businar() {
      cout << "Trim Trim" << endl;
    }
};

//  CarroDeCorrida vai herfar tudo de Veiculo e Carro
class Patinete : public Veiculo {
  public:
    void businar() {
      cout << "Plim Plim" << endl;
    }
};


int main() {

  Carro dodge;
  cout << "Dodge faz " << endl;
  dodge.businar();

  Bicicleta a;
  cout << "Bicicleta faz " << endl;
  a.businar();

  Patinete b;
  cout << "Patinete faz " << endl;
  b.businar();


  
  
  return 0;
}