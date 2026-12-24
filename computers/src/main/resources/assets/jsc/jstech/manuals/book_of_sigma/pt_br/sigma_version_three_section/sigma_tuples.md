---
section: sigma_version_three_section
order: 433
---
# Tuplas

Uma tupla junta alguns valores sem precisar de um tipo só para eles. É o jeito curto de um método devolver duas coisas de uma vez, como um nome e uma quantidade. As tuplas são do Sigma#, da versão 3 em diante. No Sigma, escreva uma struct.

O tipo de uma tupla se escreve com os tipos dos lugares entre parênteses, como (int count, string name). A tupla em si se escreve com os valores entre parênteses, como (3, "iron"). Ela tem de dois a oito lugares, e os nomes deles são opcionais, como em (int, string).

Você lê um lugar pelo nome dele, ou por Item1, Item2 e assim por diante. Uma tupla é copiada como uma struct: guardar ou passar adiante entrega uma cópia, e ninguém precisa descartar ela. Duas tuplas são iguais com == quando todos os lugares são iguais.

Dá também para desmontar uma tupla em variáveis. var (n, s) = Find(); cria duas variáveis novas, e (a, b) = (b, a); troca os valores de duas que já existem, porque todos os valores são lidos antes de qualquer um ser escrito.

```sgs Stock.sgs
using System.*;

namespace Tools;

class Stock
{
    static (int count, string name) Most()
    {
        return (64, "iron");
    }

    static void Main()
    {
        var (count, name) = Most();
        Console.PrintLine(name + ": " + count);
        (int, int) pair = (1, 2);
        (pair.Item1, pair.Item2) = (pair.Item2, pair.Item1);
        Console.PrintLine("" + pair.Item1);
    }
}
```

Este programa escreve "iron: 64", e depois "2".

Quando os mesmos valores passam por vários métodos, o melhor é dar um tipo para eles, uma struct ou um record ([](jsc:sigma_interfaces_records)). Aí os campos têm o mesmo nome em todo lugar.

> [!DEFINE] Tupla
> Alguns valores juntos, cada um no lugar dele, sem um tipo escrito só para eles.

## Se algo der errado

> [!PROBLEM] O compilador diz que uma tupla tem de dois a oito lugares.
> Fique entre dois e oito valores, ou escreva uma struct se precisar de mais.

> [!PROBLEM] O compilador diz que um valor não pode ser desmontado em tantos lugares.
> Escreva a mesma quantidade de lugares que a tupla tem.

> [!SEE] jsc:sigma_classes
