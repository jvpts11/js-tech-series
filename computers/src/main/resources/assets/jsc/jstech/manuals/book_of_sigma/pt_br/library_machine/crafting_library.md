---
section: library_machine
order: 451
---
# Interfaces e roteadores de crafting em um programa

A Interface de Crafting é a peça do cabo de crafting que guarda os padrões de uma máquina e coloca os ingredientes dentro dela ([](jsc:crafting_interfaces)). O Roteador de Entrada de Crafting fica no cabo dessa interface, e leva para uma face da máquina as entradas que o filtro dele aceita ([](jsc:input_routers_and_receiving_buses)). Um programa ajusta os dois como a janela deles ajusta: pode pausar uma máquina enquanto você conserta ela, por exemplo, ou deixar outra pegar vários jobs de uma vez.

O CraftInterface e o CraftRouter chegaram na versão 2, e existem tanto no Sigma quanto no Sigma#. No Sigma#, eles ficam em System.Network. Um programa acha cada um pelo nome que está na janela dele, nos cabos de crafting dos Computadores de Crafting da rede do seu computador. Os nomes antigos fazem a mesma coisa: craftInterface("Kiln A") e craftRouter("North").

```sgs Kiln.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class Kiln
{
    static void Main()
    {
        CraftInterface kiln = CraftInterface.Named("Kiln A");
        if (kiln == null)
        {
            Console.PrintLine("No interface is called Kiln A");
            return;
        }
        kiln.Exclusive(false).MaxJobs(4).Resume();
        Console.PrintLine(kiln.Name + " takes up to 4 jobs");
    }
}
```

A {{table}} mostra os membros do CraftInterface:

Table: Os membros do CraftInterface

| Membro | O que faz |
| --- | --- |
| `CraftInterface.Named(name)` | A interface com esse nome, ou null se não há nenhuma. |
| `CraftInterface.Name` | O nome da interface. |
| `CraftInterface.Exclusive(yes or no)` | Uma receita por vez (sim), ou várias ao mesmo tempo (não). |
| `CraftInterface.MaxJobs(number)` | Quantos jobs a interface pega ao mesmo tempo, no máximo 64. Com 0, ela pega quantos a máquina aceitar. |
| `CraftInterface.Pause()` | A interface não pega mais nenhum job novo. |
| `CraftInterface.Resume()` | A interface volta a pegar jobs. |
| `CraftInterface.Route(pattern, input, router)` | Manda uma entrada de um padrão por um roteador do cabo da própria interface. Com null no lugar do roteador, quem decide volta a ser o filtro dos roteadores. |

No Route, o padrão vai com o nome que a janela da interface mostra, e a entrada vai com o id do item, como em kiln.Route("Coarse dirt", "gravel", craftRouter("North")).

Já um CraftRouter tem estes membros:

Table: Os membros do CraftRouter

| Membro | O que faz |
| --- | --- |
| `CraftRouter.Named(name)` | O roteador com esse nome, ou null se não há nenhum. |
| `CraftRouter.Name` | O nome do roteador. |
| `CraftRouter.Only(items)` | O roteador só aceita os itens da lista. |
| `CraftRouter.AllBut(items)` | O roteador aceita tudo, menos os itens da lista. |
| `CraftRouter.Tag(tags)` | Coloca tags de itens no filtro, como em um barramento. O roteador recusa, porque ele não tem tags. |
| `CraftRouter.Any()` | Limpa o filtro, e aí o roteador aceita qualquer coisa. |
| `CraftRouter.Fuzzy(yes or no)` | Liga a busca aproximada, como em um barramento. O roteador recusa, porque ele não tem essa busca. |

Achar uma peça custa 10 instruções, e cada ajuste também. Cada ajuste devolve a própria peça, então dá para emendar um no outro. Se um deles for recusado, o programa para e diz o motivo. E, na janela da peça, cada ajuste mostra o programa que fez ele: o nome da classe em que o programa começa, ou Sigma se ele não tem uma.

Para pedir um craft à rede, o caminho é outro: use o Operations.Craft ([](jsc:operations_library)).

## Se algo der errado

> [!PROBLEM] O CraftInterface.Named ou o CraftRouter.Named devolve null.
> Dê um nome à peça na janela dela, e confira se o cabo de crafting dela chega a um Computador de Crafting da sua rede.

> [!PROBLEM] O programa para e diz que não há nenhuma Interface de Crafting com esse nome nesta rede.
> A interface saiu de lá, ou agora tem outro nome. Confira o nome na janela dela.

> [!PROBLEM] O programa para e diz que não há nenhum Roteador de Entrada de Crafting com esse nome nesta rede.
> O roteador saiu de lá, ou agora tem outro nome. Confira o nome na janela dele.

> [!PROBLEM] O programa para e diz que a interface não tem nenhum padrão com esse nome.
> Confira o nome do padrão na janela da interface.

> [!PROBLEM] O programa para e diz que essa não é uma entrada do padrão.
> Use o id de uma das entradas do padrão, como gravel, com o mod na frente se for de outro mod.

> [!PROBLEM] O programa para e diz que não há nenhum roteador com esse nome no cabo da interface.
> Use um roteador que esteja no mesmo cabo que a interface.

> [!PROBLEM] O programa para e diz que o roteador não pode ser ajustado assim.
> As tags e a busca aproximada são ajustes dos barramentos mais novos, e o roteador não tem nenhum dos dois. Liste os itens pelo nome, com o Only ou o AllBut.

> [!SEE] jsc:crafting_interfaces, jsc:input_routers_and_receiving_buses, jsc:pattern_encoders, jsc:asking_for_a_craft
