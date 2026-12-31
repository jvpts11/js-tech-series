---
section: library_basics
order: 441
---
# Math, Convert, Random e Time

Todo programa acaba fazendo contas. O Math tem as mais comuns, e o Convert transforma texto em número e número em texto. Já o Random sorteia números, e o Time diz o que o relógio do mundo marca. Nenhuma chamada deles custa nada.

No Sigma#, os quatro ficam em System.Utils. No Sigma, eles vêm com use standard;, com menos membros.

```sgs Dice.sgs
using System.IO.*;
using System.Utils.*;

namespace Games;

class Dice
{
    static void Main()
    {
        Random.Seed(Time.Tick);
        int roll = Random.Next(6) + 1;
        Console.PrintLine("You rolled " + roll);
    }
}
```

Este programa joga um dado: sai um número de 1 a 6, e outro cada vez que você roda ele.

## Math

Table: Os membros do Math

| Membro | O que faz |
| --- | --- |
| `Math.Abs(number)` | O número sem o sinal. |
| `Math.Min(a, b)` | O menor dos dois números. |
| `Math.Max(a, b)` | O maior dos dois números. |
| `Math.Floor(number)` | Arredonda para baixo, para o número inteiro. |
| `Math.Ceil(number)` | Arredonda para cima, para o número inteiro. |
| `Math.Round(number)` | O número inteiro mais próximo. Só no Sigma#. |
| `Math.Sqrt(number)` | A raiz quadrada. |
| `Math.Pow(number, power)` | O número elevado a uma potência. |
| `Math.Clamp(value, low, high)` | O valor, sem passar de low para baixo nem de high para cima. Só no Sigma#. |
| `Math.Sin(angle), Math.Cos(angle), Math.Tan(angle)` | O seno, o cosseno e a tangente de um ângulo. Versão 3. |
| `Math.Asin(number), Math.Acos(number), Math.Atan(number)` | O ângulo que tem esse seno, cosseno ou tangente. Versão 3. |
| `Math.Atan2(y, x)` | O ângulo do caminho de 0, 0 até esse ponto. Versão 3. |
| `Math.Exp(number), Math.Log(number), Math.Log10(number)` | A potência de e, o logaritmo natural e o de base 10. Versão 3. |
| `Math.PI, Math.E` | Os dois números. Só no Sigma#, versão 3. |

O Sigma tem todos os que não dizem "Só no Sigma#", e chama cada um pelo nome antigo: sqrt(x), sin(x), atan2(y, x).

Os ângulos são em radianos: uma volta inteira é 2 * Math.PI, e para passar graus para radianos você multiplica por Math.PI / 180.

Abs, Min, Max e Clamp devolvem um int se você passar ints, e um double se passar doubles. Os outros sempre devolvem um double, até mesmo Floor, Ceil e Round. Para guardar o resultado deles em um int, use um cast: int whole = (int) Math.Round(2.6); dá 3.

## Convert

Table: Os membros do Convert

| Membro | O que faz |
| --- | --- |
| `Convert.ToInt(text)` | O número inteiro escrito no texto. Para o programa se o texto não for um número. |
| `Convert.ToInt(text, fallback)` | O número inteiro escrito no texto, ou o valor reserva se o texto não for um número. Versão 2. |
| `Convert.ToLong(text)` | Um número inteiro long. Só no Sigma#. |
| `Convert.ToFloat(text)` | Um número float. Só no Sigma#. |
| `Convert.ToDouble(text)` | O número com casas decimais escrito no texto. |
| `Convert.ToBool(text)` | Verdadeiro ou falso, a partir do texto. |
| `Convert.ToString(value)` | O texto de um valor. |
| `Convert.ToString(number, base)` | O número em texto, em uma base de 2 a 36. Versão 2. |
| `Convert.TryInt(text, out value)` | Verdadeiro e o número, se o texto for um número. Falso e 0, se não for. Só no Sigma#. |
| `Convert.TryLong, Convert.TryDouble, Convert.TryBool` | O mesmo que o TryInt, para os outros tipos. Só no Sigma#. |

Espaços em volta do número não atrapalham, mas qualquer outra coisa sim: "1,000" e "12 items" não são números. E "2.5" serve para o ToDouble, mas não para o ToInt. Repare que a casa decimal é com ponto.

A base é a quantidade de algarismos usados para escrever um número. A base 10 é a de sempre, e a base 16 é a hexadecimal. Só a base 10 mantém o sinal de menos: as outras escrevem os 32 bits do número, então -1 na base 16 é ffffffff.

O Convert.ToBool aceita true, yes, y, on ou 1 como verdadeiro, e false, no, n, off ou 0 como falso, em maiúsculas ou minúsculas.

## Random

Table: Os membros do Random

| Membro | O que faz |
| --- | --- |
| `Random.Next(bound)` | Um número inteiro de 0 até o limite, sem contar o limite. |
| `Random.NextDouble()` | Um número com casas decimais de 0 até 1, sem contar o 1. Só no Sigma#. |
| `Random.Seed(number)` | Recomeça a sequência a partir desse número. |

O Random existe no Sigma# desde a versão 1, e no Sigma desde a versão 2. Só que tem um detalhe: os números de um programa formam uma sequência, e todo programa começa a dele no mesmo lugar. Então, se você nunca chamar o Seed, vão sair os mesmos números toda vez que o programa rodar. Para evitar isso, passe para o Seed um número que muda, como o Time.Tick, uma vez só, no começo. E, se você quiser repetir a mesma sequência, passe sempre o mesmo número, o que ajuda na hora de procurar um erro.

## Time

Table: Os membros do Time

| Membro | O que faz |
| --- | --- |
| `Time.Tick` | Quantos ticks o mundo já rodou, em um número inteiro long. |
| `Time.DayTime` | A hora do dia em ticks, de 0 a 23.999. Só no Sigma#. |
| `Time.Day` | O número do dia no relógio do mundo. |
| `Time.Ticks(seconds)` | Quantos ticks dão essa quantidade de segundos. Só no Sigma#. |

Um tick é um passo do relógio do mundo, e o jogo roda 20 por segundo. O Time.Tick só aumenta, então é ele que você usa para medir quanto tempo algo demora. Já o DayTime e o Day seguem o sol: 0 é seis da manhã, 6.000 é meio-dia e 18.000 é meia-noite. Eles pulam para a frente quando os jogadores dormem.

O Thread.Sleep e as outras esperas contam em ticks, então Thread.Sleep(Time.Ticks(5)) espera 5 segundos. Para horas, semanas e estações, a versão 3 tem o Calendar ([](jsc:calendar_library)). E os créditos que um programa recebe a cada tick estão explicados em [](jsc:credits_per_tick).

> [!DEFINE] Limite do sorteio
> O número que um sorteio nunca alcança. Random.Next(6) dá de 0 a 5.

## Se algo der errado

> [!PROBLEM] O programa para e diz que 'abc' não é um número.
> Passe um valor reserva para o Convert.ToInt, ou teste o texto antes com o Convert.TryInt.

> [!PROBLEM] O programa para e diz que não existe a base que você pediu.
> Use uma base de 2 a 36, como 10 ou 16.

> [!PROBLEM] O Random sorteia os mesmos números toda vez que o programa roda.
> Chame Random.Seed(Time.Tick) uma vez, no começo do programa.

> [!PROBLEM] O Random.Next sempre dá 0.
> Dê um limite de 2 ou mais. Com o limite 6, saem números de 0 a 5.

> [!PROBLEM] O compilador diz que não é possível converter 'double' para 'int'.
> Floor, Round, Sqrt e Pow devolvem um double. Escreva (int) antes da chamada, ou guarde o resultado em um double.

> [!SEE] jsc:sigma_types_variables, jsc:sigma_runtime_stops
