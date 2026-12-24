---
section: examples_language
order: 509
---
# Valores

Uma struct é um valor. Quando você guarda uma, ou passa ela para um método, o que vai é uma cópia, então mudar a cópia não mexe na original. Este exemplo mostra isso com uma struct chamada Vec, que ele guarda em um campo, em um campo static, em um array e em uma list.

Já uma classe é um tipo de referência: dois nomes podem apontar para o mesmo objeto, e os dois enxergam tudo o que mudar nele. A classe Held do exemplo tem uma struct em um campo, e o campo static dela é o mesmo para o programa inteiro.

## O programa

```sgs Values.sgs
using System.*;
using System.Collections.*;
namespace Corpus;
struct Vec {
    public int X;
    public int Y;
}
class Held {
    public Vec Spot;
    public static Vec Origin;
}
class ValuesCorpus {
    static Vec Kept;

    static void Main() {
        Vec one = new Vec();
        one.X = 1;
        one.Y = 2;

        Vec copy = one;
        copy.X = 9;
        Console.PrintLine("" + one.X + copy.X);

        Kept = one;
        Held held = new Held();
        held.Spot = one;
        Held.Origin = one;
        Console.PrintLine("" + Kept.X + held.Spot.Y + Held.Origin.X);

        Vec given = Same(one);
        Console.PrintLine("" + given.X + given.Y);

        Vec[] spots = new Vec[3];
        spots[0] = one;
        spots[1] = copy;
        spots[2] = new Vec();
        Console.PrintLine("" + spots[0].X + spots[1].X);

        List<Vec> many = new List<Vec>();
        many.Add(one);
        many.Add(copy);
        Console.PrintLine("" + many.Count);

        int total = 0;
        foreach (Vec spot in spots) {
            total = total + spot.X;
        }
        foreach (Vec spot in many) {
            total = total + spot.Y;
        }
        Console.PrintLine("" + total);

        int[] numbers = new int[4];
        numbers[0] = 5;
        numbers[3] = 7;
        int sum = 0;
        foreach (int number in numbers) {
            sum = sum + number;
        }
        Console.PrintLine("" + sum);

        string[] words = new string[2];
        words[0] = "a";
        words[1] = "b";
        string joined = "";
        foreach (string word in words) {
            joined = joined + word;
        }
        Console.PrintLine(joined);

        List<string> names = new List<string>();
        names.Add("x");
        foreach (string name in names) {
            Console.PrintLine(name);
        }
    }

    static Vec Same(Vec spot) {
        Vec back = spot;
        return back;
    }
}
```

Ele não precisa de nada além do computador. Quando você roda, ele mostra estas linhas:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sigma run Values.asm", "typed": true}, {"text": "19"}, {"text": "121"}, {"text": "12"}, {"text": "19"}, {"text": "2"}, {"text": "14"}, {"text": "12"}, {"text": "ab"}, {"text": "x"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

A primeira linha já é a lição toda: o X da primeira struct continua 1, e o X da cópia dela é 9.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `struct Vec` | Declara Vec, uma struct com dois campos, X e Y, os dois do tipo int. |
| `class Held` | Declara uma classe com um campo de struct chamado Spot e um campo static chamado Origin. |
| `Vec copy = one; copy.X = 9;` | Guarda em copy uma cópia da struct one. Mudar a cópia não muda a one. |
| `Kept = one; held.Spot = one; Held.Origin = one;` | Cada um guarda a própria cópia, então os três lugares têm valores separados. |
| `Same(one)` | Passa a struct one para um método, que devolve uma cópia dela. |
| `spots[0] = one;` | Guarda uma cópia em um elemento do array. |
| `spots[2] = new Vec();` | Coloca uma struct nova e vazia no último elemento. |
| `many.Add(one);` | Coloca uma cópia na list. |
| `foreach (Vec spot in spots)` | Percorre o array, uma struct por vez. O seguinte faz o mesmo com a list. |
| `foreach (int number in numbers)` | Soma os números de um array. Os que ninguém preencheu são 0, então a soma dá 12. |
| `joined = joined + word;` | Junta os textos de um array em um só. |

> [!DEFINE] Tipo de valor
> Um tipo em que o valor é copiado quando você guarda ou passa ele adiante, como uma struct.

> [!DEFINE] Tipo de referência
> Um tipo em que o valor é um objeto só, compartilhado: todos os nomes que apontam para ele enxergam o mesmo objeto, como em uma classe.

> [!DEFINE] Static
> Do próprio tipo, e não de um objeto dele: o programa inteiro enxerga o mesmo valor.

> [!DEFINE] Array
> Uma fila de valores do mesmo tipo, com tamanho fixo, criada com new e o tamanho, como new Vec[3].

Uma variável ou um campo em que você não colocou nada já começa com uma struct vazia, com os números em 0, então uma struct em um campo nunca fica sem nada. Com um array é igual: new Vec[3] cria 3 lugares, cada um com a sua struct vazia. Os lugares de um array de números começam em 0.

## Se algo der errado

> [!PROBLEM] Você muda uma struct, e aquela de onde ela veio continua igual.
> Uma struct é copiada toda vez que passa de um lugar para outro, então você mudou a cópia. Coloque a cópia de volta no lugar, como em spots[0] = copy;, ou use uma classe, que nunca é copiada.

> [!PROBLEM] Você muda uma struct que tirou de uma list, e a list continua com a antiga.
> O que você tirou é uma cópia. Coloque a mudada de volta, como em many[0] = copy;.

> [!PROBLEM] Uma struct declara uma classe base, e o compilador recusa com o código S3041.
> Uma struct pode implementar interfaces, mas não pode ter uma classe base. Tire a classe base dela.

> [!SEE] jsc:sigma_classes, jsc:sigma_library
