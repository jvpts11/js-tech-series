---
section: the_internet
order: 100
icon: jsc:mainframe
---
# Addresses and hostnames

Every network has addresses of its own, and every computer on it has one. An address is how the computers find each other; a hostname is the name you use for it, since a name is easier to remember than a number. You never have to set either: the Mainframe hands the addresses out, as a real network's server does, and each computer comes with a name. You see them on the Addressing tab of the Network Manager ([](jsc:network_manager)), and on each computer's own tools ([](jsc:internet_tools)).

## The network's addresses

Each network has a private range of IPv4 addresses (10.x.0.0/16), the x worked out from the network's identity. In that range the gateway always holds host number 1 and the Mainframe host number 2. Every other computer you connect is given an address from host number 10 on, on a lease that lasts four days of the world and is renewed when half of it has gone.

> [!DEFINE] Lease
> An address the Mainframe gives a computer for a time, and renews while the computer is still on the network.

A computer's address can be fixed, so it keeps the same one for good. That helps a server that others reach by its number. Pick the computer on the Addresses page of the Addressing tab, type the address and press Fix address, or open the computer's own Settings and its Address page, and choose Fixed address. Frames has no Address page, so there you fix the address from the Network Manager.

A fixed address is refused when another computer holds it, and the page says which. Release, on the Addressing tab, or From the Mainframe, in Settings, gives the computer back to a lease.

A WAN Gateway gives its network a public IPv4 address, the one other networks see it by. Every gateway of one network shares it. Each network also has an IPv6 prefix (2001:db8:...::/64), and every computer makes its own IPv6 address from it, with no lease.

Table: The systems with IPv4 only

| System | Why |
| --- | --- |
| MC-DOS, MC-NET, Frames 95 | Their originals had no IPv6 stack. |
| Quince System, Quince OS 9 | The same. |
| UNIX System V, Solarix 2 | The same. |

## Hostnames

Every computer has a hostname, the name the network knows it by. Until you give it one it is `pc-`, `srv-` or `mainframe-` followed by six characters of the computer's identity. A hostname has lower case letters, digits and hyphens, at most 63 of them, and no hyphen at either end.

The hostname lives with the system on the disk, as `/etc/hostname` does on a Unix system. The name players give the machine, its description, lives with the machine. Installers ask for the hostname too. To change it later:

Table: Changing a hostname

| Where | How |
| --- | --- |
| A Unix prompt | `hostname NAME` |
| Frames | Settings, System, Rename this PC, which sets both names |
| GNOME | About, on the Hostname row |

> [!DEFINE] Hostname
> The name a computer goes by on its network, kept with its system.

Inside a network, a hostname reaches its computer. A computer's full name adds the network's domain: `pc-3fa2c1.ores-network.com` ([](jsc:names_and_domains)).

A virtual machine or a Solarix zone is a computer of the network while it runs. It has an address of its own, its name is its hostname, and the Addressing tab lists it as a guest or a zone of its machine.

When a network has more than one WAN Gateway, they all share its public address, as CARP shares one, and the Addressing tab says how many.

## Names that must not repeat

Network names are unique on the server. Renaming a network to a name another one holds is refused, and the Rename network dialog says who holds it.

Two computers of one network may not share a hostname. When they do, the Map rings both with NAME CONFLICT, the Cluster Manager raises an alert, and both computers show "A duplicate name exists on the network" with a Rename... button. The same hostname on two federated networks is fine.

A network whose last Mainframe is broken ends: its name, its addresses and its domains go with it. The next Mainframe you place lays down a new network.

## If something goes wrong

> [!PROBLEM] A computer has no address.
> It is on no network. Join its cable to a router, and see that the network's Mainframe is on ([](jsc:first_network)).

> [!PROBLEM] A fixed address is refused.
> Another computer of the network holds that address. Pick another one, or release the other computer first.

> [!PROBLEM] A computer says a duplicate name exists.
> Another computer of the network has the same hostname. Rename one of them.

> [!SEE] jsc:names_and_domains, jsc:internet_tools
