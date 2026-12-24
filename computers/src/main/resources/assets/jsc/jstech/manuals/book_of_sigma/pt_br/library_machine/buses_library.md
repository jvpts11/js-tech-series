---
section: library_machine
order: 450
---
# Barramentos em um programa

Um barramento é uma peça na face de um cabo de dados, que leva itens entre a rede e o baú ou a máquina em que encosta ([](jsc:buses)). Os ajustes dele dizem quais itens ele leva, quantos mantém e move, e quando trabalha. Tudo o que você ajusta na janela dele, um programa também ajusta. Então dá para um programa abrir o barramento da mina só à noite, por exemplo, ou trocar o filtro quando um pedido termina.

O Bus.Named acha um barramento pelo nome que você deu na janela dele ([](jsc:bus_window)), na rede em que o seu computador está. Se não houver nenhum com esse nome, ele devolve null. O nome antigo bus faz a mesma coisa: bus("Ore in"). O Bus chegou na versão 2, e existe tanto no Sigma quanto no Sigma#. No Sigma#, ele fica em System.Network.

```sgs OreIn.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class OreIn
{
    static void Main()
    {
        Bus ore = Bus.Named("Ore in");
        if (ore == null)
        {
            Console.PrintLine("No bus is called Ore in");
            return;
        }
        ore.Only("iron_ore, coal").Keep(16).Max(64).Between(18, 6);
        Console.PrintLine(ore.Name + " is set");
    }
}
```

Com este programa, o barramento só leva minério de ferro e carvão, deixa 16 de cada no lugar de onde tira, move no máximo 64 por vez, e só trabalha das seis da tarde às seis da manhã. Ele precisa ser Standard ou mais novo, porque os mais antigos não têm horário.

Table: Os membros do Bus

| Membro | O que faz |
| --- | --- |
| `Bus.Named(name)` | O barramento com esse nome, ou null se não há nenhum. |
| `Bus.Name` | O nome do barramento. |
| `Bus.On()` | Liga o barramento. |
| `Bus.Off()` | Desliga o barramento. |
| `Bus.Continuous()` | O barramento trabalha o tempo todo. |
| `Bus.OnDemand()` | O barramento só trabalha enquanto o cabo dele recebe um sinal de redstone. |
| `Bus.ReadWrite()` | A rede pode tirar e colocar itens no inventário de um Barramento de Armazenamento Externo. |
| `Bus.ReadOnly()` | A rede só pode tirar itens dele. |
| `Bus.WriteOnly()` | A rede só pode colocar itens nele. |
| `Bus.Only(items)` | O barramento só leva os itens da lista. |
| `Bus.AllBut(items)` | O barramento leva tudo, menos os itens da lista. |
| `Bus.Tag(tag)` | Acrescenta ao filtro uma tag de itens, como c:ores. |
| `Bus.Keep(number)` | Quantos de um item ficam no inventário em que o barramento encosta. |
| `Bus.Max(number)` | Quantos de um item o barramento move por vez, no máximo. |
| `Bus.Priority(number)` | Qual barramento vai primeiro: o de número maior passa na frente. |
| `Bus.Fuzzy(yes or no)` | Se a busca é aproximada, ou seja, se um item serve para o filtro com qualquer dano e quaisquer componentes. |
| `Bus.WhenStock(item, number)` | O barramento só trabalha enquanto a rede tem menos do que essa quantidade do item ([](jsc:bus_conditions)). |
| `Bus.WhenStockTag(tag, number)` | O mesmo, somando todos os itens de uma tag. |
| `Bus.Between(from, to)` | As horas do dia em que o barramento trabalha, de 0 a 23. Between(18, 6) passa da meia-noite. |
| `Bus.After(bus)` | O barramento espera até o outro ficar um tempo sem fazer nada. |
| `Bus.Item(name)` | Um item do filtro, em um BusItem, com o Keep e o Max só dele. |

Cada ajuste devolve o próprio barramento, então dá para emendar um no outro. Por exemplo, bus("Ore in").Keep(16).Max(64) mantém 16 do item e move no máximo 64 por vez. Achar um barramento custa 10 instruções, e cada ajuste também. Ele guarda o que você ajustou, então faça isso uma vez só, e não a cada tick.

O Only e o AllBut recebem até 5 itens, separados por vírgula, e ignoram os que vierem em branco. Um item se escreve como nos comandos do jogo: iron_ore, ou mymod:tin_ore para o de outro mod.

O que dá para ajustar depende da era e do tipo do barramento ([](jsc:buses_by_era)). Os ajustes de armazenamento externo são só do Barramento de Armazenamento Externo, que não tem On nem Off ([](jsc:external_storage_bus)). Quando o barramento não aceita um ajuste, o programa para e diz o motivo. E, na janela do barramento, cada ajuste mostra o programa que fez ele: o nome da classe em que o programa começa, ou Sigma se ele não tem uma.

Um programa coloca condições de estoque e de espera, mas não consegue tirar. Para isso, use a janela do barramento. Já as horas você troca chamando o Between de novo.

## Um BusItem

Um BusItem é um item só de um barramento. Os campos dele são BusItem.Bus e BusItem.Item, com o nome do barramento e o do item. Os ajustes são BusItem.Keep e BusItem.Max, que funcionam como os do barramento, mas só para aquele item: ore.Item("coal").Keep(32). O item já precisa estar no filtro, e só um barramento Transition tem esses ajustes.

## Se algo der errado

> [!PROBLEM] O Bus.Named devolve null.
> Confira o nome na janela do barramento, e se ele está na mesma rede que o seu computador. Um barramento em uma parte do mundo que não está carregada também não é achado.

> [!PROBLEM] O programa para e diz que não há nenhum barramento com esse nome nesta rede.
> O barramento estava lá quando o programa achou ele, mas saiu ou mudou de nome. Procure de novo com o Bus.Named.

> [!PROBLEM] O programa para e diz que o barramento não pode ser ajustado assim.
> A era ou o tipo dele não tem esse ajuste. Escolha outro ajuste, ou use outro barramento. O sexto item de um filtro e a quinta condição são recusados com essa mesma mensagem.

> [!PROBLEM] O programa para e diz que o item não está no filtro do barramento.
> Coloque o item no filtro com o Only antes de ajustar o Keep ou o Max só dele.

> [!PROBLEM] O programa para e diz que não há item, fluido ou gás com esse nome.
> Confira o nome do item. O de outro mod precisa do mod na frente.

> [!PROBLEM] O programa para e diz que o número não é uma hora do dia.
> Use horas de 0 a 23.

> [!SEE] jsc:buses, jsc:programming_buses, jsc:bus_conditions, jsc:bus_filters_and_tags
