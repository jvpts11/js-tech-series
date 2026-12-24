---
section: sigma_objects
order: 417
---
# Classes, structs e enums

Uma classe é um molde, e um objeto é a coisa feita a partir dele. A classe junta alguns dados com os métodos que trabalham neles, como um caixa de loja e as vendas dele. Você declara uma classe com a palavra class, e cria um objeto dela com new. Os tipos de um programa ficam dentro de um namespace, e cada um pode ter campos, construtores e métodos.

A {{table}} mostra os tipos que você pode criar.

Table: Os tipos que você pode criar

| Espécie | Como os valores se comportam | Sigma | Sigma# |
| --- | --- | --- | --- |
| class | Cada valor é um objeto, e os nomes compartilham ele. | Não | Sim |
| struct | Cada valor é copiado quando você guarda ou passa adiante, e comparado pelos campos. | Sim, escrito struct name | Sim |
| enum | Uma lista de números com nome, como Low e High. | Sim, escrito enum name | Sim |
| interface | Uma lista de métodos que uma classe tem que escrever. | Não | Sim |
| record | Um tipo parecido com uma classe, feito de campos readonly e comparado pelos valores. | Não | Sim |
| delegate | O formato de um método, com um nome. Um valor pode guardar um método desse formato. | Um typedef de uma função | Sim |

Esta página mostra como tudo isso é escrito no Sigma#. No Sigma, as structs, os enums e os typedefs têm um jeito próprio, explicado em [](jsc:sigma_c_programs).

```sgs Shop.sgs
namespace Shop;

enum Level { Low, Mid = 5, High }     // Low is 0, Mid is 5, High is 6

struct Money { public int Cents; }     // copied when stored

class Till
{
    private int sales;
    public Till(int start) { sales = start; }
    public void Add(int cents) { sales += cents; }
    public int Total() { return sales; }
}
```

## Classes

O construtor tem o mesmo nome da classe e não devolve nada. Ele roda quando você cria um objeto com new, e serve para preparar ele. Till till = new Till(100); cria um caixa que já começa com 100 centavos. Uma classe sem construtor ganha um vazio. E um construtor pode passar a vez para outro da mesma classe, com a palavra this, ou para o da classe base, com a palavra base, como em public Till() : this(0) { }.

Você chega a um membro com um ponto. O membro de um objeto vai com o nome do objeto, como till.Total(). Já um membro estático vai com o nome do tipo, e é assim também com os valores de um enum, como Level.Mid. A palavra this é o objeto atual, e base é a classe base.

Uma variável do tipo de uma classe não guarda nada até você dar um objeto para ela. Só com Till till; ainda não existe caixa nenhum, e usar essa variável para o programa.

Um campo marcado como readonly só pode ser escrito onde é declarado ou em um construtor. Da versão 3 em diante, um valor que já se sabe na hora de compilar pode ser uma const ([](jsc:sigma_constants_goto)).

Um objeto ocupa memória até o programa descartar ele, ou até o programa acabar ([](jsc:sigma_dispose)).

## Structs e enums

Uma struct é um tipo de valor. Os valores dela são copiados quando você guarda ou passa eles adiante, então mudar a cópia não muda o original. Use uma para poucos valores que andam juntos, como uma quantia de dinheiro ou uma posição.

Um enum é uma lista de números com nome. Cada nome é um valor do tipo do enum, e você usa ele escrevendo Level.Mid. O primeiro vale 0, e cada um dos outros vale um a mais que o anterior, a não ser que você escreva o número dele. Um valor de enum não entra em um int, nem com cast. Junto de um texto, ele aparece como o número dele.

## Quem pode usar um membro

As palavras public, private, protected e internal dizem quem pode usar um membro, como no C#. Se a palavra não deixar você usar ele dali, o erro é o S3060.

Table: As palavras de acesso

| Palavra | Quem pode usar o membro |
| --- | --- |
| `public`, `internal` | O programa inteiro. |
| `protected` | O próprio tipo, e os tipos construídos em cima dele. |
| `private` | O próprio tipo, e os tipos declarados dentro dele. |
| nenhuma palavra | O mesmo que private. |

O Sigma# também tem interfaces, records e delegates, explicados em [Interfaces e records](jsc:sigma_interfaces_records) e em [Propriedades, eventos, delegates e lambdas](jsc:sigma_delegates_events).

> [!DEFINE] Struct
> Um tipo de valor, declarado com a palavra struct, que é copiado toda vez que você guarda ou passa ele adiante.

> [!DEFINE] Enum
> Um tipo em que os valores são uma lista de nomes, e cada nome tem um número.

> [!DEFINE] Campo
> Uma variável declarada dentro de uma classe ou de uma struct, que cada objeto tem para si.

> [!DEFINE] Construtor
> Um método especial, com o nome da classe, que roda quando você cria um objeto com new.

> [!DEFINE] Namespace
> Um grupo de tipos com um nome, como Shop. Um arquivo coloca os tipos dele em um namespace com uma linha namespace.

> [!DEFINE] Interface
> Uma lista de métodos, só com os cabeçalhos, que uma classe promete escrever.

> [!DEFINE] Classe base
> A classe de que outra classe herda, escrita depois de dois-pontos.

> [!DEFINE] Record
> Um tipo parecido com uma classe, feito de campos readonly e comparado pelos valores.

> [!DEFINE] Delegate
> O formato de um método, com um nome. Um valor desse tipo pode guardar qualquer método com esse formato.

## Se algo der errado

> [!PROBLEM] O compilador diz que 'Till' não tem um membro chamado 'Count'.
> Confira se o nome está escrito certo, e se a classe declara mesmo esse membro.

> [!PROBLEM] O compilador diz que 'sales' é private de 'Till', então não pode ser alcançado daqui.
> Coloque public na frente do membro, ou use um método público da classe, como o Total.

> [!PROBLEM] O compilador diz que 'Add' pertence a um objeto, não ao tipo.
> Chame ele em um objeto, como em till.Add(50).

> [!PROBLEM] Você marcou um campo como readonly e escreveu nele em um método: o compilador diz que 'count' é readonly, então só pode ser escrito onde é declarado ou em um construtor.
> Escreva nele no construtor, ou tire o readonly.

> [!PROBLEM] O compilador diz que o número de um enum precisa ser escrito como um número.
> Escreva um número inteiro comum, como em Mid = 5.

> [!PROBLEM] O compilador diz que 'Add' já está declarado aqui.
> Mude o nome de um dos dois métodos, ou dê parâmetros diferentes ao segundo.

> [!PROBLEM] O programa para e diz que não há nada aqui para acessar.
> A variável não guarda nenhum objeto. Crie um com new antes de usar ela.

> [!SEE] jsc:sigma_inheritance, jsc:sigma_interfaces_records
