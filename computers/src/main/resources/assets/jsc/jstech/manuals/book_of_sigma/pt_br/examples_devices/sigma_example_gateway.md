---
section: examples_devices
order: 508
---
# Gateway

Um Gateway de Rede liga um dos seus computadores ao ComputerCraft, ou seja, aos computadores e periféricos de outro mod, pelos cabos que eles usam ([](jsc:network_gateway)). Este exemplo lê o Gateway, escreve em um monitor do ComputerCraft, liga e desliga um computador de lá e manda uma mensagem para ele.

Você precisa do mod CC: Tweaked e de um Gateway ligado ao computador em que o programa roda. As permissões que você ajusta no Gateway são para o outro lado: elas limitam o que os programas do ComputerCraft podem pedir à sua rede, e não seguram um programa seu ([](jsc:gateway_permissions)).

## O programa

```sgs Gateway.sgs
using System.*;
using System.IO.*;
using System.Collections.*;
using External.ComputerCraft.*;
namespace Corpus;
class GatewayCorpus {
    static void Main() {
        if (!Gateway.Online) {
            Console.PrintLine("no Gateway here");
            return;
        }
        List<string> names = Gateway.Names();
        bool chosen = Gateway.Select(names[0]);
        Console.PrintLine(Gateway.Current + names.Count + chosen);
        foreach (CcComputer computer in Gateway.Computers()) {
            Console.PrintLine("" + computer.Id + computer.Name + computer.Label + computer.Online);
        }
        string monitor = null;
        foreach (CcPeripheral device in Gateway.Peripherals()) {
            Console.PrintLine(device.Name + device.Type + device.Methods.Count);
            if (device.Type == "monitor") {
                monitor = device.Name;
            }
        }

        if (monitor != null) {
            object colour = Gateway.Call(monitor, "isColour");
            Gateway.Call(monitor, "clear");
            Gateway.Call(monitor, "setCursorPos", 1, 1);
            Gateway.Call(monitor, "write", "hello ");
            Gateway.Call(monitor, "blit", "Sigma", "55555", "fffff");
            Console.PrintLine("" + colour);
        }
        bool powered = Gateway.TurnOn(1) && Gateway.Reboot(1) && Gateway.Shutdown(1);
        bool sent = Gateway.Send(1, "hello");
        Gateway.OnMessage(Heard);
        Console.PrintLine("" + powered + sent);
    }

    static void Heard(GatewayMessage message) {
        Console.PrintLine("" + message.From + message.Text + message.Tick);
    }
}
```

Para ver tudo funcionando, coloque um monitor do ComputerCraft, com pelo menos dois blocos de largura, e um computador de lá no cabo do Gateway, cada um pelo próprio modem com fio, e com o modem ligado. O monitor passa a mostrar hello Sigma, com a segunda palavra em verde-limão. No programa, o computador é o de número 1, então troque pelo número que aparecer na lista. Sem nenhum Gateway, o programa só avisa e acaba.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `Gateway.Online` | Diz se o computador tem um Gateway funcionando. Se não tem, o programa acaba aqui, porque quase todas as outras chamadas parariam ele. |
| `Gateway.Names()` | Os nomes dos Gateways ligados ao computador. |
| `Gateway.Select(names[0])` | Escolhe o primeiro deles, e responde true. Sem o Select, as chamadas usam o primeiro de qualquer jeito. |
| `Gateway.Current` | O nome do Gateway escolhido. |
| `Gateway.Computers()` | Lista os computadores do ComputerCraft, cada um com o número, o nome, o rótulo e se está ligado. |
| `Gateway.Peripherals()` | Lista os periféricos, cada um com o nome, o tipo e os métodos. O programa guarda o nome de um monitor, se achar um. |
| `Gateway.Call(monitor, "isColour")` | Chama um método do periférico sem nenhum argumento, e guarda o que ele respondeu. |
| `Gateway.Call(monitor, "write", "hello ")` | Chama um método com um argumento, que escreve no monitor. |
| `Gateway.Call(monitor, "setCursorPos", 1, 1)` | Chama um método com dois argumentos. |
| `Gateway.Call(monitor, "blit", ...)` | Chama um método com três argumentos, que é o máximo: o texto, e as cores das letras e do fundo delas. |
| `Gateway.TurnOn(1), Reboot(1), Shutdown(1)` | Ligam, reiniciam e desligam o computador do ComputerCraft de número 1, e respondem true ou false. |
| `Gateway.Send(1, "hello")` | Manda o texto hello para o computador de número 1. |
| `Gateway.OnMessage(Heard)` | Diz que Heard é o método chamado a cada mensagem que chega. |
| `Heard(GatewayMessage message)` | Mostra o número de quem mandou, o texto e o tick em que a mensagem chegou. |

Cada periférico tem os próprios métodos, e quem lista eles é a documentação do mod dele. Já ouvir é outra história: este programa acaba junto com o Main, então o Heard nunca chega a ser chamado. Um programa que escuta precisa continuar rodando, por isso ele é um script ([](jsc:sigma_entry_points)).

> [!DEFINE] ComputerCraft
> Outro mod, com computadores e periféricos próprios, que um Gateway alcança.

> [!DEFINE] Periférico
> Um dispositivo de um computador, que ele controla por meio dos métodos dele.

> [!DEFINE] Teto de prioridade
> A maior prioridade que um programa do ComputerCraft pode dar ao trabalho que pede à sua rede por um Gateway.

## Se algo der errado

> [!PROBLEM] O programa mostra "no Gateway here".
> Ligue um Gateway de Rede a este computador com um Cabo Periférico, ou encoste ele no computador.

> [!PROBLEM] O nome passado para o Select não é de nenhum Gateway, e o programa para com "este computador não tem um Gateway chamado east".
> Use um dos nomes que o Names devolve.

> [!PROBLEM] Um Call para o programa com uma mensagem.
> Não tem esse periférico no cabo, ele não tem esse método, ou o método recusou o que você passou. Confira os nomes e os métodos que o Peripherals devolve.

> [!PROBLEM] O ComputerCraft não está instalado, então o Gateway não tem o lado dele, e o programa para.
> Instale o CC: Tweaked, porque o Gateway só funciona com ele.

> [!SEE] jsc:network_gateway, jsc:gateway_permissions, jsc:sigma_library
