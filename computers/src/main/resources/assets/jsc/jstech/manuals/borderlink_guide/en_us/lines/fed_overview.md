---
section: fed_lines_basics
order: 600
icon: jsc:wan_gateway
---
# Two networks, one line

A long-distance line joins two places that no cable could: you put a WAN Gateway Computer at each end, and the line runs between their ports. What the line does depends on where the Mainframes are.

> [!DEFINE] WAN Gateway Computer
> The computer at either end of a long-distance line, with a port for the line for each of its WAN Interface Cards.

> [!DEFINE] Extension
> A long-distance line with a Mainframe on one side only: the network reaches over the line into the other place.

> [!DEFINE] Federation
> A long-distance line with a Mainframe on each side: two networks that stay two, and work with each other as far as each allows.

With a Mainframe on one side only, the line extends that network: the computers, racks and cables at the other end join it, as if one cable ran between them. With a Mainframe on each side, the two networks federate. Each keeps its own storage, its own Operations and its own log; each sees and moves the other's items only as far as the other's gateway lets it.

> [!DEFINE] Nouvell BorderLink
> The WAN Gateway Computer's own service, which carries its long-distance lines and says what each far side may do here.

## Joining two places, step by step

1. Place a WAN Gateway Computer in each place, and give it its parts and its energy ([](jsc:fed_gateway_computer)). Join each to the backbone of the network it stands on.
2. Put a WAN Interface Card for the same line in each ([](jsc:fed_wan_lines)).
3. Install a system on each, and then Nouvell BorderLink ([](jsc:fed_borderlink_window)).
4. Lay the long-distance cable from a port of one gateway to a port of the other. The first card of a gateway works port 1, the leftmost as you stand behind it.
5. Look at BorderLink on either gateway: the port says UP, and beside it Extension or Federation. The lamp over the port is green too.
6. For a federation, say on each side what the other may do ([](jsc:fed_rights_table)). Until you do, each only sees what the other holds.

## When a Mainframe is off

A Mainframe switched off still has its network. The line stays up as a federation, with the same rights on each side, and the other network never takes that network's servers as its own. Until its Mainframe runs again, what you ask of that network waits.

A federation never makes a network conflict: that comes only from two Mainframes on the same network.

Two other ways federate networks with no line at all: a modem and a telephone number, slow and early ([](jsc:dial_up)), and an Exa card that reaches another dimension ([](jsc:interdimensional_links)).

> [!SEE] jsc:fed_gateway_computer, jsc:fed_rights_table, jsc:wan_gateways
