---
section: the_internet
order: 110
icon: jsc:mainframe
---
# Names and domains

The Mainframe is its network's name server, so you reach a computer by its name. It answers every computer that asks for a name, as a DNS server does, and the network tools ask it: `nslookup`, `dig` and `ping` by name ([](jsc:internet_tools)).

> [!DEFINE] Domain
> A name under which a network's computers are reached from anywhere, as `ores-network.com`.

## The network's own domain

Every network answers to `<name>.com`, made from its name: a network called Ores Network is `ores-network.com`. A network with no name yet goes by `net-` and a short form of its identity. Each computer is reached as its hostname under it, `pc-3fa2c1.ores-network.com`, and the bare domain reaches the network's public address, or its Mainframe while it has none.

## Domains of its own

On the DNS page of the Addressing tab, Add domain gives the network another domain. With Name every computer in it ticked, every computer is reached under that domain too, by its hostname. Add name sets one name in a domain:

Table: The kinds of name

| Type | What it points to |
| --- | --- |
| A | An IPv4 address. |
| AAAA | An IPv6 address. |
| CNAME | Another name, which is looked up in turn, up to eight times. |

`www.shop.com` set as a CNAME of `shop-server` sends the browsers that ask for the first to the second.

## Across networks

A short name, a bare hostname, reaches only the network's own computers. A full name reaches the computers of every network this one reaches: federated by a WAN Gateway, by dial-up, or between dimensions. A network on its own sees only its own names.

When two networks this one reaches claim the same domain, neither answers for it, and the event log says so.

## If something goes wrong

> [!PROBLEM] A name does not resolve from another network.
> Use the full name, with the domain. Check that the two networks are federated, and that the name is set on the DNS page of the network that owns it.

> [!PROBLEM] A domain stopped answering.
> Two networks this one reaches both claim it. Remove it from one of them.
