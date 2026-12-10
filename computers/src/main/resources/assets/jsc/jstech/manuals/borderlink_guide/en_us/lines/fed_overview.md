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

A federation never makes a network conflict: that comes only from two Mainframes on the same network.

> [!DEFINE] Nouvell BorderLink
> The WAN Gateway Computer's own service, which carries its long-distance lines and says what each far side may do here.

> [!SEE] jsc:fed_gateway_computer, jsc:fed_rights_table, jsc:wan_gateways
