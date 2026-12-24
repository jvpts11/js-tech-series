---
section: the_internet
order: 120
icon: jsc:mainframe
---
# Ports and port forwarding

A computer runs many programs, and a port says which of them a call is for: the address is the house, the port is the door. Programs talk to each other across the network by ports, and you write them in Sigma#. A Sigma# program listens on a port, a number from 1 to 65535, and other programs connect to it there, by the computer's name or address and that number. The library's Port, Connection and Datagram types do it ([](jsc:sigma_reference_library)). Only one program of a machine can hold a port at a time.

> [!DEFINE] Port
> A number on a computer that one of its programs listens on, for others to connect to.

A connection carries values both ways until either end closes it. A datagram is one message sent to a port with no connection; nobody answers it, and it can be lost.

You need this page in two cases: when you write a program that others call, and when players of another network should reach a site or a program of yours.

## Between networks

Inside a network every computer reaches every other. Between networks two things stand in the way.

The network's IPv4 addresses are its own. Going out, its gateway translates them to the network's public address, so a computer of another network cannot reach one of them by its private address. A port forwarding rule lets it in: it names an outside port and its protocol (TCP or UDP), and the computer and port inside it goes to. Callers from outside connect to the network's public address and that port.

> [!DEFINE] Port forwarding
> A rule of a network's gateway that sends the calls to one of its outside ports to a computer inside.

To let other networks open a site on your server `web01`:

1. Open the Network Manager, the Addressing tab, and its Port forwarding page.
2. Press Add rule... and give the rule a name.
3. Set the outside port, port 80 for a site, and the protocol, TCP.
4. Set the hostname inside, `web01`, and its port, port 80.
5. Leave In force on, and press OK.

It works when a computer of the other network opens your domain, as `ores-network.com`, and sees the site.

IPv6 addresses are global: a computer is reached by its IPv6 address with no rule, and only its own firewall decides ([](jsc:firewalls)).

Across a federation, the far network must also let this one call. BorderLink's Call our servers right, on the far gateway's port, allows it; without it every call is refused ([](jsc:wan_gateways)). A call between networks takes a tick more for every border it crosses, and a telephone call adds its modems' lag.

## The tools

`netstat` lists the ports a computer's programs listen on and the connections open to them. `nc` checks whether a port is open (`nc -zv name port`) and sends a single message (`nc -u name port words`). Not every system has both ([](jsc:internet_tools)).

## If something goes wrong

> [!PROBLEM] A connection to another network is refused.
> The far network gives no Call our servers right on its gateway's port, or forwards nothing on that port. Set both, or connect by the computer's IPv6 address.

> [!PROBLEM] The Port forwarding page has no public address.
> The network has no WAN Gateway yet, so nothing outside can reach it ([](jsc:wan_gateways)).

> [!PROBLEM] A program cannot listen on its port.
> Another program of the machine holds it already. Stop that one, or pick another port.

> [!SEE] jsc:addresses, jsc:firewalls, jsc:web_and_certificates
