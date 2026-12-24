---
section: the_internet
order: 110
icon: jsc:mainframe
---
# Names and domains

The Mainframe is its network's name server, so you reach a computer by its name. It answers every computer that asks for a name, as a DNS server (Domain Name System) does, and the network tools ask it: `nslookup`, `dig` and `ping` by name ([](jsc:internet_tools)). It works by itself from the first day; you come here when you want names of your own, such as an address for a site.

> [!DEFINE] Domain
> A name under which a network's computers are reached from anywhere, as `ores-network.com`.

## The network's own domain

Every network answers to `<name>.com`, made from its name: a network called Ores Network is `ores-network.com`. A network with no name yet goes by `net-` and a short form of its identity. You name the network in the Network Manager ([](jsc:network_identity)).

Each computer is reached as its hostname under it, `pc-3fa2c1.ores-network.com`, and the bare domain reaches the network's public address, or its Mainframe while it has none.

## Domains of its own

On the DNS page of the Addressing tab of the Network Manager, a network takes other domains and names:

1. Press Add domain..., and type any name with any ending, but not the `.com` another network has by its name. It costs nothing.
2. Tick Name every computer under this domain too if every computer should be reached under it, by its hostname.
3. Pick the domain in the list, and press Add name... to set one name in it.
4. Give the name, its type and what it points to:

Table: The kinds of name

| Type | What it points to |
| --- | --- |
| A | An IPv4 address. |
| AAAA | An IPv6 address. |
| CNAME | Another name, which is looked up in turn, up to eight times. |

For example, `www.shop.com` set as a CNAME of `shop-server` sends the browsers that ask for the first to the second. To see that a name answers, type `nslookup` and the name at any prompt of the network.

## Across networks

A short name, a bare hostname, reaches only the network's own computers. A full name reaches the computers of every network this one reaches: federated by a WAN Gateway, by dial-up, or between dimensions. A network on its own sees only its own names.

When two networks this one reaches claim the same domain, neither answers for it, and the event log says so.

## If something goes wrong

> [!PROBLEM] A name does not resolve from another network.
> Use the full name, with the domain. Check that the two networks are federated, and that the name is set on the DNS page of the network that owns it.

> [!PROBLEM] Add domain answers "<domain> comes with the name of the network <name>".
> That `.com` is the other network's own. Choose another name, or the same one with another ending.

> [!PROBLEM] A domain stopped answering.
> Two networks this one reaches both claim it. Remove it from one of them.

> [!SEE] jsc:addresses, jsc:websites, jsc:browsers
