---
section: library_network
order: 450
---
# Port e Connection: programas que conversam por portas

Todo computador de uma rede tem um endereço e um hostname ([](jsc:addresses)), e um programa pode escutar em uma das portas dele, como faz um servidor de verdade ([](jsc:ports_and_forwarding)). Outro programa se conecta a essa porta, pelo hostname ou pelo endereço do computador, e os dois conversam nos dois sentidos pelo tempo que quiserem. Também dá para mandar um valor só para uma porta, sem conexão nenhuma. Use isso quando os seus programas ficam em computadores diferentes e um precisa pedir alguma coisa ao outro.

Port, Connection, PortMessage e Datagram ficam em System.Network, e chegaram com a versão 3 do Sigma#. Para fazer uma página que um navegador abre, use o Http ([](jsc:http_library)). E, para mandar um valor para todos os computadores interessados, use um canal ([](jsc:messaging_library)).

Um programa que escuta precisa ficar no ar, então escreva estas linhas no OnInit de um programa residente ([](jsc:sigma_entry_points)). O que se conecta também: o manipulador dele só é chamado alguns ticks depois, e um programa de console já teria acabado. Este aqui devolve tudo o que mandam para ele:

```sgs Echo.sgs
Port.Listen(7000, connection =>
        connection.OnReceive(message => message.Connection.Send(message.Value)));
```

E este, em outro computador, manda um hello para ele e mostra o que volta:

```sgs Ask.sgs
Port.Connect("srv-echo", 7000, connection => {
    if (connection.Open) {
        connection.OnReceive(message => Console.PrintLine("echo: " + message.Value));
        connection.Send("hello");
    } else {
        Console.PrintLine(connection.Error);
    }
});
```

A {{table}} mostra os membros do Port.

Table: Os membros do Port

| Membro | O que faz |
| --- | --- |
| `Port.Listen(port, handler)` | Escuta conexões nessa porta deste computador, de 1 a 65535. O manipulador é chamado com cada Connection que outro programa abrir para ela. |
| `Port.Bind(port, handler)` | Recebe os valores avulsos mandados para essa porta. O manipulador é chamado com um Datagram para cada um. |
| `Port.Close(port)` | Para de escutar na porta, ou de receber valores nela. |
| `Port.Connect(host, port, handler)` | Conecta a uma porta de outro computador, pelo hostname, pelo nome completo ou pelo endereço. O manipulador é chamado com a Connection quando ela abre, ou com uma em que o Open é falso e o Error diz por quê. |
| `Port.SendTo(host, port, value)` | Manda uma cópia do valor para o programa que recebe nessa porta de outro computador. |

Em cada computador, uma porta é de um programa por vez: se outro programa da máquina já estiver com ela, o Listen e o Bind param o seu, e você pode tratar isso com um catch ([](jsc:sigma_exceptions)).

Table: Os membros de uma Connection

| Membro | O que faz |
| --- | --- |
| `Connection.Send(value)` | Manda uma cópia do valor para o programa do outro lado. |
| `Connection.Close()` | Fecha a conexão, dos dois lados. |
| `Connection.OnReceive(handler)` | Chama o manipulador com um PortMessage para cada valor que chega. |
| `Connection.OnClose(handler)` | Chama o manipulador com a conexão quando ela fecha, de qualquer um dos lados. |
| `Connection.Remote` | O computador do outro lado. |
| `Connection.RemotePort` | A porta do outro lado. |
| `Connection.LocalPort` | A porta deste lado. |
| `Connection.Open` | Diz se a conexão está aberta. |
| `Connection.Error` | Por que ela não abriu, ou por que fechou. Vazio se nada deu errado. |

O que chega vem nestes records:

Table: Os records do Port

| Record | Campos | O que há em cada campo |
| --- | --- | --- |
| `PortMessage` | `PortMessage.Connection, PortMessage.Value, PortMessage.Tick` | A conexão por onde o valor veio, para o manipulador poder responder por ela, a cópia do valor, e o tick em que chegou. |
| `Datagram` | `Datagram.From, Datagram.FromPort, Datagram.Port, Datagram.Value, Datagram.Tick` | O computador que mandou e de qual porta, a porta para onde foi, a cópia do valor, e o tick em que chegou. |

O valor viaja como uma cópia, igual em um canal: texto, números, verdadeiro ou falso, e listas, mapas e records feitos disso, com até 32 KB. Ele leva um tick para cada trecho do caminho. Conectar, mandar e fechar custam 200 instruções cada, como pedir uma Operação. Já escutar não custa nada, e os manipuladores rodam com os créditos do seu programa.

Um valor avulso, mandado com o SendTo, é como um cartão-postal: ninguém avisa se ele foi lido, e um programa que não está recebendo naquela porta nunca vê ele. Quando você precisa ter certeza, use uma conexão.

Depois que o mundo é salvo e carregado de novo, o programa continua escutando nas portas dele, mas todas as conexões que ele tinha estão fechadas. Quem se conectou precisa se conectar outra vez.

Um computador de outra rede só alcança uma porta se o Gateway WAN daquela rede encaminhar ela, e se o firewall do computador que escuta deixar entrar ([](jsc:firewalls)).

## Se algo der errado

> [!PROBLEM] O programa para e diz que a porta já está aberta nesta máquina para outro programa.
> Outro programa do computador já está usando essa porta. Use outra, ou pare aquele programa.

> [!PROBLEM] O manipulador do Connect recebe uma conexão que não está aberta.
> Leia o Error dela. Nenhum programa escuta nessa porta daquele computador, a rede não conhece esse nome, ou um firewall não deixou passar.

> [!PROBLEM] O programa se conecta, mas o manipulador nunca é chamado.
> Ele é um programa de console, e o Main acabou antes. Escreva ele como um programa residente.

> [!PROBLEM] O programa para e diz que a conexão está fechada.
> O outro lado fechou, ou o programa de lá acabou. Confira o Open antes de mandar, ou use o OnClose para ser avisado.

> [!PROBLEM] O programa para no Connect ou no SendTo, e diz que este computador não está em uma rede.
> Confira o Network.Online antes ([](jsc:network_watches)).

> [!SEE] jsc:http_library, jsc:messaging_library, jsc:ports_and_forwarding
