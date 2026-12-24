---
section: examples_network
order: 504
---
# Crafting

Crafting é o trabalho da rede de fazer itens a partir de padrões. A Interface de Crafting guarda os padrões de uma máquina e coloca os ingredientes nela, e o Roteador de Entrada de Crafting leva um ingrediente para uma das faces da máquina. Este exemplo ajusta duas interfaces e dois roteadores, como as janelas deles fazem, e depois pede para a rede fundir ferro bruto.

A linguagem da própria rede, a IQL, também faz tudo isso ([](jsc:iql)). Aqui você não precisa dela, porque o programa só usa chamadas da biblioteca.

Padrões e jobs estão explicados em [](jsc:how_autocrafting_works), as interfaces em [](jsc:crafting_interfaces), e os roteadores em [](jsc:input_routers_and_receiving_buses).

## O programa

```sgs Crafting.sgs
using System.*;
using System.IO.*;
using System.Network.*;
using System.Operations.*;
namespace Corpus;
class CraftingCorpus {
    static void Main() {
        CraftInterface kiln = craftInterface("Kiln");
        if (kiln != null) {
            kiln.Pause();
            kiln.Exclusive(true).MaxJobs(4);
            kiln.Resume();
            Console.PrintLine(kiln.Name + " is set");
        }
        CraftRouter north = craftRouter("North");
        if (north != null) {
            north.Only("gravel, sand");
            Console.PrintLine(north.Name + " takes gravel and sand");
        }
        CraftInterface mixer = CraftInterface.Named("Mixer");
        CraftRouter west = CraftRouter.Named("West");
        if (mixer != null && west != null) {
            west.Any();
            mixer.Route("Coarse dirt", "gravel", west);
            mixer.Route("Coarse dirt", "dirt", null);
            Console.PrintLine(mixer.Name + " sends its gravel to " + west.Name);
        }
        AskResult smelted = Operations.Update("minecraft:raw_iron", "SMELT", 8);
        Console.PrintLine(smelted.Message);
    }
}
```

Ele pula as peças que não acha. Para ver ele funcionando, dê o nome Kiln a uma Interface de Crafting, na janela dela, no cabo de crafting de um Computador de Crafting da sua rede, e rode o programa: a janela da interface passa a mostrar uma receita por vez, e no máximo 4 jobs. A parte do Mixer precisa de um padrão chamado Coarse dirt naquela interface, e do roteador West no cabo da própria interface.

As duas últimas linhas fundem ferro bruto que está no armazenamento da rede. Para isso, o computador precisa ser um Computador Pessoal com uma Placa de Fornalha, e você precisa estar lá ([](jsc:workshop)). Em qualquer outro, a linha que aparece diz por que não deu certo.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `craftInterface("Kiln")` | Procura a interface de crafting pelo nome que está na janela dela, ou devolve null se nenhuma tem esse nome. |
| `Pause()` | A interface não pega nenhum job novo. |
| `Exclusive(true), MaxJobs(4)` | A interface trabalha em uma receita por vez, e pega no máximo quatro jobs. Com MaxJobs(0), ela pega quantos vierem. |
| `Resume()` | A interface volta a pegar jobs. |
| `craftRouter("North")` | Procura um roteador pelo nome, do mesmo jeito. |
| `north.Only("gravel, sand")` | O roteador só aceita os itens da lista. O AllBut aceita tudo, menos os da lista. |
| `CraftInterface.Named, CraftRouter.Named` | Procuram a interface Mixer e o roteador West pelo nome. |
| `west.Any()` | Limpa o filtro do roteador, que passa a aceitar qualquer coisa. |
| `Route("Coarse dirt", "gravel", west)` | Manda o cascalho do padrão Coarse dirt pelo roteador West. |
| `Route("Coarse dirt", "dirt", null)` | Deixa a terra por conta dos filtros dos roteadores, porque nenhum roteador foi dito. |
| `Operations.Update(...)` | Pede para fundir oito ferros brutos do armazenamento da rede, e devolve uma resposta com Ok e Message. |
| `Console.PrintLine(...)` | Mostra a mensagem dessa resposta. |

> [!DEFINE] Padrão
> A descrição guardada de um item que a rede sabe fazer, e dos itens de que ela precisa para isso.

> [!DEFINE] Job
> Uma tarefa de crafting que a rede faz, como fazer um item.

> [!DEFINE] Roteador
> Uma peça com um filtro, que leva um ingrediente de um padrão para uma face da máquina.

## Se algo der errado

> [!PROBLEM] Um nome não dá em nada: nenhuma interface nem roteador tem esse nome, e o valor vem null.
> Use o nome que aparece na janela da peça, confira se o cabo de crafting dela chega a um Computador de Crafting, e teste se o valor não é null antes de usar.

> [!PROBLEM] O Operations.Update roda em um computador sem rede, e o programa para com "este computador não está em uma rede".
> Rode o programa em um computador que esteja em uma rede.

> [!PROBLEM] O programa para em um Route.
> A interface não tem um padrão com esse nome, o padrão não tem esse ingrediente, ou o roteador não está no cabo da própria interface. A mensagem diz qual dos três.

> [!PROBLEM] Um ajuste é recusado, e o programa para com a mensagem da interface ou do roteador.
> A peça não tem esse ajuste. Um roteador, por exemplo, não tem tags nem busca aproximada, então ele recusa o Tag e o Fuzzy.

> [!SEE] jsc:iql, jsc:how_autocrafting_works, jsc:sigma_library
