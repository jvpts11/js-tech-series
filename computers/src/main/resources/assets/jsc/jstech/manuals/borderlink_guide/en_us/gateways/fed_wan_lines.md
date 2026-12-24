---
section: fed_gateway_parts
order: 602
---
# The five lines, and the ports

Each era has its long-distance line, and a WAN Interface Card that works it. The line runs between exactly two ends and never shares a block with another cable.

{{table}} shows the long-distance lines.

Table: The long-distance lines

| Era | Line | Its card | Carries | Reaches |
| --- | --- | --- | --- | --- |
| Vintage | Telephone Line | Modem Card | 1 item a tick | 2,000 cables |
| Legacy | Leased Line | T1 Card | 8 items a tick | 5,000 cables |
| Transition | T3 Line | T3 Card | 24 items a tick | 7,500 cables |
| Standard | VLDC Cable | VLDC Card | 64 items a tick | 10,000 cables |
| Advanced | Dark Fibre Cable | Optical Transport Card | 256 items a tick | 20,000 cables |

A port and a card each take the line of their own era and every older one. So the older of your two gateways picks the line: with a Legacy gateway at one end, lay a Leased Line, or a Telephone Line. An Exa gateway takes the cards and the lines of the eras before it; no card works the Exa's own Hollow-Core Fibre Cable.

The four ports are on the gateway's back, one in the middle of each lower block, numbered 1 to 4 from the left as you stand behind it. The first WAN Interface Card in its slots works port 1, the second port 2, and so on, so a port with no card does nothing. A lamp beside each number is green while the line is up, red while it is down, and dark with no card.

What crosses a way of several lines goes at the speed of the slowest line on it.

> [!SEE] jsc:fed_gateway_computer, jsc:data_cables
