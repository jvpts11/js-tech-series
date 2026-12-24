---
section: sigma_version_three_section
order: 434
---
# Métodos de extensão, operadores e indexadores

Com estes três recursos, os seus tipos, e até os que você não escreveu, ficam tão naturais de usar quanto os da própria linguagem. Eles são do Sigma#, da versão 3 em diante.

Um método de extensão acrescenta uma chamada a um tipo que não é seu. Ele é um método estático, de uma classe estática que fica direto no namespace, e o primeiro parâmetro leva this, como em static int Doubled(this int n). Aí, qualquer programa que traga esse namespace com using pode escrever count.Doubled() para um int chamado count. Coloque public na frente, para as outras classes poderem chamar. Se o tipo já tiver um método com o mesmo nome, vale o dele.

Os seus tipos também podem dar um significado aos operadores. Um operador é um método public static com a palavra operator e o sinal: public static Money operator +(Money a, Money b). Pelo menos um dos valores tem que ser do tipo em que ele está escrito. E as comparações andam em pares: quem declara == também declara !=, e < vai junto com >.

Um indexador deixa você ler e escrever em um objeto com colchetes, como em um array. Ele se escreve this[...], com um get e um set: public int this[int i] { get { ... } set { ... } }. Dentro do set, a palavra value é o que foi escrito. Um indexador recebe um valor só entre os colchetes.

```sgs Money.sgs
using System.*;

namespace Shop;

struct Money
{
    public long Cents;
    public static Money operator +(Money a, Money b)
    {
        Money sum = new Money();
        sum.Cents = a.Cents + b.Cents;
        return sum;
    }
}

static class Prices
{
    public static Money Cents(this long n)
    {
        Money made = new Money();
        made.Cents = n;
        return made;
    }
}

class Till
{
    static void Main()
    {
        long price = 150;
        long tip = 25;
        Money total = price.Cents() + tip.Cents();
        Console.PrintLine("" + total.Cents);
    }
}
```

Este programa escreve "175". price.Cents() é o método de extensão, chamado em um long, e o + entre os dois é o operador de Money.

> [!DEFINE] Método de extensão
> Um método estático que você chama como se fosse do valor que ele recebe no primeiro parâmetro.

> [!DEFINE] Indexador
> Os métodos por trás dos colchetes em um objeto de um tipo seu.

## Se algo der errado

> [!PROBLEM] O compilador diz que um tipo que declara == também declara !=.
> Escreva o par de cada comparação que você declarar, recebendo os mesmos valores.

> [!PROBLEM] O compilador diz que um método de extensão é um método estático de uma classe estática no topo de um namespace.
> Coloque static na classe dele, e tire essa classe de dentro de qualquer outra.

> [!PROBLEM] A chamada de um método de extensão não encontra nada.
> Traga com using o namespace da classe estática dele.

> [!SEE] jsc:sigma_classes, jsc:sigma_namespaces_using
