---
section: library_network
order: 447
---
# Mainframe: o trabalho que a rede já fez

O Mainframe conta tudo o que a rede dele faz: quantas Operações de cada tipo rodaram, quanto tempo elas esperaram e rodaram, e quanto moveram. Um programa que lê essas contas consegue avisar que a rede está ficando para trás antes de você perceber.

O tipo Mainframe fica em System.Network, e só existe no Sigma#. Para saber se há um Mainframe ligado na rede, use o Mainframe.Online, que responde em qualquer lugar. Já os outros membros param o programa em uma máquina que não está em nenhuma rede.

```sgs Load.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class Load
{
    static void Main()
    {
        if (!Mainframe.Online)
        {
            Console.PrintLine("No Mainframe runs here");
            return;
        }
        Console.PrintLine("At most " + Mainframe.PeakToday + " at once today");
        foreach (WorkStat work in Mainframe.Work())
        {
            Console.PrintLine(work.Type + ": " + work.Count + ", waited " + work.AverageWait + " ticks");
        }
    }
}
```

Table: Os membros do Mainframe

| Membro | O que faz |
| --- | --- |
| `Mainframe.Online` | Diz se há um Mainframe ligado na rede. |
| `Mainframe.PeakToday` | O maior número de Operações que rodaram ao mesmo tempo desde o começo do dia do jogo. É zero se não há Mainframe, ou se nada rodou. |
| `Mainframe.Stats(kind)` | O trabalho de um tipo na última hora, em um WorkStat. |
| `Mainframe.Work()` | O trabalho de todos os tipos na última hora, em uma lista de WorkStat. |

A hora aqui é uma hora do jogo: 1.000 ticks, que são 50 segundos para você. O tipo é o verbo da Operação, como "select", "insert" ou "craft", em maiúsculas ou minúsculas ([](jsc:operations_catalogue)). Um tipo que a rede não fez nessa hora vem todo zerado, e o Work só lista os que ela fez.

Online e PeakToday custam 10 instruções, o Stats custa 50, e o Work custa 50 e mais uma por linha.

## O que há em um WorkStat

Table: Os campos de um WorkStat

| Campo | O que há nele |
| --- | --- |
| `WorkStat.Type` | O tipo de trabalho, em letras minúsculas. |
| `WorkStat.Count` | Quantas Operações desse tipo terminaram. |
| `WorkStat.AverageWait` | Quantos ticks cada uma esperou antes de rodar, em média. |
| `WorkStat.AverageRun` | Quantos ticks cada uma rodou, em média. |
| `WorkStat.ShortfallPercent` | De cada cem, quantas moveram menos do que foi pedido. |
| `WorkStat.Moved` | Quantos itens todas juntas moveram, em um número inteiro long. |

Um AverageWait alto quer dizer que as Operações estão fazendo fila: o Mainframe precisa de mais filas, e quem dá isso são as placas de vídeo ([](jsc:states_and_queues)). Já um ShortfallPercent alto quer dizer que muitas vezes a rede não tem o que pedem para ela.

## Se algo der errado

> [!PROBLEM] O programa para e diz que este computador não está em uma rede.
> Confira o Network.Online antes.

> [!PROBLEM] O Mainframe.PeakToday é 0.
> Não há Mainframe ligado na rede, ou ele não fez nada desde o começo do dia. Confira o Mainframe.Online.

> [!PROBLEM] O Stats devolve tudo zerado para um tipo de trabalho.
> A rede não fez nada desse tipo na última hora, ou o tipo está escrito errado. Use o Mainframe.Work para ver os que ela fez.

> [!SEE] jsc:mainframes, jsc:operations_catalogue, jsc:states_and_queues
