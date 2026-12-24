---
section: library_network
order: 452
---
# Supercomputers: a lista TOP500 e o clima

O Supercomputers conta ao seu programa duas coisas que os supercomputadores do servidor calculam: a lista TOP500, que ordena pela velocidade os que rodaram o LINPACK ([](jsc:top500)), e o clima de hoje, segundo a previsão da sua rede ([](jsc:weather_forecasts)). Você não precisa ter um supercomputador para ler nenhuma das duas.

Ele fica em System.Network, e só existe no Sigma#.

```sgs Morning.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class Morning
{
    static void Main()
    {
        Console.PrintLine("Today: " + Supercomputers.WeatherToday());
        foreach (Top500Entry entry in Supercomputers.Top500())
        {
            Console.PrintLine(entry.Rank + ". " + entry.System + ", " + entry.Owner + ": " + entry.Rmax);
        }
    }
}
```

Table: Os membros do Supercomputers

| Membro | O que faz |
| --- | --- |
| `Supercomputers.Top500()` | A lista, do primeiro lugar em diante, em uma lista de Top500Entry. Custa 50 instruções, e mais uma por linha. |
| `Supercomputers.WeatherToday()` | O clima de hoje em palavras, em inglês, segundo a última previsão da rede; céu limpo se não há nenhuma. Custa 10 instruções. |

Quanto melhor a previsão da sua rede, mais o WeatherToday sabe. Se ela não tiver uma previsão própria, ele diz só o que este computador consegue prever sozinho.

## O que há em um Top500Entry

Table: Os campos de um Top500Entry

| Campo | O que há nele |
| --- | --- |
| `Top500Entry.Rank` | O lugar dele na lista, a partir do 1. |
| `Top500Entry.System` | O nome do supercomputador. |
| `Top500Entry.Owner` | O jogador que é dono da máquina. |
| `Top500Entry.Network` | A rede em que ele está. |
| `Top500Entry.Nodes` | Quantos nós rodaram o LINPACK. |
| `Top500Entry.Era` | A era dos nós dele. |
| `Top500Entry.Rmax` | A velocidade que o LINPACK mediu, em petaflops, no texto 1.25 PF. |
| `Top500Entry.Power` | Quanto ele gastou enquanto rodava, em quilowatts, no texto 48 kW. |

Rmax e Power são textos, feitos para mostrar na tela. Para ordenar uma lista sua, use o Rank.

## Se algo der errado

> [!PROBLEM] O Supercomputers.Top500() devolve uma lista vazia.
> Nenhum supercomputador do servidor rodou o LINPACK ainda. Mande um rodar com sbatch hpl ([](jsc:top500)).

> [!SEE] jsc:top500, jsc:weather_forecasts
