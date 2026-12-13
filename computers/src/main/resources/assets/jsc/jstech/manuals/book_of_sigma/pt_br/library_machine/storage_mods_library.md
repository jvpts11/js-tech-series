---
section: library_machine
order: 456
---
# AE2 e Refined Storage a partir de um programa

Quando um bloco de interface liga a sua rede ao sistema ME do Applied Energistics 2 ou a uma rede do Refined Storage, o seu programa alcança essa rede também: o que ela guarda, mover itens entre ela e a sua, e pedir que ela fabrique. Os blocos de interface são explicados em [](jsc:ae2_and_refined_storage).

MeNetwork fica no namespace External.AE2 e RsNetwork em External.RefinedStorage, então um arquivo que os usa começa com `using External.AE2.*;` ou `using External.RefinedStorage.*;`. `MeNetwork.Present` e `RsNetwork.Present` dizem se o mod está instalado neste mundo.

Os programas chamam o bloco de interface de Network Bridge. A Interface Computacional ME e a Interface Computacional Refined são, as duas, a Network Bridge: a primeira liga a sua rede à do AE2, a segunda à do Refined Storage. `MeNetwork.Nearest()` e `RsNetwork.Nearest()` acham a mais próxima desta máquina.

Para obter algo que só o outro mod faz, chame `MeNetwork.Craft(item, count)` ou `RsNetwork.Craft(item, count)`. O outro mod o faz, e o que ele faz chega à sua rede, como chega num pedido que você mesmo faz. O CraftJob ou RsCraftJob que a chamada devolve diz até onde o craft chegou.

A {{table}} mostra os membros de MeNetwork:

Table: Membros de MeNetwork

| Membro | O que faz |
| --- | --- |
| `MeNetwork.Nearest()` | O sistema ME que a interface mais próxima desta máquina liga à rede dela, ou null quando nenhuma liga. |
| `MeNetwork.Count(item)` | Quantos desse item ele guarda. |
| `MeNetwork.Items()` | Tudo o que ele guarda, como uma lista de MeStack: cada um com o seu Item e a sua Amount. |
| `MeNetwork.Craft(item, count)` | Pede que ele fabrique essa quantidade do item. O que ele faz vem para a sua rede. Devolve um CraftJob, ou null quando não conseguiu pedir. |
| `MeNetwork.Insert(item, count)` | Move essa quantidade do item da sua rede para ele, e devolve quantos foram. |
| `MeNetwork.Extract(item, count)` | Move essa quantidade do item dele para a sua rede, e devolve quantos vieram. |
| `MeNetwork.Energy` | A energia que ele tem guardada, na unidade do AE2. |
| `MeNetwork.CraftingCpus()` | Os processadores de fabricação dele, como uma lista de MeCpu: cada um com o seu Name, se está Busy, e os seus Bytes. |
| `MeStack.Item`, `MeStack.Amount` | Um tipo de item que o sistema ME guarda, e quantos. |
| `MeCpu.Name`, `MeCpu.Busy`, `MeCpu.Bytes` | O nome de um processador de fabricação, se ele está fabricando agora, e o seu armazenamento em bytes. |

O CraftJob que você recebe acompanha o craft por estes membros:

Table: Membros de CraftJob

| Membro | O que faz |
| --- | --- |
| `CraftJob.Id` | O número pelo qual a máquina acompanha a fabricação. |
| `CraftJob.Item`, `CraftJob.Amount` | O que foi pedido, e quantos. |
| `CraftJob.Done` | Se a fabricação acabou: tudo feito, recusado ou cancelado. |
| `CraftJob.Brought` | Quantos já chegaram à sua rede. |
| `CraftJob.Failure` | Por que a fabricação parou antes do fim, ou texto vazio enquanto segue ou depois que terminou. |

RsNetwork tem os mesmos membros de MeNetwork, com RsStack e RsCraftJob, mas sem CraftingCpus: o Refined Storage não guarda processadores de fabricação à parte ({{table}}).

Table: Membros de RsNetwork

| Membro | O que faz |
| --- | --- |
| `RsNetwork.Nearest()` | A rede do Refined Storage que a interface mais próxima desta máquina liga à rede dela, ou null. |
| `RsNetwork.Count(item)`, `RsNetwork.Items()` | Quantos desse item ela guarda, e tudo o que ela guarda como uma lista de RsStack. |
| `RsNetwork.Craft(item, count)` | Pede que ela fabrique essa quantidade do item, devolvendo um RsCraftJob, ou null. |
| `RsNetwork.Insert(item, count)`, `RsNetwork.Extract(item, count)` | Move itens da sua rede para ela, e de volta. |
| `RsNetwork.Energy` | A energia que ela tem guardada, na unidade do Refined Storage. |
| `RsStack.Item`, `RsStack.Amount` | Um tipo de item que ela guarda, e quantos. |
| `RsCraftJob.Id`, `RsCraftJob.Item`, `RsCraftJob.Amount` | O número da fabricação, o que foi pedido e quantos. |
| `RsCraftJob.Done`, `RsCraftJob.Brought`, `RsCraftJob.Failure` | Se acabou, quantos já vieram, e por que parou antes do fim. |

Um item é nomeado pelo seu id, como iron_ingot ou minecraft:iron_ingot. Uma máquina acompanha até 64 fabricações de uma vez; passando disso, a mais antiga é esquecida.

## Se algo der errado

> [!PROBLEM] O programa para e diz que o mod não está instalado neste mundo.
> Pergunte `MeNetwork.Present` ou `RsNetwork.Present` primeiro, e deixe a rede de lado quando der false.

> [!PROBLEM] O programa para e diz que nenhuma Network Bridge liga a rede desta máquina ao mod.
> Coloque o bloco de interface encostado no cabo da outra rede, com o cabo da sua rede atrás dele.

> [!PROBLEM] O programa para e diz que o texto não nomeia nenhum item, fluido ou químico.
> Confira o id do item, como minecraft:torch.

> [!PROBLEM] O programa para e diz que a máquina não acompanha mais aquela fabricação.
> A máquina a esqueceu depois de 64 fabricações mais novas, ou a máquina foi reiniciada. Peça a fabricação de novo.

> [!SEE] jsc:ae2_and_refined_storage
