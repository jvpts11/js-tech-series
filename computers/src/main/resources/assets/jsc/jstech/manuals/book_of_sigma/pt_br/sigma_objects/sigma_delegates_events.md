---
section: sigma_objects
order: 420
---
# Propriedades, eventos, delegates e lambdas

Com estes quatro recursos, as partes de um programa conversam sem precisar saber muito umas das outras: um botão chama o seu código quando alguém clica nele, uma lista se ordena pela regra que você der. O Sigma não tem nada do que está nesta página, e o Sigma# tem tudo. No Sigma, quem dá nome ao formato de uma função é o typedef, e você entrega uma função pelo nome dela ([](jsc:sigma_c_programs)).

## Propriedades

Uma propriedade é um valor de um objeto, com um nome, escrito com get e set, como em public int Size { get; set; }. Você lê e escreve nela como em um campo: till.Size = 3; ou int n = till.Size;. Com private set, só a própria classe muda o valor, e com o get sozinho, só o construtor dela. Os tipos da biblioteca têm muitas, como o Text de um rótulo.

O get e o set não têm corpo, então uma propriedade sua não roda nenhum código. Para um valor calculado na hora, escreva um método, como int Total(). E coloque sempre os dois, porque uma propriedade só com get nunca vai poder receber um valor.

## Delegates

Um delegate é o formato de um método, com um nome. Um valor desse tipo pode guardar qualquer método com esse formato, e você chama o valor como se fosse o próprio método. Por exemplo, a linha delegate int Pick(int a, int b); declara um formato que recebe dois ints e devolve um int.

O namespace System já traz três prontos:

Table: Os delegates do System

| Delegate | Recebe | Devolve |
| --- | --- | --- |
| `Action` | Nada | Nada |
| `Action<T>` | Um valor, do tipo T | Nada |
| `Func<T, R>` | Um valor, do tipo T | Um valor do tipo R |

```sgs Pick.sgs
using System.*;
using System.IO.*;

namespace Shop;

delegate int Pick(int a, int b);

class Chooser
{
    static void Main()
    {
        Pick biggest = (int a, int b) => a > b ? a : b;
        Console.PrintLine("" + biggest(3, 9));
    }
}
```

Este programa escreve 9. O valor biggest guarda uma lambda, que é o próximo assunto da página. Ele também poderia guardar um método, só com o nome dele: Pick biggest = Largest;.

## Lambdas

Uma lambda é um método curto, escrito ali mesmo onde vai ser usado. x => x \* 2 recebe um valor, e () => { instruções } não recebe nenhum e tem um bloco como corpo. Quem dá o formato é o delegate que vai receber a lambda, então os parâmetros e o resultado precisam combinar com ele. Uma lambda pode usar as variáveis locais do método em que está, e também o this.

```sgs Count.sgs
using System.*;
using System.IO.*;

namespace Shop;

class Till
{
    static void Main()
    {
        int kept = 0;
        Action count = () => {
            kept++;
            Console.PrintLine("" + kept);
        };
        count();
    }
}
```

Este programa escreve 1. A lambda mexe na própria variável kept, e não em uma cópia: depois da chamada, kept vale 1 no Main também.

## Eventos

Um evento é o jeito de um objeto avisar que algo aconteceu, para quem pediu para ser avisado. A classe declara um com a palavra event e um tipo delegate, como em public event Action Changed;. Esse tipo é Action, um com valores, como Action<int>, ou um delegate que você mesmo declarou.

O resto do programa se inscreve com +=, entregando um método ou uma lambda, e sai com -=. Só a classe que declara o evento pode disparar ele, e faz isso chamando pelo nome. Um evento sem ninguém inscrito não guarda nada, e disparar ele assim para o programa. Então teste antes: if (Changed != null) Changed();

> [!DEFINE] Evento
> Um jeito de um objeto avisar que algo aconteceu. O resto do programa se inscreve nele com += e sai com -=.

> [!DEFINE] Lambda
> Um método curto, escrito ali mesmo onde é usado, com o formato do delegate que vai receber ele.

## Se algo der errado

> [!PROBLEM] O compilador diz que o tipo de um evento precisa ser um delegate.
> Use o tipo Action, ou um delegate seu, como delegate void Heard(string text);. Action<T> não é aceito ali.

> [!PROBLEM] O compilador diz que um evento só pode ser disparado dentro do tipo que o declara.
> Chame um método da classe que declara o evento, e deixe esse método disparar.

> [!PROBLEM] O programa para com "não há nada aqui para acessar" onde um evento é disparado ou um delegate é chamado.
> Ninguém se inscreveu no evento, ou o delegate não guarda nenhum método. Compare com null antes de chamar.

> [!PROBLEM] O compilador diz que esta lambda não tem o formato que 'Pick' espera.
> Dê à lambda os mesmos parâmetros e o mesmo resultado do delegate.

> [!PROBLEM] O compilador recusa uma lambda que usa uma variável declarada por um loop.
> Escreva um método que receba o valor e devolva a lambda, e chame ele dentro do loop: assim cada lambda fica com um valor só dela. Se você declarar a variável antes do loop, todas as lambdas vão dividir a mesma.

> [!PROBLEM] O compilador diz que 'Ring' é um método: chame-o, ou passe-o onde um delegate de seu formato for esperado.
> Escreva Ring() com os parênteses, ou entregue o método para um delegate do mesmo formato.

> [!PROBLEM] O compilador para na { que vem depois de get ou de set.
> Uma propriedade sua não tem código por trás. Tire os corpos, ou escreva um método.

> [!SEE] jsc:sigma_methods_out_ref, jsc:sigma_namespaces_using
