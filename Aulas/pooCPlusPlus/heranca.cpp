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
  public: 
  string placa;
};

// BICICLETA É FILHO DE VEICULO

class Bicicleta : public Veiculo {
  public:
  bool temMarcha;
};

//  CarroDeCorrida vai herfar tudo de Veiculo e Carro
class CarroDeCorrida : public Carro {
  public:
    void ativarNOS() {
      cout << "Nitro ativado ======" << endl;
    }
};


int main() {

  Carro dodge;
  cout << "Dodge faz " << endl;
  dodge.businar();
  
  CarroDeCorrida charger;
  cout << "Charger faz " << endl;
  charger.businar();
  charger.placa = "DMR-8794";
  charger.ativarNOS();
  cout << charger.placa << endl;

  
  Bicicleta a;
  
// acessando a propridade da classe pai através da classe filha
  a.marca = "Caloi";  
  cout <<  a.marca;
  cout << "Bicicleta faz " << endl;

  a.businar();
  return 0;
}