---
section: examples_network
order: 502
---
# Rede

Este exemplo lê a rede: quanto ela guarda, quais servidores têm um item e quais computadores estão nela. Ele também fica de olho em um estoque, pede trabalhos à rede e inicia um programa em outro computador. É um exemplo comprido, e quase todo programa que cuida de uma base é feito de algumas linhas dele.

A rede são todos os computadores e dispositivos ligados por cabo de dados a um mesmo Mainframe ([](jsc:what_a_network_is)). O exemplo lê ela pelo tipo Network da biblioteca, e pergunta ao Mainframe pelo tipo Mainframe.

## O programa

```sgs Network.sgs
using System.*;
using System.IO.*;
using System.Collections.*;
using System.Network.*;
using System.Operations.*;
using System.Execution.*;
namespace Corpus;
class NetworkCorpus {
    static void Main() {
        bool online = Network.Online;
        string current = Network.Current;
        long stored = Network.Capacity + Network.Used + Network.Total("minecraft:iron_ingot");
        List<string> types = Network.Types();
        Console.PrintLine("" + online + current + stored + types.Count);
        foreach (HoldingInfo holding in Network.Find("minecraft:iron_ingot")) {
            Console.PrintLine(holding.Server + holding.Quantity);
        }
        foreach (ServerInfo server in Network.Servers()) {
            Console.PrintLine(server.Name + server.Stored + server.Capacity);
        }
        Subscription any = Network.Watch("minecraft:iron_ingot", Told);
        Subscription below = Network.WatchBelow("minecraft:iron_ingot", 10, Told);
        Subscription above = Network.WatchAbove("minecraft:iron_ingot", 100, Told);
        Console.PrintLine("" + any.Id + any.Item + below.Id + above.Id);

        List<RemoteComputer> all = Network.Computers();
        Console.PrintLine("" + all.Count);
        RemoteComputer desk = Network.Computer("desk");
        List<string> args = new List<string>();
        if (desk != null) {
            Console.PrintLine(desk.Host + desk.Name + desk.Type + desk.Os + desk.Online);
            Process one = desk.Start("C:\\tool.asm");
            Process two = desk.Start("C:\\tool.asm", args);
            Process three = desk.Start("C:\\tool.asm", args, "low");
            List<string> shell = desk.Shell("dir");
            bool sent = desk.Send(one.Id, "hi");
            List<Process> processes = desk.Processes();
            Console.PrintLine("" + two.Id + three.Id + shell.Count + sent + processes.Count);
        }

        IqlResult result = Iql.Run("QUERY items");
        List<Map<string, object>> rows = Iql.Query("QUERY items");
        IqlResult exec = Iql.Exec("restock");
        IqlResult execWith = Iql.Exec("restock", args);
        Console.PrintLine("" + result.Ok + result.Message + result.Rows.Count + rows.Count);
        Console.PrintLine("" + exec.Ok + execWith.Ok);
        if (File.Exists("C:\\job.iql")) {
            IqlResult file = Iql.RunFile("C:\\job.iql");
            Console.PrintLine("" + file.Ok);
        }

        bool mainframe = Mainframe.Online;
        int peak = Mainframe.PeakToday;
        WorkStat stat = Mainframe.Stats("SELECT");
        List<WorkStat> work = Mainframe.Work();
        Console.PrintLine("" + mainframe + peak + stat.Type + stat.Count + stat.AverageWait + stat.AverageRun);
        Console.PrintLine("" + stat.ShortfallPercent + stat.Moved + work.Count);

        AskResult pulled = Operations.Pull("minecraft:oak_log", 64);
        AskResult pushed = Operations.Push("minecraft:oak_log", 64);
        AskResult crafted = Operations.Craft("minecraft:stick", 4);
        AskResult cancelled = Operations.Cancel("op-1");
        AskResult raised = Operations.Reprioritise("op-1", "HIGH");
        Console.PrintLine("" + pulled.Ok + pulled.Message + pushed.Ok + crafted.Ok + cancelled.Ok + raised.Ok);
        OperationInfo info = Operations.Get("op-1");
        if (info != null) {
            Console.PrintLine(info.Id + info.Type + info.Item + info.Moved + info.Requested);
            Console.PrintLine(info.Status + info.Priority);
        }
        List<OperationInfo> list = Operations.List();
        Console.PrintLine("" + list.Count);
    }

    static void Told(StockEvent told) {
        Console.PrintLine(told.Item + told.Total + told.Previous);
    }
}
```

Ele precisa de um computador em uma rede com o Mainframe ligado, e trabalha de verdade nela: pede para a rede trazer 64 troncos de carvalho para o armazenamento deste computador e levar de volta, e para craftar 4 gravetos. A parte do outro computador só roda se houver um chamado desk na rede, e nele ela inicia o C:\tool.asm, que precisa estar lá. Já o arquivo job.iql só é usado se existir.

Leia as linhas que aparecem com o programa ao lado, porque cada uma junta vários valores. A primeira tem true, o id curto da rede e depois os números dela, tudo grudado.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `Network.Online` | Diz se este computador está em uma rede. |
| `Network.Capacity, Used, Total(...)` | Quanto cabe na rede, quanto ela tem guardado, e quanto tem de um item. |
| `Network.Types()` | Os nomes dos itens que a rede tem. |
| `Network.Find(...)` | Cada servidor que tem o item, com a quantidade. |
| `Network.Servers()` | Cada servidor, com o nome, o que ele guarda e a capacidade. |
| `Network.Watch, WatchBelow, WatchAbove` | Pedem um aviso quando um estoque muda, quando cai até um número, ou quando sobe até ele. |
| `Network.Computers()` | Lista os outros computadores da rede. |
| `Network.Computer(...)` | Procura um computador da rede pelo nome, ou devolve null. |
| `desk.Start(...)` | Inicia um programa naquele computador: sozinho, com argumentos, ou com argumentos e uma prioridade. |
| `desk.Shell(...)` | Roda uma linha no prompt daquele computador, e devolve o que ela mostrou. |
| `desk.Send(...)` | Manda um texto para um dos processos dele. |
| `desk.Processes()` | Lista os processos dele. |
| `Iql.Run(...)` | Roda um comando da linguagem de consulta da rede (IQL). Se o comando for recusado, o programa não para: o Ok vem false, e o Message diz por quê. |
| `Iql.Query(...)` | Roda uma consulta e devolve as linhas dela. Se a consulta for recusada, o programa para. |
| `Iql.Exec(...)` | Roda um procedimento pelo nome, com ou sem uma list de argumentos. Se não existe um chamado restock, o Ok vem false. |
| `Iql.RunFile(...)` | Roda cada comando de um arquivo. |
| `Mainframe.Online, PeakToday` | Se o Mainframe está ligado, e o máximo de Operações que ele rodou ao mesmo tempo hoje. |
| `Mainframe.Stats(...), Work()` | O trabalho de um tipo na última hora, aqui o SELECT, e o trabalho de todos os tipos. |
| `Operations.Pull, Push, Craft` | Pedem à rede um trabalho de cada tipo. Cada um responde com um Ok e um Message. |
| `Operations.Cancel, Reprioritise` | Cancelam um trabalho, ou mudam a prioridade dele, pelo id. |
| `Operations.Get, List()` | Leem um trabalho, ou todos os que estão rodando. |

Nenhum trabalho se chama op-1, então aqui o Cancel e o Reprioritise respondem false, e o Get devolve null. No seu programa, coloque ali o Id de um trabalho que o List devolveu.

Vigiar é melhor do que ficar perguntando. O manipulador Told é chamado quando o estoque muda, então o programa não precisa perguntar a cada tick. Ele mostra o item, o total e quanto havia antes da mudança. Só que este programa acaba junto com o Main, antes de qualquer coisa mudar, então ele nunca escuta nada: um programa que vigia precisa continuar rodando ([](jsc:network_watches)).

> [!DEFINE] Estoque de um servidor
> Quanto de um item um servidor tem, com a quantidade.

> [!DEFINE] Subscription
> Um pedido para a rede chamar um manipulador quando um estoque mudar.

> [!DEFINE] Pedido
> Algo que o programa pede à rede. Ela responde se aceitou, e por que não, sem parar o programa.

> [!DEFINE] IQL
> A linguagem de consulta da rede: comandos curtos, escritos como texto, que leem ou mudam a rede.

## Se algo der errado

> [!PROBLEM] O programa para com "este computador não está em uma rede".
> Ligue o computador à rede com um cabo de dados até um Mainframe ([](jsc:first_network)), e confira o Network.Online antes das outras chamadas.

> [!PROBLEM] Uma consulta é recusada, e o programa para com uma mensagem da rede.
> Leia a mensagem, ou use o Iql.Run, que não para quando o comando é recusado.

> [!PROBLEM] O Get devolve null para um trabalho que já terminou.
> Teste se a resposta não é null antes de ler os campos dela, como faz o exemplo.

> [!PROBLEM] Ele para na hora de iniciar um programa no outro computador.
> O C:\tool.asm não está lá, o outro computador está desligado, ou ele não aceita programas dos outros. A mensagem diz qual dos três.

> [!SEE] jsc:iql, jsc:mainframes, jsc:sigma_library
