---
section: library_machine
order: 456
---
# AE2 e Refined Storage em um programa

Quando um bloco de interface junta a sua rede ao sistema ME do Applied Energistics 2, ou a uma rede do Refined Storage, o seu programa também alcança aquela rede: vê o que ela tem, move itens entre ela e a sua, e pede para ela craftar coisas. Os blocos são a Interface Computacional ME e a Interface Computacional Refined, explicados em [](jsc:ae2_and_refined_storage).

O MeNetwork fica no namespace External.AE2, e o RsNetwork, em External.RefinedStorage, então um arquivo que usa eles começa com `using External.AE2.*;` ou `using External.RefinedStorage.*;`. No Sigma, as linhas são use ae2; e use refined;. Os dois chegaram na versão 3. O `MeNetwork.Present` e o `RsNetwork.Present` dizem se o mod está instalado neste mundo. E um programa em um servidor de rack não alcança nenhum dos dois: rode ele em um computador.

```sgs Borrow.sgs
using System.*;
using System.IO.*;
using External.AE2.*;

namespace Garage;

class Borrow
{
    static void Main()
    {
        if (!MeNetwork.Present)
        {
            Console.PrintLine("Applied Energistics 2 is not here");
            return;
        }
        MeNetwork me = MeNetwork.Nearest();
        if (me == null)
        {
            Console.PrintLine("No interface joins an ME system to this network");
            return;
        }
        Console.PrintLine("Iron there: " + me.Count("iron_ingot"));
        int came = me.Extract("iron_ingot", 64);
        Console.PrintLine(came + " came to our network");
    }
}
```

As mensagens de um programa chamam o bloco de interface de Network Bridge. Tanto a Interface Computacional ME quanto a Interface Computacional Refined são essa Network Bridge: a primeira junta a sua rede à do AE2, e a segunda, à do Refined Storage. O `MeNetwork.Nearest()` e o `RsNetwork.Nearest()` acham a que está mais perto desta máquina.

Para conseguir algo que só o outro mod faz, chame `MeNetwork.Craft(item, count)` ou `RsNetwork.Craft(item, count)`. O outro mod faz, e o resultado vem para a sua rede, igual a um pedido feito por você. O CraftJob ou o RsCraftJob que a chamada devolve mostra em que pé está o craft.

A {{table}} mostra os membros do MeNetwork:

Table: Os membros do MeNetwork

| Membro | O que faz |
| --- | --- |
| `MeNetwork.Nearest()` | O sistema ME que a interface mais próxima desta máquina junta à rede dela, ou null se nenhuma junta. |
| `MeNetwork.Count(item)` | Quantos desse item ele tem. |
| `MeNetwork.Items()` | Tudo o que ele tem, em uma lista de MeStack: cada um com o Item e o Amount. |
| `MeNetwork.Craft(item, count)` | Pede para ele craftar essa quantidade do item, e o resultado vem para a sua rede. Devolve um CraftJob, ou null se não deu para pedir. |
| `MeNetwork.Insert(item, count)` | Leva essa quantidade do item da sua rede para ele, e devolve quantos foram. |
| `MeNetwork.Extract(item, count)` | Traz essa quantidade do item dele para a sua rede, e devolve quantos vieram. |
| `MeNetwork.Energy` | A energia que ele tem guardada, na unidade do AE2. |
| `MeNetwork.CraftingCpus()` | Os processadores de crafting dele, em uma lista de MeCpu: cada um com o Name, o Busy, que diz se está ocupado, e o Bytes. |
| `MeStack.Item`, `MeStack.Amount` | Um tipo de item que o sistema ME tem, e quantos são. |
| `MeCpu.Name`, `MeCpu.Busy`, `MeCpu.Bytes` | O nome de um processador de crafting, se ele está craftando agora, e o armazenamento dele em bytes. |

Você acompanha o craft pelo CraftJob, com estes membros:

Table: Os membros do CraftJob

| Membro | O que faz |
| --- | --- |
| `CraftJob.Id` | O número com que a máquina acompanha o craft. |
| `CraftJob.Item`, `CraftJob.Amount` | O que foi pedido, e quantos. |
| `CraftJob.Done` | Diz se o craft terminou: tudo feito, recusado ou cancelado. |
| `CraftJob.Brought` | Quantos já chegaram à sua rede. |
| `CraftJob.Failure` | Por que o craft parou antes do fim. É um texto vazio enquanto ele continua, ou se ele terminou bem. |

O RsNetwork tem os mesmos membros do MeNetwork, com RsStack e RsCraftJob no lugar dos outros. Só não tem o CraftingCpus, porque o Refined Storage não separa os processadores de crafting ({{table}}).

Table: Os membros do RsNetwork

| Membro | O que faz |
| --- | --- |
| `RsNetwork.Nearest()` | A rede do Refined Storage que a interface mais próxima desta máquina junta à rede dela, ou null. |
| `RsNetwork.Count(item)`, `RsNetwork.Items()` | Quantos desse item ela tem, e tudo o que ela tem, em uma lista de RsStack. |
| `RsNetwork.Craft(item, count)` | Pede para ela craftar essa quantidade do item, e devolve um RsCraftJob, ou null. |
| `RsNetwork.Insert(item, count)`, `RsNetwork.Extract(item, count)` | Leva itens da sua rede para ela, e traz de volta. |
| `RsNetwork.Energy` | A energia que ela tem guardada, na unidade do Refined Storage. |
| `RsStack.Item`, `RsStack.Amount` | Um tipo de item que ela tem, e quantos são. |
| `RsCraftJob.Id`, `RsCraftJob.Item`, `RsCraftJob.Amount` | O número do craft, o que foi pedido, e quantos. |
| `RsCraftJob.Done`, `RsCraftJob.Brought`, `RsCraftJob.Failure` | Se ele terminou, quantos já chegaram, e por que parou antes do fim. |

Um item vai com o id dele, como iron_ingot ou minecraft:iron_ingot. Uma máquina acompanha até 64 crafts ao mesmo tempo, e depois disso ela esquece o mais antigo.

Craft, Insert e Extract custam 100 instruções. Ler a outra rede custa 10, e ler um craft custa 5. Ninguém avisa o seu programa quando um craft termina, então olhe o Done de vez em quando, no OnTick ou depois de um Thread.Sleep.

## Se algo der errado

> [!PROBLEM] O programa para e diz que o mod não está instalado neste mundo.
> Pergunte antes ao `MeNetwork.Present` ou ao `RsNetwork.Present`, e não mexa na rede dele se for falso.

> [!PROBLEM] O programa para e diz que nenhuma Network Bridge liga a rede desta máquina ao mod.
> Coloque o bloco de interface encostado no cabo da outra rede, com o cabo da sua rede atrás dele.

> [!PROBLEM] O Insert ou o Extract devolve menos do que você pediu.
> A rede de onde ele tira não tinha mais, ou a outra não tinha espaço. O número que ele devolve é quantos foram de verdade.

> [!PROBLEM] O Craft devolve null.
> O outro mod não tem um padrão para esse item, ou não consegue aceitar o pedido agora. As telas de crafting dele dizem qual é o caso.

> [!PROBLEM] O programa para e diz que o texto não indica nenhum item, fluido ou químico.
> Confira o id do item, como minecraft:torch.

> [!PROBLEM] O programa para e diz que a máquina não acompanha mais esse craft.
> Ela esqueceu dele depois de 64 crafts mais novos, ou o mundo foi carregado de novo desde então. Peça o craft outra vez.

> [!SEE] jsc:ae2_and_refined_storage
