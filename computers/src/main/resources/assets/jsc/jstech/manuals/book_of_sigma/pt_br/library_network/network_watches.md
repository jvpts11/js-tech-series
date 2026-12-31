---
section: library_network
order: 445
---
# A rede: o que ela tem, e como ser avisado quando isso muda

A rede é o conjunto de computadores e dispositivos ligados por cabo de dados a um mesmo Mainframe, que é a máquina que toca as operações dela ([](jsc:what_a_network_is)). Um programa em uma máquina da rede pode perguntar o que há guardado nela, e pode pedir para ser avisado quando isso mudar. É assim que um programa fica de olho no seu armazenamento por você.

O Network fica em System.Network, e só existe no Sigma#. Um programa em Sigma lê o que a rede tem com o bus_items ([](jsc:sigma_c_text_memory)). E uma máquina fora de qualquer rede não consegue perguntar nada disso: lá só respondem o Network.Online e o Network.Current, e qualquer outra chamada para o programa.

```sgs IronWatch.sgs
using System.*;
using System.IO.*;
using System.Network.*;
using System.Execution.*;

namespace Garage;

class IronWatch : IScript
{
    Subscription low;

    public void OnInit()
    {
        if (!Network.Online)
        {
            Console.PrintLine("This computer is on no network");
            Program.Exit(1);
            return;
        }
        Console.PrintLine("Iron now: " + Network.Total("iron_ingot"));
        low = Network.WatchBelow("iron_ingot", 512, Low);
    }

    void Low(StockEvent told)
    {
        Console.PrintLine("Iron is down to " + told.Total);
    }

    public void OnTick() { }

    public void OnDestroy() { }
}
```

Este programa mostra quanto ferro a rede tem, e depois fica no ar, sem gastar nada, até o ferro cair para 512 ou menos. Ele é um programa residente ([](jsc:sigma_entry_points)), porque um manipulador só roda enquanto o programa está no ar e livre para rodar ele.

Um item se escreve como nos comandos do jogo: iron_ingot para os do próprio Minecraft, e com o mod na frente para os outros, como mymod:steel_ingot. Um nome que não é de item nenhum conta como 0.

A {{table}} mostra os membros do Network.

Table: Os membros do Network

| Membro | O que faz |
| --- | --- |
| `Network.Online` | Diz se a máquina está em uma rede. |
| `Network.Current` | O id curto da rede em que a máquina está, ou null se não está em nenhuma. |
| `Network.Capacity` | Quantos itens cabem no armazenamento da rede, em um número inteiro long. |
| `Network.Used` | Quantos itens há no armazenamento da rede, em um número inteiro long. |
| `Network.Total(item)` | Quantos desse item a rede inteira tem. |
| `Network.Types()` | Os nomes dos itens que a rede tem, em uma lista: em inglês, como o jogo mostra, por exemplo Iron Ingot. |
| `Network.Stock()` | Tudo o que a rede tem, em uma lista de StockInfo: cada um com o `StockInfo.Item`, com o mesmo nome que o Types dá, o `StockInfo.Amount`, e o `StockInfo.Id`, como minecraft:oak_log, que é o que uma imagem do item pede. No Sigma, o `bus_items` escreve isso em um array de um struct seu. |
| `Network.Find(item)` | Uma lista de HoldingInfo, um para cada servidor que tem o item. |
| `Network.Servers()` | Uma lista de ServerInfo, um para cada servidor. |
| `Network.Watch(item, handler)` | Chama o manipulador quando o total desse item na rede muda. Devolve uma Subscription. |
| `Network.WatchBelow(item, threshold, handler)` | Chama o manipulador quando o total cai até o limite, ou abaixo dele. Devolve uma Subscription. |
| `Network.WatchAbove(item, threshold, handler)` | Chama o manipulador quando o total sobe até o limite, ou acima dele. Devolve uma Subscription. |
| `Network.Computers()` | Uma lista dos outros computadores da rede, cada um em um RemoteComputer ([](jsc:remote_computers)). |
| `Network.Computer(name)` | O computador com esse nome, ou null se não há nenhum. |
| `Network.OnEvent(handler)` | Chama o manipulador com um NetworkEvent cada vez que algo é escrito no log de eventos da rede. Chegou na versão 3. |

Há mais dois, o Network.SendTo e o Network.SendAllTo, que mandam itens para uma rede federada ([](jsc:operations_library)). Online, Current e Computer custam 10 instruções, e qualquer outra leitura custa 50, mais uma por linha quando devolve uma lista. Já vigiar um item ou ouvir os eventos não custa nada, então isso sai muito mais barato do que perguntar o Total a cada tick.

## O que há em cada record

Table: Os records do Network

| Record | Campos | O que há em cada campo |
| --- | --- | --- |
| `HoldingInfo` | `HoldingInfo.Server, HoldingInfo.Quantity` | O nome de um servidor, e quanto do item ele tem. |
| `ServerInfo` | `ServerInfo.Name, ServerInfo.Stored, ServerInfo.Capacity` | O nome de um servidor, quantos itens ele tem, e quantos cabem nele. |
| `StockEvent` | `StockEvent.Item, StockEvent.Total, StockEvent.Previous` | O item, o total novo, e o total de antes da mudança. |
| `Subscription` | `Subscription.Id, Subscription.Item` | O número do aviso, e o item que ele vigia. |
| `NetworkEvent` | `NetworkEvent.Level, NetworkEvent.Machine, NetworkEvent.Text, NetworkEvent.Tick` | Se é grave (info, warn ou error), de qual máquina se trata, o que ela diz, e o tick em que foi escrita. |

## Avisos

Quem guarda um aviso é o seu programa, e não a máquina. Uma vez por tick, a máquina soma o total de tudo que está sendo vigiado, e os avisos que disparam rodam na ordem em que você criou cada um. Um programa vigia no máximo 64 coisas ao mesmo tempo, contando os arquivos ([](jsc:folders_library)).

Um aviso não dispara na primeira leitura. Se o programa já começa com o total baixo, ninguém avisa que ele caiu. O WatchBelow dispara uma vez, quando o total chega ao limite ou passa para baixo dele, depois de ter estado acima. Só que um total que já está parado bem no limite ainda não passou dele: com um WatchBelow de 8 em uma rede que tem 8, o aviso dispara quando alguém tirar um. E ele se arma de novo quando o total volta a subir, até o limite ou acima dele, para poder disparar outra vez. O WatchAbove funciona igual, ao contrário.

Para parar um aviso, descarte a Subscription que ele devolveu, como em dispose low; ([](jsc:sigma_dispose)). Guarde ela em um campo da sua classe, para ainda ter ela quando precisar. Os avisos continuam lá depois que o mundo é salvo e carregado de novo.

## Os eventos da rede

O Network.OnEvent avisa o seu programa de tudo que é escrito no log de eventos da rede, na mesma hora: um UPS que passou para a bateria, uma fonte de alimentação que está falhando, um conflito entre Mainframes. Só um manipulador ouve, então, se você chamar de novo com outro, ele fica no lugar do anterior. Ficar ouvindo não custa nada, o manipulador roda com os créditos do seu programa, e tudo isso também continua depois de um save. O seu programa também pode escrever no log ([](jsc:messaging_library)).

> [!DEFINE] Total da rede
> A soma de um item em todos os servidores da rede.

> [!DEFINE] Limite de um aviso
> O número em que você deixa o aviso. Ele dispara quando o total cruza esse número, e não enquanto fica por lá.

> [!DEFINE] Armar de novo
> Um aviso volta a poder disparar quando o total volta para o outro lado do limite.

## Se algo der errado

> [!PROBLEM] O programa para e diz que este computador não está em uma rede.
> Confira o Network.Online antes, e só chame o resto se ele disser que sim.

> [!PROBLEM] O Network.Current devolve null.
> A máquina não está em nenhuma rede. Leve um cabo de dados dela até a rede, ou conecte ela por wi-fi ([](jsc:first_network)).

> [!PROBLEM] O Network.Total devolve 0 para um item que a rede tem.
> Escreva o id do item, como iron_ingot, e não o nome que o jogo mostra. O item de outro mod precisa do mod na frente, como mymod:steel_ingot.

> [!PROBLEM] O Network.Computer devolve null.
> Nenhum computador da rede tem esse nome. Veja os nomes que o Network.Computers devolve.

> [!PROBLEM] Você criou um aviso e ele não dispara.
> Um aviso só dispara em uma mudança depois da primeira leitura, então espere o total mudar. E, em um programa de console, ele nunca dispara enquanto o Main está rodando: escreva um programa residente.

> [!PROBLEM] O programa para e diz que um programa vigia no máximo 64 coisas ao mesmo tempo.
> Descarte os avisos que você não precisa mais. E crie os avisos fora do OnTick, senão ele cria mais um a cada tick.

> [!SEE] jsc:operations_library, jsc:what_a_network_is, jsc:first_network, jsc:network_identity
