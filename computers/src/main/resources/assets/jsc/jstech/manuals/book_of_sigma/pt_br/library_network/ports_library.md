---
section: library_network
order: 450
---
# Port e Connection: programas conversando por porta

Todo computador de uma rede tem um endereço e um hostname ([](jsc:addresses)), e um programa pode escutar numa das portas dele, como um servidor de verdade faz ([](jsc:ports_and_forwarding)). Outro programa se conecta a essa porta pelo hostname ou pelo endereço do computador, e os dois conversam nos dois sentidos; ou um programa manda um único valor a uma porta, sem conexão. Port, Connection, PortMessage e Datagram são tipos embutidos de System.Network e chegaram com o Sigma# 3.

{{table}} mostra os membros de Port.

Table: Membros de Port

| Membro | O que faz |
| --- | --- |
| `Port.Listen(port, handler)` | Escuta conexões naquela porta deste computador, de 1 a 65535: o handler é chamado com cada Connection que outro programa abre para ela. |
| `Port.Bind(port, handler)` | Recebe os valores avulsos mandados àquela porta: o handler é chamado com um Datagram para cada um. |
| `Port.Close(port)` | Para de escutar na porta, ou de estar ligado a ela. |
| `Port.Connect(host, port, handler)` | Conecta a uma porta de outro computador, pelo hostname, pelo nome completo ou pelo endereço. O handler é chamado com a Connection quando ela abre, ou com uma cujo Open é falso e cujo Error diz por quê. |
| `Port.SendTo(host, port, value)` | Manda uma cópia do valor ao programa ligado àquela porta de outro computador. |

Uma porta de um computador é de um programa por vez: quando outro programa da máquina já a tem aberta, Listen e Bind param o programa, o que você pode capturar.

Table: Membros de Connection

| Membro | O que faz |
| --- | --- |
| `Connection.Send(value)` | Manda uma cópia do valor ao programa na outra ponta. |
| `Connection.Close()` | Fecha a conexão, nas duas pontas. |
| `Connection.OnReceive(handler)` | Chama o handler com uma PortMessage para cada valor que chega. |
| `Connection.OnClose(handler)` | Chama o handler com a conexão quando ela fecha, por qualquer das pontas. |
| `Connection.Remote` | O computador na outra ponta. |
| `Connection.RemotePort` | A porta na outra ponta. |
| `Connection.LocalPort` | A porta nesta ponta. |
| `Connection.Open` | Sim enquanto a conexão está aberta. |
| `Connection.Error` | Por que ela não abriu, ou por que fechou; vazio quando nada deu errado. |

O que chega vem nestes records:

Table: Records de Port

| Record | Campos | O que cada campo guarda |
| --- | --- | --- |
| `PortMessage` | `PortMessage.Connection, PortMessage.Value, PortMessage.Tick` | A conexão por onde veio, para o handler responder por ela, a cópia do valor e o tick em que chegou. |
| `Datagram` | `Datagram.From, Datagram.FromPort, Datagram.Port, Datagram.Value, Datagram.Tick` | O computador que o mandou e de qual porta, a porta para onde foi mandado, a cópia do valor e o tick em que chegou. |

Um valor viaja como cópia, como num canal: texto, números, sim e não, e listas, mapas e records deles. Ele leva um tick por salto do caminho. Conectar, mandar e fechar custam 200 créditos cada, como pedir uma Operation; escutar e ligar não custam nada, e os handlers rodam com os créditos do seu programa.

Um computador de outra rede só chega a uma porta quando o WAN Gateway dessa rede a encaminha, e só quando o firewall do computador que escuta o deixa entrar ([](jsc:firewalls)).

```sgs Echo.sgs
Port.Listen(7000, connection =>
        connection.OnReceive(message => message.Connection.Send(message.Value)));
```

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

## Se algo der errado

> [!PROBLEM] O programa para e diz que a porta já está aberta nesta máquina para outro programa.
> Outro programa do computador escuta nessa porta, ou está ligado a ela. Use outra porta, ou encerre esse programa.

> [!PROBLEM] O handler do Connect recebe uma conexão que não está aberta.
> Leia o Error dela. Nenhum programa escuta naquela porta daquele computador, o nome não é um que a rede conhece, ou um firewall o mantém fora.

> [!SEE] jsc:http_library, jsc:messaging_library
