#include <iostream>
#include <string>

using namespace std;

//Definindo a classe pessoa
class Pessoa {

private:
  string cpf; // 0

public: // modificador de acesso
	string nome; // atributo
	int idade;   // atributo

    string getCPF(){
        return cpf;
    }

    void setCPF(string fullCPF){
        cpf = fullCPF;
    }

};

int main() {

  Pessoa instrutor;
  instrutor.setCPF("03294783748");

  cout << instrutor.getCPF() << endl;

return 0;
}