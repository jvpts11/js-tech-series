---
section: library_reach
order: 467
---
# EventLog e Channel: falar com outros programas

O seu programa pode escrever no log de eventos da rede, que é onde você lê o que aconteceu, e pode mandar valores para programas de outros computadores sem saber quais são. Quem faz isso são o EventLog e o Channel, que ficam em System.Network. Os dois chegaram com a versão 3 do Sigma#, e os dois precisam que a máquina esteja em uma rede. Fora de uma, qualquer chamada para o programa com uma NetworkException, que você pode tratar com um catch ([](jsc:sigma_exceptions)).

Um canal é um nome combinado entre os programas. Um deles manda um valor no canal door, e todos os que escutam o door nos outros computadores ouvem, não importa quem sejam. Para falar com um programa só, em um computador que você conhece, use uma porta ([](jsc:ports_library)). E, entre programas do mesmo computador, use mensagens ([](jsc:programs_and_processes)).

Estas linhas escutam um canal, mandam um valor nele e escrevem no log:

```sgs Door.sgs
Channel.Listen("door", message =>
        Console.PrintLine(message.From + " says " + message.Value));
Channel.Send("door", "open");
EventLog.Write("warn", "The north door is open");
```

Um programa que escuta precisa ficar no ar, então escreva a primeira linha no OnInit de um programa residente ([](jsc:sigma_entry_points)). Rode ele em dois computadores da rede, e cada um vai ouvir o que o outro mandar. Só que um programa nunca ouve o que o próprio computador manda.

A {{table}} mostra os membros do EventLog e do Channel:

Table: Os membros do EventLog e do Channel

| Membro | O que faz |
| --- | --- |
| `EventLog.Write(level, text)` | Escreve no log de eventos da rede, em nome desta máquina, no nível info, warn ou error. O texto é uma linha só, com até 256 caracteres. Todo programa que ouve pelo Network.OnEvent fica sabendo. |
| `Channel.Listen(name, handler)` | Chama o manipulador com um ChannelMessage cada vez que um valor é mandado no canal com esse nome. Se você chamar de novo para o mesmo canal, vale o último manipulador. |
| `Channel.Close(name)` | Para de ouvir o canal. |
| `Channel.Send(name, value)` | Manda uma cópia do valor pelo canal, para os programas das outras máquinas que ouvem ele: nesta rede, e nas redes federadas que deixam a sua mandar para lá. |

O log de eventos é o mesmo que o Gerenciador de Rede mostra ([](jsc:network_manager)). E o que chega por um canal vem neste record:

Table: Os records do Channel

| Record | Campos | O que há em cada campo |
| --- | --- | --- |
| `ChannelMessage` | `ChannelMessage.Channel, ChannelMessage.From, ChannelMessage.Value, ChannelMessage.Tick` | O canal por onde veio, a máquina que mandou, a cópia do valor, e o tick em que chegou. |

O nome de um canal tem até 64 caracteres, e maiúsculas contam: Door e door são dois canais. O valor viaja como uma cópia: texto, números, verdadeiro ou falso, e listas, mapas e records feitos disso, com até 32 KB no total. Se você mudar a sua cópia, nada muda em quem mandou. Um manipulador, um arquivo, uma janela ou uma thread não podem ser mandados.

O valor leva um tick para atravessar a rede dele, mais um se o computador que manda estiver no wi-fi, e mais um para cada fronteira entre redes federadas. Ninguém guarda ele: um programa que começa a ouvir depois nunca vai receber, e nada avisa quem mandou se alguém ouviu. Mandar custa 200 instruções, como pedir uma Operação, e escrever no log custa 100, como gravar em um arquivo. Ouvir não custa nada, o manipulador roda com os créditos do seu programa, e os canais que ele ouve continuam depois que o mundo é salvo.

## Se algo der errado

> [!PROBLEM] O programa para e diz que este computador não está em uma rede.
> O EventLog e o Channel precisam de uma rede. Confira o Network.Online antes ([](jsc:network_watches)).

> [!PROBLEM] O programa para e diz que uma palavra não é um nível do log de eventos.
> Escreva info, warn ou error, em maiúsculas ou minúsculas.

> [!PROBLEM] O programa para e diz que uma entrada do log de eventos é uma linha de até 256 caracteres.
> Encurte o texto, e tire as quebras de linha dele.

> [!PROBLEM] O programa para e diz que isso não é o nome de um canal.
> O nome tem de 1 a 64 caracteres, em uma linha só.

> [!PROBLEM] Um programa nunca ouve o que você manda.
> Ele só ouve um canal que está escutando, com exatamente o mesmo nome, e só o que vem de outra máquina. Também precisa ser um programa residente, e estar no ar na hora em que você manda. Entre redes federadas, confira se a dele deixa a sua mandar para lá ([](jsc:wan_gateways)).

> [!SEE] jsc:network_watches, jsc:ports_library, jsc:wan_gateways
