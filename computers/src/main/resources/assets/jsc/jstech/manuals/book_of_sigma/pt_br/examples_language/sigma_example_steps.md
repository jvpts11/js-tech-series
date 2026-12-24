---
section: examples_language
order: 510
---
# Passos

Um passo muda uma variável de um em um, ou na quantidade que você disser. O incremento soma um, o decremento tira um, e uma atribuição composta faz uma conta com a variável e já guarda o resultado nela. Em um programa você usa isso o tempo todo: para contar, para somar, para percorrer uma list.

O ++ e o -- vão antes ou depois do nome, e isso muda o que você recebe. Antes do nome, vem o valor novo. Depois do nome, vem o antigo. O exemplo mostra os dois jeitos em cada tipo de lugar que dá para mudar.

## O programa

```sgs Steps.sgs
using System.*;
using System.Collections.*;
namespace Corpus;
class Counter {
    public int Value;
    public long Big;
    public float Small;
    public double Wide;
    public static int Shared;
}
class StepsCorpus {
    static int Total;

    static void Main() {
        int local = 0;
        local++;
        local--;
        ++local;
        --local;
        int before = local++;
        int after = ++local;
        int down = local--;
        int up = --local;
        Console.PrintLine("" + before + after + down + up);

        long big = 0;
        float small = 0;
        double wide = 0;
        big++;
        small++;
        wide--;
        Console.PrintLine("" + big + small + wide);

        Total++;
        --Total;
        int shared = Total++;
        Counter.Shared++;
        int other = ++Counter.Shared;
        Console.PrintLine("" + shared + other);

        Counter counter = new Counter();
        counter.Value++;
        --counter.Value;
        int held = counter.Value++;
        int heldUp = ++counter.Value;
        counter.Big++;
        counter.Small--;
        counter.Wide++;
        Console.PrintLine("" + held + heldUp + counter.Value + counter.Big);

        int[] numbers = new int[4];
        numbers[0]++;
        --numbers[1];
        int inside = numbers[2]++;
        int insideUp = ++numbers[3];
        Console.PrintLine("" + inside + insideUp + numbers[0]);

        List<int> list = new List<int>();
        list.Add(1);
        list[0]++;
        int fromList = list[0]--;
        Console.PrintLine("" + fromList + list[0]);

        Map<string, int> map = new Map<string, int>();
        map.Put("a", 1);
        map["a"]++;
        int fromMap = ++map["a"];
        Console.PrintLine("" + fromMap);

        int kept = 0;
        Action count = () => {
            kept++;
            int was = kept++;
            int now = ++kept;
            kept--;
            Console.PrintLine("" + was + now);
        };
        count();
        Console.PrintLine("" + kept);

        int combined = 1;
        combined += 2;
        combined -= 1;
        combined *= 3;
        combined /= 2;
        combined %= 4;
        combined &= 6;
        combined |= 1;
        combined ^= 3;
        combined <<= 2;
        combined >>= 1;
        Console.PrintLine("" + combined);

        string text = "a";
        text += "b";
        text += combined;
        Console.PrintLine(text);

        counter.Value += 5;
        Counter.Shared += 2;
        numbers[0] += 3;
        list[0] += 4;
        int answered = counter.Value += 1;
        int alsoAnswered = numbers[0] += 1;
        int plain = local = 7;
        Console.PrintLine("" + answered + alsoAnswered + plain);
    }
}
```

Ele não precisa de nada além do computador. Quando você roda, ele mostra estas linhas:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sigma run Steps.asm", "typed": true}, {"text": "0220"}, {"text": "11.0-1.0"}, {"text": "02"}, {"text": "0221"}, {"text": "011"}, {"text": "21"}, {"text": "3"}, {"text": "13"}, {"text": "2"}, {"text": "0"}, {"text": "ab0"}, {"text": "857"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

Leia a primeira linha um algarismo de cada vez: before recebeu 0, que era o valor de antes do passo, after recebeu 2, down recebeu 2 e up recebeu 0. A última linha é 8, 5 e 7, os três valores que as atribuições devolveram.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `local++; local--; ++local; --local;` | Mudam uma variável local de um em um, para cima e para baixo, com o operador antes e depois do nome. |
| `int before = local++;` | Guarda o valor antigo em before, e só depois soma um em local. |
| `int after = ++local;` | Primeiro soma um em local, e depois guarda o valor novo em after. |
| `big++; small++; wide--;` | Mudam um long, um float e um double de um em um. |
| `Total++; Counter.Shared++;` | Mudam um campo static do programa e um campo static de uma classe. |
| `counter.Value++;` | Muda um campo de um objeto. |
| `numbers[0]++;` | Muda um elemento de um array. |
| `list[0]++;` | Muda um elemento de uma list. |
| `map["a"]++;` | Muda o valor guardado na chave a de um map. |
| `kept++; kept--;` | Mudam uma variável de fora que a lambda guarda. A mudança também aparece fora dela. |
| `combined += 2; ... combined >>= 1;` | Cada atribuição composta faz a conta dela com combined e guarda o resultado. |
| `text += combined;` | Coloca o número no fim do texto. |
| `int answered = counter.Value += 1;` | Uma atribuição devolve o valor que guardou, então answered recebe o valor novo. |
| `int plain = local = 7;` | Coloca 7 em local, e 7 em plain também. |

> [!DEFINE] Incremento
> Somar um a um valor, escrito ++.

> [!DEFINE] Decremento
> Tirar um de um valor, escrito --.

> [!DEFINE] Prefixo
> Um operador escrito antes do nome, como ++count, que dá o valor novo.

> [!DEFINE] Pós-fixo
> Um operador escrito depois do nome, como count++, que dá o valor antigo.

> [!DEFINE] Atribuição composta
> Uma atribuição que antes faz uma conta com a variável, como total += 2, que é o mesmo que total = total + 2.

> [!DEFINE] Variável capturada
> Uma variável de fora da lambda que ela guarda e pode mudar.

## Se algo der errado

> [!PROBLEM] A contagem sai com um a mais ou a menos, porque o programa usou o valor antigo no lugar do novo.
> Escreva o ++ antes do nome, ou deixe o passo em uma linha só dele e use o nome depois.

> [!PROBLEM] Um valor de um tipo é guardado em uma variável de outro, e o compilador diz "não é possível converter", com o código S3003.
> Dê à variável um valor do tipo dela, como um número inteiro para um int.

> [!PROBLEM] Uma condição não é um bool, como um número em um if, e o compilador recusa com o código S3009.
> Escreva uma comparação que dê verdadeiro ou falso, como count > 0.

> [!PROBLEM] Uma linha só tem um valor, como 5;, e o compilador recusa com o código S2006.
> Coloque nela uma atribuição, uma chamada ou um incremento, ou guarde o valor em uma variável.

> [!PROBLEM] Uma atribuição vai para algo que não é uma variável, um campo, uma propriedade nem um elemento, com o código S2008.
> Só dá para atribuir a uma variável, um campo, uma propriedade ou um elemento.

> [!PROBLEM] Um nome como List não é encontrado, e o compilador pede uma linha using, com o código S3040.
> Coloque using System.Collections.\*; no começo do arquivo, como no exemplo.

> [!SEE] jsc:sigma_types_variables, jsc:sigma_operators
