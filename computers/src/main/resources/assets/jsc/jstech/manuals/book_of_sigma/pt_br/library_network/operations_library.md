---
section: library_network
order: 449
---
# Operações em um programa

Uma Operação ([](jsc:what_operations_are)) é um trabalho que a rede faz. O SELECT traz um item da rede para esta máquina, o INSERT leva itens no sentido contrário, e o CRAFT pede para a rede craftar um item. O Operations é o tipo que o seu programa usa para pedir esses trabalhos, e para ver os que estão em andamento. Com ele, um programa pode craftar sozinho o que está acabando, ou esvaziar um computador para a rede.

O Operations fica em System.Operations, e só existe no Sigma#. O computador precisa estar em uma rede com um Mainframe ligado ([](jsc:first_network)). Fora de uma rede, qualquer chamada para o programa, então, na dúvida, confira o Network.Online antes. Já qualquer outra recusa não para nada: o Ok vem falso, e a mensagem diz o motivo. Os tipos de Operação estão em [](jsc:operations_catalogue).

```sgs Torches.sgs
using System.*;
using System.IO.*;
using System.Network.*;
using System.Operations.*;
using System.Execution.*;

namespace Garage;

class Torches : IScript
{
    public void OnInit()
    {
        if (!Network.Online)
        {
            Console.PrintLine("This computer is on no network");
            Program.Exit(1);
            return;
        }
        AskResult asked = Operations.Craft("torch", 64);
        if (!asked.Ok)
        {
            Console.PrintLine(asked.Message);
            Program.Exit(1);
            return;
        }
        Operations.OnSettled(asked.Id, Done);
    }

    void Done(OperationInfo operation)
    {
        Console.PrintLine("Torches: " + operation.Status + ", " + operation.Moved);
        Program.Exit(0);
    }

    public void OnTick() { }

    public void OnDestroy() { }
}
```

Este programa pede 64 tochas, espera o craft acabar sem gastar nada, mostra como terminou e para. O que um craft faz fica guardado na rede: para trazer para este computador, use o Pull.

Um item se escreve como nos comandos do jogo: iron_ingot para os do próprio Minecraft, e com o mod na frente para os outros, como mymod:steel_ingot. Estas chamadas também aceitam o nome em inglês que o jogo mostra, como "Iron Ingot".

A {{table}} mostra os membros do Operations.

Table: Os membros do Operations

| Membro | O que faz |
| --- | --- |
| `Operations.Pull(item, amount)` | Pede para a rede trazer o item para o armazenamento desta máquina (SELECT). |
| `Operations.Push(item, amount)` | Leva itens do armazenamento desta máquina para a rede (INSERT). |
| `Operations.Craft(item, amount)` | Pede para a rede craftar o item (CRAFT). |
| `Operations.Cancel(id)` | Cancela a Operação com esse id. |
| `Operations.Reprioritise(id, priority)` | Muda a prioridade da Operação. |
| `Operations.Update(item, action, amount)` | Pede um UPDATE com essa ação, como SMELT. Chegou na versão 2. |
| `Operations.Get(id)` | O OperationInfo da Operação com esse id, ou null se ela não está mais em andamento. |
| `Operations.List()` | Todas as Operações em andamento, em uma lista de OperationInfo. |
| `Operations.OnSettled(handler)` | Chama o manipulador com o OperationInfo de cada Operação da rede que termina. Chegou na versão 3. |
| `Operations.OnSettled(id, handler)` | Chama o manipulador uma vez, quando a Operação com esse id termina. Chegou na versão 3. |
| `Operations.Sample(item, amount, path)` | Leva essa quantidade do item para um dataset nesse caminho (SAMPLE); os itens são gastos. Chegou na versão 3. |
| `Operations.Train(model, dataset)` | Ensina o dataset ao modelo que está nesse caminho, no treinador mais rápido da rede (TRAIN). Chegou na versão 3. |
| `Operations.Infer(item, amount)` | Gera essa quantidade do item com um modelo carregado (INFER). Chegou na versão 3. |
| `Operations.Load(model, machine)` | Carrega o modelo na memória da máquina com esse nome (LOAD). Chegou na versão 3. |
| `Operations.Unload(model, machine)` | Tira o modelo da memória dessa máquina (UNLOAD). Chegou na versão 3. |
| `Operations.Send(network, item, amount)` | Manda essa quantidade do item para a rede federada (SEND). Chegou na versão 3. |
| `Operations.Receive(network, item, amount)` | Pede essa quantidade do item à rede federada (RECEIVE); com o nome da rede vazio, vale a primeira que tiver. Chegou na versão 3. |
| `Operations.Lock(item, amount, name)` | Reserva essa quantidade do item, com esse nome, ou sem nome se ele vier vazio (LOCK). Chegou na versão 3. |
| `Operations.Unlock(name)` | Solta a reserva com esse nome, ou todas as reservas de um item (UNLOCK). Chegou na versão 3. |
| `Operations.Pause(id)` | Pausa a Operação com esse id. Chegou na versão 3. |
| `Operations.Resume(id)` | Faz uma Operação pausada continuar. Chegou na versão 3. |
| `Operations.Retry(id)` | Roda de novo uma Operação que não terminou inteira (RETRY). Chegou na versão 3. |
| `Operations.Compose(statement)` | Pede uma Operação composta, escrita como no IQL, como "LOCK FETCH CRAFT 64 torch". Chegou na versão 3. |

O Get devolve um OperationInfo, o List devolve uma lista deles, e o OnSettled não devolve nada. Todos os outros devolvem um AskResult. Um pedido custa 200 instruções. O Get custa 50, e o List custa o mesmo e mais uma por linha ([](jsc:call_costs)).

Uma quantidade 0 quer dizer tudo o que houver, menos no Update, no Sample e no Infer, que precisam de um número de verdade. O id é o curto, que o AskResult.Id devolve e que toda lista mostra. O Update usa uma placa de uso pessoal deste computador ([](jsc:workshop)), e a ação se escreve como no IQL, depois do SET, como em "ENCHANT OFFER 2". Os cinco da IA precisam de modelos e de máquinas próprias ([](jsc:ai_statements)). E Send, Receive, Lock e Compose estão explicados nas páginas das instruções deles: [](jsc:send_receive), [](jsc:lock_unlock) e [](jsc:composed_operations).

## O que há em cada resposta

Table: Os records do Operations

| Record | Campos | O que há em cada campo |
| --- | --- | --- |
| `AskResult` | `AskResult.Ok, AskResult.Message` | Ok: verdadeiro se a rede aceitou o pedido. Message: a resposta da rede, em inglês. |
| `OperationInfo` | `OperationInfo.Id, OperationInfo.Type, OperationInfo.Item, OperationInfo.Moved, OperationInfo.Requested, OperationInfo.Status, OperationInfo.Priority, OperationInfo.Cause, OperationInfo.Waited, OperationInfo.Ran, OperationInfo.Settled, OperationInfo.By` | Id: o id para usar nas outras chamadas. Type: o verbo dela, como select ou craft. Item: o nome do item, como o jogo mostra. Moved e Requested: quanto já foi, e quanto foi pedido. Status: uma das palavras da tabela abaixo. Priority: low, med-, med, med+ ou high. Cause: por que faltou alguma coisa ou por que ela está parada, vazio se não há motivo. Waited e Ran: quantos ticks ela passou esperando e rodando. Settled: o tick do jogo em que ela terminou, ou -1 enquanto não termina. By: quem pediu. Os cinco últimos chegaram na versão 3. |
| `AskResult` | `AskResult.Id` | O id curto da Operação que o pedido começou, que o Operations.OnSettled pode esperar. Vazio se nenhuma começou. Chegou na versão 3. |

O Ok só diz que a rede aceitou o trabalho, e não que ele acabou. Para saber isso, espere a Operação terminar, como o programa lá de cima faz.

A {{table}} mostra o que o Status pode dizer.

Table: As palavras do OperationInfo.Status

| Status | O que significa |
| --- | --- |
| `pending` | Está esperando na fila. |
| `running` | Está trabalhando. |
| `waiting` | Está esperando alguma coisa, como uma máquina ou um item a caminho. |
| `locked` | O que ela precisa está preso por outra Operação. |
| `done` | Moveu ou craftou tudo o que foi pedido. |
| `partial` | Terminou com menos do que foi pedido. O Cause diz por quê. |
| `failed` | Terminou sem nada. O Cause diz por quê. |
| `discarded` | Foi cancelada. |

As quatro primeiras são de Operações em andamento, e as quatro últimas, de Operações que já terminaram ([](jsc:operation_states)).

A prioridade de um pedido se escreve de um destes jeitos:

Table: As prioridades de uma Operação

| Nível | Como escrever |
| --- | --- |
| Baixa | `low` |
| Média baixa | `medium_low` |
| Média | `medium, ou normal` |
| Média alta | `medium_high` |
| Alta | `high` |

Não confunda com a prioridade de um programa, que é outra escala: low, medium, high ou idle ([](jsc:programs_and_processes)).

## As mensagens da rede

A mensagem de um AskResult vem sempre em inglês, em qualquer idioma do jogo.

Table: As mensagens de um AskResult

| Mensagem | O que significa |
| --- | --- |
| unknown item: <item> | Não existe item com esse nome. O item de outro mod precisa do mod na frente. |
| the network has no running Mainframe | Não há nenhum Mainframe ligado na rede. |
| Network Operations Service unavailable | Não há nenhum motor rodando no Mainframe, então ele não consegue planejar um craft ([](jsc:iql_engines_overview)). |
| this computer holds no <item> | Você pediu um push de um item que esta máquina não tem. |
| nothing to push | O push não tem nada para levar. |
| no pattern crafts <item> | Nenhum padrão faz esse item. |
| no operation <id> in flight (see 'ops') | Não há Operação em andamento com esse id, então não há o que cancelar. |
| no operation <id> is still running | A mesma coisa, no Reprioritise. |
| no such priority: <name> | Esse nome não é de nenhuma das prioridades acima. |

## Ser avisado quando uma Operação termina

O Operations.OnSettled avisa o seu programa quando uma Operação da rede termina, dando certo ou não: o Status dela diz done, partial, failed ou discarded. Se você passar um id, ele espera só essa Operação, e avisa uma vez. Pull, Push e Craft devolvem esse id em AskResult.Id, então dá para pedir um craft e ser avisado quando ele ficar pronto. Ficar ouvindo não custa nada, e os manipuladores continuam lá depois que o mundo é salvo.

Um manipulador só roda quando a thread principal do programa está livre, então faça isso em um programa residente, como o do exemplo ([](jsc:sigma_entry_points)).

## Mandar para uma rede federada

Um programa também pode mandar o que a rede guarda para uma rede federada com ela ([](jsc:wan_gateways)). O nome da outra rede é o que aparece na aba Federated do programa Rede. As duas chamadas pedem o mesmo que a instrução MOVE ... TO NETWORK do IQL, e devolvem um AskResult, só que sem id para esperar. Elas chegaram na versão 3. Se você quer saber como terminou, use o Operations.Send.

Table: Mandar para outra rede

| Membro | O que faz |
| --- | --- |
| `Network.SendTo(network, item, amount)` | Manda essa quantidade do item para a outra rede. |
| `Network.SendAllTo(network)` | Manda tudo o que a sua rede guarda para a outra. |

## Se algo der errado

> [!PROBLEM] O programa para e diz que este computador não está em uma rede.
> Confira o Network.Online antes.

> [!PROBLEM] O AskResult diz que nenhum padrão faz o item.
> Crie um padrão para ele no Estúdio de Patterns ([](jsc:pattern_studio)).

> [!PROBLEM] O AskResult diz que a rede não tem nenhum Mainframe ligado.
> Ligue um Mainframe na rede e peça de novo.

> [!PROBLEM] O Ok vem verdadeiro, mas nada chega.
> O trabalho só entrou na fila. Espere por ele com o OnSettled, e leia o Status e o Cause. Um disco cheio neste computador, ou uma rede sem espaço, faz ele terminar como partial ou failed: aumente o armazenamento, com um servidor de armazenamento, por exemplo ([](jsc:storage_servers)).

> [!PROBLEM] O Operations.Get devolve null.
> A Operação já terminou ou foi cancelada. Use o Operations.List para ver o que está rodando.

> [!PROBLEM] O programa fica pedindo o mesmo craft sem parar.
> O OnTick roda 20 vezes por segundo, então um pedido escrito nele é feito 20 vezes por segundo. Peça uma vez só, e só peça de novo depois que o OnSettled avisar que o primeiro acabou.

> [!SEE] jsc:what_operations_are, jsc:operations_catalogue, jsc:network_watches
