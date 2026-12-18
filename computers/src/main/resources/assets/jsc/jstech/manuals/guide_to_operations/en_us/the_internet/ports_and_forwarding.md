---
section: the_internet
order: 120
icon: jsc:mainframe
---
# Ports and port forwarding

Programs talk to each other across the network by ports, and you write them in Sigma#. A Sigma# program listens on a port, a number from 1 to 65535, and other programs connect to it there, by the computer's name or address and that number. The library's Port, Connection and Datagram types do it ([](jsc:sigma_reference_library)). Only one program of a machine can hold a port at a time.

> [!DEFINE] Port
> A number on a computer that one of its programs listens on, for others to connect to.

A connection carries values both ways until either end closes it. A datagram is one message sent to a port with no connection; nobody answers it, and it can be lost.

## Between networks

Inside a network every computer reaches every other. Between networks two things stand in the way.

The network's IPv4 addresses are its own. Going out, its gateway translates them to the network's public address, so a computer of another network cannot reach one of them by its private address. A port forwarding rule lets it in: on the Port forwarding page of the Addressing tab, a rule names an outside port and its protocol (TCP or UDP), and the computer and port inside it goes to. Callers from outside connect to the network's public address and that port.

> [!DEFINE] Port forwarding
> A rule of a network's gateway that sends the calls to one of its outside ports to a computer inside.

IPv6 addresses are global: a computer is reached by its IPv6 address with no rule, and only its own firewall decides ([](jsc:firewalls)).

Across a federation, the far network must also let this one call. BorderLink's Call right, on the far gateway's port, allows it; without it every call is refused. A call between networks takes a tick more for every border it crosses, and a telephone call adds its modems' lag.

## The tools

`netstat` lists the ports a computer's programs listen on and the connections open to them. `nc` checks whether a port is open (`nc -zv name port`) and sends a single message (`nc -u name port words`).

## If something goes wrong

> [!PROBLEM] A connection to another network is refused.
> The far network gives no Call right on its gateway's port, or forwards nothing on that port. Set both, or connect by the computer's IPv6 address.

> [!PROBLEM] A program cannot listen on its port.
> Another program of the machine holds it already. Stop that one, or pick another port.
