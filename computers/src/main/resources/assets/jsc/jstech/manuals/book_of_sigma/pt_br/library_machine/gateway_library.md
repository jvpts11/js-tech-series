---
section: library_machine
order: 454
---
# Gateways: conversar com computadores do ComputerCraft

Um Gateway de Rede liga um dos seus computadores à rede cabeada dos computadores do ComputerCraft ([](jsc:network_gateway)). Por ele, um programa consegue listar esses computadores e os periféricos deles, chamar um método de um periférico, ligar, desligar ou reiniciar um computador, e mandar mensagens. Então dá para o seu programa escrever em um monitor do ComputerCraft, por exemplo, ou avisar o computador de lá que está na hora de trabalhar.

Você precisa do mod CC: Tweaked, e de um Gateway ligado ao computador em que o programa roda. Um servidor em um rack não tem nenhum. O Gateway e os records dele ficam em External.ComputerCraft, então um arquivo que usa eles começa com `using External.ComputerCraft.*;`. O `ComputerCraft.Present` diz se o ComputerCraft está instalado neste mundo. No Sigma, a linha é use cc;.

```sgs Neighbours.sgs
using System.*;
using System.IO.*;
using External.ComputerCraft.*;

namespace Garage;

class Neighbours
{
    static void Main()
    {
        if (!Gateway.Online)
        {
            Console.PrintLine("This computer has no Gateway");
            return;
        }
        foreach (CcPeripheral device in Gateway.Peripherals())
        {
            Console.PrintLine(device.Name + ": " + device.Type);
        }
        foreach (CcComputer computer in Gateway.Computers())
        {
            Console.PrintLine(computer.Id + ": " + computer.Label);
            Gateway.Send(computer.Id, "hello from " + Gateway.Current);
        }
    }
}
```

Este programa lista o que há no cabo do ComputerCraft, e manda um hello para cada computador de lá.

A {{table}} mostra os membros do Gateway:

Table: Os membros do Gateway

| Membro | O que faz |
| --- | --- |
| `Gateway.Online` | Diz se esta máquina tem um Gateway funcionando. |
| `Gateway.Current` | O nome do Gateway que o programa escolheu. |
| `Gateway.Names()` | Os nomes dos Gateways, em uma lista de textos. |
| `Gateway.Select(name)` | Escolhe o Gateway que as próximas chamadas usam, pelo nome, em maiúsculas ou minúsculas. |
| `Gateway.Computers()` | Os computadores do ComputerCraft, em uma lista de CcComputer. |
| `Gateway.Peripherals()` | Os periféricos, em uma lista de CcPeripheral. |
| `Gateway.Call(peripheral, method, args)` | Pede para um periférico rodar um método, com até três argumentos depois dos dois nomes, e devolve o que ele responder. |
| `Gateway.TurnOn(id)` | Liga o computador com esse número. |
| `Gateway.Shutdown(id)` | Desliga o computador com esse número. |
| `Gateway.Reboot(id)` | Reinicia o computador com esse número. |
| `Gateway.Send(id, text)` | Manda uma mensagem para esse computador. |
| `Gateway.OnMessage(handler)` | Diz qual manipulador roda para cada mensagem que vem de um computador do ComputerCraft. |

TurnOn, Shutdown, Reboot e Send devolvem verdadeiro se deu certo. Já o Call devolve um object: para mostrar na tela, junte ele a um texto, como em "" + answer.

O que o Gateway devolve vem nestes records:

Table: Os records do Gateway

| Record | Campos | O que há em cada campo |
| --- | --- | --- |
| `CcComputer` | `CcComputer.Id, CcComputer.Name, CcComputer.Label, CcComputer.Online` | O número, o nome e o rótulo do computador, e se ele está ligado. |
| `CcPeripheral` | `CcPeripheral.Name, CcPeripheral.Type, CcPeripheral.Methods` | O nome e o tipo do periférico, e os nomes dos métodos dele. |
| `GatewayMessage` | `GatewayMessage.From, GatewayMessage.Text, GatewayMessage.Tick` | O número de quem mandou, o texto, e o tick em que chegou. |

Uma chamada usa o Gateway que o programa escolheu com o Select. Se ele não escolheu nenhum, vale o primeiro que a máquina lista.

Do lado do ComputerCraft, a sua mensagem chega como o evento jsc_message, e um programa de lá espera por ela com os.pullEvent("jsc_message") ([](jsc:computercraft_side)). Para ouvir as respostas, use o OnMessage em um programa residente ([](jsc:sigma_entry_points)).

Atravessar um Gateway custa mais do que quase tudo que um programa faz: o Call custa 100 instruções e mais 5 por argumento, o Send e os três que mexem na energia custam 20, e as duas listas custam 30 e mais uma por linha. O resto custa 5, e ficar ouvindo não custa nada.

Toda chamada de método fica escrita no log do Gateway: como chamado, se passou, ou com o texto da recusa, se não passou. E as permissões que você ajusta em um Gateway são para o lado do ComputerCraft, então não seguram os seus próprios programas ([](jsc:gateway_permissions)).

## Se algo der errado

> [!PROBLEM] O programa para e diz que este computador não tem um Gateway.
> Ligue um Gateway de Rede ao computador em que o programa roda, ou rode o programa naquele que tem um.

> [!PROBLEM] O programa para e diz que este computador não tem um Gateway com esse nome.
> Confira os nomes com o Gateway.Names.

> [!PROBLEM] O programa para e diz que o Gateway não tem um lado ComputerCraft, e pergunta se o ComputerCraft está instalado.
> Instale o CC: Tweaked e abra o jogo de novo.

> [!PROBLEM] O Gateway.Call para o programa com um texto de erro.
> Não há esse periférico no cabo, ele não tem esse método, ou o próprio método recusou. Confira os nomes e os métodos no Gateway.Peripherals.

> [!PROBLEM] O compilador diz que 'Gateway' está em External.ComputerCraft.
> O arquivo é antigo, de quando o Gateway ficava em System. Coloque using External.ComputerCraft.\*; no topo.

> [!SEE] jsc:network_gateway, jsc:computercraft_side, jsc:computercraft_peripheral
