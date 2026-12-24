---
section: sigma_objects
order: 418
---
# Herança: virtual, override e abstract

Com a herança, uma classe é construída em cima de outra. A classe que herda ganha todos os membros da classe base, e ainda pode acrescentar novos ou substituir alguns. Você escreve a classe base depois de dois-pontos, como em class Car : Vehicle. Cada classe só pode ter uma.

Para um método poder ser substituído, ele precisa estar marcado como virtual na classe base. A classe derivada escreve a versão dela com override, com os mesmos parâmetros. Se você esquecer o override e repetir o nome e os parâmetros de um método de cima, o compilador recusa, e assim nenhum método some por acidente.

```sgs Garage.sgs
namespace Garage;

class Vehicle
{
    public virtual string Name() { return "vehicle"; }
}

class Car : Vehicle
{
    public override string Name() { return "car"; }
}
```

Qual versão roda depende do que o objeto é de verdade, e não do tipo da variável que guarda ele. Depois de Vehicle mine = new Car();, mine.Name() dá "car". É para isso que a herança serve: o programa pode ter uma lista de veículos e perguntar o nome de cada um, sem saber de que tipo ele é.

Table: As palavras da herança

| Palavra | O que ela diz |
| --- | --- |
| `virtual` | Uma classe construída em cima desta pode substituir o método. |
| `override` | O método substitui o da classe base. |
| `abstract` | O método não tem corpo aqui, e cada classe construída em cima desta escreve o seu. |

Um método abstract não tem corpo: ele obriga cada classe derivada a escrever um. Ele precisa estar em uma classe abstract, e uma classe assim não pode ser criada com new. Classe e herança são coisas do Sigma#. O Sigma não tem nenhuma das duas, e guarda os dados em structs ([](jsc:sigma_c_programs)).

Se o método novo precisar do trabalho do antigo, ele chama o antigo com base, como em base.Describe(). Isso roda o método da própria classe base, e nunca o novo de novo. Lembre também que uma struct não pode ter classe base, e que um método estático não pode ser virtual, override nem abstract.

## Descobrindo o que um objeto é de verdade

Uma variável do tipo Vehicle pode guardar um Car. Há três formas de perguntar isso, ou de tratar o objeto pelo que ele é:

Table: Os testes e os casts de tipo

| Forma | O que ela dá |
| --- | --- |
| `mine is Car` | true, se o objeto for um Car ou de uma classe construída em cima de Car. |
| `mine as Car` | O objeto como um Car, ou null, se ele não for um. |
| `(Car) mine` | O objeto como um Car. Se ele não for um, o programa para. |

> [!DEFINE] Herança
> O jeito de uma classe receber os membros de outra, e depois acrescentar outros ou substituir alguns.

> [!DEFINE] Virtual
> Marca um método que uma classe derivada pode substituir.

> [!DEFINE] Override
> Marca um método que substitui um método virtual da classe base.

> [!DEFINE] Abstrato
> Marca um método sem corpo, ou uma classe que não pode ser criada com new e que precisa de uma classe derivada para ficar completa.

## Se algo der errado

> [!PROBLEM] O compilador diz que só uma classe ou uma interface pode ficar depois dos dois-pontos.
> Coloque uma classe como base, e só uma. Depois dela, ou no lugar dela, podem vir interfaces.

> [!PROBLEM] O compilador diz que 'Name' já existe em 'Vehicle', então escreva-o com override para substituí-lo.
> Coloque override na frente do método.

> [!PROBLEM] O compilador diz que 'Name' em 'Vehicle' não é virtual, então nada pode substituí-lo.
> Coloque virtual no método da classe base, ou dê outro nome ao método da classe derivada.

> [!PROBLEM] O compilador diz que 'Name' é escrito com override mas nada acima o tem.
> Tire o override, ou confira se o nome e os parâmetros são iguais aos do método de cima.

> [!PROBLEM] O compilador diz que 'Draw' não tem corpo, então 'Shape' precisa ser declarado abstract.
> Declare a classe como abstract, ou dê um corpo ao método.

> [!PROBLEM] O compilador diz que 'Shape' é abstract, então não pode ser criado com new.
> Crie um objeto de uma classe derivada dela, com os corpos que faltam escritos lá.

> [!PROBLEM] O programa para com uma mensagem como "isto não é um Car".
> Um cast tratou o objeto como uma classe que ele não é. Teste antes com is, ou use as e compare o resultado com null.

> [!SEE] jsc:sigma_entry_points, jsc:sigma_classes
