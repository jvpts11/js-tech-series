---
section: library_network
order: 450
---
# Port and Connection: programs talking by port

Every computer of a network has an address and a hostname ([](jsc:addresses)), and a program can listen on one of its ports, as a real server does ([](jsc:ports_and_forwarding)). Another program connects to that port by the computer's hostname or address, and the two talk both ways; or a program sends a single value to a port, with no connection. Port, Connection, PortMessage and Datagram are built-in types of System.Network, and came with Sigma# 3.

{{table}} shows the members of Port.

Table: Port members

| Member | What it does |
| --- | --- |
| `Port.Listen(port, handler)` | Listens for connections on that port of this computer, 1 to 65535: the handler is called with each Connection another program opens to it. |
| `Port.Bind(port, handler)` | Takes the single values sent to that port: the handler is called with a Datagram for each. |
| `Port.Close(port)` | Stops listening on the port, or being bound to it. |
| `Port.Connect(host, port, handler)` | Connects to a port of another computer, named by its hostname, its full name or its address. The handler is called with the Connection once it is open, or with one whose Open is false and whose Error says why. |
| `Port.SendTo(host, port, value)` | Sends a copy of the value to the program bound to that port of another computer. |

A port of a computer is for one program at a time: when another program of the machine has it open, Listen and Bind stop the program, which you can catch.

Table: Connection members

| Member | What it does |
| --- | --- |
| `Connection.Send(value)` | Sends a copy of the value to the program at the other end. |
| `Connection.Close()` | Closes the connection, at both ends. |
| `Connection.OnReceive(handler)` | Calls the handler with a PortMessage for each value that arrives. |
| `Connection.OnClose(handler)` | Calls the handler with the connection when it closes, from either end. |
| `Connection.Remote` | The computer at the other end. |
| `Connection.RemotePort` | The port at the other end. |
| `Connection.LocalPort` | The port at this end. |
| `Connection.Open` | Yes while the connection is open. |
| `Connection.Error` | Why it could not open, or why it closed; empty when nothing went wrong. |

What arrives comes in these records:

Table: Records of Port

| Record | Fields | What each field holds |
| --- | --- | --- |
| `PortMessage` | `PortMessage.Connection, PortMessage.Value, PortMessage.Tick` | The connection it came on, so the handler can answer on it, the copy of the value, and the tick it arrived on. |
| `Datagram` | `Datagram.From, Datagram.FromPort, Datagram.Port, Datagram.Value, Datagram.Tick` | The computer that sent it and from which port, the port it was sent to, the copy of the value, and the tick it arrived on. |

A value travels as a copy, as on a channel: text, numbers, yes and no, and lists, maps and records of them. It takes a tick for every hop of the way. Connecting, sending and closing cost 200 credits each, as asking for an Operation does; listening and binding cost nothing, and the handlers run on your program's credits.

A computer of another network reaches a port only when that network's WAN Gateway forwards it, and only when the firewall of the computer that listens lets it in ([](jsc:firewalls)).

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

## If something goes wrong

> [!PROBLEM] The program stops and says the port is already open on this machine for another program.
> Another program of the computer listens on that port, or is bound to it. Use another port, or end that program.

> [!PROBLEM] Connect's handler gets a connection that is not open.
> Read its Error. No program listens on that port of that computer, the name is not one the network knows, or a firewall keeps it out.

> [!SEE] jsc:http_library, jsc:messaging_library
